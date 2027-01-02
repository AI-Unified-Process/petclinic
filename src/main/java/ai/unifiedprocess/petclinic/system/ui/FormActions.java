package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** The two ways out of every form. */
public class FormActions extends HorizontalLayout {

    public FormActions(String submitText, Runnable submit, Runnable cancel) {
        var submitButton = new Button(submitText, _ -> submit.run());
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var cancelButton = new Button("Cancel", _ -> cancel.run());
        add(submitButton, cancelButton);
    }
}
