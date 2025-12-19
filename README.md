# Pawth

## Team

- **Team name**: Hi5Labs
- **Team members**:
  - Alexandra Petre
  - Ana-Maria Constantin
  - Daan Hellemans
  - Teodor Patsov
  - Vivian Kinner

---

## Installation & Configuration

### IMPORTANT INFORMATION
- This application requires access to the **KdG network (on-campus or via VPN)**.
- By default, the application uses **HTTPS (port 443)** to ensure that GPS works. You may access it on port 80, but functionality will be limited.

### Network Requirements

- **Server IP**: `10.134.178.170`
- **Services requiring network access**:
  - Database: PostgreSQL at `10.134.178.170:5432`
  - OSRM Routing: `10.134.178.170:5000`
  - Web application: `https://10.134.178.170:443`

### Prerequisites

- **Java 21** or higher installed (project uses Java 21).
- PostgreSQL database (default port `5432`).
- Git client and access to the project repository.
- Gradle (project uses Gradle with Kotlin DSL).

### Local Setup

To run Pawth locally, you can follow these steps:

1. Clone the repository:
```bash
git clone <repository-url>
cd Pawth
```

2. Configure the database in `src/main/resources/application.properties`:
```properties
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.url=<DATABASE_URL>
spring.datasource.username=<DATABASE_USER>
spring.datasource.password=<DATABASE_PASSWORD>
```

3. Build and run:
```bash
./gradlew bootRun
```

4. Access the application in the browser:
- Web application: `https://localhost:443/`

---

## Automated Deployment (Server)

The application is automatically built and deployed daily at 4:00 AM on the KdG Linux Server (10.134.178.170) using a scheduled build script.


### What the Build Script Does

1. **Clones latest code** from GitLab repository
   ```bash
   git clone git@gitlab.com:kdg-ti/integration-2.1/25-26/team-20-pawth/spring-boot.git
   ```

2. **Builds the application**
   ```bash
   ./gradlew clean build
   ```

3. **Copies JAR file** to deployment location
   ```bash
   cp build/libs/Pawth-0.0.1-SNAPSHOT.jar /opt/pawth/pawth.jar
   ```

4. **Restarts the service** via systemd
   ```bash
   sudo systemctl restart pawth
   ```

---

## Dependencies

### Core Framework
- **Spring Boot 3.5.6**
  Main application framework providing dependency injection, auto-configuration, and embedded web server.

- **Spring Boot Starter Web**
  Provides Spring MVC for building REST controllers and web applications. Includes embedded Tomcat server.

- **Spring Boot Starter Data JPA (Hibernate)**
  Object-Relational Mapping (ORM) framework that maps Java domain entities (User, Dog, WalkedRoute, WeatherRecord, etc.) to PostgreSQL tables. Provides repository interfaces for database operations without writing SQL.

- **Spring Boot Starter Security**
  Handles user authentication and authorization, session management, password encryption (BCrypt), and CSRF protection.

- **Spring Boot Starter Validation**
  Bean validation using Jakarta Validation API for validating form inputs and DTOs with annotations like `@NotNull`, `@Size`, `@Email`.

### Database

- **PostgreSQL JDBC Driver**
  Enables connection to the PostgreSQL database storing user profiles, dogs, routes, weather data, subscriptions, and achievements.

### View Layer

- **Thymeleaf**
  Server-side HTML templating engine for rendering dynamic web pages with data from Spring controllers.

- **Thymeleaf Layout Dialect**
  Enables template inheritance and reusable layouts (headers, footers, navigation) across web pages for consistent UI design.

### Geospatial & Routing

- **OpenStreetMap Osmosis (0.48.3)**
  Tools for processing OpenStreetMap data (`.osm.pbf` files) to extract walking paths, parks, and route data for generating dog walking routes in Antwerp.

### Machine Learning

- **ONNX Runtime (1.18.0)**
  Inference engine for running pre-trained ONNX machine learning models. Used for rain prediction based on weather sensor data to determine optimal walking conditions.

### Utilities

