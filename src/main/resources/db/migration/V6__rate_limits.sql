-- Failed login counters (D-020). The key is a SHA-256 hash of the email + address or of
-- the address alone: never an email or an address in clear (D-005).
create table rate_limits (
    scope        varchar(32) not null check (scope in ('LOGIN_EMAIL_IP', 'LOGIN_IP')),
    key_hash     bytea       not null check (octet_length(key_hash) = 32),
    window_start timestamptz not null,
    failures     integer     not null,
    locked_until timestamptz,
    primary key (scope, key_hash)
);
