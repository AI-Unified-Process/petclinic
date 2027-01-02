package ai.unifiedprocess.petclinic.acceptance;

import ai.unifiedprocess.petclinic.shared.ui.Confirmation;
import ai.unifiedprocess.petclinic.shared.ui.DetailList;
import ai.unifiedprocess.petclinic.shared.ui.SaveButton;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.DescriptionList;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.NativeTable;
import com.vaadin.flow.component.html.NativeTableCell;
import com.vaadin.flow.component.html.NativeTableHeaderCell;
import com.vaadin.flow.component.html.NativeTableRow;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.shared.HasValidationProperties;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouterLink;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** One window of the application: reads what it shows and acts like its user. */
class Window {

    private final BrowserlessUIContext ui;

    Window(BrowserlessUIContext ui) {
        this.ui = ui;
    }

    BrowserlessUIContext ui() {
        return ui;
    }

    // Navigation

    void open(String address) {
        ui.activate();
        var pathAndQuery = address.substring(1).split("\\?", 2);
        ui.getUI().navigate(pathAndQuery[0],
                pathAndQuery.length > 1 ? QueryParameters.fromString(pathAndQuery[1]) : QueryParameters.empty());
        ui.roundTrip();
    }

    void chooseInMenu(String entry) {
        ui.test(menu()).clickItem(entry);
    }

    SideNav menu() {
        return ui.find(SideNav.class).single();
    }

    Component view() {
        return (Component) ui.getCurrentView();
    }

    String address() {
        ui.activate();
        return "/" + ui.getUI().getInternals().getActiveViewLocation().getPathWithQueryParameters();
    }

    // What the screen shows

    /** The component and everything in it from top to bottom, without invisible parts. */
    private static Stream<Component> tree(Component component) {
        if (!(component instanceof Text) && !component.isVisible()) {
            return Stream.empty();
        }
        return Stream.concat(Stream.of(component), component.getChildren().flatMap(Window::tree));
    }

    <T extends Component> List<T> all(Class<T> type) {
        return all(type, view());
    }

    static <T extends Component> List<T> all(Class<T> type, Component parent) {
        return tree(parent).filter(type::isInstance).map(type::cast).toList();
    }

    /** The headings of the screen from top to bottom. */
    List<String> headings() {
        return tree(view())
                .filter(component -> component instanceof H1 || component instanceof H2)
                .map(heading -> heading.getElement().getText())
                .toList();
    }

    String text() {
        return view().getElement().getTextRecursively();
    }

    /** The texts of all buttons and links in the screen. */
    List<String> actions() {
        return actions(view());
    }

    static List<String> actions(Component parent) {
        return tree(parent)
                .filter(component -> component instanceof Button || component instanceof RouterLink)
                .map(action -> action.getElement().getText())
                .toList();
    }

    void choose(String action) {
        choose(action, view());
    }

