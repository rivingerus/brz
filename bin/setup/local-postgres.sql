-- In psql als PostgreSQL-Administrator ausführen, nur für lokale Entwicklung.
-- Falls die Rollen bereits existieren, die jeweilige CREATE ROLE-Zeile überspringen.
-- Vorhandene Datenbanken nicht löschen. Bei vorhandenen DBs separate neue DBs wählen.
CREATE ROLE employment_user LOGIN PASSWORD 'employment_dev';
CREATE ROLE offers_user LOGIN PASSWORD 'offers_dev';
CREATE DATABASE employment_core OWNER employment_user;
CREATE DATABASE employment_offers OWNER offers_user;
