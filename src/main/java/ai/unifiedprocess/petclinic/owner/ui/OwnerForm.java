package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.ContactDetails;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;

import java.util.function.Consumer;

/** The form of UC-003 and UC-006. */
class OwnerForm extends RecordForm<ContactDetails> {

    private final String rejection;

    OwnerForm(String submitCaption, String rejection, Consumer<ContactDetails> onSubmit, Runnable onCancel) {
        super(ContactDetails.class, submitCaption, onSubmit, onCancel);
        this.rejection = rejection;

        TextField firstName = textField("First Name");
        TextField lastName = textField("Last Name");
        TextField address = textField("Address");
        TextField city = textField("City");
        TextField telephone = textField("Telephone");

        mandatoryText(firstName, 30).bind("firstName");
        mandatoryText(lastName, 30).bind("lastName");
        mandatoryText(address, 255).bind("address");
        mandatoryText(city, 80).bind("city");
        telephone.setRequiredIndicatorVisible(true);
        binder.forField(telephone)
                .withConverter(String::strip, text -> text)
                .withValidator(text -> !text.isEmpty(), REQUIRED)
                .withValidator(text -> text.matches("[0-9]{10}"), "must be exactly 10 digits") // UC-003 BR-002
                .bind("telephone");

        addFields(firstName, lastName, address, city, telephone);
    }

    void show(ContactDetails contact) {
        binder.readRecord(contact);
    }

    @Override
    void rejected() {
        Notification.show(rejection);
    }
}
