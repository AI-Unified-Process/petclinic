@UC-007 @status:Done @FR-014 @FR-015 @FR-016 @FR-022 @FR-023 @NFR-003 @C-011
Feature: UC-007 Add Pet to Owner

  Primary Actor: Clinic User
  Goal: Register a new pet under an existing owner so that visits and medical information can subsequently be
  tracked for it.
  Trigger: An owner brings a pet to the clinic that is not yet recorded, or asks to have a new pet recorded.
  Extends: UC-005

  Background:
    Given the pet types "bird, cat, dog, hamster, lizard, snake" are configured
    And the owner "Betty Davis", "638 Cardinal Ave.", "Sun Prairie", "6085551749" is on record
    And "Betty Davis" owns exactly these pets:
      | name  | birth date | type    |
      | Basil | 2002-08-06 | hamster |
    And the Clinic User is on the details of "Betty Davis"
    And the Clinic User chooses "Add New Pet"

  Scenario: Main success scenario
    Then the form names the owner "Betty Davis"
    And the form shows:
      | Name       |  |
      | Birth Date |  |
      | Type       |  |
    When the Clinic User enters:
      | Name       | Buddy      |
      | Birth Date | 2022-06-01 |
      | Type       | dog        |
    And the Clinic User submits the form
    Then the Owner Details view shows:
      | name | Betty Davis |
    And the notification "New Pet has been Added" is shown
    And the pets listed are exactly:
      | name  | birth date | type    |
      | Basil | 2002-08-06 | hamster |
      | Buddy | 2022-06-01 | dog     |

  Scenario Outline: A3: Missing Required Field - <missing>
    When the Clinic User enters:
      | Name       | <name>       |
      | Birth Date | <birth date> |
      | Type       | <type>       |
    And the Clinic User submits the form
    Then only the field "<missing>" is rejected
    And the field "<missing>" shows the error "required"
    And the form shows:
      | Name       | <name>       |
      | Birth Date | <birth date> |
      | Type       | <type>       |
    And no data has changed

    Examples:
      | missing    | name  | birth date | type |
      | Name       |       | 2022-06-01 | dog  |
      | Name       | "   " | 2022-06-01 | dog  |
      | Birth Date | Buddy |            | dog  |
      | Type       | Buddy | 2022-06-01 |      |

  Scenario: A4: Pet Creation Cancelled
    When the Clinic User enters:
      | Name       | Buddy      |
      | Birth Date | 2022-06-01 |
      | Type       | dog        |
    And the Clinic User cancels
    Then the Owner Details view shows:
      | name | Betty Davis |
    And no data has changed

  Scenario: A5: Owner Not Found
    For example when the pet form is opened from an outdated bookmark.

    When the Clinic User opens the pet form of an owner that does not exist
    Then the application error view shows the message "Owner not found"
    And no data has changed

  @C-011
  Scenario: Pet types cannot be maintained from the form
    Then the field "Type" accepts no value outside the configured pet types

  Rule: BR-001: Unique Pet Name per Owner

    One owner cannot have two pets with the same name. Names are compared after surrounding spaces are removed
    (BR-006) and case-insensitively, so Leo, leo, and " Leo " are the same name; different owners may have pets
    with the same name. The rule holds when two Clinic Users record pets for the same owner at the same moment: the
    later one is rejected on the name field (A7), never with the application error view (FR-015).

    Scenario Outline: A1: Duplicate Pet Name for Owner - <name>
      When the Clinic User enters:
        | Name       | <name>     |
        | Birth Date | 2023-02-02 |
        | Type       | cat        |
      And the Clinic User submits the form
      Then only the field "Name" is rejected
      And the field "Name" shows the error "already exists"
      And the form shows:
        | Name       | <name>     |
        | Birth Date | 2023-02-02 |
        | Type       | cat        |
      And no data has changed

      Examples:
        | name       |
        | Basil      |
        | bASIL      |
        | " basil  " |

    Scenario: Another owner's pet may have the same name
      Given the owner "George Franklin", "110 W. Liberty St.", "Madison", "6085551023" is on record
      And "George Franklin" owns exactly these pets:
        | name | birth date | type |
        | Leo  | 2000-09-07 | cat  |
      When the Clinic User enters:
        | Name       | Leo        |
        | Birth Date | 2023-02-02 |
        | Type       | cat        |
      And the Clinic User submits the form
      Then the pets listed are exactly:
        | name  | birth date | type    |
        | Basil | 2002-08-06 | hamster |
        | Leo   | 2023-02-02 | cat     |

    Scenario: A7: Pet Name Taken Meanwhile
      When the Clinic User enters:
        | Name       | Buddy      |
        | Birth Date | 2022-06-01 |
        | Type       | cat        |
      And the Clinic User submits the form while another Clinic User records the pet "Buddy" for "Betty Davis"
      Then only the field "Name" is rejected
      And the field "Name" shows the error "already exists"
      And the form shows:
        | Name       | Buddy      |
        | Birth Date | 2022-06-01 |
        | Type       | cat        |
      And "Betty Davis" has exactly 1 recorded pet "Buddy"

  Rule: BR-002: Birth Date Not in Future

    A pet's date of birth is always recorded, and it lies on or before today (FR-016).

    Scenario: A2: Birth Date in the Future
      When the Clinic User enters:
        | Name       | Futuro   |
        | Birth Date | today +1 |
        | Type       | dog      |
      And the Clinic User submits the form
      Then only the field "Birth Date" is rejected
      And the field "Birth Date" shows the error "invalid date"
      And the form shows:
        | Name       | Futuro   |
        | Birth Date | today +1 |
        | Type       | dog      |
      And no data has changed

    Scenario: A pet born today
      When the Clinic User enters:
        | Name       | Nova  |
        | Birth Date | today |
        | Type       | dog   |
      And the Clinic User submits the form
      Then the notification "New Pet has been Added" is shown

  Rule: BR-003: Pet Type Required on Creation

    A pet type must be chosen when a pet is first recorded (FR-014). The rejected case is the last example of A3.

    Scenario: No type is preselected
      Then the form shows:
        | Type |  |

  Rule: BR-004: Pet Name Length

    A pet's name holds at most 30 characters. A longer name is rejected on the name field like any other validation
    error, never with the application error view (FR-023).

    Scenario: A6: Pet Name Too Long
      When the Clinic User enters:
        | Birth Date | 2022-06-01 |
        | Type       | dog        |
      And the Clinic User enters 30 + 1 characters into "Name"
      And the Clinic User submits the form
      Then only the field "Name" is rejected
      And the error of the field "Name" states the maximum length 30
      And the form shows:
        | Birth Date | 2022-06-01 |
        | Type       | dog        |
      And no data has changed

    Scenario: A name of exactly 30 characters, counted without surrounding spaces
      When the Clinic User enters:
        | Name       | "  Sir Reginald Fluffington Third " |
        | Birth Date | 2022-06-01                          |
        | Type       | dog                                 |
      And the Clinic User submits the form
      Then the pets listed are exactly:
        | name                          | birth date | type    |
        | Basil                         | 2002-08-06 | hamster |
        | Sir Reginald Fluffington Third | 2022-06-01 | dog     |

  Rule: BR-005: Entries Preserved on Rejection

    UC-003 BR-005 applies to the pet form as well (FR-023). Every rejected scenario of this feature checks it.

    Scenario: A1: Duplicate Pet Name for Owner - correct only the name and continue
      When the Clinic User enters:
        | Name       | Basil      |
        | Birth Date | 2023-02-02 |
        | Type       | cat        |
      And the Clinic User submits the form
      And the Clinic User enters:
        | Name | Basil II |
      And the Clinic User submits the form
      Then the pets listed are exactly:
        | name     | birth date | type    |
        | Basil    | 2002-08-06 | hamster |
        | Basil II | 2023-02-02 | cat     |

  Rule: BR-006: Surrounding Spaces Removed

    UC-003 BR-006 applies to the pet name as well (FR-015).

    Scenario: Surrounding spaces are not recorded
      When the Clinic User enters:
        | Name       | "  Rex "   |
        | Birth Date | 2022-06-01 |
        | Type       | dog        |
      And the Clinic User submits the form
      Then "Betty Davis" has exactly 1 recorded pet "Rex"

  Rule: BR-007: Pet Type Ordering

    The pet types to choose from are offered alphabetically by name (NFR-003).

    Scenario: Pet types by name
      Then the field "Type" offers exactly "bird, cat, dog, hamster, lizard, snake" in this order
