@TC-004 @status:Automated @priority:Medium @BP-003 @walks:UC-004 @walks:UC-005 @walks:UC-006
Feature: TC-004 Owner Contact Details Updated

  Goal: A clinic user finds an owner who has moved and changed number, and updates the owner's address and
  telephone - verifying the new contact details are what a later search shows.
  Path through BP-003 Update Owner: Owner reports changed contact details -> UC-004 Find Owners by Last Name ->
  Owner on record? yes -> UC-005 View Owner Details -> UC-006 Update Owner -> Contact details updated

  Scenario: Owner Contact Details Updated
    Given the clinic's reference data is on record
    And "George Franklin" is the only owner whose last name starts with "Franklin"
    # UC-004
    When the Clinic User searches for "Franklin"
    # UC-005
    Then the Owner Details view shows:
      | address   | 110 W. Liberty St. |
      | telephone | 6085551023         |
    # UC-006
    When the Clinic User chooses "Edit Owner"
    And the Clinic User enters:
      | Address   | 88 Lakeshore Drive |
      | Telephone | 6085550777         |
    And the Clinic User submits the form
    Then the notification "Owner Values Updated" is shown
    When the Clinic User searches for "Franklin"
    Then the Owner Details view shows:
      | name      | George Franklin    |
      | address   | 88 Lakeshore Drive |
      | city      | Madison            |
      | telephone | 6085550777         |
    And the pets listed are exactly:
      | name | birth date | type |
      | Leo  | 2000-09-07 | cat  |
    And the pet "Leo" is shown with "(no visits yet)" in place of its visits
    And nothing has changed except the owner "George Franklin"
