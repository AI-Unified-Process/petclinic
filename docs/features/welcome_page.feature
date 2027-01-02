@FR-001
Feature: Welcome page
  A visitor who opens the application sees at once that this is the PetClinic.
  The welcome page is the starting point and contains no customer data.

  Scenario: The application opens with the welcome page
    When a visitor opens the application without naming a screen
    Then the welcome page is shown
    And it shows the identity of the clinic

  # Assumption (PetClinic): the clinic is called "PetClinic", the heading is "Welcome", and a picture of pets is shown.
  @assumption @C-009
  Scenario: The identity of the clinic is its name and a picture of pets
    When a visitor opens the welcome page
    Then the clinic name "PetClinic" is shown
    And the heading "Welcome" is shown
    And a picture of pets is shown
