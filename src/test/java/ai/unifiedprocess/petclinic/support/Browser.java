package ai.unifiedprocess.petclinic.support;

import static org.assertj.core.api.Assertions.assertThat;

import ai.unifiedprocess.petclinic.PetclinicApplication;
import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.SpringBrowserlessApplicationContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.HasText;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datepicker.DatePickerTester;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridTester;
import com.vaadin.flow.component.html.DescriptionList;
import com.vaadin.flow.component.html.NativeTable;
import com.vaadin.flow.component.html.NativeTableCell;
import com.vaadin.flow.component.html.NativeTableRow;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.select.SelectTester;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.sidenav.SideNavTester;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextFieldTester;
import com.vaadin.flow.router.RouterLink;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.springframework.context.ApplicationContext;

/**
 * One user's browser window on the real application, without an actual browser. Everything is found the way a user finds
 * it: by label, text and position among the visible components.
 */
public class Browser implements AutoCloseable {

    private final BrowserlessApplicationContext application;
    private final BrowserlessUIContext window;
    private final boolean ownsApplication;

    public Browser(ApplicationContext spring) {
        this(SpringBrowserlessApplicationContext.create(spring, PetclinicApplication.class), true);
    }

    private Browser(BrowserlessApplicationContext application, boolean ownsApplication) {
        this.application = application;
        this.window = application.newUser().newWindow();
        this.ownsApplication = ownsApplication;
    }

    /** The browser of a colleague with a session of their own. */
    public Browser ofAnotherUser() {
        return new Browser(application, false);
    }

    @Override
    public void close() {
        window.close();
        if (ownsApplication) {
            application.close();
        }
    }

    // --- navigation --------------------------------------------------------------------------------------------

    public void open(String address) {
        window.activate();
        window.getUI().navigate(address.replaceFirst("^/", ""));
        window.roundTrip();
    }

    public void followNavigation(String label) {
        window.<SideNavTester<SideNav>, SideNav>test(navigation()).clickItem(label);
        window.roundTrip();
    }

    public List<String> navigationLabels() {
        return navigation().getItems().stream().map(SideNavItem::getLabel).toList();
    }

    /** The navigation in the shell around the current view. */
    private SideNav navigation() {
        return window.find(SideNav.class).single();
    }

    public Component view() {
        return (Component) window.getCurrentView();
    }

    // --- finding -----------------------------------------------------------------------------------------------

    public <T> List<T> all(Class<T> type) {
        return all(type, view());
    }

    public static <T> List<T> all(Class<T> type, Component root) {
        return visible(root).filter(type::isInstance).map(type::cast).toList();
    }

    private static Stream<Component> visible(Component root) {
        // text nodes have no visibility of their own
        return root instanceof Text || root.isVisible()
                ? Stream.concat(Stream.of(root), root.getChildren().flatMap(Browser::visible))
                : Stream.empty();
    }

    public static String text(Component component) {
        return component.getElement().getTextRecursively();
    }

    // --- actions -----------------------------------------------------------------------------------------------

    public void choose(String action) {
        choose(action, view());
    }

    public void chooseForPet(String action, String pet) {
        choose(action, petPanel(pet));
    }

    public void submit() {
        click(single(all(Button.class).stream()
                .filter(button -> button.hasThemeName(ButtonVariant.LUMO_PRIMARY.getVariantName())).toList()));
    }

    public List<String> actions() {
        return actions(view());
    }

    public List<String> actions(Component root) {
        return Stream.concat(
                all(Button.class, root).stream().filter(Button::isEnabled).map(Button::getText),
                all(RouterLink.class, root).stream().map(HasText::getText)).toList();
    }

    private void choose(String action, Component root) {
        var buttons = all(Button.class, root).stream().filter(b -> b.getText().equals(action)).toList();
        if (buttons.isEmpty()) {
            follow(single(all(RouterLink.class, root).stream().filter(l -> l.getText().equals(action)).toList()));
        } else {
            click(single(buttons));
        }
    }

    private void click(Button button) {
        window.test(button).click();
        window.roundTrip();
    }

    private void follow(RouterLink link) {
        window.test(link).click();
        window.roundTrip();
    }

    private static <T> T single(List<T> found) {
        assertThat(found).hasSize(1);
        return found.getFirst();
    }

    // --- fields ------------------------------------------------------------------------------------------------

    /** The visible input fields by label. */
    public Map<String, Component> fields() {
        var fields = new LinkedHashMap<String, Component>();
        for (var field : all(Component.class)) {
            if (field instanceof HasValue<?, ?> && !(field instanceof Grid<?>)) {
                fields.put(((HasLabel) field).getLabel(), field);
            }
        }
        return fields;
    }

    public Component field(String label) {
        assertThat(fields()).containsKey(label);
        return fields().get(label);
    }

