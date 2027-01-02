package ai.unifiedprocess.petclinic.acceptance;

import org.jooq.ExecuteContext;
import org.jooq.ExecuteListener;
import org.jooq.ExecuteListenerProvider;

import java.util.concurrent.atomic.AtomicInteger;

/** Counts the rows that the application really fetches from the database. */
class LoadedRows implements ExecuteListener, ExecuteListenerProvider {

    private final transient AtomicInteger rows = new AtomicInteger();

    @Override
    public ExecuteListener provide() {
        return this;
    }

    @Override
    public void recordEnd(ExecuteContext context) {
        // The result of a count query is one value and not a row of the list
        if (context.record().size() > 1) {
            rows.incrementAndGet();
        }
    }

    int count() {
        return rows.get();
    }

    void reset() {
        rows.set(0);
    }
}
