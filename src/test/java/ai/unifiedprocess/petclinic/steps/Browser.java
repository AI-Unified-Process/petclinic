package ai.unifiedprocess.petclinic.steps;

import ai.unifiedprocess.petclinic.TestDatabase;
import com.vaadin.browserless.ComponentTester;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.browserless.ViewPackages;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import io.cucumber.spring.CucumberContextConfiguration;
import org.jooq.ExecuteListenerProvider;
import org.jooq.impl.DefaultExecuteListenerProvider;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The user's browser window: the real application on a real database, with Vaadin's browserless test support in place
 * of the browser.
 */
@CucumberContextConfiguration
@SpringBootTest
@Import({TestDatabase.class, Browser.Configuration.class})
@ViewPackages(packages = "ai.unifiedprocess.petclinic")
public class Browser extends SpringBrowserlessTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Configuration {

        @Bean
        ClinicDatabase clinicDatabase(DataSource dataSource) {
            return new ClinicDatabase(dataSource);
        }

        @Bean
        QueryLog queryLog() {
            return new QueryLog();
        }

        @Bean
        ExecuteListenerProvider queryLogProvider(QueryLog queryLog) {
            return new DefaultExecuteListenerProvider(queryLog);
        }
    }

    void start() {
        initVaadinEnvironment();
    }

    void stop() {
        cleanVaadinEnvironment();
    }

    void open(String address) {
        UI.getCurrent().navigate(address.startsWith("/") ? address.substring(1) : address);
        respond();
    }

    /** What happens when the server answers a request, for example a list loading its first rows. */
    void respond() {
        roundTrip();
    }

    Component view() {
        return ((Component) getCurrentView());
    }

    <T extends Component> List<T> all(Class<T> type) {
        return find(type, view()).all().stream().filter(Browser::shown).toList();
    }

    static boolean shown(Component component) {
        return !(component instanceof Text) && component.isVisible() && component.getParent().map(Browser::shown).orElse(true);
    }

    // actions

    Button button(String caption) {
        return button(caption, view());
    }

    Button button(String caption, Component within) {
        return find(Button.class, within).withText(caption).single();
    }

    void click(Button button) {
        test(button).click();
        respond();
    }

    void submit() {
        // what an earlier step reported must not count as the answer to this submission
        find(Notification.class).all().forEach(Notification::close);
        click(find(Button.class, view()).withId("submit").single());
    }

    void cancel() {
        click(find(Button.class, view()).withId("cancel").single());
    }

    // fields

    List<Component> fields() {
        List<Component> fields = new ArrayList<>();
        collectFields(view(), fields);
        return fields;
    }

    private static void collectFields(Component component, List<Component> fields) {
        if (!(component instanceof Text) && component.isVisible()) {
            if (component instanceof HasValue<?, ?> && component instanceof HasLabel) {
                fields.add(component);
            } else {
                component.getChildren().forEach(child -> collectFields(child, fields));
            }
        }
    }

    static String label(Component field) {
        return ((HasLabel) field).getLabel();
    }

    Component field(String label) {
        List<Component> found = fields().stream().filter(field -> label.equals(label(field))).toList();
        assertThat(found).as("field \"%s\"", label).hasSize(1);
        return found.getFirst();
    }

    HasValidation validated(String label) {
        return (HasValidation) field(label);
    }

    List<String> rejectedFields() {
        return fields().stream().filter(field -> ((HasValidation) field).isInvalid()).map(Browser::label).toList();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    String fieldValue(String label) {
        return switch (field(label)) {
            case TextField text -> text.getValue();
            case DatePicker date -> date.getValue() == null ? "" : date.getValue().toString();
            case Select select -> select.getValue() == null ? ""
                    : (String) select.getItemLabelGenerator().apply(select.getValue());
            case Component other -> throw new AssertionError("unknown kind of field: " + other);
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    void enter(String label, String value) {
        switch (field(label)) {
            case TextField text -> test(text).setValue(value);
            case DatePicker date when value.isEmpty() -> new ClearableDate(date).clear();
            case DatePicker date -> test(date).setValue(LocalDate.parse(value));
            case Select select -> {
                // leaving the type open is not an action: the field offers no empty choice
                if (!value.isEmpty() || select.getValue() != null) {
                    test((Select<Object>) select).selectItem(value.isEmpty() ? null : value);
                }
            }
            case Component other -> throw new AssertionError("unknown kind of field: " + other);
        }
        respond();
    }

    /** Vaadin's own tester refuses to clear a mandatory date, which a user can do. */
    private static class ClearableDate extends ComponentTester<DatePicker> {

        ClearableDate(DatePicker date) {
            super(date);
        }

        void clear() {
            ensureComponentIsUsable();
            setValueAsUser(null);
        }
    }

    Select<?> select(String label) {
        return (Select<?>) field(label);
    }

    List<String> offers(String label) {
        return test(select(label)).getSuggestions();
    }

    // lists

    Grid<?> list() {
        List<Grid> lists = all(Grid.class);
        assertThat(lists).as("lists in the view").hasSize(1);
        return lists.getFirst();
    }

    List<String> header(Grid<?> grid) {
        return grid.getColumns().stream().map(Grid.Column::getHeaderText).toList();
    }

    List<List<String>> rows(Grid<?> grid) {
        var tester = test(grid);
        return IntStream.range(0, tester.size())
                .mapToObj(row -> IntStream.range(0, grid.getColumns().size())
                        .mapToObj(column -> tester.getCellText(row, column))
                        .toList())
                .toList();
    }

    void select(Grid<?> grid, int row) {
        test(grid).clickRow(row);
        respond();
    }

    // messages

    List<String> notifications() {
        return find(Notification.class).all().stream().map(notification -> test(notification).getText()).toList();
    }
}
