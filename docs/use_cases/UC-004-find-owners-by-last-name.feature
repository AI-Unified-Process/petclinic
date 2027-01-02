@UC-004 @status:Done @FR-007 @FR-008 @FR-009 @FR-010 @NFR-001 @NFR-002 @NFR-003
Feature: UC-004 Find Owners by Last Name

  Primary Actor: Clinic User
  Goal: Locate one or more owners by their last name so their details can be reviewed or edited.
  Trigger: A customer calls or comes to the clinic, and the Clinic User needs to find the customer's record from
  their last name.

  Background:
    Given exactly these owners are on record:
      | first name | last name | address               | city        | telephone  | pets          |
      | George     | Franklin  | 110 W. Liberty St.    | Madison     | 6085551023 | Leo           |
      | Betty      | Davis     | 638 Cardinal Ave.     | Sun Prairie | 6085551749 | Basil         |
      | Eduardo    | Rodriquez | 2693 Commerce St.     | McFarland   | 6085558763 | Jewel, Rosy   |
      | Harold     | Davis     | 563 Friendly St.      | Windsor     | 6085553198 | Iggy          |
      | Peter      | McTavish  | 2387 S. Fair Way      | Madison     | 6085552765 | George        |
      | Jean       | Coleman   | 105 N. Lake St.       | Monona      | 6085552654 | Max, Samantha |
      | Jeff       | Black     | 1450 Oak Blvd.        | Monona      | 6085555387 | Lucky         |
      | Maria      | Escobito  | 345 Maple St.         | Madison     | 6085557683 | Mulligan      |
      | David      | Schroeder | 2749 Blackhawk Trail  | Madison     | 6085559435 | Freddy        |
      | Carlos     | Estaban   | 2335 Independence La. | Waunakee    | 6085555487 | Lucky, Sly    |

  Scenario: Main success scenario
    Given the Clinic User is on the welcome page
    When the Clinic User follows the navigation link "Find Owners"
    Then the form has exactly the fields "Last name"
    When the Clinic User searches for "Dav"
    Then the owners list shows exactly:
      | Name         | Address           | City        | Telephone  | Pets  |
      | Betty Davis  | 638 Cardinal Ave. | Sun Prairie | 6085551749 | Basil |
      | Harold Davis | 563 Friendly St.  | Windsor     | 6085553198 | Iggy  |
    When the Clinic User selects "Harold Davis" in the list
    Then the Owner Details view shows:
      | name | Harold Davis |
    And no data has changed

  Scenario: A2: Exactly One Match
    When the Clinic User searches for "Fra"
    Then the Owner Details view shows:
      | name | George Franklin |

  Scenario: A3: No Match
    When the Clinic User searches for "Nonexistent"
    Then the field "Last name" shows the error "not found"
    And the form shows:
      | Last name | Nonexistent |
    And no list is shown
    When the Clinic User enters:
      | Last name | Dav |
    And the Clinic User submits the form
    Then the field "Last name" shows no error
    And scrolling to the end shows 2 rows

  Rule: BR-001: Prefix Match

    Searches use a case-insensitive "starts with" match on last name, so "dav", "Dav", and "DAV" find the same
    owners; full-string matches are not required. The search matches the last name only, never the first name.
    Leading and trailing spaces in the search term are ignored, so "  Dav" finds the same owners as "Dav". This
    deviates from the original Spring PetClinic, whose match is case-sensitive on PostgreSQL, because a caller's
    spelling of their name says nothing about its capitalisation (FR-007).

    Decided on 2026-10-30 by the Head of Front Desk (OQ-004): the search stays on the last name; a search over
    first and last name is a separate requirement for the next release.

    Scenario Outline: "<term>" finds both Davises
      When the Clinic User searches for "<term>"
      Then the owners "Betty Davis, Harold Davis" are listed

      Examples:
        | term    |
        | dav     |
        | Dav     |
        | DAV     |
        | dAv     |
        | Davis   |
        | "  Dav" |
        | "Dav  " |

    Scenario Outline: A3: No Match - "<term>" is <reason>
      When the Clinic User searches for "<term>"
      Then the field "Last name" shows the error "not found"

      Examples:
        | term  | reason                       |
        | avis  | inside a name, not its start |
        | Betty | a first name                 |
        | Dav%  | not a wildcard               |
        | D_vis | not a wildcard               |

  Rule: BR-002: Lazy Loading

    The Owners List fetches its rows from the backend as the user scrolls, with no page controls and no fixed page
    size, and the rows fetched per scroll step do not grow with the number of owners (NFR-001, NFR-002).

    Scenario: A4: Scroll Through Results
      When the Clinic User searches for ""
      Then the list loads its rows from the backend while the user scrolls
      And one scroll step of 3 rows fetches 3 rows
      And scrolling to the end shows 10 rows

  Rule: BR-003: Empty Search Returns All

    An empty last-name field, or one that holds only spaces, matches every owner rather than raising a validation
    error; the number of owners found then decides the outcome as for any other search - the Owners List for more
    than one, the Owner Details view for exactly one, and "not found" when no owner is recorded (FR-009).

    Scenario Outline: A1: Empty Last-Name Search - "<term>" lists every owner
      When the Clinic User searches for "<term>"
      Then the field "Last name" shows no error
      And scrolling to the end shows 10 rows

      Examples:
        | term  |
        |       |
        | "   " |

    Scenario: A1: Empty Last-Name Search - only one owner is on record
      Given "George Franklin" is the only owner on record
      When the Clinic User searches for ""
      Then the Owner Details view shows:
        | name | George Franklin |

    Scenario: A1: Empty Last-Name Search - no owner is on record
      Given no owner is on record
      When the Clinic User searches for ""
      Then the field "Last name" shows the error "not found"
      And no list is shown

  Rule: BR-004: Owners List Order

    The Owners List is sorted by last name, and owners with the same last name by first name, so the order stays
    the same while the user scrolls. Each owner's pets appear in the order of UC-005 BR-002 (NFR-003).

    Scenario: Owners by last name, then first name; pets by name
      When the Clinic User searches for ""
      Then the owners list shows exactly:
        | Name              | Address               | City        | Telephone  | Pets         |
        | Jeff Black        | 1450 Oak Blvd.        | Monona      | 6085555387 | Lucky        |
        | Jean Coleman      | 105 N. Lake St.       | Monona      | 6085552654 | Max Samantha |
        | Betty Davis       | 638 Cardinal Ave.     | Sun Prairie | 6085551749 | Basil        |
        | Harold Davis      | 563 Friendly St.      | Windsor     | 6085553198 | Iggy         |
        | Maria Escobito    | 345 Maple St.         | Madison     | 6085557683 | Mulligan     |
        | Carlos Estaban    | 2335 Independence La. | Waunakee    | 6085555487 | Lucky Sly    |
        | George Franklin   | 110 W. Liberty St.    | Madison     | 6085551023 | Leo          |
        | Peter McTavish    | 2387 S. Fair Way      | Madison     | 6085552765 | George       |
        | Eduardo Rodriquez | 2693 Commerce St.     | McFarland   | 6085558763 | Jewel Rosy   |
        | David Schroeder   | 2749 Blackhawk Trail  | Madison     | 6085559435 | Freddy       |
