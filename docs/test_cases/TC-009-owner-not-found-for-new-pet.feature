@TC-009 @status:Automated @priority:Low @BP-004 @walks:UC-004
Feature: TC-009 Owner Not Found for New Pet

  Goal: A clinic user searches for a caller who reports a new animal, finds no owner with that last name and
  stops - verifying the search reports the miss and nothing is recorded.
  Path through BP-004 Add Pet: Owner reports a new animal -> UC-004 Find Owners by Last Name -> Owner on record?
  no -> Owner not on record

  Scenario: Owner Not Found for New Pet
    Given the clinic's reference data is on record
    And no owner's last name starts with "Okafor"
    # UC-004
    When the Clinic User searches for "Okafor"
    Then the Find Owners view is shown
    And the field "Last name" shows the error "not found"
    And no data has changed
