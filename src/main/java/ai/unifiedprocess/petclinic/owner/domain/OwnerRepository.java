package ai.unifiedprocess.petclinic.owner.domain;

import ai.unifiedprocess.petclinic.shared.domain.RecordNotFoundException;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static ai.unifiedprocess.petclinic.jooq.Tables.OWNERS;
import static ai.unifiedprocess.petclinic.jooq.Tables.PETS;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;

@Repository
public class OwnerRepository {

    private final DSLContext dsl;

    OwnerRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public int countByLastName(String beginning) {
        return dsl.fetchCount(OWNERS, lastNameBeginsWith(beginning));
    }

    public List<OwnerWithPetNames> findByLastName(String beginning, int offset, int limit) {
        var owner = row(OWNERS.ID, OWNERS.FIRST_NAME, OWNERS.LAST_NAME, OWNERS.ADDRESS, OWNERS.CITY, OWNERS.TELEPHONE)
                .mapping(Owner::new);
        var petNames = multiset(
                select(PETS.NAME)
                        .from(PETS)
                        .where(PETS.OWNER_ID.eq(OWNERS.ID))
                        .orderBy(lower(PETS.NAME)))
                .convertFrom(names -> names.map(Records.mapping(name -> name)));
        return dsl.select(owner, petNames)
                .from(OWNERS)
                .where(lastNameBeginsWith(beginning))
                .orderBy(lower(OWNERS.LAST_NAME), lower(OWNERS.FIRST_NAME), OWNERS.ID)
                .limit(limit)
                .offset(offset)
                .fetch(Records.mapping(OwnerWithPetNames::new));
    }

    public Owner getById(long id) {
        return dsl.select(OWNERS.ID, OWNERS.FIRST_NAME, OWNERS.LAST_NAME, OWNERS.ADDRESS, OWNERS.CITY, OWNERS.TELEPHONE)
                .from(OWNERS)
                .where(OWNERS.ID.eq(id))
                .fetchOptional(Records.mapping(Owner::new))
                .orElseThrow(() -> new RecordNotFoundException("Owner", id));
    }

    /** Stores a new owner and returns the id that the database assigned. */
    @Transactional
    public long insert(Owner owner) {
        return dsl.insertInto(OWNERS)
                .set(OWNERS.FIRST_NAME, owner.firstName())
                .set(OWNERS.LAST_NAME, owner.lastName())
                .set(OWNERS.ADDRESS, owner.address())
                .set(OWNERS.CITY, owner.city())
                .set(OWNERS.TELEPHONE, owner.telephone())
                .returningResult(OWNERS.ID)
                .fetchSingle(OWNERS.ID);
    }

    @Transactional
    public void update(Owner owner) {
        dsl.update(OWNERS)
                .set(OWNERS.FIRST_NAME, owner.firstName())
                .set(OWNERS.LAST_NAME, owner.lastName())
                .set(OWNERS.ADDRESS, owner.address())
                .set(OWNERS.CITY, owner.city())
                .set(OWNERS.TELEPHONE, owner.telephone())
                .where(OWNERS.ID.eq(owner.id()))
                .execute();
    }

    private static Condition lastNameBeginsWith(String beginning) {
        return OWNERS.LAST_NAME.startsWithIgnoreCase(beginning);
    }
}
