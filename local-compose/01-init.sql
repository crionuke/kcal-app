CREATE USER keycloak WITH PASSWORD 'keycloak';
CREATE SCHEMA IF NOT EXISTS keycloak AUTHORIZATION keycloak;
ALTER USER keycloak SET search_path TO keycloak;

CREATE USER kcal WITH PASSWORD 'kcal';
CREATE SCHEMA IF NOT EXISTS kcal AUTHORIZATION kcal;
ALTER USER kcal SET search_path TO kcal;