package ai.unifiedprocess.petclinic.owner.ui;

import com.vaadin.flow.component.html.DescriptionList;

/** Labels with their values. */
class DetailsList extends DescriptionList {

    DetailsList() {
        addClassName("details");
    }

    DetailsList entry(String label, String value) {
        DescriptionList.Description description = new DescriptionList.Description(value);
        description.addClassName(label.toLowerCase().replace(' ', '-'));
        add(new DescriptionList.Term(label), description);
        return this;
    }
}
