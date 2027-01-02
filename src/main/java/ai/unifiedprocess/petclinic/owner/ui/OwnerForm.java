package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.ContactDetails;
import ai.unifiedprocess.petclinic.system.ui.TextRules;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import java.util.Optional;

/** The contact details of an owner, for UC-003 and UC-006. */
class OwnerForm extends FormLayout {

    private final Binder<ContactDetails> binder = new Binder<>(ContactDetails.class);

    OwnerForm() {
        addClassName("entry-form");
        setResponsiveSteps(new ResponsiveStep("0", 1));

        // UC-003 BR-001, BR-004
        text("First Name", "firstName", 30);
        text("Last Name", "lastName", 30);
        text("Address", "address", 255);
        text("City", "city", 80);

        // UC-003 BR-002
        var telephone = new TextField("Telephone");
        TextRules.mandatory(binder, telephone)
                .withValidator(number -> number.matches("[0-9]{10}"), "must be exactly 10 digits")
                .bind("telephone");
        add(telephone);
    }

    private void text(String label, String property, int maxLength) {
        var field = new TextField(label);
        TextRules.mandatory(binder, field, maxLength).bind(property);
        add(field);
    }

    void show(ContactDetails contact) {
        binder.readRecord(contact);
    }

    /** The entries, or nothing when a field was rejected. */
    Optional<ContactDetails> entries() {
        try {
            return Optional.of(binder.writeRecord());
        } catch (ValidationException _) {
            return Optional.empty();
        }
    }
}
