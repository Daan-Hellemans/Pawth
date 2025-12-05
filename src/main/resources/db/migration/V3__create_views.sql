/* VIEWS OF ALL TABLES */

CREATE OR REPLACE VIEW vw_tier AS
SELECT *
FROM tier;

CREATE OR REPLACE VIEW vw_subscription AS
SELECT *
FROM subscription;

CREATE OR REPLACE VIEW vw_user_profile AS
SELECT *
FROM user_profile;

CREATE OR REPLACE VIEW vw_weather_station AS
SELECT *
FROM weather_station;

CREATE OR REPLACE VIEW vw_weather_record AS
SELECT *
FROM weather_record;

CREATE OR REPLACE VIEW vw_website_preferences AS
SELECT *
FROM website_preferences;

CREATE OR REPLACE VIEW vw_dog_profile AS
SELECT *
FROM dog_profile;

CREATE OR REPLACE VIEW vw_walked_route AS
SELECT *
FROM walked_route;

CREATE OR REPLACE VIEW vw_leg AS
SELECT *
FROM leg;

CREATE OR REPLACE VIEW vw_step AS
SELECT *
FROM step;

CREATE OR REPLACE VIEW vw_walked_dogs AS
SELECT *
FROM walked_dogs;

CREATE OR REPLACE VIEW vw_activity_record AS
SELECT *
FROM activity_record;

CREATE OR REPLACE VIEW vw_users_record AS
SELECT *
FROM users_record;

CREATE OR REPLACE VIEW vw_achievement_badge AS
SELECT *
FROM achievement_badge;

CREATE OR REPLACE VIEW vw_earned_badge AS
SELECT *
FROM earned_badge;

CREATE OR REPLACE VIEW vw_reminder AS
SELECT *
FROM reminder;

CREATE OR REPLACE VIEW vw_walk_distance AS
SELECT wr.id           AS walk_id,
       wr.user_id      AS user_id,
       wr.started_at,
       SUM(s.distance) AS distance
FROM vw_walked_route wr
         JOIN vw_leg l ON wr.id = l.route_id
         JOIN vw_step s ON l.id = s.leg_id
GROUP BY wr.id, wr.user_id, wr.started_at;

CREATE OR REPLACE VIEW vw_walk_dog_count AS
SELECT wd.walk_id,
       COUNT(DISTINCT dp.id) AS dog_count
FROM vw_walked_dogs wd
         JOIN vw_dog_profile dp ON dp.id = wd.dog_id
GROUP BY wd.walk_id;

CREATE OR REPLACE VIEW vw_user_dog_count AS
SELECT dp.user_id,
       COUNT(DISTINCT dp.id) AS dog_count
FROM vw_dog_profile dp
GROUP BY dp.user_id;

CREATE OR REPLACE VIEW vw_user_badge_count AS
SELECT b.user_id,
       COUNT(DISTINCT b.id) AS badge_count
FROM vw_earned_badge b
GROUP BY b.user_id;

CREATE OR REPLACE VIEW vw_user_walk_count AS
SELECT wr.user_id,
       COUNT(DISTINCT wr.id) AS total_walks
FROM vw_walked_route wr
GROUP BY wr.user_id;

CREATE OR REPLACE VIEW vw_weekly_walk_count AS
SELECT user_id,
       COUNT(*) AS weekly_walks
FROM vw_walk_distance
WHERE started_at >= date_trunc('week', now())
  AND started_at <  date_trunc('week', now()) + interval '1 week'
GROUP BY user_id;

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

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_walk_distance TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_walk_dog_count TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_user_dog_count TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_user_badge_count TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_user_walk_count TO pawthuser;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON vw_weekly_walk_count TO pawthuser;