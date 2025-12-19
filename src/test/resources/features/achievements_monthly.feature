Feature: Monthly achievements for users by tier

  Scenario: Unlock monthly walk achievement for Tier 3 user
    Given a user with ID 1 and reminders enabled
    And the user is in Tier 3
    And the user has walked routes in January 2025
    And there is an achievement for January 2025
    When I unlock monthly walk achievements for the user
    Then the user should earn the monthly badge
    And a reminder should be created for the user

  Scenario: Do not unlock achievement for Tier 1 user
    Given a user with ID 2 and reminders enabled
    And the user is in Tier 1
    When I unlock monthly walk achievements for the user
    Then no badges should be earned
    And no reminders should be created

  Scenario: Do not unlock achievement again if already earned
    Given a user with ID 3 and reminders enabled
    And the user is in Tier 3
    And the user has already earned the January 2025 achievement
    When I unlock monthly walk achievements for the user
    Then no new badges should be created
    And no new reminders should be created
