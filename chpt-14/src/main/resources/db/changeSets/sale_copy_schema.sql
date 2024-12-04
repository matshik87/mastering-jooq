-- liquibase formatted sql
-- changeset maciej.parandyk:create-sale_cp-sequence
create sequence if not exists sale_cpy_seq start with 26 increment by 1 cycle;
-- changeset maciej.parandyk:create-sale_cp-01
CREATE TABLE "sale_copy" (
  "sale_id"         BIGINT                              NOT NULL default nextval('sale_cpy_seq'),
  "fiscal_year"     INT                                 NOT NULL,
  "sale"            FLOAT                               NOT NULL,
  "employee_number" BIGINT                              DEFAULT NULL,
  "hot"             BOOLEAN                             DEFAULT FALSE,
  "rate"            VARCHAR(10)                         DEFAULT NULL,
  "vat"             VARCHAR(10)                         DEFAULT NULL,
  "fiscal_month"    INT                                 NOT NULL,
  "revenue_growth"  FLOAT                               NOT NULL,
  "trend"           VARCHAR(10)                         DEFAULT NULL
);