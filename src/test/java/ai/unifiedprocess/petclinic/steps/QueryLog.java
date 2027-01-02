package ai.unifiedprocess.petclinic.steps;

import org.jooq.ExecuteContext;
import org.jooq.ExecuteListener;

/** Counts the rows the application's queries read from the database, those of a pure count aside. */
class QueryLog implements ExecuteListener {

    private int rows;

    @Override
    public synchronized void recordEnd(ExecuteContext ctx) {
        if (ctx.sql() != null && !ctx.sql().startsWith("select count(")) {
            rows++;
        }
    }

    synchronized void clear() {
        rows = 0;
    }

    synchronized int fetchedRows() {
        return rows;
    }
}
