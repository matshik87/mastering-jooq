-- liquibase formatted sql
-- changeset maciej.parandyk:create-custom-views
CREATE OR REPLACE VIEW `office`.`customer_master` AS
SELECT `customer`.`customer_name`,
       `customer`.`credit_limit`,
       `customerdetail`.`city`,
       `customerdetail`.`country`,
       `customerdetail`.`address_line_first`,
       `customerdetail`.`postal_code`,
       `customerdetail`.`state`
FROM `office`.`customer`
         JOIN `office`.`customerdetail` ON `customerdetail`.`customer_number` = `customer`.`customer_number`
WHERE `customer`.`first_buy_date` IS NOT NULL;

CREATE OR REPLACE VIEW `office`.`office_master` AS
SELECT `office`.`office_code`,
       `office`.`city`,
       `office`.`country`,
       `office`.`state`,
       `office`.`phone`,
       `office`.`postal_code`
FROM `office`.`office`
WHERE `office`.`city` IS NOT NULL;

CREATE OR REPLACE VIEW `product_master` AS
SELECT `product`.`product_line`,
       `product`.`product_name`,
       `product`.`product_scale`
FROM `office`.`product`;


-- changeset maciej.parandyk:populate-bank-transaction-02
insert into `bank_transaction`(`transaction_id`, `bank_name`, `bank_iban`, `transfer_amount`, `customer_number`, `check_number`, `caching_date`, `card_type`, `status`) values

(1, 'Bank Ltd. US', 'DN44398834N34', '6631.36', 447, 'AO757239', '2003-09-15 18:22:54', 'VisaElectron', 'SUCCESS'),

(2, 'Bank Ltd. US', '348398H3493HG93', '26304.13', 447, 'OU516561', '2004-12-17 16:45:22', 'VisaElectron', 'FAILED'),

(3, 'Transilvania Bank', '8TVN598N454VN84T', '9977.85', 462, 'GC60330', '2003-11-08 18:57:25', 'VisaElectron', 'SUCCESS'),

(4, '5 Stars Bank', '8VN8UNT5U45T8', '48355.87', 462, 'PE176846', '2004-11-27 14:30:22', 'VisaElectron', 'SUCCESS'),

(5, '5 Stars Bank', 'TVU58NU58U84N4YUG', '33967.73', 398, 'AJ478695', '2005-02-14 12:09:15', 'VisaElectron', 'FAILED'),

(6, 'Optimus Bank', '8V34VN5U435334', '4588.36', 333, 'NF959653', '2005-03-01 12:12:00', 'VisaElectron', 'UNAUTHORIZED'),

(7, 'Optimus Bank', '8V34VN5U435334', '8987.36', 333, 'NF959653', '2005-03-01 14:00:00', 'MasterCard', 'UNAUTHORIZED'),

(8, 'Optimus Bank', '8V34VN5U435334', '2544.36', 333, 'NF959653', '2005-03-01 18:20:10', 'VisaElectron', 'FAILED'),

(9, 'Optimus Bank', '8V34VN5U435334', '5312.23', 333, 'NF959653', '2005-03-01 19:32:56', 'MasterCard', 'RETRIED'),

(10, '5 Stars Bank', '8VN8UNT5U45T8', '3382.13', 462, 'GC60330', '2004-07-01 12:31:56', 'VisaElectron', 'SUCCESS'),

(11, '5 Stars Bank', '8VN8UNT5U45T8', '2566.17', 462, 'GC60330', '2004-07-03 11:21:16', 'VisaElectron', 'SUCCESS'),

(12, 'Bank Ltd. US', '348398H3493HG93', '12304.13', 447, 'OU516561', '2004-12-27 16:15:22', 'VisaElectron', 'SUCCESS'),

(13, 'BRT Bank', 'TVNU343T38TUNU3T', '52151.81', 278, 'GP636783', '2003-03-02 12:32:00', 'MasterCard', 'FAILED'),

(14, 'Optimus Bank', 'GH390439i344F', '56321.33', 124, 'AE215433', '2005-03-05 12:32:56', 'VisaElectron', 'SUCCESS'),

(15, 'Optimus Bank', 'GH390439i344F', '9866.21', 124, 'AE215433', '2005-03-05 13:00:00', 'VisaElectron', 'SUCCESS'),

(16, 'Optimus Bank', 'GH390439i344F', '35057.05', 124, 'AE215433', '2005-03-05 14:12:00', 'VisaElectron', 'SUCCESS'),

(17, '5 Stars Bank', 'QQQ333330944', '6522.99', 141, 'IN446258', '2005-03-25 13:44:11', 'VisaElectron', 'SUCCESS'),

(18, '5 Stars Bank', 'QQQ333330944', '2566.17', 141, 'IN446258', '2005-03-25 14:00:05', 'VisaElectron', 'SUCCESS'),

(19, '5 Stars Bank', 'QQQ333330944', '15800.30', 141, 'IN446258', '2005-03-25 14:03:05', 'VisaElectron', 'SUCCESS'),

(20, '5 Stars Bank', 'QQQ333330944', '21455.32', 141, 'IN446258', '2005-03-25 15:13:05', 'VisaElectron', 'SUCCESS'),

(21, '5 Stars Bank', 'QQQ333330944', '9883.22', 141, 'IN446258', '2005-03-25 15:25:05', 'VisaElectron', 'SUCCESS'),

(22, '5 Stars Bank', 'QQQ333330944', '8843.26', 141, 'IN446258', '2005-03-25 16:00:05', 'VisaElectron', 'SUCCESS') ON DUPLICATE KEY UPDATE `transaction_id`=`transaction_id`;
