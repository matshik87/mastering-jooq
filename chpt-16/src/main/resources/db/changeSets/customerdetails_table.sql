-- liquibase formatted sql
-- changeset maciej.parandyk:create-customerdetails-sequence
create sequence if not exists customerdetail_seq start with 497 increment by 1 cycle;
-- changeset maciej.parandyk:create-customer-details-01
CREATE TABLE "customerdetail" (
  "customer_number"     BIGINT      NOT NULL default nextval('customerdetail_seq'),
  "address_line_first"  VARCHAR(50) NOT NULL,
  "address_line_second" VARCHAR(50) DEFAULT NULL,
  "city"                VARCHAR(50) DEFAULT NULL,
  "state"               VARCHAR(50) DEFAULT NULL,
  "postal_code"         VARCHAR(15) DEFAULT NULL,
  "country"             VARCHAR(50) DEFAULT NULL,
  CONSTRAINT "customerdetail_pk" PRIMARY KEY ("customer_number"),
  CONSTRAINT "customerdetail_address_line_first_uk" UNIQUE ("address_line_first"),
  CONSTRAINT "customerdetail_customer_fk" FOREIGN KEY ("customer_number") REFERENCES "customer" ("customer_number")
);

-- changeset maciej.parandyk:populate-customer-details-02
insert into "customerdetail"("customer_number", "address_line_first", "address_line_second", "city", "state", "postal_code", "country") values

(99, '43 Rue 2', NULL, 'Paris' , NULL, '25017', 'France'),

(100, '51, Avenue 3', NULL, NULL , NULL, '43000', NULL),

(101, '51, St 5', NULL, NULL , NULL, '44000', 'USA'),

(102, '51, St AQ', NULL, 'Bucharest' , NULL, '12000', NULL),

(103, '54, rue Royale', NULL, 'Nantes', NULL, '44000', 'France'),

(112, '8489 Strong St.', NULL, 'Las Vegas', 'NV', '75017', 'USA'),

(114, '636 St Kilda Road', 'Level 3', 'Melbourne', 'Victoria', '3004', 'Australia'),

(119, '67, rue des Cinquante Otages', NULL, 'Nantes', NULL, '44000', 'France'),

(121, 'Erling Skakkes gate 78', NULL, 'Stavern', NULL, '4110', 'Norway'),

(124, '5677 Strong St.', NULL, 'San Rafael', 'CA', '97562', 'USA'),

(125, 'ul. Filtrowa 68', NULL, 'Warszawa', NULL, '01-012', 'Poland'),

(128, 'Lyonerstr. 34', NULL, 'Frankfurt', NULL, '60528', 'Germany'),

(129, '5557 North Pendale Street', NULL, 'San Francisco', 'CA', 'AZ934VB', 'USA'),

(131, '897 Long Airport Avenue', NULL, 'NYC', 'NY', 'AA100CV', 'USA'),

(141, 'C/ Moralzarzal, 86', NULL, 'Madrid', NULL, '28034', 'Spain'),

(144, 'Berguvsvägen 8', NULL, 'Luleå', NULL, 'S-958 22', 'Sweden'),

(145, 'Vinbæltet 34', NULL, 'Kobenhavn', NULL, '1734', 'Denmark'),

(146, '2, rue du Commerce', NULL, 'Lyon', NULL, '69004', 'France'),

(148, 'Bronz Sok.', 'Bronz Apt. 3/6 Tesvikiye', 'Singapore', NULL, '079903', 'Singapore'),

(151, '4092 Furth Circle', 'Suite 400', 'NYC', 'NY', 'AA100CV', 'USA'),

(157, '7586 Pompton St.', NULL, 'Allentown', 'PA', '70267', 'USA'),

(161, '9408 Furth Circle', NULL, 'Burlingame', 'CA', '94217', 'USA'),

(166, '106 Linden Road Sandown', '2nd Floor', 'Singapore', NULL, '069045', 'Singapore'),

