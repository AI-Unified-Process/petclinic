@UC-005 @status:Done @FR-011 @FR-012 @NFR-003
Feature: UC-005 View Owner Details

  Primary Actor: Clinic User
  Goal: Inspect an owner's contact information together with the list of their pets and each pet's visit history.
  Trigger: The Clinic User needs an owner's contact details, pets, or visit history, for example while answering a
  customer's call.
  Extended by: UC-006, UC-007, UC-008, UC-009

  Background:
    Given the owner "Jean Coleman", "105 N. Lake St.", "Monona", "6085552654" is on record
    And "Jean Coleman" owns exactly these pets:
      | name     | birth date | type |
      | Samantha | 1995-09-04 | cat  |
      | Max      | 1995-09-04 | cat  |
    And the pet "Max" of "Jean Coleman" has exactly these visits:
      | date       | description |
      | 2011-03-04 | rabies shot |
      | 2009-06-04 | neutered    |

  Scenario: Main success scenario
    When the Clinic User opens the details of "Jean Coleman"
    Then the Owner Details view shows:
      | name      | Jean Coleman    |
      | address   | 105 N. Lake St. |
      | city      | Monona          |
      | telephone | 6085552654      |
    And the pets listed are exactly:
      | name     | birth date | type |
      | Max      | 1995-09-04 | cat  |
      | Samantha | 1995-09-04 | cat  |
    And the actions "Edit Owner", "Add New Pet" are offered
    And for each pet the actions "Edit Pet", "Add Visit" are offered
    And no data has changed

  Scenario: A pet without visits
    Given the owner "George Franklin", "110 W. Liberty St.", "Madison", "6085551023" is on record
    And "George Franklin" owns exactly these pets:
      | name | birth date | type |
      | Leo  | 2000-09-07 | cat  |
    When the Clinic User opens the details of "George Franklin"
    Then the pet "Leo" is shown with "(no visits yet)" in place of its visits

  Scenario Outline: The action "<action>" leads to <use case>
    Given the Clinic User is on the details of "Jean Coleman"
    When the Clinic User chooses "<action>"
    Then the view of <use case> is shown

    Examples:
      | action      | use case |
      | Edit Owner  | UC-006   |
      | Add New Pet | UC-007   |

  Scenario Outline: The action "<action>" of a pet leads to <use case>
    Given the Clinic User is on the details of "Jean Coleman"
    When the Clinic User chooses "<action>" next to the pet "Max"
    Then the view of <use case> is shown

    Examples:
      | action    | use case |
      | Edit Pet  | UC-008   |
      | Add Visit | UC-009   |

  Scenario: A1: Owner Not Found
    When the Clinic User opens the details of an owner that does not exist
    Then the application error view shows the message "Owner not found"
    And no data has changed

  Rule: BR-001: Visit Ordering

    A pet's visits are listed chronologically, by ascending visit date; visits on the same date appear in the order
    in which they were booked (NFR-003).

    Scenario: Visits by date, then in the order of booking
      Given these visits are booked for the pet "Max" of "Jean Coleman" in this order:
        | date       | description   |
        | 2012-01-10 | booked first  |
        | 2012-01-10 | booked second |
        | 2010-05-01 | ear infection |
      When the Clinic User opens the details of "Jean Coleman"
      Then the visits listed for the pet "Max" are exactly:
        | date       | description   |
        | 2009-06-04 | neutered      |
        | 2010-05-01 | ear infection |
        | 2011-03-04 | rabies shot   |
        | 2012-01-10 | booked first  |
        | 2012-01-10 | booked second |

  Rule: BR-002: Pet Ordering

    An owner's pets are listed alphabetically by name (NFR-003).

    Scenario: A later pet is listed in front
      Given "Jean Coleman" also owns the pet "Bella", a dog born on 2020-01-01
      When the Clinic User opens the details of "Jean Coleman"
      Then the pets listed are exactly:
        | name     | birth date | type |
        | Bella    | 2020-01-01 | dog  |
        | Max      | 1995-09-04 | cat  |
        | Samantha | 1995-09-04 | cat  |
