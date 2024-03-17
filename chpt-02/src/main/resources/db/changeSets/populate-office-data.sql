-- Data for the table `office`
insert into `office`.`office`(`office_code`, `city`, `phone`, `address_line_first`, `address_line_second`, `state`, `country`, `postal_code`, `territory`, `internal_budget`) values

('1', 'San Francisco', '+1 650 219 4782', '100 Market Street', 'Suite 300', 'CA', 'USA', 'AZ934VB', 'NA', 90000),

('2', 'Boston', '+1 215 837 0825', '1550 Court Place', 'Suite 102', 'MA', 'USA', 'XX021SS', 'NA', 85000),

('3', 'NYC', '+1 212 555 3000', '523 East 53rd Street', 'apt. 5A', 'NY', 'USA', 'AA100CV', 'NA', 100000),

('4', 'Paris', '+33 14 723 4404', '43 Rue Jouffroy D''abbans', NULL, NULL, 'France', 'MN750CV', 'EMEA', 35000),

('5', 'Tokyo', '+81 33 224 5000', '4-1 Kioicho', NULL, 'Chiyoda-Ku', 'Japan', 'RT102TT', 'Japan', 90000),

('6', 'Sydney', '+61 2 9264 2451', '5-11 Wentworth Avenue', 'Floor --2', NULL, 'Australia', 'XC344VD', 'APAC', 45500),

('7', 'London', '+44 20 7877 2041', '25 Old Broad Street', 'Level 7', 'N/A', 'UK', 'CV555RR', 'EMEA', 50000),

('8', NULL, '+44 20 1827 21411', '25 Hum Street', 'Level 2', NULL, 'USA', 'CV556RR', 'EMEA', 95000),

('9', 'Bucharest', '+44 20 1827 21411', '22 DN1', 'Level 12', NULL, '', 'CV557RR', 'NA', 120000),

('10', NULL, '+44 20 1827 21411', '12 Home', 'Level 22', NULL, NULL, 'CV558RR', 'NA', 110000),

('11', 'Paris', '+32 12 713 4304', '43 Rue 2', NULL, NULL, 'France', 'DT975HH', 'EMEA', 78000),

('12', 'Tokyo', '+81 33 224 3444', '4-2 Kioicho', NULL, 'Koil-Ku', 'Japan', 'DD578YU', 'Japan', 55000),

('13', 'Los Angeles', '+3 223 7995', '110 Only Street', 'Alio 0', 'CA', 'USA', 'AZ944VB', 'NA', 40000),

('14', 'San Diego', '+1 222 4345 5553', '220 Ternary Street', 'Alio 73', 'CA', 'USA', 'AZ948VB', 'NA', 65000),

('15', 'Springfield', '+1 0009 9000 777', '155 Market Place', 'Suite 107', 'MA', 'USA', 'XX521SS', 'NA', 55000) ON DUPLICATE KEY UPDATE `office_code`=`office_code`;