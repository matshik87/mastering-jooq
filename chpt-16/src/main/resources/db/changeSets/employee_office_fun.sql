-- liquibase formatted sql
-- changeset maciej.parandyk:create-employee_office_arr_fun
create or replace function "office"."employee_office_arr_fun"("office_id" VARCHAR(10)) returns bigint[]
AS $$
    select array(
        select e.employee_number from "office"."employee" e where e.office_code = "office_id"
    )
$$ language sql;