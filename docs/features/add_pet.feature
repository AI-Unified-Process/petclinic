@FR-014
Feature: Add pet
  A clinic user records an animal under its owner, so that visits can be logged
  against the right animal. The rules for the details are in the feature "Pet
  details".

  Background:
    Given owner "George Franklin" is registered with the pet "Leo"
    And the clinic treats the pet types "bird, cat, dog, hamster, lizard, snake"
    And the clinic user is on the Add Pet screen of "George Franklin"

  Scenario: A pet is added to its owner
    When the clinic user adds a pet with these details:
      | Name  | Birth Date | Type    |
      | Basil | 2012-08-06 | hamster |
    Then "George Franklin" has the pet "Basil" with exactly these details
    And "George Franklin" still has the pet "Leo"
    And "Basil" has no visits

  # Assumption (PetClinic): after saving, the owner's record with the new pet is shown.
  @assumption @FR-012 @C-009
  Scenario: Saving leads back to the owner's record
    When the clinic user adds the pet "Basil" with valid details
    Then the record of "George Franklin" is shown
    And the record shows the pet "Basil"

  # Assumption (PetClinic): the heading is "New Pet", the owner's name is shown but cannot be changed, and the button is "Add Pet".
  # Assumption (own decision): no pet type is selected at the start, so that nobody saves a wrong type by accident.
  @assumption @C-009
  Scenario: Layout of the screen
    Then the heading "New Pet" is shown
    And the owner "George Franklin" is shown for reading only
    And these fields are shown in this order and are empty:
      | Name       |
      | Birth Date |
      | Type       |
    And the action "Add Pet" is offered
