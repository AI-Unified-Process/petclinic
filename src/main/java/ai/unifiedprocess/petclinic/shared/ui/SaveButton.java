package ai.unifiedprocess.petclinic.shared.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;

/**
 * The main action of a form. The Enter key does the same in the given fields. It does not in a selection, where it
 * opens the list and chooses an entry.
 */
public class SaveButton extends Button {

    public SaveButton(String text, Runnable action, Component... fieldsWithEnterKey) {
        super(text, click -> action.run());
        addThemeVariants(ButtonVariant.PRIMARY);
        addClickShortcut(Key.ENTER).listenOn(fieldsWithEnterKey);
    }
}
