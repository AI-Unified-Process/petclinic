# Derivation notes

The feature files in `docs/features/` were derived from `docs/vision.md` and `docs/requirements.md` only.

## 1. Files and number of scenarios

"Examples" counts the rows of the Scenario Outlines. "Test runs" is scenarios plus examples. "With assumption" counts scenarios and outlines that carry `@assumption` themselves or through their rule.

| File | Scenarios | Outlines | Examples | Test runs | With assumption |
| --- | --- | --- | --- | --- | --- |
| `access_and_scope.feature` | 3 | 1 | 9 | 12 | 1 |
| `add_pet.feature` | 3 | 0 | 0 | 3 | 2 |
| `book_visit.feature` | 12 | 2 | 5 | 17 | 7 |
| `clinic_data.feature` | 10 | 2 | 5 | 15 | 12 |
| `failure_handling.feature` | 9 | 3 | 10 | 19 | 5 |
| `find_owners.feature` | 16 | 3 | 10 | 26 | 11 |
| `long_lists.feature` | 2 | 2 | 4 | 6 | 0 |
| `navigation.feature` | 1 | 3 | 25 | 26 | 3 |
| `owner_contact_details.feature` | 1 | 8 | 40 | 41 | 6 |
| `owner_record.feature` | 10 | 2 | 4 | 14 | 3 |
| `pet_details.feature` | 12 | 5 | 14 | 26 | 9 |
| `register_owner.feature` | 4 | 0 | 0 | 4 | 3 |
| `saving_changes.feature` | 6 | 3 | 15 | 21 | 5 |
| `update_owner.feature` | 4 | 1 | 5 | 9 | 3 |
| `update_pet.feature` | 3 | 1 | 3 | 6 | 2 |
| `vet_directory.feature` | 6 | 0 | 0 | 6 | 2 |
| `welcome_page.feature` | 2 | 0 | 0 | 2 | 1 |
| **Total (17 files)** | 104 | 36 | 149 | 253 | 75 |

## 2. Assumptions

There are 78. Each one stands as a comment at its scenario or rule in the named file.

### From general knowledge of the Spring PetClinic sample (46)

Written from memory, allowed by C-009. Nobody compared them with the source code of the sample.

