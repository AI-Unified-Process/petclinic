package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.datepicker.DatePicker;

/** Dates are shown and entered as yyyy-MM-dd, the way {@link java.time.LocalDate#toString()} writes them. */
public final class Dates {

    public static final String INVALID_DATE = "invalid date";

    private Dates() {
    }

    public static DatePicker picker(String label) {
        var i18n = new DatePicker.DatePickerI18n().setDateFormat("yyyy-MM-dd");
        i18n.setBadInputErrorMessage(INVALID_DATE);
        var picker = new DatePicker(label);
        picker.setI18n(i18n);
        picker.setPlaceholder("yyyy-MM-dd");
        return picker;
    }
}
