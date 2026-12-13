-- Data subject requests and what is done for each one.

create table requests (
    id                    bigint generated always as identity primary key,
    -- For display only; its format is set by the app. Links use the token, never this (D-015).
    public_number         varchar(32)   not null unique,
    -- SHA-256 of the requester's link token; the token itself is never stored (D-015, D-017).
    access_token_hash     bytea         not null unique check (length(access_token_hash) = 32),
    type                  varchar(16)   not null
        check (type in ('ACCESS', 'RECTIFICATION', 'ERASURE', 'PORTABILITY', 'OBJECTION')),
    -- From the stage-A mocks (DS-010), provisional. A refusal status waits for Q-017.
    status                varchar(32)   not null
        check (status in ('NEW', 'IDENTITY_CHECK', 'COLLECTING', 'AWAITING_APPROVAL', 'COMPLETED')),
    free_text             varchar(2000),
    received_at           timestamptz   not null default now(),
    -- Computed by the server, never by a default here: the rule for an unverified identity is Q-018.
    deadline_on           date          not null,
    extended_deadline_on  date,
    extension_reason      text,
    extension_notified_at timestamptz,
    assigned_to           bigint        references users (id) on delete restrict,
    closed_at             timestamptz,
    constraint requests_extension_check check (
        (extended_deadline_on is null and extension_reason is null)
        or (extended_deadline_on is not null
            and extension_reason is not null and length(trim(extension_reason)) > 0
            and extended_deadline_on > deadline_on))
);

-- The identifiers the requester gave (M-01). Kinds named by the brief; more after Q-015.
create table request_identifiers (
    id         bigint generated always as identity primary key,
    request_id bigint       not null references requests (id) on delete restrict,
    kind       varchar(16)  not null check (kind in ('EMAIL', 'PHONE', 'CLIENT_NUMBER')),
    value      varchar(320) not null,
    unique (request_id, kind, value)
);

-- Each identity verification step and its outcome (M-02). The method is left open
-- until Q-015; documents are not stored here until Q-008.
create table identity_verification_steps (
    id           bigint generated always as identity primary key,
    request_id   bigint      not null references requests (id) on delete restrict,
    method       varchar(64) not null,
    outcome      varchar(16) not null check (outcome in ('PENDING', 'PASSED', 'FAILED')),
    -- Null when the step was automatic (e.g. a confirmation link).
    performed_by bigint      references users (id) on delete restrict,
    note         text,
    created_at   timestamptz not null default now()
);

-- What each system answered for a request (M-03, T-01, T-02, T-03). summary holds
-- categories and counts only, never personal data values.
create table connector_results (
    id            bigint generated always as identity primary key,
    request_id    bigint      not null references requests (id) on delete restrict,
    system_id     bigint      not null references connected_systems (id) on delete restrict,
    operation     varchar(16) not null check (operation in ('FIND', 'EXPORT', 'ERASE')),
    outcome       varchar(16) not null check (outcome in ('OK', 'NO_DATA', 'FAILED')),
    started_at    timestamptz not null default now(),
    finished_at   timestamptz,
    error_message text,
    summary       jsonb
);

create index connector_results_request_idx on connector_results (request_id);
create index request_identifiers_request_idx on request_identifiers (request_id);
create index identity_verification_steps_request_idx on identity_verification_steps (request_id);
