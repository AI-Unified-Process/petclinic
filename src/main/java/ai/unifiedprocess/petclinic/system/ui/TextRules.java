package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

/** The rules every text field of the application shares; the only implementation of them (NFR-011). */
public final class TextRules {

    public static final String REQUIRED = "required";

    private TextRules() {
    }

    /**
     * A mandatory text. Surrounding spaces are removed before it is validated and recorded (UC-003 BR-006); the field
     * itself keeps what was entered (UC-003 BR-005).
     */
    public static <T> Binder.BindingBuilder<T, String> mandatory(Binder<T> binder, TextField field) {
        return binder.forField(field)
                .asRequired(REQUIRED)
                .withConverter(String::strip, text -> text)
                .withValidator(text -> !text.isEmpty(), REQUIRED);
    }

    /** A mandatory text with a maximum length, counted without the surrounding spaces (UC-003 BR-004). */
    public static <T> Binder.BindingBuilder<T, String> mandatory(Binder<T> binder, TextField field, int maxLength) {
        return mandatory(binder, field)
                .withValidator(text -> text.codePointCount(0, text.length()) <= maxLength,
                        "must be at most " + maxLength + " characters");
    }
}
