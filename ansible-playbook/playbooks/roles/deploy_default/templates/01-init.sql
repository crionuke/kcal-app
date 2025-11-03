CREATE DATABASE keycloak WITH OWNER = starters ENCODING = 'UTF8' LC_COLLATE = 'en_US.UTF-8' LC_CTYPE = 'en_US.UTF-8' TEMPLATE = template0;

ALTER DATABASE keycloak SET timezone TO 'UTC';

\c keycloak;

create user keycloak with password '{{ keycloak_db_password }}';
create schema if not exists keycloak authorization keycloak;
alter user keycloak set search_path to keycloak;

CREATE DATABASE kcal WITH OWNER = starters ENCODING = 'UTF8' LC_COLLATE = 'en_US.UTF-8' LC_CTYPE = 'en_US.UTF-8' TEMPLATE = template0;

ALTER DATABASE kcal SET timezone TO 'UTC';

\c kcal;

create user kcal with password '{{ kcal_db_password }}';
create schema if not exists kcal authorization kcal;
alter user kcal set search_path to kcal;

