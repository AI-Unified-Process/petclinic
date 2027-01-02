package ai.unifiedprocess.petclinic.features;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import org.jooq.Constants;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.ForeignKey;
import org.jooq.Index;
import org.jooq.Table;
import org.jooq.TableField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The steps of {@code docs/quality.feature} and {@code docs/entity_model.feature}. */
public class QualitySteps {

    private static final Path SOURCES = Path.of("src", "main", "java");

    @Autowired
    private DSLContext dsl;

    // --- Technology -----------------------------------------------------------------

    @Then("the scenarios run against a real PostgreSQL {int}")
    public void realPostgres(int major) {
        dsl.connection((Connection connection) -> {
            assertEquals("PostgreSQL", connection.getMetaData().getDatabaseProductName());
            assertEquals(major, connection.getMetaData().getDatabaseMajorVersion());
        });
    }

    @Then("the build compiles for Java {string}")
    public void javaOfTheBuild(String version) throws IOException {
        assertEquals(version, pomProperty("java.version"));
    }

    @Then("the application runs on Java {string}")
    public void javaAtRuntime(String version) {
        assertEquals(version, Integer.toString(Runtime.version().feature()));
    }

    @Then("the application runs on Spring Boot {string}")
    public void springBoot(String version) {
        assertVersion(version, SpringBootVersion.getVersion());
    }

    @Then("the build uses Vaadin {string}")
    public void vaadin(String version) throws IOException {
        assertVersion(version, pomProperty("vaadin.version"));
    }

    @Then("the application runs on jOOQ {string}")
    public void jooq(String version) {
        assertVersion(version, Constants.FULL_VERSION);
    }

    @Then("the build and the tests use the database image {string}")
    public void databaseImage(String image) throws IOException {
        assertTrue(Files.readString(Path.of("pom.xml")).contains("<containerImage>" + image + "</containerImage>"));
        assertTrue(Files.readString(Path.of("src", "test", "java", "ai", "unifiedprocess", "petclinic",
                "TestcontainersConfiguration.java")).contains('"' + image + '"'));
    }

    @Then("the application has no security library")
    public void noSecurity() throws IOException {
        assertFalse(Files.readString(Path.of("pom.xml")).contains("security"));
    }

    @Then("the code contains none of {string}")
    public void codeContainsNone(String names) throws IOException {
        for (Path file : files(SOURCES, ".java")) {
            String code = Files.readString(file);
            Values.list(names).forEach(name -> assertFalse(code.contains(name), file + " contains " + name));
        }
    }

    // --- Database ----------------------------------------------------------------------

    @Then("every table of the database is created by a migration under {string}")
    public void tablesComeFromMigrations(String directory) throws IOException {
        StringBuilder scripts = new StringBuilder();
        for (Path file : files(Path.of(directory), ".sql")) {
            scripts.append(Files.readString(file).toLowerCase());
        }
        List<String> tables = tables().map(Table::getName).filter(name -> !name.equals("flyway_schema_history")).toList();
        assertFalse(tables.isEmpty());
        tables.forEach(name -> assertTrue(scripts.toString().contains("create table " + name + " "), name));
    }

    @Then("the table {string} has exactly these columns:")
    public void columns(String name, DataTable expected) {
        Table<?> table = clinicTable(name);
        List<List<String>> actual = Stream.of(table.fields()).map(field -> List.of(
                field.getName(), type(field), field.getDataType().nullable() ? "no" : "yes", references(table, field)))
                .toList();
        assertEquals(Values.rows(expected).stream().map(row -> row.subList(0, 4)).toList(), actual);
    }

    @Then("the primary key of {string} is {string}")
    public void primaryKey(String name, String columns) {
        assertEquals(Values.list(columns),
                clinicTable(name).getPrimaryKey().getFields().stream().map(TableField::getName).toList());
    }

    @Then("the primary key of {string} is {string}, assigned from a sequence")
    public void primaryKeyFromSequence(String tableName, String column) {
        primaryKey(tableName, column);
        String defaultValue = dsl.select(field(name("column_default"), String.class))
                .from(table(name("information_schema", "columns")))
                .where(field(name("table_name"), String.class).eq(tableName))
                .and(field(name("column_name"), String.class).eq(column))
                .fetchSingle().value1();
        assertTrue(defaultValue != null && defaultValue.startsWith("nextval("), "No sequence behind " + tableName);
    }

    @Then("the table {string} rejects two rows with the same {string}")
    public void unique(String name, String column) {
        assertTrue(clinicTable(name).getUniqueKeys().stream().anyMatch(key ->
                key.getFields().stream().map(TableField::getName).toList().equals(List.of(column))));
    }

    @Then("the table {string} rejects two pets of one owner whose names differ only in case")
    public void uniquePetName(String name) {
        List<Index> unique = clinicTable(name).getIndexes().stream().filter(Index::getUnique).toList();
        assertTrue(unique.stream().map(Index::toString).anyMatch(Pattern.compile("owner_name").asPredicate()),
                "No unique index on owner and name: " + unique);
    }

    // --- Helpers -------------------------------------------------------------------------

    private Stream<Table<?>> tables() {
        return dsl.meta().getTables().stream().filter(table -> "public".equals(table.getSchema().getName()));
    }

    private Table<?> clinicTable(String name) {
        return tables().filter(table -> table.getName().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("No table " + name));
    }

    private static String type(Field<?> field) {
        return switch (field.getDataType().getSQLDataType().getTypeName()) {
            case "varchar" -> "varchar(" + field.getDataType().length() + ")";
            case String other -> other;
        };
    }

    private static String references(Table<?> table, Field<?> field) {
        return table.getReferences().stream()
                .filter(key -> key.getFields().stream().anyMatch(column -> column.getName().equals(field.getName())))
                .map(ForeignKey::getKey).map(key -> key.getTable().getName())
                .findFirst().orElse("");
    }

    /** {@code 3.21} covers every 3.21.x; {@code 4.1.1} only itself. */
    private static void assertVersion(String specified, String actual) {
        assertTrue(actual.equals(specified) || actual.startsWith(specified + "."),
                "Specified " + specified + ", but the project uses " + actual);
    }

    private static String pomProperty(String name) throws IOException {
        Matcher matcher = Pattern.compile("<" + Pattern.quote(name) + ">([^<]+)<")
                .matcher(Files.readString(Path.of("pom.xml")));
        assertTrue(matcher.find(), "No " + name + " in pom.xml");
        return matcher.group(1);
    }

    private static List<Path> files(Path directory, String suffix) throws IOException {
        try (Stream<Path> files = Files.walk(directory)) {
            return files.filter(file -> file.toString().endsWith(suffix)).toList();
        }
    }
}
