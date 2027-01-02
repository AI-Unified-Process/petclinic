package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.shared.ui.SaveButton;
import ai.unifiedprocess.petclinic.shared.ui.TextRules;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ReadOnlyHasValue;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.RegexpValidator;

import java.util.function.Consumer;

/** The contact details of an owner and their rules, for the registration and the correction. */
class OwnerForm extends VerticalLayout {

    private final Binder<Owner> binder = new Binder<>(Owner.class);
    private final Consumer<Owner> onSave;

    OwnerForm(String saveText, Consumer<Owner> onSave) {
        this.onSave = onSave;
        var firstName = new TextField("First Name");
        var lastName = new TextField("Last Name");
        var address = new TextField("Address");
        var city = new TextField("City");
        var telephone = new TextField("Telephone");
        firstName.setAutofocus(true);

        binder.forField(new ReadOnlyHasValue<Long>(id -> { })).bind("id");
        bindText(firstName, 30).bind("firstName");
        bindText(lastName, 30).bind("lastName");
        bindText(address, 255).bind("address");
        bindText(city, 80).bind("city");
        binder.forField(telephone)
                .withConverter(String::strip, text -> text)
                .asRequired("must not be blank")
                .withValidator(new RegexpValidator("Telephone must be a 10-digit number", "[0-9]{10}"))
                .bind("telephone");

        addClassName("form");
        add(firstName, lastName, address, city, telephone,
                new SaveButton(saveText, this::save, firstName, lastName, address, city, telephone));
    }

    private Binder.BindingBuilder<Owner, String> bindText(TextField field, int maximumLength) {
        return TextRules.bindRequiredText(binder, field, "must not be blank", maximumLength);
    }

    void read(Owner owner) {
        binder.readRecord(owner);
    }

    private void save() {
        try {
            onSave.accept(binder.writeRecord());
        } catch (ValidationException e) {
            // The binder has reported every wrong entry at its field
        }
    }
}
