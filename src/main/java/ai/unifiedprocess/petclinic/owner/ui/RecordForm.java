package ai.unifiedprocess.petclinic.owner.ui;

import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * A form over a record. It is the only place where input is validated and a rejection is reported (NFR-011); rejected
 * input stays in the fields (UC-003 BR-005).
 */
abstract class RecordForm<T extends Record> extends VerticalLayout {

    static final String REQUIRED = "required";

    final Binder<T> binder;

    private final Consumer<T> onSubmit;
    private final Button submit;
    private final Button cancel;

    RecordForm(Class<T> type, String submitCaption, Consumer<T> onSubmit, Runnable onCancel) {
        this.binder = new Binder<>(type);
        this.onSubmit = onSubmit;
        this.submit = new Button(submitCaption, _ -> submit());
        submit.setId("submit");
        submit.addThemeVariants(ButtonVariant.PRIMARY);
        this.cancel = new Button("Cancel", _ -> onCancel.run());
        cancel.setId("cancel");
        setPadding(false);
        setMaxWidth("40rem");
    }

    void addFields(Component... fields) {
        FormLayout layout = new FormLayout(fields);
        layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        layout.setWidthFull();
        // only from the text fields: elsewhere Enter picks a date, opens the types or presses "Cancel"
        submit.addClickShortcut(Key.ENTER).listenOn(
                Stream.of(fields).filter(TextField.class::isInstance).toArray(Component[]::new));
        add(layout, new HorizontalLayout(submit, cancel));
    }

    private void submit() {
        T input;
        try {
            input = binder.writeRecord();
        } catch (ValidationException _) {
            rejected(); // each field already shows its error
            return;
        }
        onSubmit.accept(input);
    }

    void rejected() {
    }

    /** A mandatory text, without surrounding spaces (UC-003 BR-001, BR-004, BR-006). */
    Binder.BindingBuilder<T, String> mandatoryText(AbstractField<?, String> field, int maxLength) {
        field.setRequiredIndicatorVisible(true);
        return binder.forField(field)
                .withConverter(String::strip, text -> text)
                .withValidator(text -> !text.isEmpty(), REQUIRED)
                .withValidator(text -> text.length() <= maxLength, "must not be longer than " + maxLength + " characters");
    }

    static TextField textField(String label) {
        TextField field = new TextField(label);
        field.setWidthFull();
        return field;
    }

    static DatePicker datePicker(String label) {
        DatePicker field = new DatePicker(label);
        field.setI18n(new DatePicker.DatePickerI18n()
                .setDateFormat("yyyy-MM-dd")
                .setBadInputErrorMessage("invalid date"));
        field.setRequiredIndicatorVisible(true);
        return field;
    }
}
