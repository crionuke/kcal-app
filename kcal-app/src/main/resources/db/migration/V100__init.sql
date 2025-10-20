create sequence kcal_slow_seq start with 1 increment by 1;

create sequence kcal_fast_seq start with 1 increment by 50;

create table kcal_guest (
    id bigint primary key default nextval('kcal_slow_seq'),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    deleted boolean not null,
    revision bigint not null,
    uid text not null,
    timezone text not null,
    unique(uid)
);
