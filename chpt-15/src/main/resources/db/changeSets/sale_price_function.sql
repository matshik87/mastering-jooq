-- liquibase formatted sql
-- changeset maciej.parandyk:create-sale_price-function
create or replace function "office"."sale_price"("quantity" INT, "list_price" REAL, "fraction_of_price" REAL)
RETURNS REAL as $$
    begin
        return ("list_price" - ("list_price" * "fraction_of_price")) * "quantity";
    end
$$ language plpgsql;