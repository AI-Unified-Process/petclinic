@UC-009 @status:Done @FR-018 @FR-019 @FR-020 @FR-021 @FR-022 @FR-023 @NFR-003
Feature: UC-009 Book Visit for Pet

  Primary Actor: Clinic User
  Goal: Record a veterinary visit for an existing pet, documenting the date and the reason for the appointment.
  Trigger: An owner brings a pet in or asks for an appointment, and the Clinic User wants to record the visit.
  Extends: UC-005

  Background:
    Given the owner "Jean Coleman", "105 N. Lake St.", "Monona", "6085552654" is on record
    And "Jean Coleman" owns exactly these pets:
      | name     | birth date | type |
      | Max      | 1995-09-04 | cat  |
      | Samantha | 1995-09-04 | cat  |
    And the pet "Max" of "Jean Coleman" has exactly these visits:
      | date       | description |
      | 2011-03-04 | rabies shot |
      | 2009-06-04 | neutered    |
    And the Clinic User is on the details of "Jean Coleman"
    And the Clinic User chooses "Add Visit" next to the pet "Max"

  Scenario: Main success scenario
    Then the form names the pet "Max"
    And the form shows:
      | Date        | today |
      | Description |       |
    And the recorded visits shown with the form are exactly:
      | date       | description |
      | 2009-06-04 | neutered    |
      | 2011-03-04 | rabies shot |
    When the Clinic User enters:
      | Description | Annual check-up |
    And the Clinic User submits the form
    Then the Owner Details view shows:
      | name | Jean Coleman |
    And the notification "Your visit has been booked" is shown
    And the visits listed for the pet "Max" are exactly:
      | date       | description     |
      | 2009-06-04 | neutered        |
      | 2011-03-04 | rabies shot     |
      | today      | Annual check-up |

  Scenario: The form shows all recorded visits, those dated in the future included
    Decided on 2026-11-14 by Simon Martinelli (OQ-003): all visits of the pet, ascending by date in the order of
    UC-005 BR-001. Rejected alternative: the last five with a link to the rest.

    Given these visits are booked for the pet "Max" of "Jean Coleman" in this order:
      | date      | description |
      | today +60 | follow-up   |
      | today     | limping     |
    When the Clinic User opens the visit form of the pet "Max" under the owner "Jean Coleman"
    Then the recorded visits shown with the form are exactly:
      | date       | description |
      | 2009-06-04 | neutered    |
      | 2011-03-04 | rabies shot |
      | today      | limping     |
      | today +60  | follow-up   |

  Scenario: A3: Owner Not Found
    When the Clinic User opens the visit form of the pet "Max" under an owner that does not exist
    Then the application error view shows the message "Owner not found"
    And no data has changed

  Scenario: A4: Visit Booking Cancelled
    When the Clinic User enters:
      | Description | Annual check-up |
    And the Clinic User cancels
    Then the Owner Details view shows:
      | name | Jean Coleman |
    And no data has changed

  Rule: BR-001: Description Required

    Every visit must have a non-blank description; a description of only spaces counts as blank (BR-007) (FR-020).

    Scenario Outline: A1: Missing Description - <description>
      When the Clinic User enters:
        | Date        | today -5      |
        | Description | <description> |
      And the Clinic User submits the form
      Then only the field "Description" is rejected
      And the field "Description" shows the error "required"
      And no data has changed

      Examples:
        | description |
        |             |
        | "   "       |

  Rule: BR-002: Default Date

    If the user does not change the date field, the visit is recorded with today's date (FR-019).

    Scenario: The date is left as it is
      When the Clinic User enters:
        | Description | Walk-in |
      And the Clinic User submits the form
      Then the pet "Max" of "Jean Coleman" has a recorded visit "Walk-in" on today

  Rule: BR-003: Owner/Pet Consistency

    A visit can only be booked for a pet through the owner who owns it; a request that names a pet of another owner
    is rejected.

    Scenario: A2: Pet Not Owned by Given Owner - the pet belongs to another owner
      Given the owner "George Franklin", "110 W. Liberty St.", "Madison", "6085551023" is on record
      When the Clinic User opens the visit form of the pet "Max" under the owner "George Franklin"
      Then the application error view shows the message "Pet not found"
      And no data has changed

    Scenario: A2: Pet Not Owned by Given Owner - the pet does not exist
      When the Clinic User opens the visit form of a pet that does not exist under "Jean Coleman"
      Then the application error view shows the message "Pet not found"
      And no data has changed

  Rule: BR-004: Visit Date Required, Past or Future

    Every visit has a date. Any calendar date is accepted, so a walk-in can be recorded for today, a missed entry
    for an earlier day, and an appointment for a later day. The visit date is not compared with the pet's birth
    date: a date before it is accepted as well.

    Decided on 2026-11-14 by S. Martinelli (OQ-001): any date is accepted. Rejected alternative: reject a date
    before the birth date on the date field.

    Scenario Outline: A visit on <date> is accepted: <reason>
      When the Clinic User enters:
        | Date        | <date>   |
        | Description | Check-up |
      And the Clinic User submits the form
      Then the pet "Max" of "Jean Coleman" has a recorded visit "Check-up" on <date>

      Examples:
        | date       | reason                    |
        | today      | walk-in                   |
        | today -365 | missed entry              |
        | today +60  | appointment               |
        | 1990-01-01 | before the pet's birthday |

    Scenario: A6: Missing Visit Date
      When the Clinic User enters:
        | Date        |                 |
        | Description | Annual check-up |
      And the Clinic User submits the form
      Then only the field "Date" is rejected
      And the field "Date" shows the error "required"
      And the form shows:
        | Description | Annual check-up |
      And no data has changed

  Rule: BR-005: Description Length

    A visit description holds at most 255 characters. A longer description is rejected on the description field like
    any other validation error, never with the application error view (FR-023).

    Scenario: A5: Description Too Long
      When the Clinic User enters:
        | Date | today -3 |
      And the Clinic User enters 255 + 1 characters into "Description"
      And the Clinic User submits the form
      Then only the field "Description" is rejected
      And the error of the field "Description" states the maximum length 255
      And the form shows:
        | Date | today -3 |
      And the field "Description" still holds 256 characters
      And no data has changed

    Scenario: A description of exactly 255 characters
      When the Clinic User enters 255 + 0 characters into "Description"
      And the Clinic User submits the form
      Then the notification "Your visit has been booked" is shown

  Rule: BR-006: Entries Preserved on Rejection

    UC-003 BR-005 applies to the visit form as well (FR-023).

    Scenario: A1: Missing Description - the date stays, add the description and continue
      When the Clinic User enters:
        | Date | today -5 |
      And the Clinic User submits the form
      Then the form shows:
        | Date | today -5 |
      When the Clinic User enters:
        | Description | Limping on the left hind leg |
      And the Clinic User submits the form
      Then the pet "Max" of "Jean Coleman" has a recorded visit "Limping on the left hind leg" on today -5

  Rule: BR-007: Surrounding Spaces Removed

    UC-003 BR-006 applies to the visit description as well: surrounding spaces are removed before the description is
    validated and recorded, so the length of BR-005 is counted without them (FR-020).

    Scenario: Surrounding spaces are not recorded
      When the Clinic User enters:
        | Description | "  Annual check-up " |
      And the Clinic User submits the form
      Then the pet "Max" of "Jean Coleman" has a recorded visit "Annual check-up" on today

    Scenario: Surrounding spaces do not count for the length
      When the Clinic User enters 255 characters surrounded by spaces into "Description"
      And the Clinic User submits the form
      Then the notification "Your visit has been booked" is shown
