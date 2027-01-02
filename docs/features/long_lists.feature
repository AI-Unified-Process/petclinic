@NFR-001 @NFR-002
Feature: Long lists
  The application stays comfortable when the clinic grows. Long lists load
  their rows little by little while the user scrolls. How many rows one step
  loads is a technical choice, but it must not depend on the size of the list.
  The numbers of records in the scenarios are test data and not limits.

  @FR-009 @NFR-001
  Scenario: The owner list loads more rows while the user scrolls
    Given 1000 owners are registered
    When the clinic user browses all owners
    Then only a part of the 1000 owners has been loaded
    And scrolling down loads further owners
    And scrolling to the end shows the last of the 1000 owners

  @FR-003 @NFR-001
  Scenario: The vet directory loads more rows while the user scrolls
    Given the clinic has 1000 veterinarians
    When a visitor opens the vet directory
    Then only a part of the 1000 veterinarians has been loaded
    And scrolling down loads further veterinarians
    And scrolling to the end shows the last of the 1000 veterinarians

  @FR-003 @FR-009 @NFR-001
  Scenario Outline: There are no page controls
    Given the <list> contains 1000 rows
    When a visitor opens the <list>
    Then there is no page number, no page size, and no control to go to another page

    Examples:
      | list          |
      | owner list    |
      | vet directory |

  @FR-003 @FR-009 @NFR-002
  Scenario Outline: A scroll step costs the same in a long list
    Given the number of rows loaded by one scroll step in a <list> of 500 rows is known
    When a visitor scrolls one step in a <list> of 10000 rows
    Then not more rows are loaded than in the list of 500 rows

    Examples:
      | list          |
      | owner list    |
      | vet directory |
