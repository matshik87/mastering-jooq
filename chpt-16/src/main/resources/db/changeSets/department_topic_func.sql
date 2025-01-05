-- liquibase formatted sql
-- changeset maciej.parandyk:department_topic_arr-func
create or replace function "office"."department_topic_arr"(IN "id" BIGINT) returns TEXT[]
AS $$
    select string_to_array("d"."topic"::text, ', ') from "office"."department" d
    where "d"."department_id" = "id"
$$ language sql;