# Use Case: View Veterinarians

## Overview

**Use Case ID:** UC-002  
**Use Case Name:** View Veterinarians  
**Primary Actor:** Visitor, Clinic User  
**Goal:** Browse the list of veterinarians employed at the clinic along with their specialties.  
**Trigger:** A Visitor or Clinic User wants to know which veterinarians work at the clinic and what they treat.  
**Status:** Implemented  
**Requirements:** [FR-003, NFR-001, NFR-002, NFR-003, C-010, C-011](../requirements.md)

## Preconditions

_None — the list relies on no prior state; a clinic without veterinarians is handled in A1._

## Main Success Scenario

1. Visitor clicks the "Veterinarians" link in the navigation bar.
2. System retrieves the first set of veterinarians, sorted by name (BR-004).
3. System renders the veterinarians grid showing, for each vet, the first name, last name, and a comma-separated list of
   specialties (or "none" if no specialties are held).
4. While veterinarians remain that are not yet loaded, the system fetches and appends the next chunk of veterinarians
   (BR-001) as the Visitor scrolls toward the end of the grid, until all entries have been loaded.

## Alternative Flows

### A1: No Veterinarians Registered

**Trigger:** The clinic has no veterinarians recorded (step 2).  
**Flow:**

1. System renders the veterinarians grid with no rows.
2. Use case ends.

### A2: Veterinarians Cannot Be Retrieved

**Trigger:** The system fails to retrieve the veterinarians (step 2).  
**Flow:**

1. System shows the application error view instead of the veterinarians grid (UC-010 A2).
2. Use case ends.

### A3: Further Veterinarians Cannot Be Retrieved

**Trigger:** The system fails to retrieve the next chunk of veterinarians while the Visitor scrolls (step 4).  
**Flow:**

1. System replaces the partially loaded veterinarians grid with the application error view inside the application
   shell (UC-010 BR-002), showing the generic message "An unexpected error occurred. Please try again later." and no
   technical details (UC-010 BR-003).
2. Use case ends.

## Postconditions

### Success Postconditions

- The veterinarians grid is rendered with all loaded entries.
- No data is modified.

### Failure Postconditions

- An empty or incomplete list is never presented as the clinic's veterinarians.

## Business Rules

### BR-001: Lazy Loading

The veterinarians grid fetches its rows from the backend as the user scrolls, with no page controls. The number of rows per fetch is not fixed, but each fetch, the first one (step 2) and every one while scrolling (step 4), returns at most 50 veterinarians, regardless of how many veterinarians the clinic has. Step 4 takes place only while veterinarians remain that are not yet loaded; when the clinic has 50 veterinarians or fewer, the first fetch returns all of them and step 4 does not occur ([NFR-001, NFR-002](../requirements.md)).

### BR-002: Specialty Ordering

A vet's specialties are listed alphabetically by name ([NFR-003](../requirements.md)).

### BR-003: Anonymous Access

UC-001 BR-001 applies to the Veterinarians view as well ([C-010](../requirements.md)).

### BR-004: Veterinarian Ordering

The veterinarians grid is sorted by last name, vets with the same last name by first name, and vets with the same last
and first name by their unique identifier in ascending order, so the order is fully defined and stays the same while the
user scrolls ([NFR-003](../requirements.md)).
