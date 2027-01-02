@FR-003
Feature: Veterinarian directory
  Anyone can find out which veterinarian of the clinic holds which specialty
  without asking a member of staff. The directory is for reading only. The
  practice loads veterinarians and specialties directly into the database.

  Background:
    Given the clinic has only these veterinarians:
      | First Name | Last Name | Specialties        |
      | Sharon     | Jenkins   |                    |
      | Linda      | Douglas   | surgery, dentistry |
      | James      | Carter    |                    |
      | Rafael     | Douglas   | surgery            |
      | Helen      | Leary     | radiology          |

  Scenario: The directory shows every veterinarian with the specialties held
    When a visitor opens the vet directory
    Then the directory contains the veterinarian "Helen Leary" with the specialty "radiology"
    And the directory contains the veterinarian "Rafael Douglas" with the specialty "surgery"
    And the directory contains 5 veterinarians

  @NFR-003
  Scenario: Veterinarians are sorted by last name, then first name
    When a visitor opens the vet directory
    Then the veterinarians are listed in this order:
      | James Carter   |
      | Linda Douglas  |
      | Rafael Douglas |
      | Sharon Jenkins |
      | Helen Leary    |

  @NFR-003
  Scenario: The specialties of a veterinarian are sorted alphabetically
    When a visitor opens the vet directory
    Then the specialties of "Linda Douglas" are listed in this order:
      | dentistry |
      | surgery   |

  # Assumption (PetClinic): a veterinarian without a specialty is listed with the word "none".
  @assumption @C-009
  Scenario: A veterinarian without a specialty is listed too
    When a visitor opens the vet directory
    Then the specialties of "James Carter" are shown as "none"

  # Assumption (PetClinic): the heading is "Veterinarians" and the columns are "Name" (first name, then last name) and "Specialties".
  # Assumption (own decision): several specialties are separated by a comma and a space.
  @assumption @C-009
  Scenario: Layout of the directory
    When a visitor opens the vet directory
    Then the heading "Veterinarians" is shown
    And the directory has the columns "Name" and "Specialties"
    And the row of "Linda Douglas" reads:
      | Name          | Specialties        |
      | Linda Douglas | dentistry, surgery |

  @C-011
  Scenario: The directory cannot be changed in the application
    When a visitor opens the vet directory
    Then there is no action to add, change, or remove a veterinarian or a specialty
