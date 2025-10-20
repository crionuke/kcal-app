create sequence core_slow_seq start with 1 increment by 1;

create sequence core_fast_seq start with 1 increment by 50;

create table core_guest (
    id bigint primary key default nextval('core_slow_seq'),
    revision bigint not null,
    created_at timestamp with time zone not null,
    created_by text not null,
    updated_at timestamp with time zone not null,
    deleted boolean not null,
    uid text not null,
    timezone text not null,
    unique(uid)
);
