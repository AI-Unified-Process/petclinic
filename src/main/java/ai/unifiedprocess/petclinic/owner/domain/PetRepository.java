package ai.unifiedprocess.petclinic.owner.domain;

import ai.unifiedprocess.petclinic.shared.domain.RecordNotFoundException;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.jooq.SelectField;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static ai.unifiedprocess.petclinic.jooq.Tables.PETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.PET_TYPES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VISITS;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.val;

@Repository
public class PetRepository {

    private static final SelectField<Pet> PET = row(PETS.ID, PETS.NAME, PETS.BIRTH_DATE,
            row(PETS.petTypes().ID, PETS.petTypes().NAME).mapping(PetType::new))
            .mapping(Pet::new);

    private static final SelectField<List<Visit>> VISITS_OF_PET = multiset(
            select(VISITS.VISIT_DATE, VISITS.DESCRIPTION)
                    .from(VISITS)
                    .where(VISITS.PET_ID.eq(PETS.ID))
                    .orderBy(VISITS.VISIT_DATE, VISITS.ID))
            .convertFrom(visits -> visits.map(Records.mapping(Visit::new)));

    private final DSLContext dsl;

    PetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public List<PetWithVisits> findByOwner(long ownerId) {
        return dsl.select(PET, VISITS_OF_PET)
                .from(PETS)
                .where(PETS.OWNER_ID.eq(ownerId))
                .orderBy(lower(PETS.NAME))
                .fetch(Records.mapping(PetWithVisits::new));
    }

    public PetWithVisits getByOwnerAndId(long ownerId, long petId) {
        return dsl.select(PET, VISITS_OF_PET)
                .from(PETS)
                .where(PETS.ID.eq(petId))
                .and(PETS.OWNER_ID.eq(ownerId))
                .fetchOptional(Records.mapping(PetWithVisits::new))
                .orElseThrow(() -> new RecordNotFoundException("Pet", petId));
    }

    /** Tells whether the owner has another pet with this name. The pet id is null for a new pet. */
    public boolean isNameUsedByAnotherPet(long ownerId, Long petId, String name) {
        return dsl.fetchExists(PETS,
                PETS.OWNER_ID.eq(ownerId)
                        .and(lower(PETS.NAME).eq(lower(val(name))))
                        .and(PETS.ID.isDistinctFrom(petId)));
    }

    public List<PetType> findTypes() {
        return dsl.select(PET_TYPES.ID, PET_TYPES.NAME)
                .from(PET_TYPES)
                .orderBy(lower(PET_TYPES.NAME), PET_TYPES.NAME)
                .fetch(Records.mapping(PetType::new));
    }

    @Transactional
    public void insert(long ownerId, Pet pet) {
        dsl.insertInto(PETS)
                .set(PETS.OWNER_ID, ownerId)
                .set(PETS.NAME, pet.name())
                .set(PETS.BIRTH_DATE, pet.birthDate())
                .set(PETS.TYPE_ID, pet.type().id())
                .execute();
    }

    @Transactional
    public void update(Pet pet) {
        dsl.update(PETS)
                .set(PETS.NAME, pet.name())
                .set(PETS.BIRTH_DATE, pet.birthDate())
                .set(PETS.TYPE_ID, pet.type().id())
                .where(PETS.ID.eq(pet.id()))
                .execute();
    }

    @Transactional
    public void insertVisit(long petId, Visit visit) {
        dsl.insertInto(VISITS)
                .set(VISITS.PET_ID, petId)
                .set(VISITS.VISIT_DATE, visit.date())
                .set(VISITS.DESCRIPTION, visit.description())
                .execute();
    }
}
