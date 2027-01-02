@TC-002 @status:Automated @priority:High @BP-005 @walks:UC-004 @walks:UC-005 @walks:UC-007 @walks:UC-009
Feature: TC-002 Visit Booked for New Pet

  Goal: A clinic user finds an existing owner who brings an animal the clinic has not seen before, adds that pet
  to the owner and books its first visit - verifying the new pet and its visit appear next to the owner's
  existing pet.
  Path through BP-005 Book Visit: Owner requests a visit -> UC-004 Find Owners by Last Name -> Owner on record?
  yes -> UC-005 View Owner Details -> Pet on record? no -> UC-007 Add Pet to Owner -> UC-009 Book Visit for Pet
  -> Visit booked

  Scenario: Visit Booked for New Pet
    Given the clinic's reference data is on record
    And "Jeff Black" is the only owner whose last name starts with "Black"
    # UC-004
    When the Clinic User searches for "Black"
    # UC-005
    Then the pets listed are exactly:
      | name  | birth date | type |
      | Lucky | 1999-08-06 | bird |
    # UC-007
    When the Clinic User chooses "Add New Pet"
    And the Clinic User enters:
      | Name       | Pepper     |
      | Birth Date | 2024-02-10 |
      | Type       | hamster    |
    And the Clinic User submits the form
    Then the notification "New Pet has been Added" is shown
    And the pets listed are exactly:
      | name   | birth date | type    |
      | Lucky  | 1999-08-06 | bird    |
      | Pepper | 2024-02-10 | hamster |
    # UC-009
    When the Clinic User chooses "Add Visit" next to the pet "Pepper"
    And the Clinic User enters:
      | Description | first check-up |
    And the Clinic User submits the form
    Then the notification "Your visit has been booked" is shown
    And the visits listed for the pet "Pepper" are exactly:
      | date  | description    |
      | today | first check-up |
    And the pet "Lucky" is shown with "(no visits yet)" in place of its visits
    And nothing has changed except 1 added pet and 1 added visit
