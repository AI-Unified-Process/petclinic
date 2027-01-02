package ai.unifiedprocess.petclinic.owner.domain;

import static ai.unifiedprocess.petclinic.jooq.Tables.VISITS;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class VisitRepository {

    private final DSLContext dsl;

    VisitRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Transactional
    public void insert(int petId, Visit visit) {
        dsl.insertInto(VISITS)
                .set(VISITS.VISIT_DATE, visit.date())
                .set(VISITS.DESCRIPTION, visit.description())
                .set(VISITS.PET_ID, petId)
                .execute();
    }
}
