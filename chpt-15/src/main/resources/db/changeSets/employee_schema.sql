-- liquibase formatted sql
-- changeset maciej.parandyk:create-employee-sequence
create sequence if not exists employee_seq start with 1703 increment by 1 cycle;
-- changeset maciej.parandyk:create-employee-01
CREATE TABLE "office"."employee" (
    "employee_number"  BIGINT       NOT NULL default nextval('employee_seq'),
    "last_name"        VARCHAR(50)  NOT NULL,
    "first_name"       VARCHAR(50)  NOT NULL,
    "extension"        VARCHAR(10)  NOT NULL,
    "email"            VARCHAR(100) NOT NULL,
    "office_code"      VARCHAR(10)  NOT NULL,
    "salary"           INT          NOT NULL,
    "commission"       INT          DEFAULT NULL,
    "reports_to"       BIGINT       DEFAULT NULL,
    "job_title"        VARCHAR(50)  NOT NULL,
    "employee_of_year" VARCHAR(500) DEFAULT NULL,
    "monthly_bonus"    VARCHAR(500) DEFAULT NULL,
    CONSTRAINT "employee_pk" PRIMARY KEY ("employee_number"),
    CONSTRAINT "employee_employee_fk" FOREIGN KEY ("reports_to") REFERENCES "employee" ("employee_number"),
    CONSTRAINT "employee_office_fk" FOREIGN KEY ("office_code") REFERENCES "office"("office_code")
);

-- changeset maciej.parandyk:populate-employee-02
insert into "office"."employee"("employee_number", "last_name", "first_name", "extension", "email", "office_code", "salary", "commission", "reports_to", "job_title", "employee_of_year", "monthly_bonus") values

(1002, 'Murphy', 'Diane', 'x5800', 'dmurphy@classicmodelcars.com', '1', 120000, 10000, NULL, 'President', NULL, '450, 210, 222, 123, 110, 0, 0, 0, 560, 440, 315, 125, 0, 900'),

(1056, 'Patterson', 'Mary', 'x4611', 'mpatterso@classicmodelcars.com', '1', 100000, 5000, 1002, 'VP Sales', NULL, NULL),

(1076, 'Firrelli', 'Jeff', 'x9273', 'jfirrelli@classicmodelcars.com', '1', 100000, 3500, 1002, 'VP Marketing', NULL, '0, 0, 0, 125, 125, 150, 232, 100, 0'),

(1088, 'Patterson', 'William', 'x4871', 'wpatterson@classicmodelcars.com', '6', 80000, NULL, 1056, 'Sales Manager (APAC)', NULL, '560, 120, 440, 320, 315, 0, 0, 100, 125, 0, 900'),

(1102, 'Bondur', 'Gerard', 'x5408', 'gbondur@classicmodelcars.com', '4', 80000, NULL, 1056, 'Sales Manager (EMEA)', NULL, NULL),

(1143, 'Bow', 'Anthony', 'x5428', 'abow@classicmodelcars.com', '1', 75000, 5000, 1056, 'Sales Manager (NA)', NULL, NULL),

(1165, 'Jennings', 'Leslie', 'x3291', 'ljennings@classicmodelcars.com', '1', 60000, NULL, 1143, 'Sales Rep', '2003, 2004', NULL),

(1166, 'Thompson', 'Leslie', 'x4065', 'lthompson@classicmodelcars.com', '1', 60000, NULL, 1143, 'Sales Rep', '2003, 2005', NULL),

(1188, 'Firrelli', 'Julie', 'x2173', 'jfirrelli@classicmodelcars.com', '2', 60000, NULL, 1143, 'Sales Rep', '2004, 2005', NULL),

(1216, 'Patterson', 'Steve', 'x4334', 'spatterson@classicmodelcars.com', '2', 55000, 1000, 1143, 'Sales Rep', '2005, 2006', NULL),

(1286, 'Tseng', 'Foon Yue', 'x2248', 'ftseng@classicmodelcars.com', '3', 55000, 2000, 1143, 'Sales Rep', '2002, 2003, 2004', NULL),

(1323, 'Vanauf', 'George', 'x4102', 'gvanauf@classicmodelcars.com', '3', 55000, 1500, 1143, 'Sales Rep', '2000, 2001, 2005', NULL),

(1337, 'Bondur', 'Loui', 'x6493', 'lbondur@classicmodelcars.com', '4', 60000, NULL, 1102, 'Sales Rep', '2004, 2007', NULL),

(1370, 'Hernandez', 'Gerard', 'x2028', 'ghernande@classicmodelcars.com', '4', 65000, NULL, 1102, 'Sales Rep', '2000, 2001', NULL),

(1401, 'Castillo', 'Pamela', 'x2759', 'pcastillo@classicmodelcars.com', '4', 55000, NULL, 1102, 'Sales Rep', '2000, 2001, 2003, 2005', NULL),

(1501, 'Bott', 'Larry', 'x2311', 'lbott@classicmodelcars.com', '7', 50000, 1000, 1102, 'Sales Rep', '2004, 2008', NULL),

(1504, 'Jones', 'Barry', 'x102', 'bjones@classicmodelcars.com', '7', 50000, 500, 1102, 'Sales Rep', '2002, 2003, 2005', NULL),

(1611, 'Fixter', 'Andy', 'x101', 'afixter@classicmodelcars.com', '6', 50000, 1000, 1088, 'Sales Rep', '2002, 2005', NULL),

(1612, 'Marsh', 'Peter', 'x102', 'pmarsh@classicmodelcars.com', '6', 55000, NULL, 1088, 'Sales Rep', '2003, 2005, 2006, 2007', NULL),

(1619, 'King', 'Tom', 'x103', 'tking@classicmodelcars.com', '6', 60000, 1000, 1088, 'Sales Rep', '2002, 2004', NULL),

(1621, 'Nishi', 'Mami', 'x101', 'mnishi@classicmodelcars.com', '5', 55000, 2000, 1056, 'Sales Rep', '2003, 2005', NULL),

(1625, 'Kato', 'Yoshimi', 'x102', 'ykato@classicmodelcars.com', '5', 60000, 2500, 1621, 'Sales Rep', '2004, 2005, 2006', NULL),

(1702, 'Gerard', 'Martin', 'x2312', 'mgerard@classicmodelcars.com', '4', 50000, 3400, 1102, 'Sales Rep', '2005, 2007', NULL) ON CONFLICT("employee_number") DO NOTHING;