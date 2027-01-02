@FR-017
Feature: Update pet
  A clinic user repairs mistakes that were made when a pet was recorded. The
  rules for the details are in the feature "Pet details".

  Background:
    Given owner "Carlos Estaban" is registered with these pets:
      | Name  | Birth Date | Type |
      | Lucky | 2010-06-24 | dog  |
      | Sly   | 2012-06-08 | cat  |
    And "Lucky" has the visit "rabies shot" on "2013-01-02"
    And the clinic treats the pet types "bird, cat, dog, hamster, lizard, snake"
    And the clinic user is on the Edit Pet screen of "Lucky"

  Scenario: The form starts with the current details
    Then the form contains:
      | Name  | Birth Date | Type |
      | Lucky | 2010-06-24 | dog  |

  Scenario Outline: Each detail can be corrected
    When the clinic user changes the <field> to "<new value>" and saves
    Then the <field> of this pet is "<new value>"
    And all other details of this pet are unchanged
    And this pet still belongs to "Carlos Estaban"
    And this pet still has the visit "rabies shot" on "2013-01-02"

    Examples:
      | field      | new value  |
      | Name       | Lucy       |
      | Birth Date | 2010-07-24 |
      | Type       | cat        |

  # Assumption (PetClinic): after saving, the owner's record with the corrected pet is shown.
  @assumption @FR-012 @C-009
  Scenario: Saving leads back to the owner's record
    When the clinic user changes the Name to "Lucy" and saves
    Then the record of "Carlos Estaban" is shown
    And the record shows the pet "Lucy"

  # Assumption (PetClinic): the heading is "Pet", the owner's name is shown but cannot be changed, and the button is "Update Pet".
  @assumption @C-009
  Scenario: Layout of the screen
    Then the heading "Pet" is shown
    And the owner "Carlos Estaban" is shown for reading only
    And the fields "Name, Birth Date, Type" are shown in this order
    And the action "Update Pet" is offered
