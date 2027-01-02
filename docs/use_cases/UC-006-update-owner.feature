@UC-006 @status:Done @FR-013 @FR-005 @FR-006 @FR-022 @FR-023
Feature: UC-006 Update Owner

  Primary Actor: Clinic User
  Goal: Modify an existing owner's contact information.
  Trigger: An owner reports changed contact details, for example after moving or getting a new telephone number.
  Extends: UC-005

  Background:
    Given the owner "Harold Davis", "563 Friendly St.", "Windsor", "6085553198" is on record
    And the Clinic User is on the details of "Harold Davis"
    And the Clinic User chooses "Edit Owner"

  Scenario: Main success scenario
    Then the form shows:
      | First Name | Harold           |
      | Last Name  | Davis            |
      | Address    | 563 Friendly St. |
      | City       | Windsor          |
      | Telephone  | 6085553198       |
    When the Clinic User enters:
      | First Name | Harry       |
      | City       | Springfield |
    And the Clinic User submits the form
    Then the Owner Details view shows:
      | name      | Harry Davis      |
      | address   | 563 Friendly St. |
      | city      | Springfield      |
      | telephone | 6085553198       |
    And the notification "Owner Values Updated" is shown
    And exactly 0 owners were added

  Scenario: The values submitted last win
    If another Clinic User changed the same owner since the form was opened, the values submitted last replace
    theirs; no conflict is reported.

    Given another Clinic User changes "Harold Davis" to "Hal Davis", "1 Other Rd.", "Madison", "6085550000"
    When the Clinic User enters:
      | City | Springfield |
    And the Clinic User submits the form
    Then the notification "Owner Values Updated" is shown
    And the recorded owner "Harold" "Davis" is exactly:
      | address   | 563 Friendly St. |
      | city      | Springfield      |
      | telephone | 6085553198       |

  Scenario: A1: Validation Errors - correct the input and continue
    When the Clinic User enters:
      | Telephone | 555 |
    And the Clinic User submits the form
    Then the field "Telephone" is rejected
    And the notification "There was an error in updating the owner." is shown
    And no data has changed
    When the Clinic User enters:
      | Telephone | 6085550777 |
    And the Clinic User submits the form
    Then the Owner Details view shows:
      | telephone | 6085550777 |

  Scenario: A2: Edit Cancelled
    When the Clinic User enters:
      | City | Springfield |
    And the Clinic User cancels
    Then the Owner Details view shows:
      | city | Windsor |
    And no data has changed

  Scenario: A3: Owner Not Found
    For example when the edit form is opened from an outdated bookmark.

    When the Clinic User opens the edit form of an owner that does not exist
    Then the application error view shows the message "Owner not found"
    And no data has changed

  Rule: BR-001: Mandatory Fields

    UC-003 BR-001 applies on update as well: none of the contact fields may be cleared or left blank (FR-005).

    Scenario Outline: A1: Validation Errors - <field> is <value>
      When the Clinic User enters:
        | <field> | <value> |
      And the Clinic User submits the form
      Then only the field "<field>" is rejected
      And no data has changed

      Examples:
        | field      | value |
        | First Name |       |
        | Last Name  |       |
        | Address    |       |
        | City       |       |
        | Telephone  |       |
        | City       | "   " |

  Rule: BR-002: Telephone Format

    UC-003 BR-002 applies on update as well (FR-006).

    Scenario Outline: A1: Validation Errors - telephone "<telephone>"
      When the Clinic User enters:
        | Telephone | <telephone> |
      And the Clinic User submits the form
      Then only the field "Telephone" is rejected
      And no data has changed

      Examples:
        | telephone   |
        | 608555102   |
        | 60855510234 |
        | +6085551023 |

  Rule: BR-003: Maximum Field Lengths

    UC-003 BR-004 applies on update as well (FR-023).

    Scenario Outline: A1: Validation Errors - <field> longer than <max> characters
      When the Clinic User enters <max> + 1 characters into "<field>"
      And the Clinic User submits the form
      Then only the field "<field>" is rejected
      And no data has changed

      Examples:
        | field      | max |
        | First Name | 30  |
        | Last Name  | 30  |
        | Address    | 255 |
        | City       | 80  |

  Rule: BR-004: Entries Preserved on Rejection

    UC-003 BR-005 applies on update as well (FR-023).

    Scenario: A1: Validation Errors - the other entries stay
      When the Clinic User enters:
        | First Name | Harry       |
        | City       | Springfield |
        | Telephone  | 555         |
      And the Clinic User submits the form
      Then only the field "Telephone" is rejected
      And the form shows:
        | First Name | Harry            |
        | Last Name  | Davis            |
        | Address    | 563 Friendly St. |
        | City       | Springfield      |
        | Telephone  | 555              |

  Rule: BR-005: Surrounding Spaces Removed

    UC-003 BR-006 applies on update as well (FR-005).

    Scenario: Surrounding spaces are not recorded
      When the Clinic User enters:
        | Last Name | " Davison " |
        | City      | "  Verona " |
      And the Clinic User submits the form
      Then the recorded owner "Harold" "Davison" is exactly:
        | address   | 563 Friendly St. |
        | city      | Verona           |
        | telephone | 6085553198       |
