@TC-011 @status:Obsolete @priority:Low @BP-005 @walks:UC-004
Feature: TC-011 Owner Not Found for Visit

  Goal: A clinic user searches for a caller who requests a visit, finds no owner with that last name and stops -
  verifying the search reports the miss and nothing is recorded.
  Path through BP-005 Book Visit: Owner requests a visit -> UC-004 Find Owners by Last Name -> Owner on record?
  no -> Owner not on record - this path no longer exists: since BP-005 routes "Owner on record? no" through
  UC-003 Register New Owner into UC-009, superseded by TC-003

  Scenario: Owner Not Found for Visit
    Given the clinic's reference data is on record
    And no owner's last name starts with "Tanaka"
    # UC-004
    When the Clinic User searches for "Tanaka"
    Then the Find Owners view is shown
    And the field "Last name" shows the error "not found"
    And no data has changed
