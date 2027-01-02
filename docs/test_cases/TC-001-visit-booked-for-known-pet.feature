@TC-001 @status:Automated @priority:High @BP-005 @walks:UC-004 @walks:UC-005 @walks:UC-009
Feature: TC-001 Visit Booked for Known Pet

  Goal: A clinic user finds an existing owner, picks one of the pets already on record and books a visit for it
  - verifying the visit is added to that pet's history.
  Path through BP-005 Book Visit: Owner requests a visit -> UC-004 Find Owners by Last Name -> Owner on record?
  yes -> UC-005 View Owner Details -> Pet on record? yes -> UC-009 Book Visit for Pet -> Visit booked

  Scenario: Visit Booked for Known Pet
    Given the clinic's reference data is on record
    And "Maria Escobito" is the only owner whose last name starts with "Escobito"
    # UC-004
    When the Clinic User searches for "Escobito"
    # UC-005
    Then the Owner Details view shows:
      | name    | Maria Escobito |
      | address | 345 Maple St.  |
    And the pets listed are exactly:
      | name     | birth date | type |
      | Mulligan | 1997-02-24 | dog  |
    And the pet "Mulligan" is shown with "(no visits yet)" in place of its visits
    # UC-009
    When the Clinic User chooses "Add Visit" next to the pet "Mulligan"
    And the Clinic User enters:
      | Description | limping on front left leg |
    And the Clinic User submits the form
    Then the notification "Your visit has been booked" is shown
    And the visits listed for the pet "Mulligan" are exactly:
      | date  | description               |
      | today | limping on front left leg |
    And the Owner Details view shows:
      | name      | Maria Escobito |
      | address   | 345 Maple St.  |
      | city      | Madison        |
      | telephone | 6085557683     |
    And nothing has changed except 1 added visit
