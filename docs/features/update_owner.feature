@FR-013
Feature: Update owner
  A clinic user corrects the contact details when an owner moves or changes the
  number. The rules for the contact details are in the feature "Owner contact
  details".

  Background:
    Given owner "George Franklin" is registered with these contact details:
      | Address            | City    | Telephone  |
      | 110 W. Liberty St. | Madison | 6085551023 |
    And "George Franklin" has the pet "Leo"
    And the clinic user is on the Edit Owner screen of "George Franklin"

  Scenario: The form starts with the current details
    Then the form contains:
      | First Name | Last Name | Address            | City    | Telephone  |
      | George     | Franklin  | 110 W. Liberty St. | Madison | 6085551023 |

  Scenario Outline: Each contact detail can be corrected
    When the clinic user changes the <field> to "<new value>" and saves
    Then the <field> of this owner is "<new value>"
    And all other details of this owner are unchanged
    And this owner still has the pet "Leo"

    Examples:
      | field      | new value         |
      | First Name | Georgina          |
      | Last Name  | Franklyn          |
      | Address    | 638 Cardinal Ave. |
      | City       | Sun Prairie       |
      | Telephone  | 6085551749        |

  # Assumption (PetClinic): after saving, the owner's record with the new details is shown.
  @assumption @FR-012 @C-009
  Scenario: Saving leads back to the record
    When the clinic user changes the City to "Monona" and saves
    Then the record of "George Franklin" is shown
    And the record shows the city "Monona"

  # Assumption (PetClinic): when two users change the same owner at the same time, the last save wins without a warning.
  @assumption @C-009
  Scenario: Two users correct the same owner
    Given a second clinic user has opened the same form
    And the second clinic user has changed the City to "Monona" and saved
    When the first clinic user changes the City to "Windsor" and saves
    Then the City of this owner is "Windsor"

  # Assumption (PetClinic): the heading is "Owner", the fields are those of the registration, and the button is "Update Owner".
  @assumption @C-009
  Scenario: Layout of the screen
    Then the heading "Owner" is shown
    And the fields "First Name, Last Name, Address, City, Telephone" are shown in this order
    And the action "Update Owner" is offered
