@TC-006 @status:Automated @priority:Low @BP-001 @walks:UC-001 @walks:UC-002
Feature: TC-006 Veterinarian Specialties Found

  Goal: A visitor arrives on the welcome page and finds out which veterinarian holds which specialty, without
  any customer data being involved.
  Path through BP-001 View Veterinarians: Visitor looks for a veterinarian -> UC-001 View Welcome Page -> UC-002
  View Veterinarians -> Specialties known

  Scenario: Veterinarian Specialties Found
    Given the clinic's reference data is on record
    # UC-001
    When the Visitor opens the address "/"
    Then the navigation offers "Home", "Find Owners", "Veterinarians", "Error"
    # UC-002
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
