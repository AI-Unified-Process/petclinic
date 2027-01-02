package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Visit;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeTable;
import com.vaadin.flow.component.html.NativeTableCell;
import com.vaadin.flow.component.html.NativeTableHeaderCell;
import com.vaadin.flow.component.html.NativeTableRow;
import com.vaadin.flow.component.html.Span;
import java.util.List;

/** The recorded visits of a pet in the order they are given. */
class VisitHistory extends Div {

    VisitHistory(List<Visit> visits) {
        addClassName("visit-history");
        if (visits.isEmpty()) {
            add(new Span("(no visits yet)"));
            return;
        }
        var table = new NativeTable();
        table.getHead().add(new NativeTableRow(
                new NativeTableHeaderCell("Visit Date"), new NativeTableHeaderCell("Description")));
        visits.forEach(visit -> table.getBody().add(new NativeTableRow(
                new NativeTableCell(visit.date().toString()), new NativeTableCell(visit.description()))));
        add(table);
    }
}
