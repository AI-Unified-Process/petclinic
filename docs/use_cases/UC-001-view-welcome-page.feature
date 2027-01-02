@UC-001 @status:Done @FR-001 @FR-002 @C-010
Feature: UC-001 View Welcome Page

  Primary Actor: Visitor, Clinic User
  Goal: Display the application's home page so the user can orient themselves and navigate to the main
  functional areas.
  Trigger: A Visitor or Clinic User wants to find out what the clinic's application offers and where to start.

  There are no alternative flows: the welcome page shows static content without data access, so nothing can fail.

  Scenario: Main success scenario
    When the Visitor opens the address "/"
    Then the welcome page is shown with the clinic logo and a decorative image
    And the navigation offers "Home", "Find Owners", "Veterinarians", "Error"
    And no data has changed

  Rule: BR-001: Anonymous Access

    The welcome page is reachable without authentication; there are no accounts and no login (C-010).

    Scenario: The welcome page is reachable without a login
      Given nobody is logged in
      When the Visitor opens the address "/"
      Then the welcome page is shown with the clinic logo and a decorative image
