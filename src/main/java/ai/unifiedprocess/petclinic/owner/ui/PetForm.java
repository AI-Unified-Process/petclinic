package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.PetDetails;
import ai.unifiedprocess.petclinic.owner.domain.PetNameTakenException;
import ai.unifiedprocess.petclinic.owner.domain.PetType;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.function.SerializablePredicate;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

/** The form of UC-007 and UC-008. */
class PetForm extends RecordForm<PetDetails> {

    private static final String NAME_TAKEN = "already exists";

    private final TextField name = textField("Name");

    PetForm(String submitCaption, List<PetType> types, SerializablePredicate<String> nameTaken,
            Consumer<PetDetails> onSubmit, Runnable onCancel) {
        super(PetDetails.class, submitCaption, onSubmit, onCancel);

        DatePicker birthDate = datePicker("Birth Date");
        Select<PetType> type = new Select<>();
        type.setLabel("Type");
        type.setItems(types);
        type.setItemLabelGenerator(PetType::name);
        type.setEmptySelectionAllowed(false); // UC-008 BR-003

        mandatoryText(name, 30)
                .withValidator(text -> !nameTaken.test(text), NAME_TAKEN)
                .bind("name");
        binder.forField(birthDate)
                .asRequired(REQUIRED)
                .withValidator(date -> !date.isAfter(LocalDate.now()), "invalid date")
                .bind("birthDate");
        binder.forField(type)
                .asRequired(REQUIRED)
                .bind("type");

        addFields(name, birthDate, type);
    }

    void show(PetDetails pet) {
        binder.readRecord(pet);
    }

    /** UC-007 A7, UC-008 A8 */
    void save(Runnable write) {
        try {
            write.run();
        } catch (PetNameTakenException _) {
            name.setErrorMessage(NAME_TAKEN);
            name.setInvalid(true);
        }
    }
}
