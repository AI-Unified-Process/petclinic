@UC-010 @status:Done @FR-024 @FR-025 @FR-002 @NFR-004 @NFR-005 @C-010
Feature: UC-010 View Application Error

  Primary Actor: Visitor, Clinic User
  Goal: See a friendly error page with a way back whenever a failure occurs during navigation, so users are never
  shown a raw technical error or stranded on a blank page. The "Error" drawer link demonstrates this page on
  demand, mirroring the Spring PetClinic /oups demonstration page.
  Trigger: A Visitor or Clinic User opens the error demonstration, or a failure occurs while the system prepares a
  view the user requested.

  Scenario: Main success scenario
    Given the Visitor is on the welcome page
    When the Visitor follows the navigation link "Error"
    Then the application error view is shown with the heading "Something happened..."
    When the Visitor follows the link "Back to Home"
    Then the welcome page is shown with the clinic logo and a decorative image
    And no data has changed

  Scenario Outline: A1: Resource Not Found - <address>
    The pages that can run into this flow: UC-005 A1, UC-006 A3, UC-007 A5, UC-008 A5 and A6, UC-009 A2 and A3,
    and any address that matches no view.

    When the Visitor opens the address "<address>"
    Then the application error view is shown with the heading "Something happened..."
    And the application error view shows the message "<message>"
    And no data has changed

    Examples:
      | address             | message         |
      | owners/99999        | Owner not found |
      | owners/99999/edit   | Owner not found |
      | no-such-page        | Page not found  |

  Scenario Outline: A2: Unexpected Error - the <data> cannot be read
    Given the <data> cannot be read from the database
    When the Visitor opens the address "<address>"
    Then the application error view is shown with the heading "Something happened..."
    And the application error view shows the message "An unexpected error occurred. Please try again later."

    Examples:
      | data          | address  |
      | owners        | owners/6 |
      | veterinarians | vets     |

  Rule: BR-001: Anonymous Access

    UC-001 BR-001 applies to the error view as well (C-010).

    Scenario: The error view is reachable without a login
      Given nobody is logged in
      When the Visitor opens the address "oups"
      Then the application error view is shown with the heading "Something happened..."

  Rule: BR-002: Navigation Shell Preserved

    The error view renders inside the application shell so the drawer and header remain functional. Users are never
    stranded on a blank page (NFR-005).

    Scenario Outline: The navigation leads away from the error view at "<address>"
      When the Visitor opens the address "<address>"
      Then the navigation offers "Home", "Find Owners", "Veterinarians", "Error"
      When the Visitor follows the navigation link "Veterinarians"
      Then the view of UC-002 is shown

      Examples:
        | address      |
        | oups         |
        | owners/99999 |
        | no-such-page |

  Rule: BR-003: Message Only, No Technical Details

    The error view shows a failure's own message only when the application wrote that message for the user: a
    resource that cannot be found (A1) and the error demonstration (BR-004). The not-found messages are "Owner not
    found" when no owner exists with the requested identifier, "Pet not found" when the requested pet does not exist
    or belongs to another owner, and "Page not found" for a URL that matches no view; the message the framework
    produces for an unknown URL is never shown. Every other failure is shown with the generic message "An unexpected
    error occurred. Please try again later.", because its own message may carry technical details. The error view
    never shows technical details such as a stack trace or the original message of an unexpected failure; those
    remain visible in server logs only (NFR-004).

    Scenario: The message of a database failure stays in the server log
      Given the owners cannot be read from the database
      When the Visitor opens the address "owners/6"
      Then the application error view shows nothing but the heading, the message and the link "Back to Home"
      And the message contains none of "relation", "select", "owners", "Exception"

  Rule: BR-004: Error Demonstration

    The error demonstration, reached through the "Error" link and at the address /oups, exists purely to demonstrate
    the error view. Opening it always fails with the message below, matching the Spring PetClinic original (FR-025).

    Scenario: The demonstration always fails with the same message
      When the Visitor opens the address "oups"
      Then the application error view shows the message "Expected: controller used to showcase what happens when an exception is thrown"
