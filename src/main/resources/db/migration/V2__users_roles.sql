-- Staff accounts only: the requester has no account, only a link to the request (D-017).
-- Which pages and actions each role has: Q-019.
alter table users
    add constraint users_role_check check (role in ('OPERATOR', 'RESPONSIBLE', 'ADMIN')),
    add column enabled boolean not null default true;
