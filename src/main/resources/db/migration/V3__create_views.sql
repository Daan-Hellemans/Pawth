/* VIEWS OF ALL TABLES */

CREATE OR REPLACE VIEW vw_tier AS
SELECT * FROM tier;

CREATE OR REPLACE VIEW vw_subscription AS
SELECT * FROM subscription;

CREATE OR REPLACE VIEW vw_user_profile AS
SELECT * FROM user_profile;

CREATE OR REPLACE VIEW vw_weather_station AS
SELECT * FROM weather_station;

CREATE OR REPLACE VIEW vw_weather_record AS
SELECT * FROM weather_record;

CREATE OR REPLACE VIEW vw_website_preferences AS
SELECT * FROM website_preferences;

CREATE OR REPLACE VIEW vw_dog_profile AS
SELECT * FROM dog_profile;

CREATE OR REPLACE VIEW vw_walked_route AS
SELECT * FROM walked_route;

CREATE OR REPLACE VIEW vw_leg AS
SELECT * FROM leg;

CREATE OR REPLACE VIEW vw_step AS
SELECT * FROM step;

CREATE OR REPLACE VIEW vw_walked_dogs AS
SELECT * FROM walked_dogs;

CREATE OR REPLACE VIEW vw_activity_record AS
SELECT * FROM activity_record;

CREATE OR REPLACE VIEW vw_users_record AS
SELECT * FROM users_record;

CREATE OR REPLACE VIEW vw_achievement_badge AS
SELECT * FROM achievement_badge;

CREATE OR REPLACE VIEW vw_earned_badge AS
SELECT * FROM earned_badge;

CREATE OR REPLACE VIEW vw_reminder AS
SELECT * FROM reminder;

/* GRANT PRIVILEGES */

GRANT USAGE ON SCHEMA public TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_tier TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_subscription TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_user_profile TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_weather_station TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_weather_record TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_website_preferences TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_dog_profile TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_walked_route TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_leg TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_step TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_walked_dogs TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_activity_record TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_users_record TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_achievement_badge TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_earned_badge TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_reminder TO pawthuser;