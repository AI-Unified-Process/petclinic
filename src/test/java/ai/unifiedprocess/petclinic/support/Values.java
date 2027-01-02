package ai.unifiedprocess.petclinic.support;

import io.cucumber.datatable.DataTable;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** The notation of values in the features. */
public final class Values {

    private static final Pattern TODAY = Pattern.compile("today(?: ([+-]\\d+))?");

    private Values() {
    }

    /** An empty cell is no text, quotes keep surrounding spaces, and "today +n" is the date n days from now. */
    public static String of(String cell) {
        if (cell == null) {
            return "";
        }
        if (cell.length() >= 2 && cell.startsWith("\"") && cell.endsWith("\"")) {
            return cell.substring(1, cell.length() - 1);
        }
        var today = TODAY.matcher(cell);
        if (today.matches()) {
            int days = today.group(1) == null ? 0 : Integer.parseInt(today.group(1));
            return LocalDate.now().plusDays(days).toString();
        }
        return cell;
    }

    public static List<List<String>> rows(DataTable table) {
        return table.cells().stream().map(row -> row.stream().map(Values::of).toList()).toList();
    }

    public static List<List<String>> rowsWithoutHeader(DataTable table) {
        var rows = rows(table);
        return rows.subList(1, rows.size());
    }

    public static Map<String, String> pairs(DataTable table) {
        var pairs = new LinkedHashMap<String, String>();
        rows(table).forEach(row -> pairs.put(row.get(0), row.get(1)));
        return pairs;
    }

    public static List<String> list(String commaSeparated) {
        return commaSeparated.isBlank() ? List.of() : List.of(commaSeparated.split(", "));
    }
}
