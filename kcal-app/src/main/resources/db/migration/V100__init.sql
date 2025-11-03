create sequence kcal_slow_seq start with 1 increment by 1;

create sequence kcal_fast_seq start with 1 increment by 50;

create table kcal_guest (
    id bigint primary key default nextval('kcal_slow_seq'),
    revision bigint not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    deleted boolean not null,
    uid text not null,
    timezone text not null,
    unique(uid)
);

create table kcal_product (
    id bigint primary key default nextval('kcal_slow_seq'),
    revision bigint not null,
    created_at timestamp with time zone not null,
    created_by text not null,
    updated_at timestamp with time zone not null,
    deleted boolean not null,
    energy numeric(21, 4) not null,
    base text not null,
    title text not null,
    icon text not null,
    published boolean not null,
    brand text,
    carbs numeric(21, 4),
    proteins numeric(21, 4),
    fats numeric(21, 4),
    search_vector tsvector generated always as (to_tsvector('simple', coalesce(title, '') || ' ' || coalesce(brand, ''))) stored
);

create index kcal_product_search_vector_idx on kcal_product using gin(search_vector);

create table kcal_record (
    id bigint primary key default nextval('kcal_slow_seq'),
    revision bigint not null,
    created_at timestamp with time zone not null,
    created_by text not null,
    updated_at timestamp with time zone not null,
    deleted boolean not null,
    day_date date not null,
    meal_type text not null,
    title text,
    product_id bigint references kcal_product(id),
    quantity numeric(21, 4),
    energy numeric(21, 4)
);

create table kcal_goal (
    id bigint primary key default nextval('kcal_slow_seq'),
    revision bigint not null,
    created_at timestamp with time zone not null,
    created_by text not null,
    updated_at timestamp with time zone not null,
    deleted boolean not null,
    day_date date not null,
    goal_value numeric(21, 4) not null,
    constraint kcal_goal_created_by_day_date_unique unique (created_by, day_date)
);
