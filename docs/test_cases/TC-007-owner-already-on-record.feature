@TC-007 @status:Automated @priority:Medium @BP-002 @walks:UC-004
Feature: TC-007 Owner Already on Record

  Goal: A clinic user checks whether a caller who wants to register is already a customer, finds the owner and
  registers nobody - verifying no duplicate owner is created.
  Path through BP-002 Register New Owner: New client wants to register -> UC-004 Find Owners by Last Name ->
  Owner already on record? yes -> Owner already on record

  Scenario: Owner Already on Record
    Given the clinic's reference data is on record
    And "David Schroeder" is the only owner whose last name starts with "Schroeder"
    # UC-004
    When the Clinic User searches for "Schroeder"
    Then the Owner Details view shows:
      | name      | David Schroeder      |
      | address   | 2749 Blackhawk Trail |
      | city      | Madison              |
      | telephone | 6085559435           |
    And no data has changed
