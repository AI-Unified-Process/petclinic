package ai.unifiedprocess.petclinic.shared.ui;

import com.vaadin.flow.component.html.DescriptionList;
import com.vaadin.flow.component.html.Div;

/** Details for reading only, each with its label. */
public class DetailList extends DescriptionList {

    public DetailList() {
        addClassName("detail-list");
    }

    public DetailList with(String label, String value) {
        add(new Div(new Term(label), new Description(value)));
        return this;
    }
}
