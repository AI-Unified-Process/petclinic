Feature: Owner contact details
  The clinic must always be able to reach an owner. These rules apply when an
  owner is registered and when an owner is corrected. In each scenario only
  the named field has the stated value, all other fields are valid.

  @FR-005
  Rule: Name, address, city, and telephone are mandatory

    Scenario Outline: A missing detail is rejected
      Given the clinic user is <activity>
      When the clinic user tries to save without the <field>
      Then the save is rejected
      And the <field> is reported as missing

      Examples: Registration
        | activity                | field      |
        | registering a new owner | First Name |
        | registering a new owner | Last Name  |
        | registering a new owner | Address    |
        | registering a new owner | City       |
        | registering a new owner | Telephone  |

      Examples: Correction
        | activity                     | field      |
        | correcting an existing owner | First Name |
        | correcting an existing owner | Last Name  |
        | correcting an existing owner | Address    |
        | correcting an existing owner | City       |
        | correcting an existing owner | Telephone  |

    # Assumption (PetClinic): a value that consists only of spaces counts as missing.
    @assumption @C-009
    Scenario Outline: Only spaces count as missing
      Given the clinic user is registering a new owner
      When the clinic user tries to save with only spaces as <field>
      Then the save is rejected
      And the <field> is reported as missing

      Examples:
        | field      |
        | First Name |
        | Last Name  |
        | Address    |
        | City       |
        | Telephone  |

    # Assumption (PetClinic): the message for a missing text value is "must not be blank".
    # Assumption (own decision): a missing telephone number gets only this message, and not the one about the 10 digits too. The sample shows both.
    @assumption @C-009
    Scenario Outline: Wording of the message
      Given the clinic user is registering a new owner
      When the clinic user tries to save without the <field>
      Then the only message at the field "<field>" is "must not be blank"

      Examples:
        | field      |
        | First Name |
        | Last Name  |
        | Address    |
        | City       |
        | Telephone  |

  @FR-006
  Rule: A telephone number has exactly 10 digits

    Scenario Outline: A number with exactly 10 digits is accepted
      Given the clinic user is <activity>
      When the clinic user saves with the telephone number "6085551023"
      Then the telephone number of this owner is "6085551023"

      Examples:
        | activity                     |
        | registering a new owner      |
        | correcting an existing owner |

    Scenario Outline: Any other number is rejected
      Given the clinic user is <activity>
      When the clinic user tries to save with the telephone number "<number>"
      Then the save is rejected
      And the Telephone is reported as not valid

      Examples:
        | activity                     | number       | reason           |
        | registering a new owner      | 608555102    | 9 digits         |
        | registering a new owner      | 60855510231  | 11 digits        |
        | registering a new owner      | 608-555-1023 | separators       |
        | registering a new owner      | 608555102A   | contains letters |
        | registering a new owner      | +608555102   | contains a sign  |
        | correcting an existing owner | 608555102    | 9 digits         |
        | correcting an existing owner | 60855510231  | 11 digits        |

    # Assumption (PetClinic): the message is "Telephone must be a 10-digit number".
    @assumption @C-009
    Scenario: Wording of the message
      Given the clinic user is registering a new owner
      When the clinic user tries to save with the telephone number "608555102"
      Then the only message at the field "Telephone" is "Telephone must be a 10-digit number"

  # Assumption (PetClinic): the maximum lengths are first name 30, last name 30, address 255, city 80, as in the sample database.
  # Assumption (own decision): a text that is too long is rejected at the field with "must have at most <maximum> characters". It is not cut off. The sample does not check this in the form.
  @assumption @FR-023 @NFR-011 @C-009
  Rule: Texts have a maximum length

    Scenario Outline: A text of the maximum length is accepted
      Given the clinic user is registering a new owner
      When the clinic user saves with a <field> of <maximum> characters
      Then the owner is registered with the complete <field>

      Examples:
        | field      | maximum |
        | First Name | 30      |
        | Last Name  | 30      |
        | Address    | 255     |
        | City       | 80      |

    Scenario Outline: A longer text is rejected
      Given the clinic user is <activity>
      When the clinic user tries to save with a <field> of <length> characters
      Then the save is rejected
      And the field "<field>" reports "must have at most <maximum> characters"

      Examples:
        | activity                     | field      | length | maximum |
        | registering a new owner      | First Name | 31     | 30      |
        | registering a new owner      | Last Name  | 31     | 30      |
        | registering a new owner      | Address    | 256    | 255     |
        | registering a new owner      | City       | 81     | 80      |
        | correcting an existing owner | Last Name  | 31     | 30      |

  # Assumption (own decision): spaces before and after a value are removed before it is checked and saved, on all forms. This keeps search and order reliable.
  @assumption @FR-004 @FR-005 @FR-006
  Rule: Spaces around a value are not saved

    Scenario Outline: Spaces around a value are removed
      Given the clinic user is registering a new owner
      When the clinic user saves with <entered> as <field>
      Then the owner is registered with "<saved>" as <field>

      Examples:
        | field     | entered        | saved      |
        | Last Name | " Franklin "   | Franklin   |
        | Telephone | " 6085551023 " | 6085551023 |
