package ai.unifiedprocess.petclinic.shared.ui;

import com.vaadin.flow.component.datepicker.DatePicker;

/** A date field that shows and reads dates as year-month-day, for example 2013-01-04. */
public class IsoDatePicker extends DatePicker {

    public IsoDatePicker(String label) {
        super(label);
        setI18n(new DatePickerI18n()
                .setDateFormat("yyyy-MM-dd")
                .setBadInputErrorMessage("invalid date"));
        setPlaceholder("yyyy-mm-dd");
        // The calendar opens with its button only, so that a typed date needs no extra key to leave the field
        setAutoOpen(false);
    }
}
