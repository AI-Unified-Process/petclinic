@FR-004
Feature: Register owner
  A clinic user registers a new owner with contact details. From then on pets
  and visits can be recorded for this owner. The rules for the contact details
  are in the feature "Owner contact details".

  Background:
    Given the clinic user is on the Register Owner screen

  Scenario: A new owner is registered
    When the clinic user registers an owner with these details:
      | First Name | Last Name | Address            | City    | Telephone  |
      | George     | Franklin  | 110 W. Liberty St. | Madison | 6085551023 |
    Then "George Franklin" is registered with exactly these details
    And "George Franklin" has no pets

  # Assumption (PetClinic): after the registration the new owner's record is shown, so that a pet can be added at once.
  @assumption @C-009
  Scenario: The registration leads to the new record
    When the clinic user registers the owner "George Franklin" with valid details
    Then the record of "George Franklin" is shown

  # Assumption (PetClinic): two owners may have the same name, and even the same details. The application does not warn.
  @assumption @C-009
  Scenario: A second owner with the same name is accepted
    Given an owner "Betty Davis" is already registered
    When the clinic user registers the owner "Betty Davis" with valid details
    Then two owners with the name "Betty Davis" are registered

  # Assumption (PetClinic): the heading is "Owner", the fields are as listed below, and the button is "Add Owner".
  @assumption @C-009
  Scenario: Layout of the screen
    Then the heading "Owner" is shown
    And these fields are shown in this order and are empty:
      | First Name |
      | Last Name  |
      | Address    |
      | City       |
      | Telephone  |
    And the action "Add Owner" is offered
