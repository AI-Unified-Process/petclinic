package ai.unifiedprocess.petclinic.owner.domain;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static ai.unifiedprocess.petclinic.database.Tables.PETS;
import static ai.unifiedprocess.petclinic.database.Tables.TYPES;
import static ai.unifiedprocess.petclinic.database.Tables.VISITS;
import static org.jooq.impl.DSL.collation;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.val;

@Repository
@Transactional(readOnly = true)
public class PetRepository {

    private final DSLContext dsl;

    PetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public List<Pet> findByOwner(int ownerId) {
        return find(PETS.OWNER_ID.eq(ownerId));
    }

    /** Empty also when the pet exists but belongs to another owner (UC-009 BR-003). */
    public Optional<Pet> findByIdAndOwner(int petId, int ownerId) {
        return find(PETS.ID.eq(petId).and(PETS.OWNER_ID.eq(ownerId))).stream().findFirst();
    }

    /** UC-005 BR-002: pets by name; BR-001: visits by date, those of one day in the order of booking. */
    private List<Pet> find(Condition condition) {
        return dsl.select(
                        PETS.ID,
                        row(PETS.NAME, PETS.BIRTH_DATE, row(TYPES.ID, TYPES.NAME).mapping(PetType::new))
                                .mapping(PetDetails::new),
                        multiset(select(VISITS.VISIT_DATE, VISITS.DESCRIPTION)
                                .from(VISITS)
                                .where(VISITS.PET_ID.eq(PETS.ID))
                                .orderBy(VISITS.VISIT_DATE, VISITS.ID))
                                .convertFrom(visits -> visits.map(Records.mapping(Visit::new))))
                .from(PETS)
                .join(TYPES).on(TYPES.ID.eq(PETS.TYPE_ID))
                .where(condition)
                .orderBy(PETS.NAME.collate(collation("und-x-icu")), PETS.ID)
                .fetch(Records.mapping(Pet::new));
    }

    /** UC-007 BR-007 */
    public List<PetType> findTypes() {
        return dsl.select(TYPES.ID, TYPES.NAME)
                .from(TYPES)
                .orderBy(TYPES.NAME.collate(collation("und-x-icu")))
                .fetch(Records.mapping(PetType::new));
    }

    /**
     * UC-007 BR-001, UC-008 BR-001: whether the owner has a pet with this name, whatever its case.
     *
     * @param exceptPetId the pet being edited, or {@code null} for a new one
     */
    public boolean isNameTaken(int ownerId, String name, Integer exceptPetId) {
        return dsl.fetchExists(PETS,
                PETS.OWNER_ID.eq(ownerId)
                        .and(lower(PETS.NAME).eq(lower(val(name))))
                        .and(exceptPetId == null ? noCondition() : PETS.ID.ne(exceptPetId)));
    }

    /** @throws PetNameTakenException when another user took the name meanwhile */
    @Transactional
    public void insert(int ownerId, PetDetails pet) {
        try {
            dsl.insertInto(PETS)
                    .set(PETS.OWNER_ID, ownerId)
                    .set(PETS.NAME, pet.name())
                    .set(PETS.BIRTH_DATE, pet.birthDate())
                    .set(PETS.TYPE_ID, pet.type().id())
                    .execute();
        } catch (DuplicateKeyException e) {
            throw new PetNameTakenException(e);
        }
    }

    /** @throws PetNameTakenException when another user took the name meanwhile */
    @Transactional
    public void update(int petId, PetDetails pet) {
        try {
            dsl.update(PETS)
                    .set(PETS.NAME, pet.name())
                    .set(PETS.BIRTH_DATE, pet.birthDate())
                    .set(PETS.TYPE_ID, pet.type().id())
                    .where(PETS.ID.eq(petId))
                    .execute();
        } catch (DuplicateKeyException e) {
            throw new PetNameTakenException(e);
        }
    }
}
