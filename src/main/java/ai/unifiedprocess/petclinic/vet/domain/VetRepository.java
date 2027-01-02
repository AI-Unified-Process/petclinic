package ai.unifiedprocess.petclinic.vet.domain;

import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static ai.unifiedprocess.petclinic.database.Tables.SPECIALTIES;
import static ai.unifiedprocess.petclinic.database.Tables.VETS;
import static ai.unifiedprocess.petclinic.database.Tables.VET_SPECIALTIES;
import static org.jooq.impl.DSL.collation;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
public class VetRepository {

    private final DSLContext dsl;

    VetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public int count() {
        return dsl.fetchCount(VETS);
    }

    /** UC-002 BR-004: by last name, then first name; BR-002: specialties by name. */
    public List<Vet> find(int offset, int limit) {
        var alphabetical = collation("und-x-icu");
        return dsl.select(
                        VETS.ID,
                        VETS.FIRST_NAME,
                        VETS.LAST_NAME,
                        multiset(select(SPECIALTIES.NAME)
                                .from(VET_SPECIALTIES)
                                .join(SPECIALTIES).on(SPECIALTIES.ID.eq(VET_SPECIALTIES.SPECIALTY_ID))
                                .where(VET_SPECIALTIES.VET_ID.eq(VETS.ID))
                                .orderBy(SPECIALTIES.NAME.collate(alphabetical)))
                                .convertFrom(names -> names.getValues(SPECIALTIES.NAME)))
                .from(VETS)
                .orderBy(VETS.LAST_NAME.collate(alphabetical), VETS.FIRST_NAME.collate(alphabetical), VETS.ID)
                .offset(offset)
                .limit(limit)
                .fetch(Records.mapping(Vet::new));
    }
}
