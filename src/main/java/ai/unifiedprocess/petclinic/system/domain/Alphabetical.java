package ai.unifiedprocess.petclinic.system.domain;

import org.jooq.Collation;
import org.jooq.Field;
import org.jooq.impl.DSL;

/** The alphabetical order of every list (NFR-003), the same whatever locale the database was created with. */
public final class Alphabetical {

    private static final Collation LANGUAGE_NEUTRAL = DSL.collation(DSL.name("und-x-icu"));

    private Alphabetical() {
    }

    public static Field<String> by(Field<String> name) {
        return name.collate(LANGUAGE_NEUTRAL);
    }
}
