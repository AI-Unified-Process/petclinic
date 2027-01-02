package ai.unifiedprocess.petclinic.owner.domain;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.SelectField;
import org.jooq.Records;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static ai.unifiedprocess.petclinic.database.Tables.OWNERS;
import static ai.unifiedprocess.petclinic.database.Tables.PETS;
import static org.jooq.impl.DSL.collation;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
public class OwnerRepository {

    private static final SelectField<ContactDetails> CONTACT =
            row(OWNERS.FIRST_NAME, OWNERS.LAST_NAME, OWNERS.ADDRESS, OWNERS.CITY, OWNERS.TELEPHONE)
                    .mapping(ContactDetails::new);

    private final DSLContext dsl;

    OwnerRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public int countByLastName(String start) {
        return dsl.fetchCount(OWNERS, lastNameStartsWith(start));
    }

    /** UC-004 BR-004: by last name, then first name; the pets by name. */
    public List<OwnerListEntry> findByLastName(String start, int offset, int limit) {
        var alphabetical = collation("und-x-icu");
        return dsl.select(
                        row(OWNERS.ID, CONTACT).mapping(Owner::new),
                        multiset(select(PETS.NAME)
                                .from(PETS)
                                .where(PETS.OWNER_ID.eq(OWNERS.ID))
                                .orderBy(PETS.NAME.collate(alphabetical)))
                                .convertFrom(names -> names.getValues(PETS.NAME)))
                .from(OWNERS)
                .where(lastNameStartsWith(start))
                .orderBy(OWNERS.LAST_NAME.collate(alphabetical), OWNERS.FIRST_NAME.collate(alphabetical), OWNERS.ID)
                .offset(offset)
                .limit(limit)
                .fetch(Records.mapping(OwnerListEntry::new));
    }

    public Optional<Owner> findById(int id) {
        return dsl.select(OWNERS.ID, CONTACT)
                .from(OWNERS)
                .where(OWNERS.ID.eq(id))
                .fetchOptional(Records.mapping(Owner::new));
    }

    /** @return the identifier assigned to the new owner (UC-003 BR-003) */
    @Transactional
    public int insert(ContactDetails contact) {
        return dsl.insertInto(OWNERS)
                .set(OWNERS.FIRST_NAME, contact.firstName())
                .set(OWNERS.LAST_NAME, contact.lastName())
                .set(OWNERS.ADDRESS, contact.address())
                .set(OWNERS.CITY, contact.city())
                .set(OWNERS.TELEPHONE, contact.telephone())
                .returningResult(OWNERS.ID)
                .fetchSingle(OWNERS.ID);
    }

    @Transactional
    public void update(int id, ContactDetails contact) {
        dsl.update(OWNERS)
                .set(OWNERS.FIRST_NAME, contact.firstName())
                .set(OWNERS.LAST_NAME, contact.lastName())
                .set(OWNERS.ADDRESS, contact.address())
                .set(OWNERS.CITY, contact.city())
                .set(OWNERS.TELEPHONE, contact.telephone())
                .where(OWNERS.ID.eq(id))
                .execute();
    }

    /** UC-004 BR-001: case-insensitive; a wildcard in the term is an ordinary character. */
    private static Condition lastNameStartsWith(String start) {
        return OWNERS.LAST_NAME.startsWithIgnoreCase(start);
    }
}
