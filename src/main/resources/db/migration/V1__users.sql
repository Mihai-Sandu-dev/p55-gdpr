-- Only what login needs today; the full schema plan (11 Dec) revisits this table.
create table users (
    id            bigint generated always as identity primary key,
    email         varchar(320) not null unique,
    password_hash varchar(72)  not null,
    role          varchar(32)  not null,
    created_at    timestamptz  not null default now()
);
