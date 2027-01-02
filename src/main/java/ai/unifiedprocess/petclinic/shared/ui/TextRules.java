package ai.unifiedprocess.petclinic.shared.ui;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.StringLengthValidator;

/** The rules that hold for every text on every form. */
public final class TextRules {

    private TextRules() {
    }

    /**
     * Removes the spaces around the text, then rejects a missing text and a text over the maximum length. The field
     * itself has no maximum length, because the browser would cut the text off without a word.
     */
    public static <T> Binder.BindingBuilder<T, String> bindRequiredText(Binder<T> binder, TextField field,
            String messageIfMissing, int maximumLength) {
        return binder.forField(field)
                .withConverter(String::strip, text -> text)
                .asRequired(messageIfMissing)
                .withValidator(new StringLengthValidator(
                        "must have at most %d characters".formatted(maximumLength), 0, maximumLength));
    }
}
