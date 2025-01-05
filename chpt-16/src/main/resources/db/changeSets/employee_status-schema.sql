-- liquibase formatted sql
-- changeset maciej.parandyk:create-employee_status-sequence
CREATE TABLE "employee_status" (
    "id"              SERIAL      NOT NULL,
    "employee_number" BIGINT      NOT NULL,
    "status"          VARCHAR(50) NOT NULL,
    "acquired_date"   DATE        NOT NULL,
    CONSTRAINT "id_pk" PRIMARY KEY ("id"),
    CONSTRAINT "employee_status_employee_fk" FOREIGN KEY ("employee_number") REFERENCES "office"."employee" ("employee_number")
);