- `access_and_scope`: a recorded visit cannot be changed. No requirement asks for it and the sample does not offer it.
- `add_pet`: after saving, the owner's record with the new pet is shown.
- `add_pet`: the heading is "New Pet", the owner's name is shown but cannot be changed, and the button is "Add Pet".
- `book_visit`: after saving, the owner's record with the new visit is shown.
- `book_visit`: a description that consists only of spaces counts as missing. The message is "must not be blank".
- `book_visit`: a description has at most 255 characters, as in the sample database.
- `book_visit`: every date is accepted, in the past (a late entry), in the future (an announced visit), and before the birth date of the pet.
- `book_visit`: the heading is "New Visit". The pet is shown with name, birth date, type, and owner for reading only. The fields are "Date" and "Description", the button is "Add Visit", and the history has the heading "Previous Visits".
- `clinic_data`: kinds of records, details, and lengths follow the sample database (its variant with lengths). The requirements name the details of owners, pets, and visits, but no length. A telephone number has 20 characters in storage although the form accepts only 10 digits.
- `clinic_data`: the number of records on each side of a relation follows the sample.
- `failure_handling`: the heading of the error page is "Something happened..." and the demonstration shows the message below.
- `find_owners`: the jump also applies to an empty search when the clinic has only one owner, FR-008 goes before FR-009.
- `find_owners`: the message is "has not been found" and is shown at the field "Last Name".
- `find_owners`: an empty search in a clinic without owners is reported like any other search without a match.
- `find_owners`: the heading is "Owners" and the columns are "Name", "Address", "City", "Telephone", and "Pets".
- `find_owners`: the screen has the heading "Find Owners", one field "Last Name", and the buttons "Find Owner" and "Add Owner".
- `find_owners`: a registration is started from the search screen, because a caller who is not found is usually new.
- `navigation`: the menu entries are labelled "Home", "Find Owners", "Veterinarians", and "Error", in this order.
- `navigation`: the failure demonstration (FR-025) has its own menu entry "Error".
- `navigation`: each screen has an address of its own that can be opened directly. The addresses follow the sample, but the vet directory is "/vets" and not "/vets.html".
- `navigation`: the list of search results has the address "/owners" with the search term in the query parameter "lastName", so that a list can be reloaded.
- `owner_contact_details`: a value that consists only of spaces counts as missing.
- `owner_contact_details`: the message for a missing text value is "must not be blank".
- `owner_contact_details`: the message is "Telephone must be a 10-digit number".
- `owner_contact_details`: the maximum lengths are first name 30, last name 30, address 255, city 80, as in the sample database.
- `owner_record`: headings are "Owner Information" and "Pets and Visits". Actions are "Edit Owner" and "Add New Pet" once, and "Edit Pet" and "Add Visit" at each pet.
- `owner_record`: labels are "Name", "Address", "City", "Telephone" for the owner, "Name", "Birth Date", "Type" for a pet, and "Visit Date", "Description" for a visit.
- `owner_record`: dates are shown as year-month-day on every screen, for example 2013-01-04.
- `pet_details`: names that differ only in upper and lower case count as the same name.
- `pet_details`: the message is "is already in use".
- `pet_details`: the message for a text that is not a date is "invalid date", also for the visit date.
- `pet_details`: name, birth date, and type are all mandatory. FR-014 names the three details but does not say so.
- `pet_details`: the message for a missing value is "is required". A name that consists only of spaces counts as missing.
- `pet_details`: a pet name has at most 30 characters, as in the sample database.
- `register_owner`: after the registration the new owner's record is shown, so that a pet can be added at once.
- `register_owner`: two owners may have the same name, and even the same details. The application does not warn.
- `register_owner`: the heading is "Owner", the fields are as listed below, and the button is "Add Owner".
- `saving_changes`: the texts of the confirmations are the original ones, including their wording.
- `update_owner`: after saving, the owner's record with the new details is shown.
- `update_owner`: when two users change the same owner at the same time, the last save wins without a warning.
- `update_owner`: the heading is "Owner", the fields are those of the registration, and the button is "Update Owner".
- `update_pet`: after saving, the owner's record with the corrected pet is shown.
- `update_pet`: the heading is "Pet", the owner's name is shown but cannot be changed, and the button is "Update Pet".
- `vet_directory`: a veterinarian without a specialty is listed with the word "none".
- `vet_directory`: the heading is "Veterinarians" and the columns are "Name" (first name, then last name) and "Specialties".
- `welcome_page`: the clinic is called "PetClinic", the heading is "Welcome", and a picture of pets is shown.

### Own decisions (32)

