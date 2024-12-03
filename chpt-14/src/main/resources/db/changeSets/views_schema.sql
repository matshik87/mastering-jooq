-- liquibase formatted sql
-- changeset maciej.parandyk:create-custom-views
CREATE OR REPLACE VIEW "office"."customer_master" AS
SELECT "customer"."customer_name",
       "customer"."credit_limit",
       "customerdetail"."city",
       "customerdetail"."country",
       "customerdetail"."address_line_first",
       "customerdetail"."postal_code",
       "customerdetail"."state"
FROM "office"."customer"
         JOIN "office"."customerdetail" ON "customerdetail"."customer_number" = "customer"."customer_number"
WHERE "customer"."first_buy_date" IS NOT NULL;

CREATE OR REPLACE VIEW "office"."office_master" AS
SELECT "office"."office_code",
       "office"."city",
       "office"."country",
       "office"."state",
       "office"."phone",
       "office"."postal_code"
FROM "office"."office"
WHERE "office"."city" IS NOT NULL;

CREATE OR REPLACE VIEW "product_master" AS
SELECT "product"."product_line",
       "product"."product_name",
       "product"."product_scale"
FROM "office"."product";