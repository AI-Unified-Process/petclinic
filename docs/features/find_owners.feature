Feature: Find owners
  A caller often gives only a part of a name. A clinic user finds the record
  with the beginning of the last name, or browses all owners. This feature
  covers what the search finds and where it leads. The behaviour of long lists
  is described in the feature "Long lists".

  Background:
    Given the only registered owners are:
      | First Name | Last Name | Address               | City        | Telephone  | Pets       |
      | George     | Franklin  | 110 W. Liberty St.    | Madison     | 6085551023 | Leo        |
      | Harold     | Davis     | 563 Friendly St.      | Windsor     | 6085553198 | Iggy       |
      | Betty      | Davis     | 638 Cardinal Ave.     | Sun Prairie | 6085551749 | Basil      |
      | Carlos     | Estaban   | 2335 Independence La. | Waunakee    | 6085555487 | Sly, Lucky |
      | Maria      | Escobito  | 345 Maple St.         | Madison     | 6085557683 | Mulligan   |
    And the clinic user is on the Find Owners screen

  @FR-007
  Rule: The search finds owners whose last name begins with the search term

    Scenario Outline: The beginning of the last name is enough and case does not matter
      When the clinic user searches for the last name "<term>"
      Then the Owners screen lists exactly "<owners>"

      Examples: Beginning of the last name
        | term  | owners                         |
        | Davis | Betty Davis, Harold Davis      |
        | Da    | Betty Davis, Harold Davis      |
        | Es    | Maria Escobito, Carlos Estaban |

      Examples: Upper and lower case
        | term  | owners                    |
        | davis | Betty Davis, Harold Davis |
        | DAVIS | Betty Davis, Harold Davis |

    Scenario Outline: Other parts of the name are not searched
      When the clinic user searches for the last name "<term>"
      Then the clinic user is told that no owner matches

      Examples:
        | term  | reason                        |
        | avis  | middle and end of a last name |
        | Betty | a first name                  |

    # Assumption (own decision): spaces before and after the search term are ignored. The sample does not do this.
    @assumption
    Scenario: Spaces around the search term are ignored
      When the clinic user searches for the last name "  Davis "
      Then the Owners screen lists exactly "Betty Davis, Harold Davis"

    # Assumption (own decision): every character of the search term is taken literally, there are no wildcards.
    @assumption
    Scenario Outline: There are no wildcards
      When the clinic user searches for the last name "<term>"
      Then the clinic user is told that no owner matches

      Examples:
        | term |
        | %    |
        | D_v  |
        | D*   |

  @FR-008
  Rule: A single match opens the owner's record directly

    Scenario: Only one owner matches
      When the clinic user searches for the last name "Fra"
      Then the record of "George Franklin" is shown

    # Assumption (PetClinic): the jump also applies to an empty search when the clinic has only one owner, FR-008 goes before FR-009.
    @assumption @FR-009 @C-009
    Scenario: An empty search in a clinic with only one owner
      Given "George Franklin" is the only registered owner
      When the clinic user searches without a search term
      Then the record of "George Franklin" is shown

  @FR-009
  Rule: An empty search lists every owner

    Scenario: The search term is left empty
      When the clinic user searches without a search term
      Then the Owners screen lists 5 owners

    # Assumption (own decision): a search term that consists only of spaces counts as empty.
    @assumption
    Scenario: The search term has only spaces
      When the clinic user searches for the last name "   "
      Then the Owners screen lists 5 owners

  @FR-010
  Rule: A search without a match is reported

    Scenario: No owner matches and the clinic user can correct the spelling
      When the clinic user searches for the last name "Davos"
      Then the clinic user is told that no owner matches
      And the Find Owners screen is still shown
      And the search term is still "Davos"

    # Assumption (PetClinic): the message is "has not been found" and is shown at the field "Last Name".
    @assumption @C-009
    Scenario: Wording of the message
      When the clinic user searches for the last name "Davos"
      Then the field "Last Name" reports "has not been found"

    # Assumption (PetClinic): an empty search in a clinic without owners is reported like any other search without a match.
    @assumption @FR-009 @C-009
    Scenario: No owner is registered yet
      Given no owner is registered
      When the clinic user searches without a search term
      Then the clinic user is told that no owner matches

  @NFR-003
  Rule: Owners are listed by last name, then first name

    Scenario: Order of the list
      When the clinic user searches without a search term
      Then the owners are listed in this order:
        | Betty Davis     |
        | Harold Davis    |
        | Maria Escobito  |
        | Carlos Estaban  |
        | George Franklin |

    Scenario: The pets of an owner in the list are sorted by name
      When the clinic user searches without a search term
      Then the pets of "Carlos Estaban" are listed in this order:
        | Lucky |
        | Sly   |

    # Assumption (own decision): upper and lower case do not influence any alphabetical order in the application.
    @assumption
    Scenario: Upper and lower case do not influence the order
      Given owner "Anna de Vries" is also registered
      When the clinic user searches for the last name "D"
      Then the owners are listed in this order:
        | Betty Davis   |
        | Harold Davis  |
        | Anna de Vries |

    # Assumption (own decision): owners with the same last and first name are listed in the order of their registration. Veterinarians with the same name are listed in the order in which they were loaded.
    @assumption
    Scenario: Two owners have the same name
      Given another owner "Betty Davis" from "Monona" is registered later
      When the clinic user searches for the last name "Davis"
      Then the cities of the listed owners are, in this order:
        | Sun Prairie |
        | Monona      |
        | Windsor     |

  Rule: The list leads to the owner's record

    @FR-011
    Scenario: The clinic user opens a record from the list
      Given the clinic user has searched for the last name "Davis"
      When the clinic user chooses "Harold Davis" in the list
      Then the record of "Harold Davis" is shown

    # Assumption (PetClinic): the heading is "Owners" and the columns are "Name", "Address", "City", "Telephone", and "Pets".
    # Assumption (own decision): several pet names are separated by a comma and a space.
    @assumption @FR-009 @C-009
    Scenario: Layout of the list
      When the clinic user searches without a search term
      Then the heading "Owners" is shown
      And the row of "Carlos Estaban" reads:
        | Name           | Address               | City     | Telephone  | Pets       |
        | Carlos Estaban | 2335 Independence La. | Waunakee | 6085555487 | Lucky, Sly |

  Rule: The search screen is also the start of a registration

    # Assumption (PetClinic): the screen has the heading "Find Owners", one field "Last Name", and the buttons "Find Owner" and "Add Owner".
    @assumption @FR-004 @FR-007 @C-009
    Scenario: Layout of the search screen
      Then the heading "Find Owners" is shown
      And the field "Last Name" is empty
      And the actions "Find Owner" and "Add Owner" are offered

    # Assumption (PetClinic): a registration is started from the search screen, because a caller who is not found is usually new.
    @assumption @FR-004 @C-009
    Scenario: The clinic user starts to register a new owner
      When the clinic user chooses "Add Owner"
      Then the Register Owner screen is shown
