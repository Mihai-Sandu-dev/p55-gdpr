-- The organization's systems and their retention rules. Both stay empty here: the real
-- systems and the rule values come from the interview, as a later migration (D-014).

-- Connector kinds named by the brief (M-03). Connector credentials never live here:
-- they come from environment variables.
create table connected_systems (
    id             bigint generated always as identity primary key,
    code           varchar(64)  not null unique,
    name           varchar(200) not null,
    connector_kind varchar(16)  not null
        check (connector_kind in ('OWN_DB', 'CSV_EXPORT', 'API', 'MAILER')),
    enabled        boolean      not null default true,
    created_at     timestamptz  not null default now()
);

-- What happens to one category of data in one system on erasure (M-05, TW-01, TW-07).
-- RETAIN needs a legal basis; retain_years and condition are optional ("contract în derulare").
create table retention_rules (
    id            bigint generated always as identity primary key,
    system_id     bigint       not null references connected_systems (id) on delete restrict,
    data_category varchar(100) not null,
    action        varchar(16)  not null check (action in ('ERASE', 'ANONYMIZE', 'RETAIN')),
    retain_years  integer      check (retain_years > 0),
    condition     text,
    legal_basis   text         not null,
    source        text         not null,
    created_at    timestamptz  not null default now(),
    unique (system_id, data_category)
);