    public void enter(String label, String value) {
        switch (field(label)) {
            case TextField field -> window.test(TextFieldTester.class, field).setValue(value);
            case DatePicker field when value.isEmpty() -> {
                // the tester knows no way to empty the field
                assertThat(window.test(DatePickerTester.class, field).isUsable()).isTrue();
                field.clear();
            }
            case DatePicker field -> window.test(DatePickerTester.class, field)
                    .setValue(LocalDate.parse(value));
            case Select<?> field when value.isEmpty() ->
                    assertThat(shown(label)).as("a type cannot be removed").isEmpty();
            case Select<?> field -> window.test(SelectTester.class, field).selectItem(value);
            case Component other -> throw new AssertionError("Unknown kind of field: " + other);
        }
        window.roundTrip();
    }

    /** The value of a field the way the user sees it. */
    public String shown(String label) {
        return switch (field(label)) {
            case TextField field -> field.getValue();
            case DatePicker field -> field.getValue() == null ? "" : field.getValue().toString();
            case Select<?> field -> selected(field);
            case Component other -> throw new AssertionError("Unknown kind of field: " + other);
        };
    }

    private static <T> String selected(Select<T> select) {
        return select.getValue() == null ? "" : select.getItemLabelGenerator().apply(select.getValue());
    }

    @SuppressWarnings("unchecked")
    public List<String> offered(String label) {
        return window.test(SelectTester.class, (Select<?>) field(label)).getSuggestions();
    }

    public boolean isRejected(String label) {
        return ((HasValidation) field(label)).isInvalid();
    }

    public String error(String label) {
        return isRejected(label) ? ((HasValidation) field(label)).getErrorMessage() : "";
    }

    public List<String> rejectedFields() {
        return fields().keySet().stream().filter(this::isRejected).toList();
    }

    public List<String> notifications() {
        return window.find(Notification.class).all().stream()
                .map(notification -> notification.getElement().getProperty("text")).toList();
    }

    // --- read-only values --------------------------------------------------------------------------------------

    /** The labelled values of the view itself, without those of the pets. */
    public Map<String, String> facts() {
        return facts(all(DescriptionList.class).getFirst());
    }

    private static Map<String, String> facts(DescriptionList list) {
        var facts = new LinkedHashMap<String, String>();
        var texts = list.getChildren().map(Browser::text).toList();
        for (int i = 0; i < texts.size(); i += 2) {
            facts.put(texts.get(i), texts.get(i + 1));
        }
        return facts;
    }

    public List<Component> petPanels() {
        return all(Component.class).stream()
                .filter(c -> c.getElement().getClassList().contains("pet-panel")).toList();
    }

    public Map<String, String> petFacts(Component panel) {
        return facts(all(DescriptionList.class, panel).getFirst());
    }

    public Component petPanel(String pet) {
        return single(petPanels().stream().filter(panel -> petFacts(panel).get("Name").equals(pet)).toList());
    }

    /** The visits table below the component, without its header. */
    public static List<List<String>> visits(Component root) {
        var rows = new ArrayList<List<String>>();
        for (var table : all(NativeTable.class, root)) {
            for (var row : all(NativeTableRow.class, table.getBody())) {
                rows.add(all(NativeTableCell.class, row).stream().map(Browser::text).toList());
            }
        }
        return rows;
    }

    // --- lists -------------------------------------------------------------------------------------------------

    public boolean showsList() {
        return !all(Grid.class).isEmpty();
    }

    public Grid<?> grid() {
        return single(all(Grid.class));
    }

    public List<String> gridHeader() {
        return grid().getColumns().stream().map(Grid.Column::getHeaderText).toList();
    }

    public int gridSize() {
        return gridTester().size();
    }

    public List<String> gridRow(int row) {
        var tester = gridTester();
        return java.util.stream.IntStream.range(0, grid().getColumns().size()).mapToObj(column -> {
            try {
                return text(tester.getCellComponent(row, column));
            } catch (IllegalArgumentException _) {
                return tester.getCellText(row, column);
            }
        }).toList();
    }

    public void selectInGrid(String name) {
        for (int row = 0; row < gridSize(); row++) {
            if (gridRow(row).getFirst().equals(name)) {
                follow((RouterLink) gridTester().getCellComponent(row, 0));
                return;
            }
        }
        throw new AssertionError(name + " is not listed");
    }

    /** What the browser tells the server when the user scrolls to these rows. */
    public void scrollTo(int firstRow, int rows) {
        window.activate();
        grid().getDataCommunicator().setViewportRange(firstRow, rows);
        window.roundTrip();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private GridTester<Grid<Object>, Object> gridTester() {
        return window.test(GridTester.class, (Grid) grid());
    }
}