(167, 'Brehmen St. 121', 'PR 334 Sentrum', 'Bergen', NULL, 'N 5804', 'Norway '),

(168, '149 Spinnaker Dr.', 'Suite 101', 'New Haven', 'CT', '97823', 'USA'),

(169, 'Estrada da saúde n. 58', NULL, 'Lisboa', NULL, '1756', 'Portugal'),

(171, '184, chaussée de Tournai', NULL, 'Lille', NULL, '59000', 'France'),

(172, '265, boulevard Charonne', NULL, 'Paris', NULL, '75012', 'France'),

(173, '4658 Baden Av.', NULL, 'Cambridge', 'MA', '51247', 'USA'),

(175, '25593 South Bay Ln.', NULL, 'Bridgewater', 'CT', '97562', 'USA'),

(177, '1-6-20 Dojima', NULL, 'Kita-ku', 'Osaka', ' 530-0003', 'Japan'),

(181, '2678 Kingston Rd.', 'Suite 101', 'NYC', 'NY', 'AA100CV', 'USA'),

(186, 'Keskuskatu 45', NULL, 'Helsinki', NULL, '21240', 'Finland'),

(187, 'Fauntleroy Circus', NULL, 'Manchester', NULL, 'EC2 5NT', 'UK'),

(189, '25 Maiden Lane', 'Floor No. 4', 'Dublin', NULL, '2', 'Ireland'),

(198, '16780 Pompton St.', NULL, 'Brickhaven', 'MA', '58339', 'USA'),

(201, '12, Berkeley Gardens Blvd', NULL, 'Liverpool', NULL, 'WX1 6LT', 'UK'),

(202, '1900 Oak St.', NULL, 'Vancouver', 'BC', 'V3F 2K1', 'Canada'),

(204, '7635 Spinnaker Dr.', NULL, 'Brickhaven', 'MA', '58339', 'USA'),

(205, '78934 Hillside Dr.', NULL, 'Pasadena', 'CA', '90003', 'USA'),

(206, 'Suntec Tower Three', '8 Temasek', 'Singapore', NULL, '038988', 'Singapore'),

(209, '24, place Kléber', NULL, 'Strasbourg', NULL, '67000', 'France'),

(211, 'Bank of China Tower', '1 Garden Road', 'Central Hong Kong', NULL, NULL, 'Hong Kong'),

(216, 'Rambla de Cataluña, 23', NULL, 'Barcelona', NULL, '08022', 'Spain'),

(219, '4097 Douglas Av.', NULL, 'Glendale', 'CA', '92561', 'USA'),

(223, 'Taucherstraße 10', NULL, 'Cunewalde', NULL, '01307', 'Germany'),

(227, 'Smagsloget 45', NULL, 'Århus', NULL, '8200', 'Denmark'),

(233, '43 rue St. Laurent', NULL, 'Montréal', 'Québec', 'H1J 1C3', 'Canada'),

(237, 'Gran Vía, 1', NULL, 'Madrid', NULL, '28001', 'Spain'),

(239, '361 Furth Circle', NULL, 'San Diego', 'CA', '91217', 'USA'),

(240, 'Garden House', 'Crowther Way 23', 'Cowes', 'Isle of Wight', 'PO31 7PJ', 'UK'),

(242, '1 rue Alsace-Lorraine', NULL, 'Toulouse', NULL, '31000', 'France'),

(247, 'Magazinweg 7', NULL, 'Frankfurt', NULL, '60528', 'Germany'),

(249, 'Via Monte Bianco 34', NULL, 'Torino', NULL, '10100', 'Italy'),

(250, '27 rue du Colonel Pierre Avia', NULL, 'Paris', NULL, '75508', 'France'),

(256, '67, avenue de l''Europe', NULL, 'Versailles', NULL, '78000', 'France'),

(259, 'Mehrheimerstr. 369', NULL, 'Köln', NULL, '50739', 'Germany'),