- `add_pet`: no pet type is selected at the start, so that nobody saves a wrong type by accident.
- `book_visit`: a longer description is rejected with "must have at most 255 characters".
- `book_visit`: the user may not clear the date. The message is "is required". FR-018 names the date but not what happens without it.
- `clinic_data`: every detail is mandatory in the database. The sample allows some empty values.
- `clinic_data`: the database backs up the rule of FR-015 about different pet names. NFR-011 allows this but does not demand it.
- `clinic_data`: the database applies the rule without regard to upper and lower case, as the form does.
- `clinic_data`: the names of specialties and pet types are unique, and a veterinarian holds the same specialty only once. Owners and veterinarians may have equal names.
- `clinic_data`: the database setup loads the reference data of the sample, because the application has no screens for it.
- `clinic_data`: no owners, pets, or visits are delivered. Every scenario states the records it needs.
- `failure_handling`: the way back is a link with the text "Home".
- `failure_handling`: if the message of a failure is itself technical, for example from the database, a general text replaces it. NFR-004 asks for the failure message, but also forbids technical detail.
- `failure_handling`: an address with an unknown number leads to the error page with a clear message. The sample uses a longer text. A pet under the wrong owner counts as unknown.
- `failure_handling`: an address that does not exist gives the message "Page not found" in the application frame, with the link "Home".
- `find_owners`: spaces before and after the search term are ignored. The sample does not do this.
- `find_owners`: every character of the search term is taken literally, there are no wildcards.
- `find_owners`: a search term that consists only of spaces counts as empty.
- `find_owners`: upper and lower case do not influence any alphabetical order in the application.
- `find_owners`: owners with the same last and first name are listed in the order of their registration. Veterinarians with the same name are listed in the order in which they were loaded.
- `find_owners`: several pet names are separated by a comma and a space.
- `owner_contact_details`: a missing telephone number gets only this message, and not the one about the 10 digits too. The sample shows both.
- `owner_contact_details`: a text that is too long is rejected at the field with "must have at most <maximum> characters". It is not cut off. The sample does not check this in the form.
- `owner_contact_details`: spaces before and after a value are removed before it is checked and saved, on all forms. This keeps search and order reliable.
- `owner_record`: visits of one pet on the same date are listed in the order in which they were recorded.
- `pet_details`: the rule also holds when two users save at the same moment. The form of the second user reports the name as usual, it is not an unexpected failure.
- `pet_details`: the message is "must not be in the future". The sample shows a general text about an invalid date, which does not say what is wrong.
- `pet_details`: the type is mandatory in a correction too. The sample checks it only for a new pet.
- `pet_details`: a longer name is rejected with "must have at most 30 characters".
- `saving_changes`: the confirmation is shown on the owner's record and disappears without an action of the user. How long it stays is open.
- `saving_changes`: a wrong entry stays in its field, so that the user can correct it instead of entering it again.
- `saving_changes`: all wrong fields are reported together, each with its own message.
- `saving_changes`: a user leaves a form through the menu or the browser. There is no cancel button, as in the sample, and no question about unsaved entries.
- `vet_directory`: several specialties are separated by a comma and a space.

## 3. Requirements that are not expressed in Gherkin

All 25 functional requirements are covered. These are not, because they describe how the software is built or how the team works. The application shows no behaviour that a scenario could honestly check:

- NFR-006, NFR-007, NFR-008, NFR-013: rules for tests, traceability, and the way of working. The tags on features, rules, and scenarios support NFR-008.
- NFR-010, NFR-012: code structure and transaction boundary. They need a structure check in the build.
- C-001 to C-007: platform, frameworks, persistence, database, schema ownership, Docker. They need the build configuration.
- C-008: a rule about which document wins, not about the application.

Only partly expressed:

- NFR-009: `clinic_data.feature` states the data and its rules. Exact column types, and table and column names, are left to the second team.
- NFR-011: the effect is described (message at the field). That there is exactly one implementation is a code rule.
- NFR-004: the log and the browser output are checked only for the demonstrated failure.
- C-009: tagged where a sample detail is used. Parity as a whole cannot be checked by a scenario.

## 4. Contradictions and gaps in the requirements

Contradictions:

- The vision wants to find an owner from "the fragment of a name". FR-007 searches only the beginning of the last name. The features follow FR-007.
- FR-008 and FR-009 collide when the clinic has only one owner. The features open the record.
- NFR-004 wants the failure message on the error page and forbids technical detail. A failure message can be technical. The features replace such a message.
- FR-018 says "book", the vision puts appointments out of scope. The features treat a visit as a record with any date.
- C-009 asks for parity with the sample. FR-007 documents a deviation, but other requirements (NFR-001 without pages, NFR-005) deviate from the sample without calling it a deviation.
- NFR-009 expects that the specification states every type, length, key, and uniqueness constraint. The two documents state none of them.

Gaps:

- No field lengths, message texts, labels, screen layouts, or screen addresses.
- Not stated which pet details are mandatory, and whether a visit date is mandatory or limited.
- Not stated whether pet names are compared with or without regard to case.
- Not stated how the clinic's pet types, specialties, and veterinarians are named, and whether a new installation contains data.
- Nothing about simultaneous changes, unknown records, or unknown addresses.
- Nothing about the order of equal names or of visits on the same date.
- FR-006 does not say what happens with spaces around a number. The features remove them first.
- Not decided here and still open: the time zone of "today" (the server's is the natural choice), the time a confirmation stays visible, the language and accessibility of the screens, and thresholds for response time. The requirements themselves name the missing thresholds.
