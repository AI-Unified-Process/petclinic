package ai.unifiedprocess.petclinic.vet.domain;

import static ai.unifiedprocess.demo.petclinic.database.Tables.SPECIALTIES;
import static ai.unifiedprocess.demo.petclinic.database.Tables.VETS;
import static ai.unifiedprocess.demo.petclinic.database.Tables.VET_SPECIALTIES;
import static org.jooq.Records.mapping;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

import java.util.stream.Stream;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Reads the veterinarians with their specialties (UC-002). */
@Repository
@Transactional(readOnly = true)
public class VetRepository {

    /** UC-002 BR-001: the most veterinarians a single fetch returns. */
    public static final int MAX_FETCH_SIZE = 50;

    private final DSLContext dsl;

    public VetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    /**
     * One chunk of veterinarians for the lazy grid, specialties pre-joined so the
     * grid never queries per row.
     */
    // UC-002 BR-001: a fetch returns at most 50 vets, whatever the limit asked.
    public Stream<Vet> findPage(int offset, int limit) {
        return dsl.select(VETS.ID, VETS.FIRST_NAME, VETS.LAST_NAME,
                multiset(select(SPECIALTIES.NAME)
                        .from(VET_SPECIALTIES)
                        .join(SPECIALTIES).on(SPECIALTIES.ID.eq(VET_SPECIALTIES.SPECIALTY_ID))
                        .where(VET_SPECIALTIES.VET_ID.eq(VETS.ID))
                        // UC-002 BR-002: a vet's specialties alphabetically by name.
                        .orderBy(SPECIALTIES.NAME.asc()))
                        .convertFrom(specialties -> specialties.getValues(SPECIALTIES.NAME)))
                .from(VETS)
                // UC-002 BR-004: by last name, then first name, then id.
                .orderBy(VETS.LAST_NAME.asc(), VETS.FIRST_NAME.asc(), VETS.ID.asc())
                .offset(offset)
                .limit(Math.min(limit, MAX_FETCH_SIZE))
                .fetch(mapping(Vet::new))
                .stream();
    }

    /** The number of veterinarians the clinic has. */
    public int count() {
        return dsl.fetchCount(VETS);
    }
}
