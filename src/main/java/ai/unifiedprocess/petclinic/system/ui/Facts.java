package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.html.DescriptionList;

/** Read-only values with their labels. */
public class Facts extends DescriptionList {

    public Facts() {
        addClassName("facts");
    }

    public Facts with(String label, String value) {
        add(new Term(label), new Description(value));
        return this;
    }
}
