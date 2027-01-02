package ai.unifiedprocess.petclinic.features;

import io.cucumber.datatable.DataTable;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The small language inside the table cells. Gherkin trims every cell and knows
 * only text, so spaces and relative dates need a notation of their own:
 * {@code " Smith "} in quotes keeps its spaces, {@code today +1} is tomorrow.
 */
final class Values {

    private Values() {
    }

    static String text(String cell) {
        if (cell == null) {
            return "";
        }
        return cell.length() >= 2 && cell.startsWith("\"") && cell.endsWith("\"")
                ? cell.substring(1, cell.length() - 1)
                : cell;
    }

    /** {@code null} for an empty cell. */
    static LocalDate date(String cell) {
        String text = text(cell);
        if (text.isEmpty()) {
            return null;
        }
        if (text.startsWith("today")) {
            String offset = text.substring("today".length()).trim();
            return LocalDate.now().plusDays(offset.isEmpty() ? 0 : Integer.parseInt(offset));
        }
        return LocalDate.parse(text);
    }

    static List<String> list(String commaSeparated) {
        return Arrays.stream(commaSeparated.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    /** A table of two columns, the first one naming the field. */
    static Map<String, String> fields(DataTable table) {
        Map<String, String> fields = new LinkedHashMap<>();
        table.cells().forEach(row -> fields.put(row.get(0), row.get(1) == null ? "" : row.get(1)));
        return fields;
    }

    /** The rows under the header, every cell as text. */
    static List<List<String>> rows(DataTable table) {
        return table.cells().stream().skip(1)
                .map(row -> row.stream().map(Values::text).toList())
                .toList();
    }
}
