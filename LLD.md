# SplitMate low-level design

[Reference: Designing Splitwise](https://github.com/ashishps1/awesome-low-level-design/blob/main/problems/splitwise.md)

Keep the reference's group, payer, participant and transfer relationships. Replace polymorphic split records with a pure calculation strategy and persisted final shares. Replace the singleton's maps with injected stateless services and a transactional relational ledger. One currency (INR), one payer per expense. A payment records a transfer, it does not move funds.

## Class model
```mermaid
classDiagram
  Group "1" *-- "*" GroupMember
  GroupMember "*" --> "1" User
  Group "1" <-- "*" Expense
  Expense "*" --> "1" User : payer
  Expense "1" *-- "*" ExpenseSplit
  ExpenseSplit "*" --> "1" User
  Group "1" <-- "*" Balance
  Balance --> User : user and otherUser
  Settlement --> User : sender and receiver
  Settlement --> Group
  SplitwiseService --> GroupService
  SplitwiseService --> BalanceService
  ExpenseService --> BalanceService
  SettlementService --> BalanceService
  ExpenseService --> SplitStrategyFactory
  SplitStrategyFactory --> SplitStrategy
  class SplitStrategy {
    <<interface>>
    +calculate(total, participants) Map
  }
  SplitStrategy <|.. EqualSplitStrategy
  SplitStrategy <|.. PercentSplitStrategy
  SplitStrategy <|.. ExactSplitStrategy
```

## Accounting and concurrency

Store one signed row per group and unordered pair, ordered by canonical UUID text. Positive means the first user is owed money. Each non-self share credits the payer against its participant. An edit reverses the old postings before applying new ones; deletion reverses only. A payment credits the sender against the receiver. Sum both sides with opposite signs to get net balances. Net totals always sum to zero.

Pairwise history may contain cycles. For simplified payments accept transfers from net debtors to net creditors up to both outstanding amounts, even without a direct edge. Also allow direct repayments up to direct debt. Show both raw edges and net positions; a zero-net group needs no further payments. Keep historical participants in the group by refusing removal while referenced.

Use READ COMMITTED and acquire the group row for update before membership checks and ledger mutations, including first insert for a pair. Resolve expense group by scalar query before locking, then load fresh state. Serialize only within a group. Require a version on edits/deletes to reject stale clients; JPA versions guard concurrent row updates. Roll back the entire command on any failure. Concurrent collections in one JVM cannot enforce these invariants across processes.

## Calculation contracts

Validate positive two-decimal totals and distinct members. For equal and percentage quotas floor to paisa, then award missing paisa in descending fractional remainder order, UUID text breaking ties. Reject any zero result. Exact amounts must already reconcile. O(p log p) time and O(p) space for p participants with deterministic ordering.

For m members and b balance rows, aggregate in O(m+b) expected time. Match largest outstanding debtor and creditor with UUID tie-breaking using ordered queues. Each step clears at least one position, at most m-1 transfers. O(b + m log m) expected time, O(m) auxiliary space excluding input. Greedy reduces transfers but does not guarantee a global minimum.

## Boundaries and permissions

Spring constructor injection supplies repositories (persistence abstraction) and collaborators. A factory resolves the enum once per request; strategies encapsulate independent allocation rules. DTOs define input and output contracts; a mapper prevents recursive ORM serialization and password disclosure. The facade coordinates composite reads. Group creator administers membership. Only the authenticated payer creates, edits or deletes their own expense; only the sender records payments. All group operations require membership.

## Schema (Flyway V1)

```mermaid
erDiagram
    USERS ||--o{ GROUP_MEMBERS : joins
    EXPENSE_GROUPS ||--|{ GROUP_MEMBERS : includes
    EXPENSE_GROUPS ||--o{ EXPENSES : contains
    USERS ||--o{ EXPENSES : pays
    EXPENSES ||--|{ EXPENSE_SPLITS : allocates
    USERS ||--o{ EXPENSE_SPLITS : owes
    EXPENSE_GROUPS ||--o{ BALANCES : scopes
    USERS ||--o{ BALANCES : either_side
    EXPENSE_GROUPS ||--o{ SETTLEMENTS : records
    USERS ||--o{ SETTLEMENTS : sends_or_receives
    GROUP_MEMBERS {
        uuid id PK
        uuid group_id FK
        uuid user_id FK
        varchar role
    }
    EXPENSES {
        uuid id PK
        uuid group_id FK
        uuid paid_by_id FK
        numeric amount
        bigint version
        bigint revision
    }
    EXPENSE_SPLITS {
        uuid id PK
        uuid expense_id FK
        uuid user_id FK
        numeric amount_owed
    }
    BALANCES {
        uuid id PK
        uuid group_id FK
        uuid user_id FK
        uuid other_user_id FK
        numeric amount
        bigint version
    }
    SETTLEMENTS {
        uuid id PK
        uuid group_id FK
        uuid sender_id FK
        uuid receiver_id FK
        numeric amount
    }
```

[Migration](src/main/resources/db/migration/V1__ledger.sql): unique normalized email, one membership per user/group and one allocation per expense/user. Composite membership foreign keys protect payers, pair endpoints and settlement parties. The service verifies split membership under lock. Date and ID indexes support stable ordering. Monetary columns have scale two; balances have extra headroom for aggregation. Zero rows are retained to preserve pair history. Expense revision forces a version change even on split-only edits.

## Expense creation

```mermaid
sequenceDiagram
    actor Payer
    Payer->>ExpenseController: POST group expense + JWT
    ExpenseController->>ExpenseService: create(subject, group, input)
    ExpenseService->>GroupService: lock group and check membership
    ExpenseService->>SplitStrategyFactory: get(type)
    SplitStrategyFactory-->>ExpenseService: strategy
    ExpenseService->>SplitStrategy: calculate(total, participants)
    ExpenseService->>GroupService: resolve all participants
    ExpenseService->>ExpenseRepository: save expense with splits
    ExpenseService->>BalanceService: post non-self shares
    BalanceService->>BalanceRepository: insert or adjust signed pairs
    ExpenseService-->>ExpenseController: commit and return view
    ExpenseController-->>Payer: 201
```

## Settlement

```mermaid
sequenceDiagram
    actor Sender
    Sender->>SettlementController: POST payment + JWT
    SettlementController->>SettlementService: pay(subject, group, input)
    SettlementService->>GroupService: lock group and validate parties
    SettlementService->>BalanceService: read current positions
    alt exceeds debt
        SettlementService-->>SettlementController: rollback, 409
    else valid
        SettlementService->>BalanceService: credit sender against receiver
        SettlementService->>SettlementRepository: save receipt
        SettlementService-->>SettlementController: commit and return receipt
        SettlementController-->>Sender: 201
    end
```

For example, if C owes B ₹10 and B owes A ₹10, C can pay A ₹10. The three pair postings then form a cycle; net balances are zero. Use suggestions for a net settlement plan, not the sum of direct and suggested payments. A later expense correction never deletes an existing receipt; it may create a credit in the opposite direction.

Lock duration grows with group size. Expense creation performs membership and pair lookups per participant. Group reads use ordinary READ COMMITTED queries and are not a frozen snapshot across requests. Suggestions are advisory; the server revalidates payment limits after locking.
