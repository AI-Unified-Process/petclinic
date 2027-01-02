@NFR-009
Feature: Entity model

  The entities of the clinic, their attributes and their relationships. The database matches it with zero deviations
  (NFR-009). Value rules such as the telephone format and the birth date are the form's, not the schema's (NFR-011):
  UC-003 BR-002, UC-007 BR-002.

  Relationships, read from the references below:
    an OWNER owns any number of PETs; a PET_TYPE classifies any number of PETs; a PET receives any number of VISITs;
    a VET has any number of SPECIALTYs and a SPECIALTY is assigned to any number of VETs.

  Rule: OWNER

    Represents a pet owner who is registered with the clinic and can bring pets in for visits.

    Scenario: The attributes of OWNER
      Then the table "owners" has exactly these columns:
        | attribute  | type         | mandatory | references | description                      |
        | id         | integer      | yes       |            | Unique identifier                |
        | first_name | varchar(30)  | yes       |            | Owner's first name               |
        | last_name  | varchar(30)  | yes       |            | Owner's last name                |
        | address    | varchar(255) | yes       |            | Street address of the owner      |
        | city       | varchar(80)  | yes       |            | City of residence                |
        | telephone  | varchar(20)  | yes       |            | Contact phone number (10 digits) |
      And the primary key of "owners" is "id", assigned from a sequence

  Rule: PET

    Represents an animal belonging to an owner that can be the subject of veterinary visits.

    Scenario: The attributes of PET
      Then the table "pets" has exactly these columns:
        | attribute  | type        | mandatory | references | description                         |
        | id         | integer     | yes       |            | Unique identifier                   |
        | name       | varchar(30) | yes       |            | Name of the pet                     |
        | birth_date | date        | yes       |            | Date of birth of the pet            |
        | type_id    | integer     | yes       | types      | Reference to the pet type (species) |
        | owner_id   | integer     | yes       | owners     | Reference to the owning owner       |
      And the primary key of "pets" is "id", assigned from a sequence
      And the table "pets" rejects two pets of one owner whose names differ only in case

  Rule: PET_TYPE

    Defines the species or category of a pet (e.g., Cat, Dog, Hamster, Lizard, Snake, Bird).

    Scenario: The attributes of PET_TYPE
      Then the table "types" has exactly these columns:
        | attribute | type        | mandatory | references | description                  |
        | id        | integer     | yes       |            | Unique identifier            |
        | name      | varchar(80) | yes       |            | Display name of the pet type |
      And the primary key of "types" is "id", assigned from a sequence
      And the table "types" rejects two rows with the same "name"

  Rule: VISIT

    Represents a veterinary visit booked for a specific pet, documenting the reason for the appointment.

    Scenario: The attributes of VISIT
      Then the table "visits" has exactly these columns:
        | attribute   | type         | mandatory | references | description                                                                   |
        | id          | integer      | yes       |            | Unique identifier, ascending in the order visits are recorded (UC-005 BR-001) |
        | visit_date  | date         | yes       |            | Date of the visit (UI defaults to today when booking)                         |
        | description | varchar(255) | yes       |            | Description of the visit purpose                                              |
        | pet_id      | integer      | yes       | pets       | Reference to the pet being visited                                            |
      And the primary key of "visits" is "id", assigned from a sequence

  Rule: VET

    Represents a veterinarian employed by the clinic who may hold one or more specialties.

    Scenario: The attributes of VET
      Then the table "vets" has exactly these columns:
        | attribute  | type        | mandatory | references | description       |
        | id         | integer     | yes       |            | Unique identifier |
        | first_name | varchar(30) | yes       |            | Vet's first name  |
        | last_name  | varchar(30) | yes       |            | Vet's last name   |
      And the primary key of "vets" is "id", assigned from a sequence

  Rule: SPECIALTY

    Defines a veterinary specialty (e.g., radiology, surgery, dentistry) that can be assigned to vets.

    Scenario: The attributes of SPECIALTY
      Then the table "specialties" has exactly these columns:
        | attribute | type        | mandatory | references | description               |
        | id        | integer     | yes       |            | Unique identifier         |
        | name      | varchar(80) | yes       |            | Display name of specialty |
      And the primary key of "specialties" is "id", assigned from a sequence
      And the table "specialties" rejects two rows with the same "name"

  Rule: VET_SPECIALTY

    Join entity that associates veterinarians with the specialties they hold (many-to-many).

    Scenario: The attributes of VET_SPECIALTY
      Then the table "vet_specialties" has exactly these columns:
        | attribute    | type    | mandatory | references  | description                     |
        | vet_id       | integer | yes       | vets        | Reference to the veterinarian   |
        | specialty_id | integer | yes       | specialties | Reference to the specialty held |
      And the primary key of "vet_specialties" is "vet_id, specialty_id"
