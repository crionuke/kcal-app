create sequence kcal_slow_seq start with 1 increment by 1;

create sequence kcal_fast_seq start with 1 increment by 50;

create table kcal_product (
    id bigint primary key default nextval('kcal_slow_seq'),
    revision bigint not null,
    created_at timestamp with time zone not null,
    created_by text not null,
    updated_at timestamp with time zone not null,
    deleted boolean not null,
    title text not null,
    brand text,
    energy numeric(21, 4) not null,
    weight numeric(21, 4),
    weight_unit text,
    servings integer,
    serving_unit text,
    volume numeric(21, 4),
    volume_unit text,
    carbs numeric(21, 4),
    proteins numeric(21, 4),
    fats numeric(21, 4)
);
