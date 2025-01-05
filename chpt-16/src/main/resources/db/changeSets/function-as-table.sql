-- liquibase formatted sql
-- changeset maciej.parandyk:create-product_of_product_line
create or replace function "office"."product_of_product_line"(IN "p_line_in" VARCHAR)
    RETURNS
        TABLE
        (
            "p_id"   BIGINT,
            "p_name" VARCHAR,
            "p_line" VARCHAR
        )
    LANGUAGE plpgsql
as $$
BEGIN
    return query
        select p.product_id   as "p_id",
               p.product_name as "p_name",
               p.product_line as "p_line"
        from "office"."product" "p"
        where "p".product_line = "p_line_in";
END
$$;