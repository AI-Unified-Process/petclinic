package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Visit;
import ai.unifiedprocess.petclinic.system.ui.Dates;
import ai.unifiedprocess.petclinic.system.ui.TextRules;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import java.util.Optional;

/** Date and reason of a visit, for UC-009. */
class VisitForm extends FormLayout {

    private final Binder<Visit> binder = new Binder<>(Visit.class);

    VisitForm() {
        addClassName("entry-form");
        setResponsiveSteps(new ResponsiveStep("0", 1));

        // BR-004: any date is accepted
        var date = Dates.picker("Date");
        binder.forField(date).asRequired(TextRules.REQUIRED).bind("date");

        // BR-001, BR-005, BR-007
        var description = new TextField("Description");
        TextRules.mandatory(binder, description, 255).bind("description");

        add(date, description);
    }

    void show(Visit visit) {
        binder.readRecord(visit);
    }

    /** The entries, or nothing when a field was rejected. */
    Optional<Visit> entries() {
        try {
            return Optional.of(binder.writeRecord());
        } catch (ValidationException _) {
            return Optional.empty();
        }
    }
}
