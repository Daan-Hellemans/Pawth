Feature: Weather service operations

  Scenario: Get latest weather for a station by device UID
    Given a weather station exists with device UID "device-123"
    And the station has a latest weather record with temperature 20
    When I request the latest weather for device UID "device-123"
    Then the returned temperature should be 20

  Scenario: Activate a weather station with a valid activation code
    Given a weather station exists with activation code "ACT123"
    And the station is not yet registered
    When I activate the station with code "ACT123" for user "john" at latitude 51.2194 and longitude 4.4025
    Then the activation result should be true

  Scenario: Fail activation when activation code is invalid
    Given no weather station exists with activation code "INVALID"
    When I activate the station with code "INVALID" for user "john" at latitude 51.2194 and longitude 4.4025
    Then the activation result should be false

  Scenario: Fail activation when station is already registered
    Given a weather station exists with activation code "TAKEN123"
    And the station is already registered by user "sara"
    When I activate the station with code "TAKEN123" for user "john" at latitude 51.2194 and longitude 4.4025
    Then the activation result should be false
