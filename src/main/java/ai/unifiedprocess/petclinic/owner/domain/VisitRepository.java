package ai.unifiedprocess.petclinic.owner.domain;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import static ai.unifiedprocess.petclinic.database.Tables.VISITS;

@Repository
public class VisitRepository {

    private final DSLContext dsl;

    VisitRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Transactional
    public void insert(int petId, Visit visit) {
        dsl.insertInto(VISITS)
                .set(VISITS.PET_ID, petId)
                .set(VISITS.VISIT_DATE, visit.date())
                .set(VISITS.DESCRIPTION, visit.description())
                .execute();
    }
}
