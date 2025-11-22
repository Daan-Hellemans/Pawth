/* DROP IF EXISTS */

DROP TYPE IF EXISTS weather_station_status_enum;
DROP TYPE IF EXISTS user_type_enum;
DROP TYPE IF EXISTS step_type_enum;
DROP TYPE IF EXISTS route_conditions_enum;
DROP TYPE IF EXISTS website_theme_enum;
DROP TYPE IF EXISTS measurement_units_enum;
DROP TYPE IF EXISTS goal_type_enum;
DROP TYPE IF EXISTS biological_sex_enum;

/* ENUMERATION TYPES */

CREATE TYPE biological_sex_enum
AS ENUM ('M', 'F', 'U');

CREATE TYPE goal_type_enum
AS ENUM ('METERS', 'MINUTES', 'TIMES');

CREATE TYPE measurement_units_enum
AS ENUM ('IMPERIAL', 'METRIC');

CREATE TYPE website_theme_enum
AS ENUM ('DARK', 'LIGHT');

CREATE TYPE route_conditions_enum
AS ENUM ('EXCELLENT', 'ACCEPTABLE', 'NOT_OPTIMAL');

CREATE TYPE step_type_enum
AS ENUM ('PARK', 'ROAD');

CREATE TYPE user_type_enum
AS ENUM ('NORMAL', 'ADMIN');

CREATE TYPE weather_station_status_enum
AS ENUM ('RUNNING', 'BROKEN', 'OFFLINE');