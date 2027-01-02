Feature: Saving changes
  Staff always know whether their work was saved. A change takes effect with a
  visible confirmation, or it is refused with a clear statement at the field
  that needs a correction. This holds for every form of the application.

  Background:
    Given owner "George Franklin" is registered with the pet "Leo"

  @FR-022
  Rule: Every saved change is confirmed

    Scenario Outline: A successful save is confirmed
      When the clinic user successfully <change>
      Then a confirmation is shown

      Examples:
        | change                     |
        | registers an owner         |
        | corrects "George Franklin" |
        | adds a pet                 |
        | corrects the pet "Leo"     |
        | books a visit for "Leo"    |

    # Assumption (PetClinic): the texts of the confirmations are the original ones, including their wording.
    @assumption @C-009
    Scenario Outline: Wording of the confirmation
      When the clinic user successfully <change>
      Then the confirmation "<text>" is shown

      Examples:
        | change                     | text                        |
        | registers an owner         | New Owner Created           |
        | corrects "George Franklin" | Owner Values Updated        |
        | adds a pet                 | New Pet has been Added      |
        | corrects the pet "Leo"     | Pet details has been edited |
        | books a visit for "Leo"    | Your visit has been booked  |

    # Assumption (own decision): the confirmation is shown on the owner's record and disappears without an action of the user. How long it stays is open.
    @assumption
    Scenario: The confirmation does not interrupt the work
      When the clinic user successfully adds a pet
      Then the confirmation is shown on the record of "George Franklin"
      And the clinic user can continue without closing it

    Scenario: A rejected save is not confirmed
      When the clinic user tries to register an owner without a city
      Then no confirmation is shown

  @FR-023
  Rule: Rejected input is reported at its field and nothing else is lost

    Scenario Outline: One wrong field is reported and the other entries stay
      When the clinic user <attempt>
      Then a message is shown at the field "<field>"
      And no other field has a message
      And all other entries are still in the form
      And nothing is saved

      Examples:
        | attempt                                                        | field       |
        | tries to register an owner with the telephone number "12345"   | Telephone   |
        | tries to correct "George Franklin" without a city              | City        |
        | tries to add a pet to "George Franklin" with the name "Leo"    | Name        |
        | tries to correct the pet "Leo" with a birth date in the future | Birth Date  |
        | tries to book a visit for "Leo" without a description          | Description |

    # Assumption (own decision): a wrong entry stays in its field, so that the user can correct it instead of entering it again.
    @assumption
    Scenario: The wrong entry stays in the field
      When the clinic user tries to register an owner with the telephone number "12345"
      Then the field "Telephone" still contains "12345"

    # Assumption (own decision): all wrong fields are reported together, each with its own message.
    @assumption
    Scenario: Several wrong fields are reported together
      When the clinic user tries to register an owner without a city and with the telephone number "12345"
      Then a message is shown at the field "City"
      And a message is shown at the field "Telephone"

    Scenario: The corrected form can be saved
      Given the clinic user has tried to register the owner "Jean Coleman" with the telephone number "12345"
      When the clinic user changes only the telephone number to "6085552654" and saves
      Then "Jean Coleman" is registered with the telephone number "6085552654"
      And a confirmation is shown

  # Assumption (own decision): a user leaves a form through the menu or the browser. There is no cancel button, as in the sample, and no question about unsaved entries.
  @assumption @FR-002
  Rule: Nothing is saved without an explicit save

    Scenario: The clinic user leaves a form without saving
      Given the clinic user is on the Edit Owner screen of "George Franklin"
      And the clinic user has changed the city to "Monona" but has not saved
      When the clinic user leaves the screen through the navigation menu
      Then the city of "George Franklin" is unchanged
