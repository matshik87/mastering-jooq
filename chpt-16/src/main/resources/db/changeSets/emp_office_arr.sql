-- liquibase formatted sql
-- changeset maciej.parandyk:create-employee_office_arr
create or replace function "office"."employee_office_arr"(IN "office" VARCHAR(10)) returns BIGINT[]
AS $$
    select array(select "e".employee_number from "office"."employee" "e" where "e".office_code = "office")
$$ language sql;