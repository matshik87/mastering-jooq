-- liquibase formatted sql
-- changeset maciej.parandyk:create-update_msrp-function
create or replace function "office"."update_msrp"("id" BIGINT, "debit" INT) returns REAL
AS $$
update "office"."product" "p" set "msrp" = "msrp" - "debit"
where "p"."product_id" = "id"
returning "p"."msrp"
$$ language sql;