(260, '23 Tsawassen Blvd.', NULL, 'Tsawassen', 'BC', 'T2F 8M4', 'Canada'),

(273, 'Berliner Platz 43', NULL, 'München', NULL, '80805', 'Germany'),

(276, '201 Miller Street', 'Level 15', 'North Sydney', 'NSW', '2060', 'Australia'),

(278, 'Via Ludovico il Moro 22', NULL, 'Bergamo', NULL, '24100', 'Italy'),

(282, 'Monitor Money Building', '815 Pacific Hwy', 'Chatswood', 'NSW', '2067', 'Australia'),

(286, '39323 Spinnaker Dr.', NULL, 'Cambridge', 'MA', '51247', 'USA'),

(293, 'Rte des Arsenaux 41 ', NULL, 'Fribourg', NULL, '1700', 'Switzerland'),

(298, 'Grenzacherweg 237', NULL, 'Genève', NULL, '1203', 'Switzerland'),

(299, 'Drammensveien 126A', 'PB 211 Sentrum', 'Oslo', NULL, 'N 0106', 'Norway '),

(303, 'Kingsfordweg 151', NULL, 'Amsterdam', NULL, '1043 GR', 'Netherlands'),

(307, 'Obere Str. 57', NULL, 'Berlin', NULL, '12209', 'Germany'),

(311, 'Torikatu 38', NULL, 'Oulu', NULL, '90110', 'Finland'),

(314, 'Rue Joseph-Bens 532', NULL, 'Bruxelles', NULL, 'B-1180', 'Belgium'),

(319, '3758 North Pendale Street', NULL, 'White Plains', 'NY', '24067', 'USA'),

(320, '4575 Hillside Dr.', NULL, 'New Bedford', 'MA', '50553', 'USA'),

(321, '7734 Strong St.', NULL, 'San Francisco', 'CA', 'AZ934VB', 'USA'),

(323, '162-164 Grafton Road', 'Level 2', 'Auckland ', NULL, NULL, 'New Zealand'),

(324, '25 Old Broad Street', 'Level 7', 'Bristol', 'N/A', 'CV555RR', 'UK'),

(328, '7476 Moss Rd.', NULL, 'Newark', 'NJ', '94019', 'USA'),

(333, '31 Duncan St. West End', NULL, 'South Brisbane', 'Queensland', '4101', 'Australia'),

(334, 'Software Engineering Center', 'SEC Oy', 'Espoo', NULL, 'FIN-02271', 'Finland'),

(335, 'Maubelstr. 90', NULL, 'Brandenburg', NULL, '14776', 'Germany'),

(339, '782 First Street', NULL, 'Philadelphia', 'PA', '71270', 'USA'),

(344, 'Merchants House', '27-30 Merchant''s Quay', 'Madrid', NULL, '28023', 'Spain'),

(347, '6047 Douglas Av.', NULL, 'Los Angeles', 'CA', '91003', 'USA'),

(348, '8 Johnstown Road', NULL, 'Cork', 'Co. Cork', NULL, 'Ireland'),

(350, '12, rue des Bouchers', NULL, 'Marseille', NULL, '13008', 'France'),

(353, '59 rue de l''Abbaye', NULL, 'Reims', NULL, '51100', 'France'),

(356, '1250 Pretorius Street', NULL, 'Hatfield', 'Pretoria', '0028', 'South Africa'),

(357, '199 Great North Road', NULL, 'Auckland', NULL, NULL, 'New Zealand'),

(361, 'Luisenstr. 48', NULL, 'Münster', NULL, '44087', 'Germany'),

(362, '8616 Spinnaker Dr.', NULL, 'Boston', 'MA', 'XX021SS', 'USA'),

(363, '2304 Long Airport Avenue', NULL, 'Nashua', 'NH', '62005', 'USA'),

(369, 'Jardim das rosas n. 32', NULL, 'Lisboa', NULL, '1675', 'Portugal'),

