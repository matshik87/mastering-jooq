-- liquibase formatted sql
-- changeset maciej.parandyk:product-make-productline-not-nullable'
ALTER TABLE "office"."product" ALTER COLUMN "product_line" SET NOT NULL;