@TC-012 @status:Automated @priority:Low @BP-006 @walks:UC-004 @walks:UC-005
Feature: TC-012 Pet Not Found for Correction

  Goal: A clinic user finds the owner who reports changed pet details but not the animal they name, and changes
  nothing - verifying the owner's pets are untouched.
  Path through BP-006 Update Pet: Owner reports changed pet details -> UC-004 Find Owners by Last Name -> Owner
  on record? yes -> UC-005 View Owner Details -> Pet on record? no -> Pet not on record

  Scenario: Pet Not Found for Correction
    Given the clinic's reference data is on record
    And "Eduardo Rodriquez" is the only owner whose last name starts with "Rodriquez"
    # UC-004
    When the Clinic User searches for "Rodriquez"
    # UC-005
    Then the pets listed are exactly:
      | name  | birth date | type |
      | Jewel | 2000-03-07 | dog  |
      | Rosy  | 2001-04-17 | dog  |
    And no data has changed
