package ai.unifiedprocess.petclinic.vet.domain;

import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;

import java.util.List;

import static ai.unifiedprocess.petclinic.jooq.Tables.SPECIALTIES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.VET_SPECIALTIES;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

@Repository
public class VetRepository {

    private final DSLContext dsl;

    VetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public int count() {
        return dsl.fetchCount(VETS);
    }

    public List<Vet> find(int offset, int limit) {
        var specialties = multiset(
                select(SPECIALTIES.NAME)
                        .from(VET_SPECIALTIES)
                        .join(SPECIALTIES).on(SPECIALTIES.ID.eq(VET_SPECIALTIES.SPECIALTY_ID))
                        .where(VET_SPECIALTIES.VET_ID.eq(VETS.ID))
                        .orderBy(lower(SPECIALTIES.NAME), SPECIALTIES.NAME))
                .convertFrom(names -> names.map(Records.mapping(name -> name)));
        return dsl.select(VETS.ID, VETS.FIRST_NAME, VETS.LAST_NAME, specialties)
                .from(VETS)
                .orderBy(lower(VETS.LAST_NAME), lower(VETS.FIRST_NAME), VETS.ID)
                .limit(limit)
                .offset(offset)
                .fetch(Records.mapping(Vet::new));
    }
}
