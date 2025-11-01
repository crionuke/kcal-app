create user keycloak with password '{{ keycloak_db_password }}';
create schema if not exists keycloak authorization keycloak;
alter user keycloak set search_path to keycloak;

create user kcal with password '{{ kcal_db_password }}';
create schema if not exists kcal authorization kcal;
alter user kcal set search_path to kcal;

create user core with password '{{ core_db_password }}';
create schema if not exists core authorization core;
alter user core set search_path to core;