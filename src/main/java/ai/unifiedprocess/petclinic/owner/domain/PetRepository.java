package ai.unifiedprocess.petclinic.owner.domain;

import static ai.unifiedprocess.petclinic.jooq.Tables.PETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.TYPES;
import static org.jooq.Records.mapping;
import static org.jooq.impl.DSL.noCondition;

import ai.unifiedprocess.petclinic.system.domain.Alphabetical;
import ai.unifiedprocess.petclinic.system.domain.ResourceNotFoundException;
import java.util.List;
import org.jooq.DSLContext;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PetRepository {

    private final DSLContext dsl;

    PetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    /** UC-007 BR-007. */
    public List<PetType> findTypes() {
        return dsl.select(TYPES.ID, TYPES.NAME)
                .from(TYPES)
                .orderBy(Alphabetical.by(TYPES.NAME))
                .fetch(mapping(PetType::new));
    }

    /**
     * UC-007 BR-001: whether another pet of the owner has the name, whatever its case.
     *
     * @param petId the pet that is being edited and not compared against itself, or {@code null} for a new pet
     */
    public boolean isNameTaken(int ownerId, String name, Integer petId) {
        return dsl.fetchExists(PETS,
                PETS.OWNER_ID.eq(ownerId),
                PETS.NAME.equalIgnoreCase(name),
                petId == null ? noCondition() : PETS.ID.ne(petId));
    }

    @Transactional
    public void insert(int ownerId, PetDetails pet) {
        try {
            dsl.insertInto(PETS)
                    .set(PETS.NAME, pet.name())
                    .set(PETS.BIRTH_DATE, pet.birthDate())
                    .set(PETS.TYPE_ID, pet.type().id())
                    .set(PETS.OWNER_ID, ownerId)
                    .execute();
        } catch (DuplicateKeyException e) {
            throw new PetNameTakenException(e);
        }
    }

    /** UC-008: the values submitted last win, so every detail is written. */
    @Transactional
    public void update(int petId, PetDetails pet) {
        int updated;
        try {
            updated = dsl.update(PETS)
                    .set(PETS.NAME, pet.name())
                    .set(PETS.BIRTH_DATE, pet.birthDate())
                    .set(PETS.TYPE_ID, pet.type().id())
                    .where(PETS.ID.eq(petId))
                    .execute();
        } catch (DuplicateKeyException e) {
            throw new PetNameTakenException(e);
        }
        if (updated == 0) {
            throw ResourceNotFoundException.pet();
        }
    }
}
