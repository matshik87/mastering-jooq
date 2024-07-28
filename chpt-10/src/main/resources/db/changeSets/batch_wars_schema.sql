-- liquibase formatted sql
-- changeset maciej.parandyk:create-batch-wars
CREATE TABLE `batch_wars`
(
    `batch_id`     BIGINT      NOT NULL AUTO_INCREMENT,
    `key`          VARCHAR(15) NOT NULL,
    `value`        INT         NOT NULL,
    `version`      INT         NOT NULL,
    `creationDate` TIMESTAMP   NOT NULL DEFAULT NOW(),
    `updateDate`   TIMESTAMP,
    constraint batch_wars_pk primary key (batch_id)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;