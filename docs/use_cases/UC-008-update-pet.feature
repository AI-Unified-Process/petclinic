@UC-008 @status:Done @FR-017 @FR-015 @FR-016 @FR-022 @FR-023 @NFR-003 @C-011
Feature: UC-008 Update Pet

  Primary Actor: Clinic User
  Goal: Modify the details of an existing pet (name, birth date, or type).
  Trigger: The Clinic User learns that a pet's recorded name, birth date, or type is wrong, for example when the
  owner points out a mistake made at registration.
  Extends: UC-005

  Background:
    Given the pet types "bird, cat, dog, hamster, lizard, snake" are configured
    And the owner "Jean Coleman", "105 N. Lake St.", "Monona", "6085552654" is on record
    And "Jean Coleman" owns exactly these pets:
      | name     | birth date | type |
      | Max      | 1995-09-04 | cat  |
      | Samantha | 1995-09-04 | cat  |
    And the Clinic User is on the details of "Jean Coleman"
    And the Clinic User chooses "Edit Pet" next to the pet "Samantha"

  Scenario: Main success scenario
    Then the form shows:
      | Name       | Samantha   |
      | Birth Date | 1995-09-04 |
      | Type       | cat        |
    When the Clinic User enters:
      | Name       | Sam        |
      | Birth Date | 1996-01-02 |
      | Type       | dog        |
    And the Clinic User submits the form
    Then the Owner Details view shows:
      | name | Jean Coleman |
    And the notification "Pet details has been edited" is shown
    And the pets listed are exactly:
      | name | birth date | type |
      | Max  | 1995-09-04 | cat  |
      | Sam  | 1996-01-02 | dog  |

  Scenario: The values submitted last win
    If another Clinic User changed the same pet since the form was opened, the values submitted last replace
    theirs; no conflict is reported. A name another pet of the owner has taken meanwhile is still rejected (A8).

    Given another Clinic User changes the pet "Samantha" of "Jean Coleman" to "Sammy", a dog born on 1999-09-09
    When the Clinic User enters:
      | Birth Date | 1996-01-02 |
    And the Clinic User submits the form
    Then the notification "Pet details has been edited" is shown
    And the pets listed are exactly:
      | name     | birth date | type |
      | Max      | 1995-09-04 | cat  |
      | Samantha | 1996-01-02 | cat  |

  Scenario Outline: A3: Missing Required Field - <missing>
    When the Clinic User enters:
      | Name       | <name>       |
      | Birth Date | <birth date> |
      | Type       | dog          |
    And the Clinic User submits the form
    Then only the field "<missing>" is rejected
    And the field "<missing>" shows the error "required"
    And the form shows:
      | Name       | <name>       |
      | Birth Date | <birth date> |
      | Type       | dog          |
    And no data has changed

    Examples:
      | missing    | name  | birth date |
      | Name       |       | 1996-01-02 |
      | Name       | "   " | 1996-01-02 |
      | Birth Date | Sam   |            |

  Scenario: A4: Pet Edit Cancelled
    When the Clinic User enters:
      | Name | Sam |
    And the Clinic User cancels
    Then the Owner Details view shows:
      | name | Jean Coleman |
    And no data has changed

  Scenario: A5: Owner Not Found
    For example when the edit form is opened from an outdated bookmark.

    When the Clinic User opens the edit form of the pet "Max" under an owner that does not exist
    Then the application error view shows the message "Owner not found"
    And no data has changed

  Scenario: A6: Pet Not Found for Owner - the pet does not exist
    When the Clinic User opens the edit form of a pet that does not exist under "Jean Coleman"
    Then the application error view shows the message "Pet not found"
    And no data has changed

  Scenario: A6: Pet Not Found for Owner - the pet belongs to another owner
    Given the owner "George Franklin", "110 W. Liberty St.", "Madison", "6085551023" is on record
    When the Clinic User opens the edit form of the pet "Max" under the owner "George Franklin"
    Then the application error view shows the message "Pet not found"
    And no data has changed

  Rule: BR-001: Unique Pet Name per Owner

    UC-007 BR-001 applies on update as well; the pet being edited is not compared against itself, and a name taken
    by another Clinic User at the same moment is rejected on the name field (A8) (FR-015).

    Decided on 2026-10-25 by the Clinic Manager (OQ-005): the rule holds on update as well.

    Scenario Outline: A1: Duplicate Pet Name - <name>
      When the Clinic User enters:
        | Name       | <name>     |
        | Birth Date | 1996-01-02 |
      And the Clinic User submits the form
      Then only the field "Name" is rejected
      And the field "Name" shows the error "already exists"
      And the form shows:
        | Name       | <name>     |
        | Birth Date | 1996-01-02 |
        | Type       | cat        |
      And no data has changed

      Examples:
        | name    |
        | Max     |
        | mAX     |
        | " max " |

    Scenario: The pet is not compared against itself
      When the Clinic User enters:
        | Name | SAMANTHA |
      And the Clinic User submits the form
      Then "Jean Coleman" has exactly 1 recorded pet "SAMANTHA"

    Scenario: Another owner's pet may have the same name
      Given the owner "George Franklin", "110 W. Liberty St.", "Madison", "6085551023" is on record
      And "George Franklin" owns exactly these pets:
        | name | birth date | type |
        | Leo  | 2000-09-07 | cat  |
      When the Clinic User enters:
        | Name | Leo |
      And the Clinic User submits the form
      Then "Jean Coleman" has exactly 1 recorded pet "Leo"

    Scenario: A8: Pet Name Taken Meanwhile
      When the Clinic User enters:
        | Name       | Buddy      |
        | Birth Date | 1996-01-02 |
        | Type       | dog        |
      And the Clinic User submits the form while another Clinic User records the pet "Buddy" for "Jean Coleman"
      Then only the field "Name" is rejected
      And the field "Name" shows the error "already exists"
      And the form shows:
        | Name       | Buddy      |
        | Birth Date | 1996-01-02 |
        | Type       | dog        |
      And "Jean Coleman" has exactly 1 recorded pet "Samantha"
      And "Jean Coleman" has exactly 1 recorded pet "Buddy"

  Rule: BR-002: Birth Date Not in Future

    UC-007 BR-002 applies on update as well (FR-016).

    Scenario: A2: Birth Date in the Future
      When the Clinic User enters:
        | Birth Date | today +1 |
      And the Clinic User submits the form
      Then only the field "Birth Date" is rejected
      And the field "Birth Date" shows the error "invalid date"
      And the form shows:
        | Name       | Samantha |
        | Birth Date | today +1 |
        | Type       | cat      |
      And no data has changed

    Scenario: Today is accepted
      When the Clinic User enters:
        | Birth Date | today |
      And the Clinic User submits the form
      Then the notification "Pet details has been edited" is shown

  Rule: BR-003: Pet Type on Update

    A pet always keeps a type: the edit form offers only the available pet types, in the order of UC-007 BR-007,
    the current type stays selected unless the Clinic User chooses another one, and the type cannot be removed.
    UC-007 BR-003 therefore needs no separate check on update (FR-017).

    Scenario: The offered types
      Then the field "Type" offers exactly "bird, cat, dog, hamster, lizard, snake" in this order
      And the field "Type" cannot be cleared

    Scenario: The current type stays
      When the Clinic User enters:
        | Name | Sam |
      And the Clinic User submits the form
      Then the pets listed are exactly:
        | name | birth date | type |
        | Max  | 1995-09-04 | cat  |
        | Sam  | 1995-09-04 | cat  |

  Rule: BR-004: Pet Name Length

    UC-007 BR-004 applies on update as well (FR-023).

    Scenario: A7: Pet Name Too Long
      When the Clinic User enters 30 + 1 characters into "Name"
      And the Clinic User submits the form
      Then only the field "Name" is rejected
      And the error of the field "Name" states the maximum length 30
      And the form shows:
        | Birth Date | 1995-09-04 |
        | Type       | cat        |
      And no data has changed

    Scenario: A name of exactly 30 characters
      When the Clinic User enters 30 + 0 characters into "Name"
      And the Clinic User submits the form
      Then the notification "Pet details has been edited" is shown

  Rule: BR-005: Entries Preserved on Rejection

    UC-003 BR-005 applies to the pet edit form as well (FR-023). Every rejected scenario of this feature checks it.

    Scenario: A1: Duplicate Pet Name - correct only the name and continue
      When the Clinic User enters:
        | Name       | Max        |
        | Birth Date | 1996-01-02 |
      And the Clinic User submits the form
      And the Clinic User enters:
        | Name | Sam |
      And the Clinic User submits the form
      Then the pets listed are exactly:
        | name | birth date | type |
        | Max  | 1995-09-04 | cat  |
        | Sam  | 1996-01-02 | cat  |

  Rule: BR-006: Surrounding Spaces Removed

    UC-003 BR-006 applies to the pet name on update as well (FR-015).

    Scenario: Surrounding spaces are not recorded
      When the Clinic User enters:
        | Name | "  Sammy " |
      And the Clinic User submits the form
      Then "Jean Coleman" has exactly 1 recorded pet "Sammy"
