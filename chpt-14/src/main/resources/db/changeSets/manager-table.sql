-- liquibase formatted sql
-- changeset maciej.parandyk:create-manager-sequence
create sequence if not exists manager_seq start with 4 increment by 1 cycle;

-- changeset maciej.parandyk:create-manager-01
DROP TABLE IF EXISTS "office"."manager";
CREATE TABLE "office"."manager" (
  "manager_id"         BIGINT       NOT NULL default nextval('manager_seq'),
  "manager_name"       VARCHAR(50)  NOT NULL DEFAULT 'anonymous',
  "manager_detail"     JSON         DEFAULT NULL,
  "manager_evaluation" VARCHAR(500) DEFAULT NULL,
  CONSTRAINT "manager_pk" PRIMARY KEY ("manager_id")
);

-- changeset maciej.parandyk:populate-manager-02
insert into "office"."manager" ("manager_id", "manager_name", "manager_evaluation", "manager_detail") values

('1', 'Joana Nimar', '67, 34, 33, 66', '{"firstName":"Joana", "lastName":"Nimar", "gender":"Female", "dob":"1983-01-01", "email":"joananimar@gmail.com", "age":30, "address":{"streetAddress":"21 Fake Street", "city":"New York City", "state":"NY", "zipOrPostal":"10021"}, "phoneNumber":[{"type":"home", "number":["212 555-1234", "212 543-0933"]}, {"type":"mobile", "number":["646 555-4567", "644 153-3527", "626 231-6743"]}], "summary":"6 years of management experience", "computerSkills":[{"OS":["Linux"], "Office":["MS Word", "Excel"], "Management":["X10Mangement", "ManPlat1", "AllCeo"], "Tools":["GMail", "Meet"]}], "shareholder":"5%", "projects":[{"name":"SBS (aka. Shared Business Services)", "start":"2015-08-01", "end":"2019-11-21", "type":"development", "role":"Sr. Manager", "details":"Develop a powerful team in a short time"}, {"name":"RLCM (aka. Role Lifecycle Management)", "start":"2011-03-01", "end":"2015-07-01", "type":"development", "role":"Manager Leader", "details":"Increase income"}, {"name":"Member-Provider Portal Enhancement", "start":"2009-03-01", "end":"2011-03-01", "type":"enhancement", "role":"Technical Leader", "details":"Managing the enhancement and defects fixing team"}]}'),

('2', 'Mark Janel', '99, 23, 11, 23', '{"firstName":"Mark", "lastName":"Janel", "gender":"Male", "dob":"1985-03-07", "email":"markjanel@yahoo.com", "age":37, "address":{"streetAddress":"24 Red Street", "city":"Banesti", "state":"Prahova", "zipOrPostal":"506734"}, "phoneNumber":[{"type":"home", "number":["0727 823 989", "0723 621 723", "0712 212 676"]}, {"type":"mobile", "number":["378 555 233", "678 154 227"]}], "summary":"4 years of management experience", "computerSkills":[{"OS":["Windows"], "Office":["Power Point", "Access", "FoxPro"], "Management":["AllCeo", "ManagementTools Suite"], "Tools":["Skype", "GMail", "Meet", "Google Calendar"]}], "projects":[{"name":"Business Retail", "start":"2012-02-05", "end":"2014-10-11", "type":"retail", "role":"General Manager", "details":"Expand retail business"}, {"name":"Selling Point", "start":"2011-01-01", "end":"2012-02-05", "type":"selling", "role":"Manager Leader", "details":"Manager of selling department"}]}'),

('3', 'Olivia Goy', '99, 34, 11, 78', '{"firstName":"Olivia", "lastName":"Goy", "gender":"Female", "dob":"1978-08-04", "email":"oliviagoy@gmail.com", "age":42, "address":{"streetAddress":"118 National Street", "city":"Barcelona", "state":"Catalonia", "zipOrPostal":"660933"}, "phoneNumber":[{"type":"home", "number":["0999 3844 3333", "0223 1333 4455", "0265 7883 4422"]}, {"type":"mobile", "number":["980 992 122", "112 644 212", "322 323 642"]}], "summary":"10 years of management experience", "computerSkills":[{"OS":["Linux", "Windows"], "Office":["MS Word", "Power Point"], "Management":["ManPlat1", "AllCeo", "TeamManagement"], "Tools":["Slack"]}], "projects":[{"name":"Marketing Share", "start":"2016-08-02", "end":"2021-06-02", "type":"administrator", "role":"Principal Manager", "details":"Marketing share for small companies"}, {"name":"Draft Management", "start":"2014-06-06", "end":"2016-08-02", "type":"development", "role":"Manager Leader", "details":"First e-management platform"}, {"name":"Car Management", "start":"2005-03-21", "end":"2014-06-06", "type":"enhancement", "role":"Leader of retail", "details":"Enhancement of cars management"}]}') ON CONFLICT("manager_id") DO NOTHING;