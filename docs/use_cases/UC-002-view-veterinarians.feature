@UC-002 @status:Done @FR-003 @NFR-001 @NFR-002 @NFR-003 @C-010 @C-011
Feature: UC-002 View Veterinarians

  Primary Actor: Visitor, Clinic User
  Goal: Browse the list of veterinarians employed at the clinic along with their specialties.
  Trigger: A Visitor or Clinic User wants to know which veterinarians work at the clinic and what they treat.

  Background:
    Given these veterinarians are on record:
      | first name | last name | specialties        |
      | James      | Carter    |                    |
      | Linda      | Douglas   | dentistry, surgery |
      | Sharon     | Jenkins   |                    |
      | Helen      | Leary     | radiology          |
      | Rafael     | Ortega    | surgery            |
      | Henry      | Stevens   | radiology          |

  Scenario: Main success scenario
    Given the Visitor is on the welcome page
    When the Visitor follows the navigation link "Veterinarians"
    Then the veterinarians list shows exactly:
      | First Name | Last Name | Specialties        |
      | James      | Carter    | none               |
      | Linda      | Douglas   | dentistry, surgery |
      | Sharon     | Jenkins   | none               |
      | Helen      | Leary     | radiology          |
      | Rafael     | Ortega    | surgery            |
      | Henry      | Stevens   | radiology          |
    And no data has changed

  Scenario: A1: No Veterinarians Registered
    Given no veterinarian is on record
    When the Visitor opens the veterinarians list
    Then the veterinarians list shows exactly:
      | First Name | Last Name | Specialties |

  Scenario: A2: Veterinarians Cannot Be Retrieved
    An empty or incomplete list is never presented as the clinic's veterinarians. See UC-010 A2.

    Given the veterinarians cannot be read from the database
    When the Visitor opens the veterinarians list
    Then the application error view shows the message "An unexpected error occurred. Please try again later."
    And no list is shown

  @C-011
  Scenario: The list offers no way to maintain veterinarians
    When the Visitor opens the veterinarians list
    Then the view offers no action and no input field

  Rule: BR-001: Lazy Loading

    The veterinarians grid fetches its rows from the backend as the user scrolls, with no page controls and no
    fixed page size, and the rows fetched per scroll step do not grow with the number of vets (NFR-001, NFR-002).

    Scenario Outline: A scroll step costs the same for <more> more veterinarians
      Given <more> more veterinarians are on record
      When the Visitor opens the veterinarians list
      Then the list loads its rows from the backend while the user scrolls
      And one scroll step of 50 rows fetches 50 rows
      And scrolling to the end shows <total> rows

      Examples:
        | more | total |
        | 100  | 106   |
        | 200  | 206   |

  Rule: BR-002: Specialty Ordering

    A vet's specialties are listed alphabetically by name (NFR-003).

    Scenario: Specialties are recorded in another order than they are shown
      Given the veterinarian "Ada" "Aebi" with the specialties "surgery, dentistry, radiology" is on record
      When the Visitor opens the veterinarians list
      Then row 1 of the list shows "Ada", "Aebi", "dentistry, radiology, surgery"

  Rule: BR-003: Anonymous Access

    UC-001 BR-001 applies to the Veterinarians view as well (C-010).

    Scenario: The veterinarians are visible without a login
      Given nobody is logged in
      When the Visitor opens the veterinarians list
      Then scrolling to the end shows 6 rows

  Rule: BR-004: Veterinarian Ordering

    The veterinarians grid is sorted by last name, and vets with the same last name by first name, so the order
    stays the same while the user scrolls (NFR-003).

    Scenario: Vets with the same last name are sorted by first name
      Given the veterinarian "Zoe" "Carter" with the specialties "" is on record
      And the veterinarian "Adam" "Carter" with the specialties "" is on record
      When the Visitor opens the veterinarians list
      Then row 1 of the list shows "Adam", "Carter", "none"
      And row 2 of the list shows "James", "Carter", "none"
      And row 3 of the list shows "Zoe", "Carter", "none"
      And row 4 of the list shows "Linda", "Douglas", "dentistry, surgery"
