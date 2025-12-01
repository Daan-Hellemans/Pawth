Feature: Walk history service behavior

  Scenario: Retrieve the walk history for a user
    Given the user with id 10 has two walked routes
    When I request the walk history for user 10
    Then I should receive 2 walked routes

  Scenario: Retrieve a walked route by ID
    Given a walked route exists with id 5
    When I request walked route 5
    Then the walked route should be returned

  Scenario: Missing walked route returns null
    Given no walked route exists with id 99
    When I request walked route 99
    Then the result should be null

  Scenario: Update a note for a walk
    Given a walked route exists with id 7
    When I update walk 7 with note "   great walk   "
    Then the note should be updated to "great walk"

  Scenario: Blank note removes the note
    Given a walked route exists with id 8
    When I update walk 8 with note "   "
    Then the note should be updated to null
