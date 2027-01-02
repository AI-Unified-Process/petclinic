package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Visit;
import com.vaadin.flow.component.grid.Grid;

import java.util.List;

/** A pet's visits, in the order the repository gives them (UC-005 BR-001). */
class VisitGrid extends Grid<Visit> {

    VisitGrid(List<Visit> visits) {
        addColumn(Visit::date).setHeader("Date").setAutoWidth(true).setFlexGrow(0);
        addColumn(Visit::description).setHeader("Description");
        setSelectionMode(SelectionMode.NONE);
        setAllRowsVisible(true);
        setItems(visits);
    }
}
