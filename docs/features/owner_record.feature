@FR-011
Feature: Owner record
  One screen answers the common question: who is this owner, which animals do
  they have, and what has each animal been seen for. Every next step starts
  from this screen, so a clinic user never returns to a menu during a call.

  Background:
    Given owner "Jean Coleman" is registered with these contact details:
      | Address         | City   | Telephone  |
      | 105 N. Lake St. | Monona | 6085552654 |
    And "Jean Coleman" has these pets:
      | Name     | Birth Date | Type |
      | Samantha | 2012-09-04 | cat  |
      | Max      | 2012-09-04 | cat  |
    And the pets of "Jean Coleman" have these visits:
      | Pet      | Visit Date | Description |
      | Samantha | 2013-01-04 | spayed      |
      | Samantha | 2013-01-01 | rabies shot |
      | Max      | 2013-01-02 | rabies shot |

  Scenario: The record shows the contact details
    When the clinic user opens the record of "Jean Coleman"
    Then the record shows:
      | Name         | Address         | City   | Telephone  |
      | Jean Coleman | 105 N. Lake St. | Monona | 6085552654 |

  Scenario: The record shows each pet with birth date and type
    When the clinic user opens the record of "Jean Coleman"
    Then the record shows the pets:
      | Name     | Birth Date | Type |
      | Max      | 2012-09-04 | cat  |
      | Samantha | 2012-09-04 | cat  |

  Scenario: The record shows the visits of each pet with that pet
    When the clinic user opens the record of "Jean Coleman"
    Then the record shows for the pet "Max" the visits:
      | Visit Date | Description |
      | 2013-01-02 | rabies shot |

  @NFR-003
  Scenario: Pets are sorted by name
    When the clinic user opens the record of "Jean Coleman"
    Then the pets are listed in this order:
      | Max      |
      | Samantha |

  @NFR-003
  Scenario: The visits of a pet are sorted by date, oldest first
    When the clinic user opens the record of "Jean Coleman"
    Then the visits of "Samantha" are listed in this order:
      | 2013-01-01 | rabies shot |
      | 2013-01-04 | spayed      |

  # Assumption (own decision): visits of one pet on the same date are listed in the order in which they were recorded.
  @assumption @NFR-003
  Scenario: Two visits on the same date
    Given "Max" has the visit "ear infection" on "2013-02-01"
    And "Max" later gets the visit "allergy" on "2013-02-01"
    When the clinic user opens the record of "Jean Coleman"
    Then the last two visits of "Max" are, in this order:
      | 2013-02-01 | ear infection |
      | 2013-02-01 | allergy       |

  Scenario: A pet without a visit is shown too
    Given "Jean Coleman" has the pet "Oscar" without a visit
    When the clinic user opens the record of "Jean Coleman"
    Then the record shows the pet "Oscar" with no visits

  Scenario: An owner without a pet has a record too
    Given owner "Peter McTavish" is registered without a pet
    When the clinic user opens the record of "Peter McTavish"
    Then the record shows the contact details of "Peter McTavish"
    And the record shows no pets

  @FR-012
  Rule: Every editing action is reachable from the record

    Scenario Outline: Actions for the owner
      Given the clinic user is on the record of "Jean Coleman"
      When the clinic user chooses to <action>
      Then the <screen> screen for "Jean Coleman" is shown

      Examples:
        | action            | screen     |
        | correct the owner | Edit Owner |
        | add a pet         | Add Pet    |

    Scenario Outline: Actions for one pet
      Given the clinic user is on the record of "Jean Coleman"
      When the clinic user chooses to <action> for the pet "Max"
      Then the <screen> screen for the pet "Max" of "Jean Coleman" is shown

      Examples:
        | action              | screen     |
        | correct the details | Edit Pet   |
        | book a visit        | Book Visit |

  # Assumption (PetClinic): headings are "Owner Information" and "Pets and Visits". Actions are "Edit Owner" and "Add New Pet" once, and "Edit Pet" and "Add Visit" at each pet.
  @assumption @FR-012 @C-009
  Scenario: Wording of headings and actions
    When the clinic user opens the record of "Jean Coleman"
    Then the headings "Owner Information" and "Pets and Visits" are shown
    And the actions "Edit Owner" and "Add New Pet" are offered
    And the actions "Edit Pet" and "Add Visit" are offered for each pet

  # Assumption (PetClinic): labels are "Name", "Address", "City", "Telephone" for the owner, "Name", "Birth Date", "Type" for a pet, and "Visit Date", "Description" for a visit.
  # Assumption (PetClinic): dates are shown as year-month-day on every screen, for example 2013-01-04.
  @assumption @C-009
  Scenario: Labels and date format
    When the clinic user opens the record of "Jean Coleman"
    Then the owner is described with the labels "Name, Address, City, Telephone"
    And each pet is described with the labels "Name, Birth Date, Type"
    And each visit is described with the labels "Visit Date, Description"
    And the birth date of "Max" is shown as "2012-09-04"
