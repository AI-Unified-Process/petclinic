@TC-013 @status:Automated @priority:Low @BP-006 @walks:UC-004
Feature: TC-013 Owner Not Found for Pet Correction

  Goal: A clinic user searches for a caller who reports changed details of an animal, finds no owner with that
  last name and stops - verifying the search reports the miss and nothing is recorded.
  Path through BP-006 Update Pet: Owner reports changed pet details -> UC-004 Find Owners by Last Name -> Owner
  on record? no -> Owner not on record

  Scenario: Owner Not Found for Pet Correction
    Given the clinic's reference data is on record
    And no owner's last name starts with "Novak"
    # UC-004
    When the Clinic User searches for "Novak"
    Then the Find Owners view is shown
    And the field "Last name" shows the error "not found"
    And no data has changed
