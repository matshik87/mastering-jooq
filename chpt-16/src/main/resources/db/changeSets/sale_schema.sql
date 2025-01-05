-- liquibase formatted sql
-- changeset maciej.parandyk:create-sale-sequence
create sequence if not exists sale_seq start with 26 increment by 1 cycle;
-- changeset maciej.parandyk:create-sale-01
CREATE TABLE "sale" (
  "sale_id"         BIGINT                              NOT NULL default nextval('sale_seq'), -- in PostgreSQL/Oracle this PK is a sequence
  "fiscal_year"     INT                                 NOT NULL,
  "sale"            FLOAT                               NOT NULL,
  "employee_number" BIGINT                              DEFAULT NULL,
  "hot"             BOOLEAN                             DEFAULT FALSE,
  "rate"            VARCHAR(10)                         DEFAULT NULL,
  "vat"             VARCHAR(10)                         DEFAULT NULL,
  "fiscal_month"    INT                                 NOT NULL,
  "revenue_growth"  FLOAT                               NOT NULL,
  "trend"           VARCHAR(10)                         DEFAULT NULL,
  CONSTRAINT "sale_pk" PRIMARY KEY ("sale_id"),
  CONSTRAINT "sale_employee_fk" FOREIGN KEY ("employee_number") REFERENCES "employee" ("employee_number") ON UPDATE CASCADE
);


-- changeset maciej.parandyk:populate-sale-02

insert into "sale"("sale_id", "fiscal_year", "sale", "employee_number", "fiscal_month", "revenue_growth", "trend") values

(1, 2003, 5282.64, 1370, 1, 0, 'CONSTANT'),

(2, 2004, 1938.24, 1370, 2, 0, 'CONSTANT'),

(3, 2004, 1676.14, 1370, 3, -13.52, 'DOWN'),

(4, 2003, 3213, 1166, 1, -39.17, 'DOWN'),

(5, 2004, 2121.35, 1166, 4, 26.56, 'UP'),

(6, 2004, 3711.12, 1166, 4, 74.94, 'UP'),

(7, 2003, 3449.26, 1611, 3, 7.35, 'UP'),

(8, 2003, 4704.92, 1611, 4, 36.40, 'UP'),

(9, 2004, 2974.43, 1611, 5, -19.85, 'DOWN'),

(10, 2004, 4755.6, 1611, 6, 59.88, 'UP'),

(11, 2004, 5657.4, 1611, 6, 18.96, 'UP'),

(12, 2004, 3660.75, 1370, 7, -35.29, 'DOWN'),

(13, 2004, 2812.32, 1370, 8, -23.17, 'DOWN'),

(14, 2005, 1607.76, 1370, 2, 0, 'CONSTANT'),

(15, 2005, 4996.62, 1370, 3, 210.78, 'UP'),

(16, 2003, 5571.8, 1504, 4, 18.42, 'UP'),

(17, 2003, 1491.38, 1504, 6, -73.23, 'DOWN'),

(18, 2004, 3884.34, 1504, 9, 38.11, 'UP'),

(19, 2004, 5241.44, 1504, 10, 34.93, 'UP'),

(20, 2004, 51241.54, 1143, 11, 877.62, 'UP'),

(21, 2003, 25241.43, 1143, 8, 1592.48, 'UP'),

(22, 2000, 12434.22, 1370, 11, 0, 'CONSTANT'),

(23, 2007, 9008.22, 1504, 3, 0, 'CONSTANT'),

(24, 2007, 150399.34, 1611, 7, 1569.57, 'UP'),

(25, 2005, 52343.12, 1102, 5, 947.57, 'UP')

ON CONFLICT("sale_id") DO NOTHING;
