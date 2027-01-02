package ai.unifiedprocess.petclinic.acceptance;

import java.time.LocalDate;

final class Dates {

    private Dates() {
    }

    /** Reads "today", "yesterday", "tomorrow", or a date as year-month-day. */
    static LocalDate parse(String text) {
        return switch (text) {
            case "today" -> LocalDate.now();
            case "yesterday" -> LocalDate.now().minusDays(1);
            case "tomorrow" -> LocalDate.now().plusDays(1);
            default -> LocalDate.parse(text);
        };
    }
}
