package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.PetDetails;
import ai.unifiedprocess.petclinic.owner.domain.PetNameTakenException;
import ai.unifiedprocess.petclinic.owner.domain.PetType;
import ai.unifiedprocess.petclinic.system.ui.Dates;
import ai.unifiedprocess.petclinic.system.ui.TextRules;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** The details of a pet, for UC-007 and UC-008. */
class PetForm extends FormLayout {

    private static final String ALREADY_EXISTS = "already exists";

    private final Binder<PetDetails> binder = new Binder<>(PetDetails.class);
    private final TextField name = new TextField("Name");

    /**
     * @param types     the types to choose from, in the order they are offered
     * @param nameTaken whether another pet of the owner has the name
     */
    PetForm(List<PetType> types, Predicate<String> nameTaken) {
        addClassName("entry-form");
        setResponsiveSteps(new ResponsiveStep("0", 1));

        // UC-007 BR-001, BR-004, BR-006
        TextRules.mandatory(binder, name, 30)
                .withValidator(text -> !nameTaken.test(text), ALREADY_EXISTS)
                .bind("name");

        // UC-007 BR-002
        var birthDate = Dates.picker("Birth Date");
        binder.forField(birthDate)
                .asRequired(TextRules.REQUIRED)
                .withValidator(date -> !date.isAfter(LocalDate.now()), Dates.INVALID_DATE)
                .bind("birthDate");

        // UC-007 BR-003, BR-007; UC-008 BR-003: without an empty entry a chosen type cannot be removed
        var type = new Select<PetType>();
        type.setLabel("Type");
        type.setItems(types);
        type.setItemLabelGenerator(PetType::name);
        type.setEmptySelectionAllowed(false);
        binder.forField(type).asRequired(TextRules.REQUIRED).bind("type");

        add(name, birthDate, type);
    }

    void show(PetDetails pet) {
        binder.readRecord(pet);
    }

    /** Hands valid entries to {@code save}. Rejected entries stay in the form. */
    void submit(Consumer<PetDetails> save) {
        try {
            save.accept(binder.writeRecord());
        } catch (ValidationException _) {
            // the fields show what is wrong
        } catch (PetNameTakenException _) {
            name.setErrorMessage(ALREADY_EXISTS);
            name.setInvalid(true);
        }
    }
}
