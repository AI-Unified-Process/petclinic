package ai.unifiedprocess.petclinic.vet.domain;

import static ai.unifiedprocess.demo.petclinic.database.tables.Specialties.SPECIALTIES;
import static ai.unifiedprocess.demo.petclinic.database.tables.VetSpecialties.VET_SPECIALTIES;
import static ai.unifiedprocess.demo.petclinic.database.tables.Vets.VETS;
import static org.jooq.Records.mapping;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

import java.util.stream.Stream;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Reads the veterinarians and their specialties for the vet directory (UC-002). */
@Repository
@Transactional(readOnly = true)
public class VetRepository {

    /** Most veterinarians a single fetch returns (UC-002 BR-001). */
    public static final int MAX_FETCH_SIZE = 50;

    private final DSLContext dsl;

    public VetRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    /**
     * One chunk of the vet directory, each vet with their specialties.
     *
     * @param offset index of the first vet to return
     * @param limit number of vets wanted; capped at {@link #MAX_FETCH_SIZE}
     */
    public Stream<Vet> findPage(int offset, int limit) {
        return dsl.select(
                        VETS.ID,
                        VETS.FIRST_NAME,
                        VETS.LAST_NAME,
                        multiset(
                                select(SPECIALTIES.NAME)
                                        .from(VET_SPECIALTIES)
                                        .join(SPECIALTIES)
                                        .on(SPECIALTIES.ID.eq(VET_SPECIALTIES.SPECIALTY_ID))
                                        .where(VET_SPECIALTIES.VET_ID.eq(VETS.ID))
                                        // UC-002 BR-002: a vet's specialties alphabetically by name.
                                        .orderBy(SPECIALTIES.NAME.asc()))
                                .convertFrom(r -> r.map(mapping(name -> name))))
                .from(VETS)
                // UC-002 BR-004: last name, then first name, then id - a total order.
                .orderBy(VETS.LAST_NAME.asc(), VETS.FIRST_NAME.asc(), VETS.ID.asc())
                .offset(offset)
                // UC-002 BR-001: no fetch returns more than 50 veterinarians.
                .limit(Math.min(limit, MAX_FETCH_SIZE))
                .fetch(mapping(Vet::new))
                .stream();
    }

    /** Number of veterinarians the clinic has; sizes the lazy grid (UC-002 BR-001). */
    public int count() {
        return dsl.fetchCount(VETS);
    }
}
