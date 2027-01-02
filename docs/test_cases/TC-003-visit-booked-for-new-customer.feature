@TC-003 @status:Automated @priority:Critical @BP-005 @walks:UC-004 @walks:UC-003 @walks:UC-007 @walks:UC-009
Feature: TC-003 Visit Booked for New Customer

  Goal: A clinic user searches for a caller who turns out not to be a customer yet, registers the owner, adds
  the pet and books its first visit - verifying owner, pet and visit are linked on the Owner Details view.
  Path through BP-005 Book Visit: Owner requests a visit -> UC-004 Find Owners by Last Name -> Owner on record?
  no -> UC-003 Register New Owner -> UC-007 Add Pet to Owner -> UC-009 Book Visit for Pet -> Visit booked

  Scenario: Visit Booked for New Customer
    Given the clinic's reference data is on record
    And no owner's last name starts with "Keller"
    # UC-004
    When the Clinic User searches for "Keller"
    Then the field "Last name" shows the error "not found"
    # UC-003
    When the Clinic User chooses "Add Owner"
    And the Clinic User enters:
      | First Name | Anna          |
      | Last Name  | Keller        |
      | Address    | 17 Birch Road |
      | City       | Middleton     |
      | Telephone  | 6085550123    |
    And the Clinic User submits the form
    Then the notification "New Owner Created" is shown
    And the Owner Details view shows:
      | name      | Anna Keller   |
      | address   | 17 Birch Road |
      | city      | Middleton     |
      | telephone | 6085550123    |
    And the pets listed are exactly:
      | name | birth date | type |
    # UC-007
    When the Clinic User chooses "Add New Pet"
    And the Clinic User enters:
      | Name       | Milo       |
      | Birth Date | 2024-08-01 |
      | Type       | dog        |
    And the Clinic User submits the form
    Then the notification "New Pet has been Added" is shown
    And the pets listed are exactly:
      | name | birth date | type |
      | Milo | 2024-08-01 | dog  |
    # UC-009
    When the Clinic User chooses "Add Visit" next to the pet "Milo"
    And the Clinic User enters:
      | Description | puppy vaccination |
    And the Clinic User submits the form
    Then the notification "Your visit has been booked" is shown
    And the visits listed for the pet "Milo" are exactly:
      | date  | description       |
      | today | puppy vaccination |
    When the Clinic User searches for "Keller"
    Then the Owner Details view shows:
      | name      | Anna Keller   |
      | address   | 17 Birch Road |
      | city      | Middleton     |
      | telephone | 6085550123    |
    And nothing has changed except 1 added owner and 1 added pet and 1 added visit
