create table users (
    id uuid primary key,
    name varchar(100) not null,
    email varchar(254) not null unique,
    password varchar(100) not null
);
create table expense_groups (
    id uuid primary key,
    name varchar(120) not null,
    description varchar(500),
    created_at timestamp with time zone not null
);
create table group_members (
    id uuid primary key,
    group_id uuid not null references expense_groups(id),
    user_id uuid not null references users(id),
    role varchar(20) not null check (role in ('ADMIN','MEMBER')),
    joined_at timestamp with time zone not null,
    unique(group_id,user_id)
);
create index memberships_by_user on group_members(user_id,group_id);
create table expenses (
    id uuid primary key,
    group_id uuid not null references expense_groups(id),
    paid_by_id uuid not null references users(id),
    amount numeric(18,2) not null check(amount > 0),
    description varchar(500) not null,
    expense_date date not null,
    split_type varchar(20) not null check (split_type in ('EXACT','EQUAL','PERCENTAGE')),
    version bigint not null,
    revision bigint not null,
    foreign key(group_id,paid_by_id) references group_members(group_id,user_id)
);
create index expenses_by_group on expenses(group_id,expense_date,id);
create table expense_splits (
    id uuid primary key,
    expense_id uuid not null references expenses(id),
    user_id uuid not null references users(id),
    amount_owed numeric(18,2) not null check(amount_owed > 0),
    unique(expense_id,user_id)
);
create index participant_history on expense_splits(user_id,expense_id);
create table balances (
    id uuid primary key,
    group_id uuid not null references expense_groups(id),
    user_id uuid not null references users(id),
    other_user_id uuid not null references users(id),
    amount numeric(30,2) not null,
    version bigint not null,
    check(cast(user_id as varchar(36)) < cast(other_user_id as varchar(36))),
    unique(group_id,user_id,other_user_id),
    foreign key(group_id,user_id) references group_members(group_id,user_id),
    foreign key(group_id,other_user_id) references group_members(group_id,user_id)
);
create index balances_by_other on balances(group_id,other_user_id);
create table settlements (
    id uuid primary key,
    group_id uuid not null references expense_groups(id),
    sender_id uuid not null references users(id),
    receiver_id uuid not null references users(id),
    amount numeric(18,2) not null check(amount > 0),
    created_at timestamp with time zone not null,
    note varchar(500),
    check(sender_id <> receiver_id),
    foreign key(group_id,sender_id) references group_members(group_id,user_id),
    foreign key(group_id,receiver_id) references group_members(group_id,user_id)
);
create index transfers_by_group on settlements(group_id,created_at desc,id);
