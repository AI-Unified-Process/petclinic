package ai.unifiedprocess.petclinic.owner.domain;

import static ai.unifiedprocess.petclinic.jooq.Tables.OWNERS;
import static ai.unifiedprocess.petclinic.jooq.Tables.PETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.TYPES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VISITS;
import static org.jooq.Records.mapping;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;

import ai.unifiedprocess.petclinic.system.domain.Alphabetical;
import ai.unifiedprocess.petclinic.system.domain.ResourceNotFoundException;
import java.util.List;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.SelectField;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class OwnerRepository {

    private static final SelectField<ContactDetails> CONTACT =
            row(OWNERS.FIRST_NAME, OWNERS.LAST_NAME, OWNERS.ADDRESS, OWNERS.CITY, OWNERS.TELEPHONE)
                    .mapping(ContactDetails::new);

    private final DSLContext dsl;

    OwnerRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    /** UC-004 BR-002, BR-004: one scroll step of the owners whose last name starts with the given text. */
    public List<OwnerListEntry> findByLastName(String start, int offset, int limit) {
        return dsl.select(OWNERS.ID, CONTACT,
                        multiset(select(PETS.NAME)
                                .from(PETS)
                                .where(PETS.OWNER_ID.eq(OWNERS.ID))
                                .orderBy(Alphabetical.by(PETS.NAME), PETS.ID))
                                .convertFrom(names -> names.getValues(PETS.NAME)))
                .from(OWNERS)
                .where(lastNameStartsWith(start))
                .orderBy(Alphabetical.by(OWNERS.LAST_NAME), Alphabetical.by(OWNERS.FIRST_NAME), OWNERS.ID)
                .offset(offset)
                .limit(limit)
                .fetch(mapping(OwnerListEntry::new));
    }

    public int countByLastName(String start) {
        return dsl.fetchCount(OWNERS, lastNameStartsWith(start));
    }

    /** UC-005: the owner with the pets by name (BR-002) and the visits by date, then order of booking (BR-001). */
    public Owner get(int id) {
        return dsl.select(OWNERS.ID, CONTACT,
                        multiset(select(PETS.ID,
                                row(PETS.NAME, PETS.BIRTH_DATE, row(TYPES.ID, TYPES.NAME).mapping(PetType::new))
                                        .mapping(PetDetails::new),
                                multiset(select(VISITS.VISIT_DATE, VISITS.DESCRIPTION)
                                        .from(VISITS)
                                        .where(VISITS.PET_ID.eq(PETS.ID))
                                        .orderBy(VISITS.VISIT_DATE, VISITS.ID))
                                        .convertFrom(visits -> visits.map(mapping(Visit::new))))
                                .from(PETS)
                                .join(TYPES).on(TYPES.ID.eq(PETS.TYPE_ID))
                                .where(PETS.OWNER_ID.eq(OWNERS.ID))
                                .orderBy(Alphabetical.by(PETS.NAME), PETS.ID))
                                .convertFrom(pets -> pets.map(mapping(Pet::new))))
                .from(OWNERS)
                .where(OWNERS.ID.eq(id))
                .fetchOptional(mapping(Owner::new))
                .orElseThrow(ResourceNotFoundException::owner);
    }

    /** UC-003 BR-003: the database assigns the identifier. */
    @Transactional
    public int insert(ContactDetails contact) {
        return dsl.insertInto(OWNERS)
                .set(OWNERS.FIRST_NAME, contact.firstName())
                .set(OWNERS.LAST_NAME, contact.lastName())
                .set(OWNERS.ADDRESS, contact.address())
                .set(OWNERS.CITY, contact.city())
                .set(OWNERS.TELEPHONE, contact.telephone())
                .returningResult(OWNERS.ID)
                .fetchSingle()
                .value1();
    }

    /** UC-006: the values submitted last win, so every contact detail is written. */
    @Transactional
    public void update(int id, ContactDetails contact) {
        int updated = dsl.update(OWNERS)
                .set(OWNERS.FIRST_NAME, contact.firstName())
                .set(OWNERS.LAST_NAME, contact.lastName())
                .set(OWNERS.ADDRESS, contact.address())
                .set(OWNERS.CITY, contact.city())
                .set(OWNERS.TELEPHONE, contact.telephone())
                .where(OWNERS.ID.eq(id))
                .execute();
        if (updated == 0) {
            throw ResourceNotFoundException.owner();
        }
    }

    /** UC-004 BR-001: case-insensitive, and % and _ are ordinary characters. */
    private static Condition lastNameStartsWith(String start) {
        return OWNERS.LAST_NAME.startsWithIgnoreCase(start);
    }
}