(376, 'Hauptstr. 29', NULL, 'Bern', NULL, '3012', 'Switzerland'),

(379, '7825 Douglas Av.', NULL, 'Brickhaven', 'MA', '58339', 'USA'),

(381, 'Boulevard Tirou, 255', NULL, 'Charleroi', NULL, 'B-6000', 'Belgium'),

(382, 'Geislweg 14', NULL, 'Salzburg', NULL, '5020', 'Austria'),

(385, '15 McCallum Street', 'NatWest Center #13-03', 'Makati City', NULL, '1227 MM', 'Philippines'),

(386, 'Strada Provinciale 124', NULL, 'Reggio Emilia', NULL, '42100', 'Italy'),

(398, '2-2-8 Roppongi', NULL, 'Minato-ku', 'Tokyo', '106-0032', 'Japan'),

(406, '25, rue Lauriston', NULL, 'Paris', NULL, '75016', 'France'),

(409, 'Adenauerallee 900', NULL, 'Stuttgart', NULL, '70563', 'Germany'),

(412, '101 Lambton Quay', 'Level 11', 'Wellington', NULL, NULL, 'New Zealand'),

(415, 'Hansastr. 15', NULL, 'Munich', NULL, '80686', 'Germany'),

(424, '5905 Pompton St.', 'Suite 750', 'NYC', 'NY', 'AA100CV', 'USA'),

(443, 'Heerstr. 22', NULL, 'Leipzig', NULL, '04179', 'Germany'),

(447, '2440 Pompton St.', NULL, 'Glendale', 'CT', '97561', 'USA'),

(448, 'Åkergatan 24', NULL, 'Bräcke', NULL, 'S-844 67', 'Sweden'),

(450, '3086 Ingle Ln.', NULL, 'San Jose', 'CA', '94217', 'USA'),

(452, 'Kirchgasse 6', NULL, 'Graz', NULL, '8010', 'Austria'),

(455, '567 North Pendale Street', NULL, 'New Haven', 'CT', '97823', 'USA'),

(456, '5290 North Pendale Street', 'Suite 200', 'NYC', 'NY', 'AA100CV', 'USA'),

(458, 'C/ Araquil, 67', NULL, 'Madrid', NULL, '28023', 'Spain'),

(459, 'Walserweg 21', NULL, 'Aachen', NULL, '52066', 'Germany'),

(462, '1785 First Street', NULL, 'New Bedford', 'MA', '50553', 'USA'),

(465, 'c/ Gobelas, 19-1 Urb. La Florida', NULL, 'Madrid', NULL, '28023', 'Spain'),

(471, '7 Allen Street', NULL, 'Glen Waverly', 'Victoria', '3150', 'Australia'),

(473, '20093 Cologno Monzese', 'Alessandro Volta 16', 'Milan', NULL, NULL, 'Italy'),

(475, '3675 Furth Circle', NULL, 'Burbank', 'CA', '94019', 'USA'),

(477, 'Forsterstr. 57', NULL, 'Mannheim', NULL, '68306', 'Germany'),

(480, '2 Pobedy Square', NULL, 'Saint Petersburg', NULL, '196143', 'Russia'),

(481, '3 Hagalim Blv.', NULL, 'Herzlia', NULL, '47625', 'Israel'),

(484, 'C/ Romero, 33', NULL, 'Sevilla', NULL, '41101', 'Spain'),

(486, '11328 Douglas Av.', NULL, 'Philadelphia', 'PA', '71270', 'USA'),

(487, '2793 Furth Circle', NULL, 'Brisbane', 'CA', '94217', 'USA'),

(489, '120 Hanover Sq.', NULL, 'London', NULL, 'WA1 1DP', 'UK'),

(495, '6251 Ingle Ln.', NULL, 'Boston', 'MA', 'XX021SS', 'USA'),

(496, 'Arenales 1938 3''A''', NULL, 'Auckland ', NULL, NULL, 'New Zealand') ON CONFLICT("customer_number") DO NOTHING;