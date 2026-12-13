-- Append-only audit log with a hash chain, enforced by the database (M-07, D-018).
-- details holds ids and facts about the step, never names or emails.

create table audit_log (
    id            bigint      primary key,  -- set by the trigger, contiguous
    request_id    bigint      references requests (id) on delete restrict,
    occurred_at   timestamptz not null,     -- set by the trigger
    actor_kind    varchar(16) not null check (actor_kind in ('STAFF', 'REQUESTER', 'SYSTEM')),
    actor_user_id bigint      references users (id) on delete restrict,
    action        varchar(64) not null,
    details       jsonb,
    prev_hash     bytea       not null,     -- set by the trigger
    hash          bytea       not null unique
);

create index audit_log_request_idx on audit_log (request_id);

-- hash = sha256(prev_hash || canonical row), where the canonical row is
-- id|request_id|occurred_at (UTC, microseconds)|actor_kind|actor_user_id|action|details,
-- with an empty string for a null. The first entry's prev_hash is 32 zero bytes.
-- The lock serializes inserts, so ids and the chain never fork.
create function audit_log_chain() returns trigger
    language plpgsql as $$
declare
    last_id   bigint;
    last_hash bytea;
begin
    perform pg_advisory_xact_lock(hashtext('audit_log_chain'));
    select id, hash into last_id, last_hash from audit_log order by id desc limit 1;

    new.id          := coalesce(last_id, 0) + 1;
    new.occurred_at := now();
    new.prev_hash   := coalesce(last_hash, '\x0000000000000000000000000000000000000000000000000000000000000000'::bytea);
    new.hash        := sha256(new.prev_hash || convert_to(concat_ws('|',
        new.id::text,
        coalesce(new.request_id::text, ''),
        to_char(new.occurred_at at time zone 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
        new.actor_kind,
        coalesce(new.actor_user_id::text, ''),
        new.action,
        coalesce(new.details::text, '')), 'UTF8'));
    return new;
end;
$$;

create function audit_log_refuse_change() returns trigger
    language plpgsql as $$
begin
    raise exception 'audit_log is append-only: % is not allowed', tg_op;
end;
$$;

create trigger audit_log_chain
    before insert on audit_log
    for each row execute function audit_log_chain();

create trigger audit_log_no_update_delete
    before update or delete on audit_log
    for each row execute function audit_log_refuse_change();

create trigger audit_log_no_truncate
    before truncate on audit_log
    for each statement execute function audit_log_refuse_change();
