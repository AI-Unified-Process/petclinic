package ai.unifiedprocess.petclinic.support;

import org.jooq.ExecuteContext;
import org.jooq.ExecuteListener;
import org.jooq.ExecuteListenerProvider;

/** Counts the rows the application really reads from the database, apart from the single row of a count query. */
public class FetchCounter implements ExecuteListener, ExecuteListenerProvider {

    private int rows;

    @Override
    public ExecuteListener provide() {
        return this;
    }

    @Override
    public void recordEnd(ExecuteContext ctx) {
        if (ctx.sql() != null && !ctx.sql().startsWith("select count(*)")) {
            rows++;
        }
    }

    public void reset() {
        rows = 0;
    }

    public int rows() {
        return rows;
    }
}
