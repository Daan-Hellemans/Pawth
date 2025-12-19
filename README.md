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

### Prerequisites

- Java 17 or higher installed and configured in `JAVA_HOME` (server uses OpenJDK 17).
- PostgreSQL database available (default port `5432`).
- Git client and access to the project repository.
- Maven or Gradle (depending on your build setup).
- Access to the Pawth database credentials (user `pawthuser`).

### Backend (Spring Boot)

1. Clone the Spring Boot repository:
```bash
git clone https://gitlab.com/kdg-ti/integration-2.1/25-26/team-20-pawth/spring-boot.git
cd Pawth
   ```
2. Configure the database in `application.properties`:
```bash
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.url=jdbc:postgresql://10.134.178.170:5432/pawth
spring.datasource.username=pawthuser
spring.datasource.password=Hi5Labs
   ```
3. Build and run:
```bash
./gradlew bootRun
   ```

4. Access the application in the browser:

- Web Home page: `https://10.134.178.170/start`

---

## Dependencies

### Libraries
- **Spring Boot Web / Spring MVC**
Exposes REST endpoints, renders the dashboard, and calls external APIs via RestTemplate.
- **Spring Data JPA (Hibernate)**
Maps domain entities (Weather, WeatherStation) to PostgreSQL tables and provides repository interfaces like WeatherRepository and WeatherStationRepository for database operations without raw SQL.
- **PostgreSQL JDBC Driver**
Enables connection to the PostgreSQL database storing weather readings and station metadata.
- **Lombok**
Generates getters, setters, and other boilerplate code via annotations such as @Data to improve readability and reduce manual coding.
- **Thymeleaf & Thymeleaf Layout Dialect**
Renders web pages and supports reusable layouts for a consistent frontend design.
- **Indriya (tech.units:indriya:2.2)**
Handles unit conversions and measurements (e.g., temperature, pressure).
- **Osmosis (com.github.openstreetmap:osmosis:0.48.3)**
Tools for processing OpenStreetMap data for route management.
- **ONNX Runtime (com.microsoft.onnxruntime:onnxruntime:1.18.0)**
Supports AI inference using ONNX models.
- **Validation & Security**
  - spring-boot-starter-validation for validating incoming requests
  - spring-boot-starter-security for authentication and authorization
- **Testing Libraries**
  - spring-boot-starter-test for JUnit testing
  - io.cucumber:cucumber-java:6.10.4 for behavior-driven development tests
  - net.java.dev.jna:jna-platform:5.13.0 for native access in tests
  - junit-platform-launcher for JUnit runtime

## Plugins
- **java**
  Standard Java plugin.
- **org.springframework.boot** 
  Spring Boot plugin for building and running the app.
- **io.spring.dependency-management**
  Manages Spring dependencies automatically.
- **annotationProcessor (Lombok)**
  Enables Lombok annotations to be processed at compile time.

---

## Interface with Other Systems

### Arduino Weather Station

The system integrates with an Arduino-based weather station through a separate data collector and REST interface.

- **Hardware**: Arduino Uno with sensors for temperature, humidity, air pressure, air quality, UV index.
- **Connectivity**:
- Uses an ESP Wi-Fi module controlled via AT commands (`SoftwareSerial`) to connect to the local Wi-Fi network.
- The Arduino sends periodic HTTP requests with measured sensor values to the data collector.

### Data Collector (Intermediate Service)

- Implemented as a separate service that receives HTTP POSTs from the Arduino.
- Validates incoming data (MAC address, sensor values) and writes records to the PostgreSQL `weatherrecords` table.
- Automatically sets a timestamp (`measuredat`) when the reading is stored.

### Spring Boot Backend
**Reading ingestion**:
- Spring Data JPA maps the `weatherrecords` and `weatherstations` tables to the `Weather` and `WeatherStation` entities.
- Repositories such as `WeatherRepository` and `WeatherStationRepository` provide methods like `findTopByStationOrderByTimestampDesc` and `findByMac`.

**API / Web UI**:
- Service layer (`WeatherServiceImpl`) exposes `getLatestWeather(mac)` to retrieve the most recent reading for a given station.
- A controller and Thymeleaf view render the dashboard showing the latest temperature, humidity, air pressure, air quality, and UV index.

### External Weather API

- The backend calls the OpenWeather One Call 3.0 API for:
- Comparing Arduino sensor data against a reliable external source.
- Potentially using forecast data in route generation.

---

## Backend Model & Code

### Data Model

The Spring Boot backend uses **JPA entities** to represent the domain and map to the PostgreSQL tables.

- **WeatherStation**  
  Represents a physical Arduino weather station. Fields include:
    - `id` – unique database identifier
    - `mac` – MAC address of the station
    - `latitude`, `longitude` – coordinates of the station
    - One‑to‑many relationship with `Weather` readings 

- **Weather**  
  Represents a single weather measurement recorded by a station. Fields include:
    - `id` – unique database identifier
    - `station` – `ManyToOne` reference to `WeatherStation`
    - `temperatureCelsius`, `humidityPercent`, `pressureHPa`, `aqIndex`, `uvIndex`
    - `timestamp` – time at which the reading was measured 

---

### Repositories

Spring Data JPA repositories handle database access using the model classes. 

- **WeatherRepository** (`JpaRepository<Weather, Long>`)
    - `List<Weather> findAll()`
    - `Optional<Weather> findTopByStationOrderByTimestampDesc(WeatherStation station)`  latest reading for a station

- **WeatherStationRepository** (`JpaRepository<WeatherStation, Long>`)
    - `Optional<WeatherStation> findByMac(String mac)`  find station by MAC address 

Standard `JpaRepository` methods like `save`, `findById`, and `deleteById` are also available. 

---

### Service Layer

The **service layer** contains the backend logic that uses the model and repositories. 

- **WeatherServiceImpl**
    - Depends on `WeatherRepository` and `WeatherStationRepository`
    - Implements `Weather getLatestWeather(String mac)` by:
        1. Looking up the `WeatherStation` for the given MAC address.
        2. Using `findTopByStationOrderByTimestampDesc` to get the most recent `Weather` reading.
        3. Returning the `Weather` entity (the model) to the caller.

---

### Controller Layer

The **controller layer** exposes the data from the model through HTTP endpoints and a Thymeleaf view. 

- **WeatherDashboardController**
    - `GET /dashboard`:
        - Accepts an optional `mac` parameter.
        - Calls `weatherService.getLatestWeather(mac)` and adds the returned `Weather` object to the `Model`.
        - Returns the `dashboard` Thymeleaf template, which reads the model attributes to show temperature, humidity, pressure, air quality, and UV index.
    - `GET /api/latest?mac=...`:
        - Returns the latest `Weather` as JSON using `ResponseEntity<Weather>`.

Controllers stay thin: they just handle HTTP, call the service, and pass `Weather` / `WeatherStation` model objects to the view or JSON response.

---

### Flow Summary

1. Arduino sends weather data to the **data collector**, which writes rows into `weatherstations` and `weatherrecords`. 
2. The Spring Boot backend uses the **model** (`Weather`, `WeatherStation`) and **repositories** to read this data from PostgreSQL. 
3. `WeatherServiceImpl` retrieves the latest reading for a station using the MAC address.
4. `WeatherDashboardController` exposes this model data via `/dashboard` (HTML) and `/api/latest` (JSON), so the frontend can display the current weather.


## Tracer Bullet
[Google Drive](https://docs.google.com/document/d/1lCvnoyYZ7OoYeSUH5PFuiGYX4aW5wKfS__pMNQ2IXK4/edit?usp=sharing)




