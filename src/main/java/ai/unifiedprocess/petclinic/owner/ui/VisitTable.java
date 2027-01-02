package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Visit;
import com.vaadin.flow.component.html.NativeTable;
import com.vaadin.flow.component.html.NativeTableCell;
import com.vaadin.flow.component.html.NativeTableHeaderCell;
import com.vaadin.flow.component.html.NativeTableRow;

import java.util.List;

/** The visits of one pet, in the given order. */
class VisitTable extends NativeTable {

    VisitTable(List<Visit> visits) {
        addClassName("visit-table");
        getHead().add(new NativeTableRow(
                new NativeTableHeaderCell("Visit Date"), new NativeTableHeaderCell("Description")));
        visits.forEach(visit -> getBody().add(new NativeTableRow(
                new NativeTableCell(visit.date().toString()), new NativeTableCell(visit.description()))));
    }
}
