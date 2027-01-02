@TC-008 @status:Automated @priority:Low @BP-003 @walks:UC-004
Feature: TC-008 Owner Not Found for Contact Update

  Goal: A clinic user searches for a caller who reports changed contact details, finds no owner with that last
  name and stops - verifying the search reports the miss and nothing is recorded.
  Path through BP-003 Update Owner: Owner reports changed contact details -> UC-004 Find Owners by Last Name ->
  Owner on record? no -> Owner not on record

  Scenario: Owner Not Found for Contact Update
    Given the clinic's reference data is on record
    And no owner's last name starts with "Lindqvist"
    # UC-004
    When the Clinic User searches for "Lindqvist"
    Then the Find Owners view is shown
    And the field "Last name" shows the error "not found"
    And no data has changed
