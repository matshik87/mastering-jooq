-- liquibase formatted sql
-- changeset maciej.parandyk:change-sale-rates-and-vat-into-varchar
alter table `sale`
    rename column `rate` to `rate_tmp`,
    rename column `vat` to `vat_tmp`,
    add column `rate` varchar(10),
    add column `vat` varchar(5);

update `sale`
SET `rate` =
CASE `rate_tmp`
WHEN 'SILVER' THEN 'SILVER'
WHEN 'GOLD' THEN 'GOLD'
WHEN 'PLATINUM' THEN 'PLATINUM'
ELSE NULL
END;

update `sale`
SET `vat` =
CASE `vat_tmp`
WHEN 'NONE' THEN 'NONE'
WHEN 'MIN' THEN 'MIN'
WHEN 'MAX' THEN 'MAX'
ELSE NULL
END;

alter table `sale`
    drop column `rate_tmp`,
    drop column `vat_tmp`;
