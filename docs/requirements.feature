Feature: Functional requirements

  The catalogue of AIUP PetClinic. Every rule is one requirement, told as a user story. A use case realizes a
  requirement by carrying its id as a tag, so the scenarios of FR-015 are the ones found by the tag @FR-015.

  FR-007 is case-insensitive: UC-004 BR-001 specifies a case-insensitive "starts with" match, so searching smith
  finds Smith. This deliberately deviates from the original sample (C-009); the reason is stated in the rule itself.

  @FR-001 @priority:High
  Rule: FR-001: Welcome Page

    As a visitor, I want to land on a welcome page that shows the clinic's identity so that I know I am in the
    right place.

  @FR-002 @priority:High
  Rule: FR-002: Main Navigation

    As a visitor, I want a navigation menu that is present on every screen so that I can reach the home page,
    owner search, and vet directory from anywhere.

  @FR-003 @priority:High
  Rule: FR-003: Browse Veterinarians

    As a visitor, I want to see the clinic's veterinarians with the specialties each of them holds so that I
    know who treats what.

  @FR-004 @priority:High
  Rule: FR-004: Register Owner

    As a clinic user, I want to register a new owner with their contact details so that their pets and visits
    can be tracked from then on.

  @FR-005 @priority:High
  Rule: FR-005: Complete Contact Details

    As a clinic user, I want the system to insist on name, address, city, and telephone so that I can always
    reach an owner about their animal.

  @FR-006 @priority:High
  Rule: FR-006: Usable Telephone Number

    As a clinic user, I want telephone numbers rejected unless they are exactly 10 digits so that the number I
    dial back is actually callable.

  @FR-007 @priority:High
  Rule: FR-007: Find Owners by Last Name

    As a clinic user, I want to search owners by the beginning of a last name so that I can find a caller's
    record from the little they tell me.

  @FR-008 @priority:Medium
  Rule: FR-008: Jump to Single Match

    As a clinic user, I want to be taken straight to an owner's record when the search matches only one owner so
    that I skip a pointless one-row list.

  @FR-009 @priority:Low
  Rule: FR-009: Browse All Owners

    As a clinic user, I want an empty search to list every owner so that I can browse the customer base without
    inventing a search term.

  @FR-010 @priority:High
  Rule: FR-010: Report Unsuccessful Search

    As a clinic user, I want to be told when no owner matches my search so that I can correct the spelling
    instead of assuming the owner is unknown.

  @FR-011 @priority:High
  Rule: FR-011: View Owner Record

    As a clinic user, I want one screen showing an owner's contact details, their pets, and each pet's visit
    history so that I can answer a caller at once.

  @FR-012 @priority:High
  Rule: FR-012: Act From the Owner Record

    As a clinic user, I want every editing action reachable from the owner's record so that I never have to
    navigate back to a menu mid-call.

  @FR-013 @priority:High
  Rule: FR-013: Update Owner

    As a clinic user, I want to correct an owner's contact details so that the record stays accurate when the
    owner moves or changes number.

  @FR-014 @priority:High
  Rule: FR-014: Add Pet

    As a clinic user, I want to record a pet's name, date of birth, and species under its owner so that visits
    can be logged against the right animal.

  @FR-015 @priority:High
  Rule: FR-015: Distinguishable Pet Names

    As a clinic user, I want a pet name rejected when the same owner already has a pet with that name so that I
    never log a visit against the wrong animal.

  @FR-016 @priority:Medium
  Rule: FR-016: Plausible Date of Birth

    As a clinic user, I want a date of birth in the future rejected so that an animal's age is never
    nonsensical.

  @FR-017 @priority:High
  Rule: FR-017: Update Pet

    As a clinic user, I want to correct a pet's name, date of birth, or species so that mistakes made at
    registration can be repaired.

  @FR-018 @priority:High
  Rule: FR-018: Book Visit

    As a clinic user, I want to record a visit for a pet with a date and the reason for it so that the animal's
    history is complete.

  @FR-019 @priority:Medium
  Rule: FR-019: Visit Date Defaults to Today

    As a clinic user, I want the visit date pre-filled with today's date so that recording a walk-in takes one
    field less.

  @FR-020 @priority:High
  Rule: FR-020: Stated Reason per Visit

    As a clinic user, I want a visit rejected without a description so that the history explains why the animal
    came in.

  @FR-021 @priority:Medium
  Rule: FR-021: Visit History in Context

    As a clinic user, I want a pet's recorded visits shown while I book a new one so that I can see whether this
    is a follow-up.

  @FR-022 @priority:High
  Rule: FR-022: Confirm Successful Changes

    As a clinic user, I want an explicit confirmation after every saved change so that I know the record was
    stored and not silently lost.

  @FR-023 @priority:High
  Rule: FR-023: Field-Level Correction

    As a clinic user, I want rejected input reported on the offending field with my other entries preserved so
    that I fix one field instead of retyping all.

  @FR-024 @priority:High
  Rule: FR-024: Plain-Language Error Page

    As a visitor, I want an unexpected failure to produce a readable message with a way back to the home page so
    that I am never stranded.

  @FR-025 @priority:Low
  Rule: FR-025: Error Page Demonstration

    As a visitor, I want a route that deliberately fails so that the error handling can be shown without
    breaking anything.
