package ai.unifiedprocess.petclinic.steps;

import io.cucumber.datatable.DataTable;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** How the features write values: quotes around significant spaces, and dates relative to today. */
final class Values {

    private static final Pattern RELATIVE_DATE = Pattern.compile("today(?: ([+-]\\d+))?");

    private Values() {
    }

    static String value(String cell) {
        if (cell == null) {
            return "";
        }
        if (cell.length() >= 2 && cell.startsWith("\"") && cell.endsWith("\"")) {
            return cell.substring(1, cell.length() - 1);
        }
        Matcher relative = RELATIVE_DATE.matcher(cell);
        if (relative.matches()) {
            String days = relative.group(1);
            return LocalDate.now().plusDays(days == null ? 0 : Long.parseLong(days)).toString();
        }
        return cell;
    }

    static LocalDate date(String cell) {
        return LocalDate.parse(value(cell));
    }

    static List<String> names(String commaSeparated) {
        return commaSeparated == null || commaSeparated.isBlank() ? List.of() : List.of(commaSeparated.split(", "));
    }

    /** A table without header: label and value. */
    static Map<String, String> pairs(DataTable table) {
        Map<String, String> pairs = new LinkedHashMap<>();
        table.cells().forEach(row -> pairs.put(row.get(0), value(row.get(1))));
        return pairs;
    }

    /** The rows below the header. */
    static List<List<String>> rows(DataTable table) {
        return table.cells().stream().skip(1).map(row -> row.stream().map(Values::value).toList()).toList();
    }
}
