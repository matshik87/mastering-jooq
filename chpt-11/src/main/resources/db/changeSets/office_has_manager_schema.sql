-- liquibase formatted sql
-- changeset maciej.parandyk:create-office_has_manager-01
CREATE TABLE `office_has_manager` (
  `offices_office_code` VARCHAR(10) NOT NULL,
  `managers_manager_id` BIGINT      NOT NULL,
  CONSTRAINT `office_manager_uk` UNIQUE (`offices_office_code`, `managers_manager_id`),
  CONSTRAINT `office_fk` FOREIGN KEY (`offices_office_code`) REFERENCES `office` (`office_code`) ON UPDATE NO ACTION ON DELETE NO ACTION,
  CONSTRAINT `manager_fk` FOREIGN KEY (`managers_manager_id`) REFERENCES `manager` (`manager_id`) ON UPDATE NO ACTION ON DELETE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- changeset maciej.parandyk:populate-office_has_manager-02

insert into `office_has_manager` (`offices_office_code`, `managers_manager_id`) values

('1', '1'),

('2', '1'),

('1', '3'),

('3', '1'),

('4', '2'),

('5', '3'),

('5', '2'),

('6', '3'),

('6', '2'),

('6', '1'),

('7', '2') ON DUPLICATE KEY UPDATE `offices_office_code`=`offices_office_code`;