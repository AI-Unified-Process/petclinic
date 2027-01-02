Feature: Pet details
  Two animals of the same owner must be easy to tell apart, and the age of an
  animal must make sense. These rules apply when a pet is added and when it is
  corrected. In each scenario only the named field has the stated value, all
  other fields are valid.

  Background:
    Given owner "Carlos Estaban" is registered with the pets "Lucky, Sly"
    And owner "Jeff Black" is registered with the pet "Oscar"

  @FR-015
  Rule: The pets of one owner have different names

    Scenario: A new pet cannot have the name of another pet of the owner
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user tries to save with the name "Lucky"
      Then the save is rejected
      And the Name is reported as already used by this owner

    Scenario: A pet cannot be renamed to the name of another pet of the owner
      Given the clinic user is correcting the pet "Sly" of "Carlos Estaban"
      When the clinic user tries to save with the name "Lucky"
      Then the save is rejected
      And the Name is reported as already used by this owner

    Scenario: A pet may have the same name as a pet of another owner
      Given the clinic user is adding a pet to "Jeff Black"
      When the clinic user saves with the name "Lucky"
      Then "Jeff Black" has the pets "Lucky, Oscar"

    @FR-017
    Scenario: A pet keeps its own name in a correction
      Given the clinic user is correcting the pet "Lucky" of "Carlos Estaban"
      When the clinic user changes only the birth date and saves
      Then the correction is saved

    # Assumption (PetClinic): names that differ only in upper and lower case count as the same name.
    @assumption @C-009
    Scenario Outline: Upper and lower case do not make a name different
      Given the clinic user is <activity>
      When the clinic user tries to save with the name "<name>"
      Then the save is rejected
      And the Name is reported as already used by this owner

      Examples:
        | activity                                     | name  |
        | adding a pet to "Carlos Estaban"             | lucky |
        | correcting the pet "Sly" of "Carlos Estaban" | LUCKY |

    # Assumption (PetClinic): the message is "is already in use".
    @assumption @C-009
    Scenario: Wording of the message
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user tries to save with the name "Lucky"
      Then the only message at the field "Name" is "is already in use"

    # Assumption (own decision): the rule also holds when two users save at the same moment. The form of the second user reports the name as usual, it is not an unexpected failure.
    @assumption @NFR-011
    Scenario: Two users add a pet with the same name at the same moment
      Given two clinic users are adding a pet with the name "Rex" to "Jeff Black"
      When both save at the same moment
      Then "Jeff Black" has exactly one pet with the name "Rex"
      And one of the two users sees the Name reported as already used by this owner

  @FR-016
  Rule: The birth date is not in the future

    Scenario Outline: A birth date in the future is rejected
      Given the clinic user is <activity>
      When the clinic user tries to save with the birth date "tomorrow"
      Then the save is rejected
      And the Birth Date is reported as not valid

      Examples:
        | activity                                       |
        | adding a pet to "Carlos Estaban"               |
        | correcting the pet "Lucky" of "Carlos Estaban" |

    Scenario Outline: A birth date up to today is accepted
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user saves with the name "Rex" and the birth date "<date>"
      Then "Rex" has the birth date "<date>"

      Examples:
        | date      |
        | today     |
        | yesterday |

    # Assumption (own decision): the message is "must not be in the future". The sample shows a general text about an invalid date, which does not say what is wrong.
    @assumption
    Scenario: Wording of the message
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user tries to save with the birth date "tomorrow"
      Then the only message at the field "Birth Date" is "must not be in the future"

    # Assumption (PetClinic): the message for a text that is not a date is "invalid date", also for the visit date.
    @assumption @FR-018 @FR-023 @C-009
    Scenario: A text that is not a date is rejected
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user tries to save with the text "last spring" as birth date
      Then the save is rejected
      And the only message at the field "Birth Date" is "invalid date"

  # Assumption (PetClinic): name, birth date, and type are all mandatory. FR-014 names the three details but does not say so.
  # Assumption (PetClinic): the message for a missing value is "is required". A name that consists only of spaces counts as missing.
  # Assumption (own decision): the type is mandatory in a correction too. The sample checks it only for a new pet.
  @assumption @FR-014 @FR-017 @C-009
  Rule: Name, birth date, and type are mandatory

    Scenario Outline: A missing detail is rejected
      Given the clinic user is <activity>
      When the clinic user tries to save without the <field>
      Then the save is rejected
      And the only message at the field "<field>" is "is required"

      Examples: New pet
        | activity                         | field      |
        | adding a pet to "Carlos Estaban" | Name       |
        | adding a pet to "Carlos Estaban" | Birth Date |
        | adding a pet to "Carlos Estaban" | Type       |

      Examples: Correction
        | activity                                       | field      |
        | correcting the pet "Lucky" of "Carlos Estaban" | Name       |
        | correcting the pet "Lucky" of "Carlos Estaban" | Birth Date |
        | correcting the pet "Lucky" of "Carlos Estaban" | Type       |

    Scenario: A name with only spaces counts as missing
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user tries to save with only spaces as Name
      Then the save is rejected
      And the only message at the field "Name" is "is required"

  # Assumption (PetClinic): a pet name has at most 30 characters, as in the sample database.
  # Assumption (own decision): a longer name is rejected with "must have at most 30 characters".
  @assumption @FR-023 @C-009
  Rule: A pet name has at most 30 characters

    Scenario: A name of 30 characters is accepted
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user saves with a Name of 30 characters
      Then the pet is saved with the complete name

    Scenario: A name of 31 characters is rejected
      Given the clinic user is adding a pet to "Carlos Estaban"
      When the clinic user tries to save with a Name of 31 characters
      Then the save is rejected
      And the field "Name" reports "must have at most 30 characters"

  @FR-014
  Rule: The type is one of the pet types that the clinic treats

    @NFR-003 @C-011
    Scenario Outline: The pet types of the clinic are offered in alphabetical order
      Given the practice has loaded the pet types "snake, cat, dog, bird"
      When the clinic user is <activity>
      Then the offered pet types are, in this order:
        | bird  |
        | cat   |
        | dog   |
        | snake |

      Examples:
        | activity                                       |
        | adding a pet to "Carlos Estaban"               |
        | correcting the pet "Lucky" of "Carlos Estaban" |

    @C-011
    Scenario: No new pet type can be entered
      When the clinic user is adding a pet to "Carlos Estaban"
      Then only an offered pet type can be selected
