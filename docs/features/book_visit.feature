@FR-018
Feature: Book visit
  A clinic user records that an animal came in and why. The history of the
  animal is then complete and can be relied on later. To book a visit means to
  record it with a date. There are no time slots, no assignment to a
  veterinarian, and no cancellation.

  Background:
    Given owner "Jean Coleman" is registered with these pets:
      | Name     | Birth Date | Type |
      | Max      | 2012-09-04 | cat  |
      | Samantha | 2012-09-04 | cat  |
    And the pets of "Jean Coleman" have these visits:
      | Pet      | Visit Date | Description |
      | Max      | 2013-01-03 | neutered    |
      | Max      | 2013-01-02 | rabies shot |
      | Samantha | 2013-01-04 | spayed      |
    And the clinic user is on the Book Visit screen of "Max"

  Scenario: A visit is recorded for the pet
    When the clinic user books a visit on "2013-02-15" with the description "ear infection"
    Then "Max" has the visit "ear infection" on "2013-02-15"
    And "Max" has 3 visits
    And "Samantha" has 1 visit

  # Assumption (PetClinic): after saving, the owner's record with the new visit is shown.
  @assumption @FR-012 @C-009
  Scenario: Saving leads back to the owner's record
    When the clinic user books a visit on "2013-02-15" with the description "ear infection"
    Then the record of "Jean Coleman" is shown
    And the record shows for "Max" the visit "ear infection" on "2013-02-15"

  @FR-019
  Rule: The visit date starts with today's date

    Scenario: The date is pre-filled
      Then the field "Date" contains today's date

    Scenario: A walk-in is recorded without entering a date
      When the clinic user books a visit with the description "limping" and leaves the date as it is
      Then "Max" has the visit "limping" on today's date

  @FR-020
  Rule: A visit has a description

    Scenario: A visit without a description is rejected
      When the clinic user tries to book a visit without a description
      Then the save is rejected
      And the Description is reported as missing
      And "Max" still has 2 visits

    # Assumption (PetClinic): a description that consists only of spaces counts as missing. The message is "must not be blank".
    @assumption @C-009
    Scenario Outline: Wording of the message
      When the clinic user tries to book a visit with <content> as description
      Then the save is rejected
      And the only message at the field "Description" is "must not be blank"

      Examples:
        | content     |
        | nothing     |
        | only spaces |

    # Assumption (PetClinic): a description has at most 255 characters, as in the sample database.
    @assumption @FR-023 @C-009
    Scenario: A description of 255 characters is accepted
      When the clinic user books a visit with a description of 255 characters
      Then the visit is saved with the complete description

    # Assumption (own decision): a longer description is rejected with "must have at most 255 characters".
    @assumption @FR-023 @C-009
    Scenario: A description of 256 characters is rejected
      When the clinic user tries to book a visit with a description of 256 characters
      Then the save is rejected
      And the field "Description" reports "must have at most 255 characters"

  Rule: A visit has a date

    # Assumption (own decision): the user may not clear the date. The message is "is required". FR-018 names the date but not what happens without it.
    @assumption
    Scenario: A visit without a date is rejected
      When the clinic user clears the date and tries to book a visit
      Then the save is rejected
      And the only message at the field "Date" is "is required"

    # Assumption (PetClinic): every date is accepted, in the past (a late entry), in the future (an announced visit), and before the birth date of the pet.
    @assumption @C-009
    Scenario Outline: Past and future dates are accepted
      When the clinic user books a visit on "<date>" with the description "check-up"
      Then "Max" has the visit "check-up" on "<date>"

      Examples:
        | date       | reason                   |
        | yesterday  | late entry               |
        | tomorrow   | announced visit          |
        | 2012-09-03 | the day before the birth |

  @FR-021
  Rule: The earlier visits of the pet are shown during the booking

    @NFR-003
    Scenario: The earlier visits are shown, oldest first
      Then the earlier visits are listed in this order:
        | 2013-01-02 | rabies shot |
        | 2013-01-03 | neutered    |

    Scenario: The visits of other pets are not shown
      Then the earlier visits do not contain "spayed"

    Scenario: A pet comes in for the first time
      Given "Jean Coleman" has the pet "Oscar" without a visit
      When the clinic user opens the Book Visit screen of "Oscar"
      Then no earlier visits are shown

  # Assumption (PetClinic): the heading is "New Visit". The pet is shown with name, birth date, type, and owner for reading only. The fields are "Date" and "Description", the button is "Add Visit", and the history has the heading "Previous Visits".
  @assumption @FR-021 @C-009
  Scenario: Layout of the screen
    Then the heading "New Visit" is shown
    And the pet is shown for reading only as:
      | Name | Birth Date | Type | Owner        |
      | Max  | 2012-09-04 | cat  | Jean Coleman |
    And the fields "Date, Description" are shown in this order
    And the action "Add Visit" is offered
    And the heading "Previous Visits" is shown above the earlier visits
