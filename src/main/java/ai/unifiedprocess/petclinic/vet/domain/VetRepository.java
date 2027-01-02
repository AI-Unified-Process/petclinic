package ai.unifiedprocess.petclinic.vet.domain;

import static ai.unifiedprocess.petclinic.jooq.Tables.SPECIALTIES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.VET_SPECIALTIES;
import static org.jooq.Records.mapping;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

import ai.unifiedprocess.petclinic.system.domain.Alphabetical;
import java.util.List;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class VetRepository {

    private final DSLContext dsl;

    VetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    /** UC-002 BR-001, BR-002, BR-004: one scroll step of the directory. */
    public List<Vet> findAll(int offset, int limit) {
        return dsl.select(VETS.ID, VETS.FIRST_NAME, VETS.LAST_NAME,
                        multiset(select(SPECIALTIES.NAME)
                                .from(VET_SPECIALTIES)
                                .join(SPECIALTIES).on(SPECIALTIES.ID.eq(VET_SPECIALTIES.SPECIALTY_ID))
                                .where(VET_SPECIALTIES.VET_ID.eq(VETS.ID))
                                .orderBy(Alphabetical.by(SPECIALTIES.NAME)))
                                .convertFrom(names -> names.getValues(SPECIALTIES.NAME)))
                .from(VETS)
                .orderBy(Alphabetical.by(VETS.LAST_NAME), Alphabetical.by(VETS.FIRST_NAME), VETS.ID)
                .offset(offset)
                .limit(limit)
                .fetch(mapping(Vet::new));
    }

    public int count() {
        return dsl.fetchCount(VETS);
    }
}