- **Lombok**
  Annotation processor that generates boilerplate code (getters, setters, constructors, builders) at compile time via annotations like `@Data`, `@Getter`, `@Setter`, reducing manual coding and improving readability.

### Testing

- **Spring Boot Starter Test**
  Comprehensive testing framework including JUnit 5, Mockito, AssertJ, and Spring Test utilities for unit and integration testing.

- **Cucumber Java (6.10.4)**
  Behavior-Driven Development (BDD) testing framework using Gherkin syntax (Given/When/Then) for writing human-readable acceptance tests.

- **JNA Platform (5.13.0)**
  Java Native Access library providing platform-specific native integration needed by certain testing tools.

---

## Interface with Other Systems

### Arduino Weather Station Integration

The Pawth system integrates with Arduino-based weather stations to provide real-time environmental data for route generation and walking condition assessment. You can find more information in the [Arduino Repository](https://gitlab.com/kdg-ti/integration-2.1/25-26/team-20-pawth/arduino). The measurements are saved in the database using our [Python data collector](https://gitlab.com/kdg-ti/integration-2.1/25-26/team-20-pawth/data-collector).

#### Data Flow

1. **Weather Station Registration**
  - Each weather station has a unique `device_uid` and `activation_code`
  - Users register their station through the web interface at `/dashboard` (Register Station tab)
  - Registration associates the station with the user account and records GPS coordinates

2. **Data Collection**
  - Arduino sends HTTP POST requests to the data collector service every 10 minutes
  - Payload includes: Device UID, Activation Code, Temperature (°C), Humidity (%), Pressure (hPa), Air Quality Index, UV index
  - Data collector validates the request and inserts records into the `weather_record` table with automatic timestamp

3. **Spring Boot Integration**
  - **Entities**: `WeatherStation` and `WeatherRecord` (JPA entities mapped to database tables)
  - **Repositories**: `WeatherStationRepository`, `WeatherRepository` (Spring Data JPA)
  - **Service Layer**: `WeatherServiceImpl` provides:
    - `getLatestWeather(deviceUid)`: Retrieves most recent weather reading for a station
    - `activateStation(code, lon, lat, user)`: Registers a new weather station
  - **Controllers**:
    - `DashboardController` displays weather dashboard with latest readings
    - Weather data accessible via REST endpoints for JSON responses

4. **Route Generation Integration**
  - Weather data feeds into `WeatherConditionCalculator`
  - ONNX rain prediction model analyzes sensor data to forecast precipitation probability
  - Route conditions calculated as: `EXCELLENT`, `ACCEPTABLE`, or `NOT_OPTIMAL`
  - `RouteGeneratorFactory` uses weather conditions to adjust route suggestions

### External APIs

#### OSRM (Open Source Routing Machine)
- **URL**: `http://10.134.178.170:5000`
- **Purpose**: Calculates actual walking routes between GPS coordinates
- **Integration**: `OSRMService` sends routing requests and processes GeoJSON responses
- **Used for**: Generating turn-by-turn walking directions with distance and duration estimates

---

## Features

- **Dog Profile Management**: Create and manage multiple dog profiles with custom preferences
- **Intelligent Route Generation**: AI-powered route suggestions based on:
  - Dog preferences (distance, duration, terrain type)
  - Weather conditions (real-time sensor data + rain prediction)
  - *Planned: User preferences (lit routes, daily walk frequency)*
- **Walk Tracking**: Record completed walks with GPS tracking and satisfaction ratings
- **Achievement System**: Earn badges based on walks finished
- **Leaderboard**: Compete with other users on walk statistics
- **Subscription Tiers**: Three tiers with increasing features (free, €1.99/month, €3.49/month)
- **Weather Dashboard**: Real-time environmental data from personal weather stations
- **Statistics**: Detailed walk history, progress tracking, and analytics

---

## Tracer Bullet Documentation

[Google Drive - Tracer Bullet Document](https://docs.google.com/document/d/1lCvnoyYZ7OoYeSUH5PFuiGYX4aW5wKfS__pMNQ2IXK4/edit?usp=sharing)