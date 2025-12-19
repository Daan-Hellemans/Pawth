Feature: Weather condition calculation for routes

  Scenario: Route condition is EXCELLENT for low rain probability
    Given I have weather records with temperature 20, pressure 1010, humidity 50
    When I calculate route conditions
    Then the route condition should be EXCELLENT

  Scenario: Route condition is ACCEPTABLE for medium rain probability
    Given I have weather records with temperature 18, pressure 1005, humidity 60
    When I calculate route conditions
    Then the route condition should be ACCEPTABLE

  Scenario: Route condition is NOT_OPTIMAL for high rain probability
    Given I have weather records with temperature 15, pressure 1000, humidity 70
    When I calculate route conditions
    Then the route condition should be NOT_OPTIMAL

  Scenario: No weather records returns ACCEPTABLE
    Given I have no weather records
    When I calculate route conditions
    Then the route condition should be ACCEPTABLE
