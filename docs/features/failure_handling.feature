Feature: Failure handling
  Nobody is stranded when something goes wrong. An unexpected failure gives a
  readable message and a way to go on. It never shows technical detail. A
  demonstration screen fails on purpose, so that this can be shown at any time.

  @FR-025
  Scenario: The demonstration screen always fails
    When a visitor opens the error demonstration
    Then the error page is shown

  @FR-025
  Scenario: The demonstration breaks nothing
    Given owner "George Franklin" is registered
    When a visitor opens the error demonstration
    Then the record of "George Franklin" can still be opened and is unchanged

  @FR-024
  Scenario: The error page offers a way back to the home page
    Given the error page is shown to a visitor
    When the visitor chooses the way back to the home page
    Then the welcome page is shown

  # Assumption (PetClinic): the heading of the error page is "Something happened..." and the demonstration shows the message below.
  # Assumption (own decision): the way back is a link with the text "Home".
  @assumption @FR-024 @FR-025 @C-009
  Scenario: Wording of the error page
    When a visitor opens the error demonstration
    Then the heading "Something happened..." is shown
    And the message "Expected: controller used to showcase what happens when an exception is thrown" is shown
    And the link "Home" is shown

  @NFR-004
  Rule: Technical detail goes to the server log and never to the browser

    Scenario: The error page shows only the message of the failure
      When a visitor opens the error demonstration
      Then the message of the failure is shown
      And no stack trace, class name, or query is sent to the browser

    Scenario: The technical detail is in the server log
      When a visitor opens the error demonstration
      Then the server log contains the failure with its stack trace

    # Assumption (own decision): if the message of a failure is itself technical, for example from the database, a general text replaces it. NFR-004 asks for the failure message, but also forbids technical detail.
    @assumption @FR-024
    Scenario: A technical failure message is replaced
      Given the database is not available
      When the clinic user searches for the last name "Davis"
      Then the error page is shown
      And the message "An unexpected error occurred. Please try again." is shown

  @NFR-005
  Rule: The application frame survives a failure

    Scenario: Header and navigation drawer stay visible
      When a visitor opens the error demonstration
      Then the header and the navigation drawer are shown around the error page

    Scenario Outline: The navigation works after a failure
      Given the error page is shown to a visitor
      When the visitor uses the navigation menu to go to the <screen>
      Then the <screen> is shown

      Examples:
        | screen        |
        | welcome page  |
        | owner search  |
        | vet directory |

  # Assumption (own decision): an address with an unknown number leads to the error page with a clear message. The sample uses a longer text. A pet under the wrong owner counts as unknown.
  @assumption @FR-024 @NFR-005
  Rule: A record that does not exist is reported in plain language

    Scenario Outline: The address contains an unknown number
      Given no owner and no pet has the number 99999
      And owner "George Franklin" is registered with the pet "Leo"
      When the clinic user opens the address "<address>"
      Then the error page is shown with the message "<message>"

      Examples:
        | address                                         | message                       |
        | /owners/99999                                   | Owner not found with id 99999 |
        | /owners/99999/edit                              | Owner not found with id 99999 |
        | /owners/99999/pets/new                          | Owner not found with id 99999 |
        | /owners/{George Franklin}/pets/99999/edit       | Pet not found with id 99999   |
        | /owners/{George Franklin}/pets/99999/visits/new | Pet not found with id 99999   |

    Scenario: The pet belongs to another owner
      Given owner "George Franklin" is registered with the pet "Leo"
      And owner "Betty Davis" is registered
      When the clinic user opens the Edit Pet address of "Leo" under the owner "Betty Davis"
      Then the error page is shown
      And no details of "Leo" are shown

  # Assumption (own decision): an address that does not exist gives the message "Page not found" in the application frame, with the link "Home".
  @assumption @FR-024 @NFR-005
  Scenario Outline: The address does not exist
    When a visitor opens the address "<address>"
    Then the message "Page not found" is shown
    And the link "Home" is shown
    And the header and the navigation drawer are shown around the message

    Examples:
      | address      |
      | /appointment |
      | /owners/abc  |
