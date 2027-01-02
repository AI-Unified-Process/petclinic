@TC-010 @status:Obsolete @priority:Low @BP-005 @walks:UC-004 @walks:UC-005
Feature: TC-010 Pet Not Found for Visit

  Goal: A clinic user finds the owner who requests a visit but not the animal the visit is for, and books
  nothing - verifying no visit is recorded.
  Path through BP-005 Book Visit: Owner requests a visit -> UC-004 Find Owners by Last Name -> Owner on record?
  yes -> UC-005 View Owner Details -> Pet on record? no -> Pet not on record - this path no longer exists: since
  BP-005 routes "Pet on record? no" through UC-007 Add Pet to Owner into UC-009, superseded by TC-002

  Scenario: Pet Not Found for Visit
    Given the clinic's reference data is on record
    And "Peter McTavish" is the only owner whose last name starts with "McTavish"
    # UC-004
    When the Clinic User searches for "McTavish"
    # UC-005
    Then the pets listed are exactly:
      | name   | birth date | type  |
      | George | 2000-01-20 | snake |
    And the pet "George" is shown with "(no visits yet)" in place of its visits
    And no data has changed
