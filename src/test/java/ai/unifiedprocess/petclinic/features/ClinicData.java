package ai.unifiedprocess.petclinic.features;

import io.cucumber.spring.ScenarioScope;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static ai.unifiedprocess.demo.petclinic.database.Tables.OWNERS;
import static ai.unifiedprocess.demo.petclinic.database.Tables.PETS;
import static ai.unifiedprocess.demo.petclinic.database.Tables.SPECIALTIES;
import static ai.unifiedprocess.demo.petclinic.database.Tables.TYPES;
import static ai.unifiedprocess.demo.petclinic.database.Tables.VETS;
import static ai.unifiedprocess.demo.petclinic.database.Tables.VET_SPECIALTIES;
import static ai.unifiedprocess.demo.petclinic.database.Tables.VISITS;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.val;

/** What is on record: the Given steps write it, the Then steps compare it. */
@Component
@ScenarioScope
public class ClinicData {

    private static final List<Table<?>> TABLES =
            List.of(OWNERS, PETS, VISITS, TYPES, VETS, SPECIALTIES, VET_SPECIALTIES);

    private final DSLContext dsl;
    private Map<String, List<Record>> before;
    private boolean unreadable;

    public ClinicData(DSLContext dsl) {
        this.dsl = dsl;
    }

    DSLContext dsl() {
        return dsl;
    }

    // --- What changed -----------------------------------------------------------

    /** Called by every Given that writes: the comparison starts after it. */
    void prepared() {
        before = null;
    }

    /** Called by every When: remembers the data before the first action. */
    void rememberBeforeAction() {
        if (before == null && !unreadable) {
            before = snapshot();
        }
    }

    void markUnreadable() {
        unreadable = true;
    }

    Map<String, List<Record>> before() {
        if (before == null) {
            throw new IllegalStateException("The scenario compares data, but no When step came first");
        }
        return before;
    }

    Map<String, List<Record>> snapshot() {
        Map<String, List<Record>> snapshot = new LinkedHashMap<>();
        for (Table<?> table : TABLES) {
            snapshot.put(table.getName(),
                    new ArrayList<>(dsl.selectFrom(table).orderBy(table.fields()).fetch()));
        }
        return snapshot;
    }

    // --- Owners -----------------------------------------------------------------

    Integer ownerId(String fullName) {
        List<Integer> ids = dsl.select(OWNERS.ID).from(OWNERS)
                .where(concat(OWNERS.FIRST_NAME, val(" "), OWNERS.LAST_NAME).eq(fullName))
                .fetch(OWNERS.ID);
        if (ids.size() != 1) {
            throw new AssertionError("Expected one owner '" + fullName + "' on record, found " + ids.size());
        }
        return ids.getFirst();
    }

    void ownerOnRecord(String fullName, String address, String city, String telephone) {
        int space = fullName.indexOf(' ');
        String firstName = fullName.substring(0, space);
        String lastName = fullName.substring(space + 1);
        boolean exists = dsl.fetchExists(OWNERS, OWNERS.FIRST_NAME.eq(firstName).and(OWNERS.LAST_NAME.eq(lastName)));
        if (exists) {
            dsl.update(OWNERS)
                    .set(OWNERS.ADDRESS, address).set(OWNERS.CITY, city).set(OWNERS.TELEPHONE, telephone)
                    .where(OWNERS.ID.eq(ownerId(fullName)))
                    .and(OWNERS.ADDRESS.ne(address).or(OWNERS.CITY.ne(city)).or(OWNERS.TELEPHONE.ne(telephone)))
                    .execute();
        } else {
            dsl.insertInto(OWNERS, OWNERS.FIRST_NAME, OWNERS.LAST_NAME, OWNERS.ADDRESS, OWNERS.CITY, OWNERS.TELEPHONE)
                    .values(firstName, lastName, address, city, telephone)
                    .execute();
        }
        prepared();
    }

