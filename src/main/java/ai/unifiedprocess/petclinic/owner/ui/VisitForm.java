package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Visit;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.textfield.TextField;

import java.time.LocalDate;
import java.util.function.Consumer;

/** The form of UC-009. */
class VisitForm extends RecordForm<Visit> {

    VisitForm(Consumer<Visit> onSubmit, Runnable onCancel) {
        super(Visit.class, "Add Visit", onSubmit, onCancel);

        DatePicker date = datePicker("Date");
        date.setValue(LocalDate.now()); // BR-002
        TextField description = textField("Description");

        binder.forField(date).asRequired(REQUIRED).bind("date");
        mandatoryText(description, 255).bind("description");

        addFields(date, description);
    }
}
