@UC-003 @status:Done @FR-004 @FR-005 @FR-006 @FR-022 @FR-023
Feature: UC-003 Register New Owner

  Primary Actor: Clinic User
  Goal: Add a new pet owner to the clinic so that their pets and visits can subsequently be tracked.
  Trigger: A new customer comes to the clinic and the Clinic User wants to record them as an owner.

  Background:
    Given the Clinic User is on the Find Owners view
    And the Clinic User chooses "Add Owner"

  Scenario: Main success scenario
    Then the form shows:
      | First Name |  |
      | Last Name  |  |
      | Address    |  |
      | City       |  |
      | Telephone  |  |
    When the Clinic User enters:
      | First Name | Jane       |
      | Last Name  | Whitfield  |
      | Address    | 123 Oak St |
      | City       | Madison    |
      | Telephone  | 5551234567 |
    And the Clinic User submits the form
    Then the Owner Details view shows:
      | name      | Jane Whitfield |
      | address   | 123 Oak St     |
      | city      | Madison        |
      | telephone | 5551234567     |
    And the notification "New Owner Created" is shown
    And exactly 1 owner was added

  Scenario: A1: Validation Errors - correct the input and continue
    When the Clinic User enters:
      | First Name | Jane       |
      | Last Name  | Whitfield  |
      | Address    | 123 Oak St |
      | City       | Madison    |
      | Telephone  | 555        |
    And the Clinic User submits the form
    Then the field "Telephone" is rejected
    And the notification "There was an error in creating the owner." is shown
    And no data has changed
    When the Clinic User enters:
      | Telephone | 5551234567 |
    And the Clinic User submits the form
    Then the Owner Details view shows:
      | name      | Jane Whitfield |
      | telephone | 5551234567     |

  Scenario: A2: Registration Cancelled
    When the Clinic User enters:
      | First Name | Jane       |
      | Last Name  | Whitfield  |
      | Address    | 123 Oak St |
      | City       | Madison    |
      | Telephone  | 5551234567 |
    And the Clinic User cancels
    Then the Find Owners view is shown
    And no data has changed

  Rule: BR-001: Mandatory Fields

    First name, last name, address, city, and telephone are required; none of them may be blank - a value of only
    spaces counts as blank - because the clinic must be able to reach an owner about their animal (FR-005).

    Scenario Outline: A1: Validation Errors - <field> is <value>
      When the Clinic User enters a valid owner
      And the Clinic User enters:
        | <field> | <value> |
      And the Clinic User submits the form
      Then only the field "<field>" is rejected
      And no data has changed

      Examples:
        | field      | value |
        | First Name |       |
        | First Name | "   " |
        | Last Name  |       |
        | Last Name  | "   " |
        | Address    |       |
        | Address    | "   " |
        | City       |       |
        | City       | "   " |
        | Telephone  |       |
        | Telephone  | "   " |

  Rule: BR-002: Telephone Format

    An owner's telephone number is exactly 10 digits, with no country code, leading "+", spaces, or separators. A
    number from abroad that does not fit this format is rejected like any other invalid telephone (FR-006).

    Decided on 2026-11-14 by S. Martinelli (OQ-002): keep exactly 10 digits, as in the original Spring PetClinic.
    Rejected alternatives: E.164 with a leading + and 7 to 15 digits; no format check at all.

    Scenario Outline: A1: Validation Errors - telephone "<telephone>"
      When the Clinic User enters a valid owner
      And the Clinic User enters:
        | Telephone | <telephone> |
      And the Clinic User submits the form
      Then only the field "Telephone" is rejected
      And no data has changed

      Examples:
        | telephone     | reason            |
        | 608555102     | 9 digits          |
        | 60855510234   | 11 digits         |
        | +6085551023   | leading plus      |
        | 608 555 10    | spaces            |
        | 608-555-10    | separators        |
        | 608555102x    | a letter          |
        | +41791234567  | number from abroad |

  Rule: BR-003: System-Assigned Identifier

    An owner's identifier is assigned by the system when the owner is recorded; the Clinic User can neither enter
    nor change it.

    Scenario: The form has no field for an identifier
      Then the form has exactly the fields "First Name", "Last Name", "Address", "City", "Telephone"
      When the Clinic User enters a valid owner
      And the Clinic User submits the form
      Then the new owner has an identifier no other owner has

  Rule: BR-004: Maximum Field Lengths

    First name and last name hold at most 30 characters, address at most 255, and city at most 80. Longer input is
    rejected on the offending field like any other validation error, never with the application error view (FR-023).

    Scenario Outline: A1: Validation Errors - <field> longer than <max> characters
      When the Clinic User enters a valid owner
      And the Clinic User enters <max> + 1 characters into "<field>"
      And the Clinic User submits the form
      Then only the field "<field>" is rejected
      And no data has changed

      Examples:
        | field      | max |
        | First Name | 30  |
        | Last Name  | 30  |
        | Address    | 255 |
        | City       | 80  |

    Scenario Outline: <field> of exactly <max> characters is recorded
      When the Clinic User enters a valid owner
      And the Clinic User enters <max> + 0 characters into "<field>"
      And the Clinic User submits the form
      Then exactly 1 owner was added

      Examples:
        | field      | max |
        | First Name | 30  |
        | Last Name  | 30  |
        | Address    | 255 |
        | City       | 80  |

  Rule: BR-005: Entries Preserved on Rejection

    When input is rejected, the error is reported on the offending field and every value the Clinic User entered
    stays in the form, so only the rejected field has to be corrected (FR-023).

    Scenario: A1: Validation Errors - the other entries stay
      When the Clinic User enters:
        | First Name | Jane       |
        | Last Name  | Whitfield  |
        | Address    | "   "      |
        | City       | Madison    |
        | Telephone  | 555        |
      And the Clinic User submits the form
      Then the field "Address" is rejected
      And the field "Telephone" is rejected
      And the form shows:
        | First Name | Jane       |
        | Last Name  | Whitfield  |
        | Address    | "   "      |
        | City       | Madison    |
        | Telephone  | 555        |

  Rule: BR-006: Surrounding Spaces Removed

    Leading and trailing spaces are removed from first name, last name, address, city, and telephone before they
    are validated and recorded, so " Smith " is recorded as "Smith" and a value of only spaces is blank (BR-001).
    Recorded names therefore match a search the way UC-004 BR-001 trims the search term (FR-005).

    Scenario: Surrounding spaces are not recorded
      When the Clinic User enters:
        | First Name | "  Jane "       |
        | Last Name  | " Smith "       |
        | Address    | " 123 Oak St  " |
        | City       | " Madison "     |
        | Telephone  | " 5551234567 "  |
      And the Clinic User submits the form
      Then the recorded owner "Jane" "Smith" is exactly:
        | address   | 123 Oak St |
        | city      | Madison    |
        | telephone | 5551234567 |
