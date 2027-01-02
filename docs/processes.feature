Feature: Business processes

  Every process is one rule, every path through it one line. The paths with a TC id are executable scenarios in
  docs/test_cases, found by the tag of the process, for example @BP-005. All activities are performed by the actor
  named in the rule.

  @BP-001
  Rule: BP-001: View Veterinarians

    Actor: Visitor
    Goal: A member of the public knows which veterinarian treats what, without occupying the front desk.
    Starts when: Visitor looks for a veterinarian

    TC-006: UC-001 -> UC-002 -> ends with "Specialties known"

  @BP-002
  Rule: BP-002: Register New Owner

    Actor: Clinic User
    Goal: A new client is on record with contact details the clinic can reach them by.
    Starts when: New client wants to register

    TC-007: UC-004 -> Owner already on record? yes -> ends with "Owner already on record"
    no own test case: UC-004 -> Owner already on record? no -> UC-003 -> ends with "Owner registered"

  @BP-003
  Rule: BP-003: Update Owner

    Actor: Clinic User
    Goal: The clinic's contact details of an owner are correct again.
    Starts when: Owner reports changed contact details

    TC-004: UC-004 -> Owner on record? yes -> UC-005 -> UC-006 -> ends with "Contact details updated"
    TC-008: UC-004 -> Owner on record? no -> ends with "Owner not on record"

  @BP-004
  Rule: BP-004: Add Pet

    Actor: Clinic User
    Goal: A new animal is on record under its owner.
    Starts when: Owner reports a new animal

    TC-009: UC-004 -> Owner on record? no -> ends with "Owner not on record"
    no own test case: UC-004 -> Owner on record? yes -> UC-005 -> UC-007 -> ends with "Animal on record"

  @BP-005
  Rule: BP-005: Book Visit

    Actor: Clinic User
    Goal: An animal has a visit booked with the reason for it.
    Starts when: Owner requests a visit

    TC-001: UC-004 -> Owner on record? yes -> UC-005 -> Pet on record? yes -> UC-009 -> ends with "Visit booked"
    TC-002: UC-004 -> Owner on record? yes -> UC-005 -> Pet on record? no -> UC-007 -> UC-009 -> ends with "Visit booked"
    TC-003: UC-004 -> Owner on record? no -> UC-003 -> UC-007 -> UC-009 -> ends with "Visit booked"

  @BP-006
  Rule: BP-006: Update Pet

    Actor: Clinic User
    Goal: The clinic's details of an animal are correct again.
    Starts when: Owner reports changed pet details

    TC-005: UC-004 -> Owner on record? yes -> UC-005 -> Pet on record? yes -> UC-008 -> ends with "Pet details updated"
    TC-012: UC-004 -> Owner on record? yes -> UC-005 -> Pet on record? no -> ends with "Pet not on record"
    TC-013: UC-004 -> Owner on record? no -> ends with "Owner not on record"
