package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Visit;
import ai.unifiedprocess.petclinic.shared.ui.IsoDatePicker;
import ai.unifiedprocess.petclinic.shared.ui.SaveButton;
import ai.unifiedprocess.petclinic.shared.ui.TextRules;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.time.LocalDate;
import java.util.function.Consumer;

/** The details of a visit and their rules. */
class VisitForm extends VerticalLayout {

    private final Binder<Visit> binder = new Binder<>(Visit.class);
    private final Consumer<Visit> onSave;

    VisitForm(Consumer<Visit> onSave) {
        this.onSave = onSave;
        var date = new IsoDatePicker("Date");
        var description = new TextField("Description");
        date.setValue(LocalDate.now());
        description.setAutofocus(true);

        binder.forField(date).asRequired("is required").bind("date");
        TextRules.bindRequiredText(binder, description, "must not be blank", 255).bind("description");

        addClassName("form");
        add(date, description, new SaveButton("Add Visit", this::save, date, description));
    }

    private void save() {
        try {
            onSave.accept(binder.writeRecord());
        } catch (ValidationException e) {
            // The binder has reported every wrong entry at its field
        }
    }
}
