package ai.unifiedprocess.petclinic.steps;

import static ai.unifiedprocess.petclinic.support.Values.list;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ai.unifiedprocess.petclinic.PetclinicApplication;
import ai.unifiedprocess.petclinic.support.ClinicData;
import ai.unifiedprocess.petclinic.support.TestDatabase;
import com.vaadin.flow.server.Platform;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;
import org.jooq.Constants;
import org.springframework.boot.SpringBootVersion;
import org.springframework.dao.DuplicateKeyException;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The constraints on technology and the database schema. */
public class TechnologySteps {

    private final ClinicData data;
    private final PostgreSQLContainer container;

    public TechnologySteps(ClinicData data, PostgreSQLContainer container) {
        this.data = data;
        this.container = container;
    }

    // --- versions ----------------------------------------------------------------------------------------------

    @Then("the scenarios run against a real PostgreSQL {int}")
    public void realPostgres(int version) {
        assertThat(data.jdbc().queryForObject("SELECT version()", String.class)).startsWith("PostgreSQL " + version + ".");
    }

    @Then("the build compiles for Java {string}")
    public void compilesFor(String version) throws IOException {
        assertThat(TestDatabase.buildProperty("compiler.release")).isEqualTo(version);
        try (var in = new DataInputStream(
                PetclinicApplication.class.getResourceAsStream("PetclinicApplication.class"))) {
            in.skipNBytes(6);
            assertThat(in.readUnsignedShort() - 44).as("version of the class files").isEqualTo(Integer.parseInt(version));
        }
    }

    @Then("the application runs on Java {string}")
    public void runsOnJava(String version) {
        assertThat(Runtime.version().feature()).isEqualTo(Integer.parseInt(version));
    }

    @Then("the application runs on Spring Boot {string}")
    public void runsOnSpringBoot(String version) {
        assertThat(SpringBootVersion.getVersion()).isEqualTo(version);
    }

    @Then("the build uses Vaadin {string}")
    public void usesVaadin(String version) {
        assertThat(TestDatabase.buildProperty("vaadin.version")).startsWith(version + ".");
        assertThat(Platform.getVaadinVersion()).hasValueSatisfying(v -> assertThat(v).startsWith(version + "."));
    }

    @Then("the application runs on jOOQ {string}")
    public void runsOnJooq(String version) {
        assertThat(Constants.FULL_VERSION).startsWith(version + ".");
    }

    @Then("the build and the tests use the database image {string}")
    public void databaseImage(String image) throws IOException {
        assertThat(container.getDockerImageName()).isEqualTo(image);
        var pom = Files.readString(Path.of("pom.xml"));
        assertThat(pom).contains("<database.image>" + image + "</database.image>")
                .contains("<containerImage>${database.image}</containerImage>");
    }

    // --- what the code does not contain ------------------------------------------------------------------------

    @Then("the code contains none of {string}")
    public void codeWithout(String words) throws IOException {
        try (var files = Files.walk(Path.of("src/main"))) {
            var sources = files.filter(Files::isRegularFile).toList();
            assertThat(sources).isNotEmpty();
            for (var source : sources) {
                assertThat(Files.readString(source)).as(source.toString())
                        .doesNotContain(list(words).toArray(String[]::new));
            }
        }
    }

    @Then("the application has no security library")
    public void noSecurityLibrary() {
        assertThat(System.getProperty("java.class.path").toLowerCase()
                .split(Pattern.quote(System.getProperty("path.separator"))))
                .noneMatch(entry -> entry.matches(".*(spring-security|shiro|keycloak|pac4j).*"));
        assertThatThrownBy(() -> Class.forName("org.springframework.security.core.Authentication"))
                .isInstanceOf(ClassNotFoundException.class);
    }

    // --- schema ------------------------------------------------------------------------------------------------

    @Then("every table of the database is created by a migration under {string}")
    public void tablesFromMigrations(String directory) throws IOException {
        var scripts = new ArrayList<String>();
        var created = new ArrayList<String>();
        try (var files = Files.list(Path.of(directory))) {
            for (var file : files.sorted().toList()) {
                scripts.add(file.getFileName().toString());
                Pattern.compile("CREATE TABLE (\\w+)").matcher(Files.readString(file)).results()
                        .forEach(match -> created.add(match.group(1)));
            }
        }
        assertThat(data.jdbc().queryForList(
                "SELECT script FROM flyway_schema_history WHERE success ORDER BY installed_rank", String.class))
                .isEqualTo(scripts);
        assertThat(data.jdbc().queryForList("SELECT tablename FROM pg_tables "
                + "WHERE schemaname = 'public' AND tablename <> 'flyway_schema_history'", String.class))
                .containsExactlyInAnyOrderElementsOf(created);
    }

    @Then("the table {string} has exactly these columns:")
    public void columns(String table, DataTable expected) {
        var references = new HashMap<String, String>();
        data.jdbc().query("""
                SELECT a.attname, c.confrelid::regclass::text
                FROM pg_constraint c JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = ANY (c.conkey)
                WHERE c.contype = 'f' AND c.conrelid = ?::regclass""",
                row -> {
                    references.put(row.getString(1), row.getString(2));
                }, table);
        var columns = data.jdbc().query("""
                SELECT attname, format_type(atttypid, atttypmod), attnotnull, col_description(attrelid, attnum)
                FROM pg_attribute WHERE attrelid = ?::regclass AND attnum > 0 AND NOT attisdropped
                ORDER BY attnum""",
                (row, _) -> List.of(row.getString(1),
                        row.getString(2).replace("character varying", "varchar"),
                        row.getBoolean(3) ? "yes" : "no",
                        references.getOrDefault(row.getString(1), ""),
                        row.getString(4)), table);
        assertThat(columns).isEqualTo(
                ai.unifiedprocess.petclinic.support.Values.rowsWithoutHeader(expected));
    }

    @Then("the primary key of {string} is {string}")
    public void primaryKey(String table, String columns) {
        assertThat(data.jdbc().queryForList("""
                SELECT a.attname FROM pg_index i
                JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY (i.indkey)
                WHERE i.indisprimary AND i.indrelid = ?::regclass
                ORDER BY array_position(i.indkey::int[], a.attnum::int)""", String.class, table))
                .isEqualTo(list(columns));
    }

    @Then("the primary key of {string} is {string}, assigned from a sequence")
    public void primaryKeyFromSequence(String table, String column) {
        primaryKey(table, column);
        assertThat(data.jdbc().queryForObject("SELECT pg_get_serial_sequence(?, ?)", String.class, table, column))
                .isNotNull();
    }

    @Then("the table {string} rejects two pets of one owner whose names differ only in case")
    public void rejectsSamePetName(String table) {
        assertThat(table).isEqualTo("pets");
        data.addPet("George Franklin", "Twin", "2020-01-01", "cat");
        assertThatThrownBy(() -> data.addPet("George Franklin", "tWIN", "2021-01-01", "dog"))
                .isInstanceOf(DuplicateKeyException.class);
        data.addPet("Betty Davis", "tWIN", "2021-01-01", "dog");
    }

    @Then("the table {string} rejects two rows with the same {string}")
    public void rejectsSameValue(String table, String column) {
        var insert = "INSERT INTO " + table + " (" + column + ") VALUES ('twin')";
        data.jdbc().update(insert);
        assertThatThrownBy(() -> data.jdbc().update(insert)).isInstanceOf(DuplicateKeyException.class);
    }
}
