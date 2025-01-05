-- liquibase formatted sql
-- changeset maciej.parandyk:create-average_price_by_productline-procedure
create or replace procedure "office"."get_avg_price_by_product_line"(IN "pl" VARCHAR, OUT "average" DECIMAL)
    language plpgsql as $$
begin
    select avg(p.buy_price)
    into "average"
    from "office"."product" p
    where p.product_line = "pl";
end
$$;