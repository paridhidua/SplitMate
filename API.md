# SplitMate HTTP API

Use dummy values in API examples. Never commit real passwords, bearer tokens, or signing keys. PostgreSQL credentials and the JWT signing secret belong on the server, not in API requests. Group administrators use their own login token; there is no separate admin key.

Send JSON with Content-Type: application/json. Use Authorization: Bearer ACCESS_TOKEN except for registration, login and the documentation. All IDs are UUIDs. The examples below use placeholders in angle brackets; replace them with returned IDs.

| Method and path | Request / response |
| --- | --- |
| POST /api/auth/register | name, email, password (8+ characters, at most 72 UTF-8 bytes); 201 accessToken and userId |
| POST /api/auth/login | email, password; 200 accessToken and userId |
| GET /api/users/me | Own id, name, email |
| GET /api/users/{id} | Self or another member of a shared group |
| POST /api/groups | name and optional description; 201 group with creator as ADMIN |
| GET /api/groups | Groups you belong to |
| GET /api/groups/{id} | Group details and members |
| POST /api/groups/{id}/members | Admin: {"userId":"<other user>"}; 204 |
| DELETE /api/groups/{id}/members/{userId} | Admin: remove member without ledger history; 204 |
| POST /api/groups/{id}/expenses | Expense input below; 201 expense including version |
| GET /api/groups/{id}/expenses | Expenses by descending expense date |
| GET /api/expenses/{id} | Expense including calculated splits and version |
| PUT /api/expenses/{id}?version=0 | Payer: full replacement using last observed version; 200 updated expense |
| DELETE /api/expenses/{id}?version=0 | Payer: supply last observed version; 204 |
| GET /api/groups/{id}/balances | Net map (positive = owed to user) and signed pairs expressed as positive sender-to-receiver transfers |
| GET /api/groups/{id}/settlement-suggestions | Suggested transfers based on net positions |
| GET /api/users/me/balances | Your net and direct transfers by group |
| POST /api/groups/{id}/settlements | Payment input below; 201 receipt |
| GET /api/groups/{id}/settlements?page=0&size=20 | Newest first; zero-based page, size 1–100; items, page, size, total |

All reads return 200 on success. Errors include status and message, e.g. `{"status":409,"message":"Stale expense version"}`. Expect 400 for invalid inputs, 401 for invalid credentials or missing authentication, 403 for insufficient permissions, 404 for missing records and 409 for conflicts including overpayment.

## Two-user walkthrough

Register Alice and Bob separately (change name and email for Bob). Keep both tokens and user IDs.

```json
{"name":"Alice","email":"alice@example.org","password":"example-only-123"}
```

As Alice create a group with `{"name":"Trip"}`, then add Bob by ID. As Alice post an expense:

```json
{
  "description": "Lunch",
  "amount": 250.01,
  "expenseDate": "2026-12-20",
  "splitType": "EQUAL",
  "participants": [{"userId":"<Alice>"},{"userId":"<Bob>"}]
}
```

The payer comes from the token and only receives a share if listed. Use 1–1000 distinct group members. For PERCENTAGE include a numeric value on each participant, e.g. 40 and 60 (up to six decimal places). For EXACT use amounts, e.g. 100 and 150.01. Amounts are INR with at most two decimal places. For an edit send the full input again, not the response's calculated splits.

Check suggestions. As Bob record a partial payment to Alice:

```json
{"receiver":"<Alice>","amount":100,"note":"Paid by bank transfer"}
```

Retrieve settlement history, then check suggestions for the remaining ₹25.00 or ₹25.01. For a complete schema see Swagger UI at /swagger-ui/index.html.