    void onlyTheseOwners(List<String> fullNames) {
        var others = concat(OWNERS.FIRST_NAME, val(" "), OWNERS.LAST_NAME).notIn(fullNames);
        List<Integer> removed = dsl.select(OWNERS.ID).from(OWNERS).where(others).fetch(OWNERS.ID);
        removePets(dsl.select(PETS.ID).from(PETS).where(PETS.OWNER_ID.in(removed)).fetch(PETS.ID));
        dsl.deleteFrom(OWNERS).where(OWNERS.ID.in(removed)).execute();
        prepared();
    }

    // --- Pets -------------------------------------------------------------------

    Integer petId(String petName, String owner) {
        return dsl.select(PETS.ID).from(PETS)
                .where(PETS.NAME.eq(petName)).and(PETS.OWNER_ID.eq(ownerId(owner)))
                .fetchSingle(PETS.ID);
    }

    Integer petId(String petName) {
        return dsl.select(PETS.ID).from(PETS).where(PETS.NAME.eq(petName)).fetchSingle(PETS.ID);
    }

    void petOnRecord(String owner, String name, LocalDate birthDate, String type) {
        Integer ownerId = ownerId(owner);
        Integer typeId = typeId(type);
        boolean asSpecified = dsl.fetchExists(PETS, PETS.OWNER_ID.eq(ownerId).and(PETS.NAME.eq(name))
                .and(PETS.BIRTH_DATE.eq(birthDate)).and(PETS.TYPE_ID.eq(typeId)));
        if (!asSpecified) {
            dsl.insertInto(PETS, PETS.NAME, PETS.BIRTH_DATE, PETS.TYPE_ID, PETS.OWNER_ID)
                    .values(name, birthDate, typeId, ownerId)
                    .execute();
        }
        prepared();
    }

    void onlyThesePets(String owner, List<String> names) {
        removePets(dsl.select(PETS.ID).from(PETS)
                .where(PETS.OWNER_ID.eq(ownerId(owner))).and(PETS.NAME.notIn(names)).fetch(PETS.ID));
        prepared();
    }

    List<String> petNames(String owner) {
        return dsl.select(PETS.NAME).from(PETS).where(PETS.OWNER_ID.eq(ownerId(owner))).fetch(PETS.NAME);
    }

    Integer typeId(String type) {
        return dsl.select(TYPES.ID).from(TYPES).where(TYPES.NAME.eq(type)).fetchSingle(TYPES.ID);
    }

    private void removePets(List<Integer> ids) {
        dsl.deleteFrom(VISITS).where(VISITS.PET_ID.in(ids)).execute();
        dsl.deleteFrom(PETS).where(PETS.ID.in(ids)).execute();
    }

    // --- Visits -----------------------------------------------------------------

    void removeVisits(Integer petId) {
        dsl.deleteFrom(VISITS).where(VISITS.PET_ID.eq(petId)).execute();
        prepared();
    }

    void visitOnRecord(Integer petId, LocalDate date, String description) {
        dsl.insertInto(VISITS, VISITS.PET_ID, VISITS.VISIT_DATE, VISITS.DESCRIPTION)
                .values(petId, date, description)
                .execute();
        prepared();
    }

    // --- Veterinarians ----------------------------------------------------------

    void removeVets() {
        dsl.deleteFrom(VET_SPECIALTIES).execute();
        dsl.deleteFrom(VETS).execute();
        prepared();
    }

    void vetOnRecord(String firstName, String lastName, List<String> specialties) {
        Integer vetId = dsl.insertInto(VETS, VETS.FIRST_NAME, VETS.LAST_NAME).values(firstName, lastName)
                .returning(VETS.ID).fetchSingle().getId();
        for (String specialty : specialties) {
            Integer specialtyId = dsl.select(SPECIALTIES.ID).from(SPECIALTIES)
                    .where(SPECIALTIES.NAME.eq(specialty)).fetchSingle(SPECIALTIES.ID);
            dsl.insertInto(VET_SPECIALTIES, VET_SPECIALTIES.VET_ID, VET_SPECIALTIES.SPECIALTY_ID)
                    .values(vetId, specialtyId).execute();
        }
        prepared();
    }
}