    void choose(String action, Component parent) {
        ui.activate();
        ui.test(all(Button.class, parent).stream()
                .filter(button -> button.getText().equals(action))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No action \"%s\" in %s".formatted(action, actions(parent)))))
                .click();
    }

    void follow(String link) {
        ui.activate();
        ui.test(all(RouterLink.class).stream()
                .filter(candidate -> candidate.getText().equals(link))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No link \"%s\" on the screen".formatted(link))))
                .click();
    }

    /** Labels and values that are shown for reading only. */
    Map<String, String> details() {
        return details(view());
    }

    static Map<String, String> details(Component parent) {
        var list = all(DetailList.class, parent).getFirst();
        var labels = all(DescriptionList.Term.class, list);
        var values = all(DescriptionList.Description.class, list);
        var details = new LinkedHashMap<String, String>();
        IntStream.range(0, labels.size()).forEach(i -> details.put(labels.get(i).getText(), values.get(i).getText()));
        return details;
    }

    List<VerticalLayout> petCards() {
        return all(VerticalLayout.class).stream().filter(layout -> layout.hasClassName("pet-card")).toList();
    }

    VerticalLayout petCard(String petName) {
        return petCards().stream()
                .filter(card -> details(card).get("Name").equals(petName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("The screen does not show the pet " + petName));
    }

    /** The rows of the visit history with date and description, without the header. */
    static List<List<String>> visits(Component parent) {
        return all(NativeTable.class, parent).stream()
                .flatMap(table -> all(NativeTableRow.class, table.getBody()).stream())
                .map(row -> all(NativeTableCell.class, row).stream().map(cell -> cell.getElement().getText()).toList())
                .toList();
    }

    static List<String> visitLabels(Component parent) {
        return all(NativeTableHeaderCell.class, parent).stream().map(cell -> cell.getElement().getText()).toList();
    }

    // Lists

    @SuppressWarnings("unchecked")
    private Grid<Object> grid() {
        return (Grid<Object>) all(Grid.class).getFirst();
    }

    List<String> columns() {
        var tester = ui.test(grid());
        return IntStream.range(0, grid().getColumns().size()).mapToObj(tester::getHeaderCell).toList();
    }

    /** Every row of the list with the displayed text of each column. */
    List<Map<String, String>> rows() {
        var columns = columns();
        var tester = ui.test(grid());
        var rows = new ArrayList<Map<String, String>>();
        for (int row = 0; row < tester.size(); row++) {
            var cells = new LinkedHashMap<String, String>();
            for (int column = 0; column < columns.size(); column++) {
                cells.put(columns.get(column), cellText(row, column));
            }
            rows.add(cells);
        }
        return rows;
    }

    private String cellText(int row, int column) {
        var tester = ui.test(grid());
        return grid().getColumns().get(column).getRenderer() instanceof ComponentRenderer
                ? ((RouterLink) tester.getCellComponent(row, column)).getText()
                : tester.getCellText(row, column);
    }

    List<String> column(String name) {
        return rows().stream().map(row -> row.get(name)).toList();
    }

    Map<String, String> row(String name) {
        return rows().stream().filter(row -> row.get("Name").equals(name)).findFirst().orElseThrow();
    }

    void openFromList(String name) {
        var row = column("Name").indexOf(name);
        ui.test((RouterLink) ui.test(grid()).getCellComponent(row, 0)).click();
    }

    // Forms

    private List<AbstractField<?, ?>> fieldComponents() {
        return tree(view())
                .filter(component -> component instanceof AbstractField && component instanceof HasLabel)
                .<AbstractField<?, ?>>map(field -> (AbstractField<?, ?>) field)
                .toList();
    }

    List<String> fields() {
        return fieldComponents().stream().map(field -> ((HasLabel) field).getLabel()).toList();
    }

    AbstractField<?, ?> field(String label) {
        return fieldComponents().stream()
                .filter(field -> ((HasLabel) field).getLabel().equals(label))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No field \"%s\" in %s".formatted(label, fields())));
    }

    void fill(Map<String, String> entries) {
        entries.forEach(this::fill);
    }

    /** Enters a text, a date, or a selection. An empty text clears the field. */
    void fill(String label, String entry) {
        ui.activate();
        switch (field(label)) {
            case TextField text -> ui.test(text).setValue(entry);
            // The tester has no way to clear a date
            case DatePicker date when entry.isEmpty() -> date.clear();
            case DatePicker date -> ui.test(date).setValue(LocalDate.parse(entry));
            case Select<?> select -> ui.test(select).selectItem(entry.isEmpty() ? null : entry);
            case AbstractField<?, ?> other -> throw new IllegalArgumentException("Cannot fill " + other);
        }
    }

    Map<String, String> entries() {
        var entries = new LinkedHashMap<String, String>();
        fields().forEach(label -> entries.put(label, entry(label)));
        return entries;
    }

    String entry(String label) {
        return switch (field(label)) {
            case Select<?> select -> displayedSelection(select);
            case AbstractField<?, ?> field -> field.getValue() == null ? "" : field.getValue().toString();
        };
    }

    private static <T> String displayedSelection(Select<T> select) {
        return select.getValue() == null ? "" : select.getItemLabelGenerator().apply(select.getValue());
    }

    /** The pet types or other values that a selection offers, without the empty entry. */
    List<String> offers(String label) {
        ui.activate();
        return ui.test((Select<?>) field(label)).getSuggestions().stream().filter(offer -> !offer.isEmpty()).toList();
    }

    void save() {
        ui.activate();
        ui.test(all(SaveButton.class).getFirst()).click();
    }

    /** The messages at the fields. A field without a message is missing here. */
    Map<String, String> messages() {
        var messages = new LinkedHashMap<String, String>();
        fieldComponents().stream()
                .filter(field -> field instanceof HasValidationProperties validated && validated.isInvalid())
                .forEach(field -> messages.put(
                        ((HasLabel) field).getLabel(), ((HasValidationProperties) field).getErrorMessage()));
        return messages;
    }

    List<Confirmation> confirmations() {
        return ui.find(Confirmation.class).all();
    }

    String confirmationText() {
        return ui.test(ui.find(Confirmation.class).single()).getText();
    }
}
