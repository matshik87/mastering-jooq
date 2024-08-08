-- liquibase formatted sql
-- changeset maciej.parandyk:create-token-01
CREATE TABLE `token`
(
    `token_id`   BIGINT    NOT NULL AUTO_INCREMENT,
    `sale_id`    BIGINT    NOT NULL,
    `amount`     FLOAT     NOT NULL,
    `updated_on` TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT `token_pk` PRIMARY KEY (`token_id`),
    CONSTRAINT `token_sale_fk` FOREIGN KEY (`sale_id`) REFERENCES `sale` (`sale_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;


-- changeset maciej.parandyk:populate-token-02
insert into `token`(`token_id`, `sale_id`, `amount`)
values (1, 1, 1500),
       (2, 1, 2687.55),
       (3, 1, 1095.09) ON DUPLICATE KEY
UPDATE `token_id`=`token_id`;