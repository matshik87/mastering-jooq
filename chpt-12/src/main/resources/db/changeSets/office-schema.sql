CREATE TABLE `office`.`office` (
  `office_code`         VARCHAR(10) NOT NULL,
  `city`                VARCHAR(50) DEFAULT NULL,
  `phone`               VARCHAR(50) NOT NULL,
  `address_line_first`  VARCHAR(50) NOT NULL,
  `address_line_second` VARCHAR(50) DEFAULT NULL,
  `state`               VARCHAR(50) DEFAULT NULL,
  `country`             VARCHAR(50) DEFAULT NULL,
  `postal_code`         VARCHAR(15) NOT NULL,
  `territory`           VARCHAR(10) NOT NULL,
  `location`            POINT       DEFAULT NULL,
  `internal_budget`     INT         NOT NULL,
  CONSTRAINT `office_pk` PRIMARY KEY (`office_code`),
  CONSTRAINT `office_postal_code_uk` UNIQUE (`postal_code`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;