package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Pet;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import ai.unifiedprocess.petclinic.owner.domain.PetType;
import ai.unifiedprocess.petclinic.shared.ui.IsoDatePicker;
import ai.unifiedprocess.petclinic.shared.ui.SaveButton;
import ai.unifiedprocess.petclinic.shared.ui.TextRules;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ReadOnlyHasValue;
import com.vaadin.flow.data.binder.ValidationException;
import org.springframework.dao.DuplicateKeyException;

import java.time.LocalDate;
import java.util.function.Consumer;

/** The details of a pet and their rules, for a new pet and the correction. */
class PetForm extends VerticalLayout {

    private final Binder<Pet> binder = new Binder<>(Pet.class);
    private final Consumer<Pet> onSave;

    PetForm(PetRepository pets, long ownerId, String saveText, Consumer<Pet> onSave) {
        this.onSave = onSave;
        var name = new TextField("Name");
        var birthDate = new IsoDatePicker("Birth Date");
        var type = new Select<PetType>();
        type.setLabel("Type");
        type.setItemLabelGenerator(petType -> petType == null ? "" : petType.name());
        type.setEmptySelectionAllowed(true);
        type.setItems(pets.findTypes());
        name.setAutofocus(true);

        var id = new ReadOnlyHasValue<Long>(petId -> { });
        binder.forField(id).bind("id");
        TextRules.bindRequiredText(binder, name, "is required", 30)
                .withValidator(text -> !pets.isNameUsedByAnotherPet(ownerId, id.getValue(), text), "is already in use")
                .bind("name");
        binder.forField(birthDate)
                .asRequired("is required")
                .withValidator(date -> !date.isAfter(LocalDate.now()), "must not be in the future")
                .bind("birthDate");
        binder.forField(type)
                .asRequired("is required")
                .bind("type");

        addClassName("form");
        add(name, birthDate, type, new SaveButton(saveText, this::save, name, birthDate));
    }

    void read(Pet pet) {
        binder.readRecord(pet);
    }

    private void save() {
        try {
            onSave.accept(binder.writeRecord());
        } catch (ValidationException e) {
            // The binder has reported every wrong entry at its field
        } catch (DuplicateKeyException e) {
            // Another user took the name between the check and the save, so the same check finds it now
            if (binder.validate().isOk()) {
                throw e;
            }
        }
    }
}
