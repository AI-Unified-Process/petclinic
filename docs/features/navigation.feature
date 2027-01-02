@FR-002
Feature: Main navigation
  The same navigation menu is present on every screen. It sits in a drawer of
  the application frame, next to a header. From any screen it takes one step to
  reach the home page, the owner search, and the vet directory.

  Scenario Outline: Every screen offers the navigation menu
    Given owner "George Franklin" is registered with the pet "Leo"
    When a visitor is on the <screen> screen
    Then the navigation menu leads to the welcome page, the owner search, and the vet directory

    Examples:
      | screen         |
      | Welcome        |
      | Find Owners    |
      | Owners         |
      | Veterinarians  |
      | Owner Record   |
      | Register Owner |
      | Edit Owner     |
      | Add Pet        |
      | Edit Pet       |
      | Book Visit     |
      | Error          |

  # Assumption (PetClinic): the menu entries are labelled "Home", "Find Owners", "Veterinarians", and "Error", in this order.
  # Assumption (PetClinic): the failure demonstration (FR-025) has its own menu entry "Error".
  @assumption @FR-025 @C-009
  Scenario Outline: A menu entry opens its screen
    Given a visitor is on the Welcome screen
    When the visitor chooses "<entry>" in the navigation menu
    Then the <screen> screen is shown

    Examples: Menu entries in the order of the menu
      | entry         | screen        |
      | Home          | Welcome       |
      | Find Owners   | Find Owners   |
      | Veterinarians | Veterinarians |
      | Error         | Error         |

  # Assumption (PetClinic): each screen has an address of its own that can be opened directly. The addresses follow the sample, but the vet directory is "/vets" and not "/vets.html".
  @assumption @C-009
  Scenario Outline: Each screen can be opened directly by its address
    Given owner "George Franklin" is registered with the pet "Leo"
    When a visitor opens the address "<address>" with the numbers of that owner and that pet
    Then the <screen> screen is shown

    Examples:
      | address                               | screen         |
      | /                                     | Welcome        |
      | /vets                                 | Veterinarians  |
      | /owners/find                          | Find Owners    |
      | /owners/new                           | Register Owner |
      | /owners/{owner}                       | Owner Record   |
      | /owners/{owner}/edit                  | Edit Owner     |
      | /owners/{owner}/pets/new              | Add Pet        |
      | /owners/{owner}/pets/{pet}/edit       | Edit Pet       |
      | /owners/{owner}/pets/{pet}/visits/new | Book Visit     |
      | /oups                                 | Error          |

  # Assumption (PetClinic): the list of search results has the address "/owners" with the search term in the query parameter "lastName", so that a list can be reloaded.
  @assumption @FR-007 @C-009
  Scenario: A list of search results can be opened directly by its address
    Given the only registered owners are:
      | First Name | Last Name |
      | Betty      | Davis     |
      | Harold     | Davis     |
      | George     | Franklin  |
    When a visitor opens the address "/owners?lastName=Davis"
    Then the Owners screen lists exactly "Betty Davis, Harold Davis"
