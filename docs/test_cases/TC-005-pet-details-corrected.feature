@TC-005 @status:Automated @priority:Medium @BP-006 @walks:UC-004 @walks:UC-005 @walks:UC-008
Feature: TC-005 Pet Details Corrected

  Goal: A clinic user finds an owner among several with the same last name and corrects the birth date of one of
  the owner's pets - verifying the corrected pet is shown under the right owner.
  Path through BP-006 Update Pet: Owner reports changed pet details -> UC-004 Find Owners by Last Name -> Owner
  on record? yes -> UC-005 View Owner Details -> Pet on record? yes -> UC-008 Update Pet -> Pet details updated

  Scenario: Pet Details Corrected
    Given the clinic's reference data is on record
    # UC-004
    When the Clinic User searches for "Davis"
    Then the owners "Betty Davis, Harold Davis" are listed
    When the Clinic User selects "Harold Davis" in the list
    # UC-005
    Then the pets listed are exactly:
      | name | birth date | type   |
      | Iggy | 2000-11-30 | lizard |
    # UC-008
    When the Clinic User chooses "Edit Pet" next to the pet "Iggy"
    And the Clinic User enters:
      | Birth Date | 2000-11-03 |
    And the Clinic User submits the form
    Then the notification "Pet details has been edited" is shown
    And the pets listed are exactly:
      | name | birth date | type   |
      | Iggy | 2000-11-03 | lizard |
    And the pet "Iggy" is shown with "(no visits yet)" in place of its visits
    When the Clinic User opens the details of "Betty Davis"
    Then the pets listed are exactly:
      | name  | birth date | type    |
      | Basil | 2002-08-06 | hamster |
    And nothing has changed except the pet "Iggy" of "Harold Davis"
