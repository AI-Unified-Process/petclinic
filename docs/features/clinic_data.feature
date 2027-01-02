@NFR-009 @C-009
Feature: Clinic data
  The application keeps six kinds of records. An owner has pets, a pet has
  visits. A pet has one pet type. A veterinarian holds specialties. This
  feature says what is stored. The database must match it without a deviation.
  Each kind of record also has a number that the database assigns. The number
  identifies the record and appears in the address of a screen.
  Value rules of the forms, for example the 10 digits of a telephone number,
  are in the features of the forms and not here.

  # Assumption (PetClinic): kinds of records, details, and lengths follow the sample database (its variant with lengths). The requirements name the details of owners, pets, and visits, but no length. A telephone number has 20 characters in storage although the form accepts only 10 digits.
  # Assumption (own decision): every detail is mandatory in the database. The sample allows some empty values.
  @assumption
  Rule: Each record has a fixed set of details

    @FR-004 @FR-005
    Scenario: Details of an owner
      Then the stored details of an owner are exactly:
        | Detail     | Kind   | Maximum Length | Mandatory |
        | Number     | number |                | yes       |
        | First Name | text   | 30             | yes       |
        | Last Name  | text   | 30             | yes       |
        | Address    | text   | 255            | yes       |
        | City       | text   | 80             | yes       |
        | Telephone  | text   | 20             | yes       |

    @FR-014
    Scenario: Details of a pet
      Then the stored details of a pet are exactly:
        | Detail     | Kind                  | Maximum Length | Mandatory |
        | Number     | number                |                | yes       |
        | Name       | text                  | 30             | yes       |
        | Birth Date | date                  |                | yes       |
        | Type       | reference to pet type |                | yes       |
        | Owner      | reference to owner    |                | yes       |

    @FR-018 @FR-020
    Scenario: Details of a visit
      Then the stored details of a visit are exactly:
        | Detail      | Kind             | Maximum Length | Mandatory |
        | Number      | number           |                | yes       |
        | Pet         | reference to pet |                | yes       |
        | Visit Date  | date             |                | yes       |
        | Description | text             | 255            | yes       |

    @FR-003
    Scenario: Details of a veterinarian
      Then the stored details of a veterinarian are exactly:
        | Detail     | Kind   | Maximum Length | Mandatory |
        | Number     | number |                | yes       |
        | First Name | text   | 30             | yes       |
        | Last Name  | text   | 30             | yes       |

    @FR-003 @FR-014
    Scenario Outline: Details of a <record>
      Then the stored details of a <record> are exactly:
        | Detail | Kind   | Maximum Length | Mandatory |
        | Number | number |                | yes       |
        | Name   | text   | 80             | yes       |

      Examples:
        | record    |
        | specialty |
        | pet type  |

  Rule: Records belong together

    # Assumption (PetClinic): the number of records on each side of a relation follows the sample.
    @assumption @FR-003 @FR-014 @FR-018
    Scenario: Relations between the records
      Then the relations between the records are exactly:
        | Record       | Relation   | Other Record | How Many     |
        | pet          | belongs to | owner        | exactly one  |
        | owner        | has        | pet          | zero or more |
        | pet          | has        | pet type     | exactly one  |
        | visit        | belongs to | pet          | exactly one  |
        | pet          | has        | visit        | zero or more |
        | veterinarian | holds      | specialty    | zero or more |
        | specialty    | is held by | veterinarian | zero or more |

  Rule: Some values are unique

    # Assumption (own decision): the database backs up the rule of FR-015 about different pet names. NFR-011 allows this but does not demand it.
    @assumption @FR-015 @NFR-011
    Scenario: The database refuses a second pet with the same name for one owner
      Given owner "Carlos Estaban" has the pet "Lucky"
      When a second pet "Lucky" of "Carlos Estaban" is written directly to the database
      Then the database refuses it

    # Assumption (own decision): the database applies the rule without regard to upper and lower case, as the form does.
    @assumption @FR-015
    Scenario: The database ignores upper and lower case in pet names
      Given owner "Carlos Estaban" has the pet "Lucky"
      When a second pet "LUCKY" of "Carlos Estaban" is written directly to the database
      Then the database refuses it

    # Assumption (own decision): the names of specialties and pet types are unique, and a veterinarian holds the same specialty only once. Owners and veterinarians may have equal names.
    @assumption @C-011
    Scenario Outline: The database refuses duplicate reference data
      Given the practice has loaded <existing>
      When the practice loads <duplicate>
      Then the database refuses it

      Examples:
        | existing                                     | duplicate                                         |
        | the specialty "surgery"                      | another specialty "surgery"                       |
        | the pet type "cat"                           | another pet type "cat"                            |
        | "Linda Douglas" with the specialty "surgery" | the specialty "surgery" for "Linda Douglas" again |

  # Assumption (own decision): the database setup loads the reference data of the sample, because the application has no screens for it.
  # Assumption (own decision): no owners, pets, or visits are delivered. Every scenario states the records it needs.
  @assumption @C-011
  Rule: A new installation contains the reference data and no customers

    @FR-014
    Scenario: Pet types of a new installation
      Given a new installation
      Then the pet types are exactly "bird, cat, dog, hamster, lizard, snake"

    @FR-003
    Scenario: Veterinarians and specialties of a new installation
      Given a new installation
      Then the specialties are exactly "dentistry, radiology, surgery"
      And the veterinarians are exactly:
        | First Name | Last Name | Specialties        |
        | James      | Carter    |                    |
        | Linda      | Douglas   | dentistry, surgery |
        | Sharon     | Jenkins   |                    |
        | Helen      | Leary     | radiology          |
        | Rafael     | Ortega    | surgery            |
        | Henry      | Stevens   | radiology          |

    @FR-004
    Scenario: Customer register of a new installation
      Given a new installation
      Then no owner, no pet, and no visit is stored
