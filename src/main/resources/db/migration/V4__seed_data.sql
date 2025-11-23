-- tiers
INSERT INTO tier (name, description, price, is_active, ads_required, can_customize, sees_weather, has_badges, has_details, has_reminders, max_dogs, max_routes, max_walks)
VALUES ('Pawr User', 'Free tier. 2 walks per day, basic routing, ads included, public weather.', 0.00, TRUE, TRUE, FALSE, TRUE, FALSE, FALSE, TRUE, 1, 5, 2);
INSERT INTO tier (name, description, price, is_active, ads_required, can_customize, sees_weather, has_badges, has_details, has_reminders, max_dogs, max_routes, max_walks)
VALUES ('Pawth Finder', '1.99/month. No ads, unlimited walks, customization, detailed statistics.', 1.99, TRUE, FALSE, TRUE, TRUE, FALSE, TRUE, TRUE, 3, 20, 9999);
INSERT INTO tier (name, description, price, is_active, ads_required, can_customize, sees_weather, has_badges, has_details, has_reminders, max_dogs, max_routes, max_walks)
VALUES ('Pawtastic', '3.49/month. Full access: no ads, badges, achievements, statistics and unlimited everything.', 3.49, TRUE, FALSE, TRUE, TRUE, TRUE, TRUE, TRUE, 10, 999, 9999);
-- users
INSERT INTO user_profile (username, email, profile_picture, name, bio, created_on, is_active, user_type, subscription_id, password) VALUES ('johndoe', 'johndoe@example.com', null, 'John Doe', null, '2025-10-20 14:32:31.267690', true, 'NORMAL', null, '');
INSERT INTO user_profile (username, email, profile_picture, name, bio, created_on, is_active, user_type, subscription_id, password) VALUES ('JimmyJay', 'jimmy@jay.com', null, 'JimmyJay', null, '2025-11-17 16:43:46.128914', true, 'NORMAL', null, '$2a$10$d/3.AvMKPhdIwJI4goximexG3mGnlaSOf/kGKvl1MrhJy3i1mRJLO');
INSERT INTO user_profile (username, email, profile_picture, name, bio, created_on, is_active, user_type, subscription_id, password) VALUES ('DogFan67', 'vivian@kinner.de', null, 'DogFan67', null, '2025-11-17 23:11:00.813602', true, 'NORMAL', null, '$2a$10$51/2RremAI5HsEmJU4sooOjjEVEUZ0a2qB4FDqzePvkcTofUt0jwq');
INSERT INTO user_profile (username, email, profile_picture, name, bio, created_on, is_active, user_type, subscription_id, password) VALUES ('tedkop', 'teodorpatsov@gmail.com', null, 'tedkop', null, '2025-11-18 12:43:53.178251', true, 'NORMAL', null, '$2a$10$53FXhPYUfeNsaP47V7gM4uTD4rcfB3d6tdA2scNGDeLNrTr2kJzVK');
-- a weather station
INSERT INTO weather_station (latitude, longitude, device_uid, activation_code, registered_user_id, registered_on, status)
VALUES (51.21816072090246, 4.400931314864536, 'DEVSTN0001', 'AAAAA-AAAAA', null, '2025-11-17 10:50:44.099233', 'RUNNING');
-- weather records
INSERT INTO weather_record (station_id, temperature, pressure, air_quality, uv_index, measured_at, humidity) VALUES (1, 25.04, 1001.35, 4, 1, '2025-10-24 08:02:44.798683', 46);
INSERT INTO weather_record (station_id, temperature, pressure, air_quality, uv_index, measured_at, humidity) VALUES (1, 22.48, 1012.79, 3, 1, '2025-11-10 10:41:30.152233', 55);
INSERT INTO weather_record (station_id, temperature, pressure, air_quality, uv_index, measured_at, humidity) VALUES (1, 23.45, 1012.76, 5, 1, '2025-11-10 10:44:39.547958', 53);
INSERT INTO weather_record (station_id, temperature, pressure, air_quality, uv_index, measured_at, humidity) VALUES (1, 24.48, 1012.71, 6, 1, '2025-11-10 10:51:16.497196', 49);
-- a walked route
INSERT INTO walked_route (user_id, started_at, duration, is_satisfied, conditions, latitude, longitude)
VALUES (2, '2025-01-20 14:30:00.000000', 1320, false, 'EXCELLENT', 51.21816072090246,4.400931314864536);