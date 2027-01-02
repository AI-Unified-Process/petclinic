Feature: Access and scope
  The application runs on the trusted network of the clinic. Visitor and clinic
  user are roles in the work, not accounts. Anyone who reaches the application
  can use every screen. This feature also protects the limits of the scope.

  @C-010
  Scenario Outline: Every screen is open without a login
    Given owner "George Franklin" is registered with the pet "Leo"
    When a person who has not identified themselves opens the <screen> screen
    Then the <screen> screen is shown without a question for a user name or a password

    Examples:
      | screen         |
      | Welcome        |
      | Veterinarians  |
      | Find Owners    |
      | Register Owner |
      | Owner Record   |
      | Edit Owner     |
      | Add Pet        |
      | Edit Pet       |
      | Book Visit     |

  @FR-011
  Scenario: Owners, pets, and visits cannot be removed
    Given owner "George Franklin" is registered with the pet "Leo" and a visit of "Leo"
    When the clinic user opens the record of "George Franklin"
    Then there is no action to remove the owner, the pet, or the visit

  # Assumption (PetClinic): a recorded visit cannot be changed. No requirement asks for it and the sample does not offer it.
  @assumption @FR-011 @FR-018 @C-009
  Scenario: A recorded visit cannot be changed
    Given owner "George Franklin" is registered with the pet "Leo" and a visit of "Leo"
    When the clinic user opens the record of "George Franklin"
    Then there is no action to change the visit

  @C-011
  Scenario: There are no screens to maintain reference data
    When a visitor looks at the navigation menu
    Then no entry leads to a screen that maintains veterinarians, specialties, or pet types
