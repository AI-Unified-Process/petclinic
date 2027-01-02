package ai.unifiedprocess.petclinic.steps;

import ai.unifiedprocess.petclinic.PetclinicApplication;
import com.vaadin.flow.server.Version;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import org.jooq.Constants;
import org.jooq.DSLContext;
import org.springframework.boot.SpringBootVersion;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static ai.unifiedprocess.petclinic.steps.Values.names;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** The technology constraints (docs/quality.feature) and the schema (docs/entity_model.feature). */
public class TechnologySteps {

    private static final Path MIGRATIONS = Path.of("src/main/resources/db/migration");

    private final ClinicDatabase clinic;
    private final DSLContext dsl;
    private final PostgreSQLContainer postgres;

    public TechnologySteps(ClinicDatabase clinic, DSLContext dsl, PostgreSQLContainer postgres) {
        this.clinic = clinic;
        this.dsl = dsl;
        this.postgres = postgres;
    }

    // ---- quality

    @Then("the scenarios run against a real PostgreSQL {int}")
    public void realPostgres(int version) {
        // asked through the application's own database access
        String server = dsl.fetchSingle("select version()").into(String.class);
        assertThat(server).startsWith("PostgreSQL " + version + ".");
        assertThat(postgres.isRunning()).isTrue();
    }

    @Then("the build compiles for Java {string}")
    public void compiledFor(String version) throws IOException {
        String resource = "/" + PetclinicApplication.class.getName().replace('.', '/') + ".class";
        try (var in = new DataInputStream(PetclinicApplication.class.getResourceAsStream(resource))) {
            in.readInt(); // magic number
            in.readUnsignedShort(); // minor version
            assertThat(in.readUnsignedShort() - 44).isEqualTo(Integer.parseInt(version));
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
    public void usesVaadin(String version) throws IOException {
        assertThat(pomProperty("vaadin.version")).startsWith(version + ".");
        // the platform and its server core share major and minor version
        assertThat(Version.getMajorVersion() + "." + Version.getMinorVersion()).isEqualTo(version);
    }

    @Then("the application runs on jOOQ {string}")
    public void runsOnJooq(String version) {
        assertThat(Constants.FULL_VERSION).startsWith(version + ".");
    }

    @Then("the code contains none of {string}")
    public void codeContainsNoneOf(String words) throws IOException {
        List<Path> sources = files(Path.of("src/main/java"), ".java");
        assertThat(sources).isNotEmpty();
        for (Path source : sources) {
            assertThat(Files.readString(source)).as(source.toString())
                    .doesNotContain(names(words).toArray(String[]::new));
        }
    }

    @Then("the build and the tests use the database image {string}")
    public void databaseImage(String image) throws IOException {
        assertThat(pomProperty("database.image")).isEqualTo(image);
        assertThat(Files.readString(Path.of("pom.xml")))
                .contains("<containerImage>${database.image}</containerImage>");
        assertThat(postgres.getDockerImageName()).isEqualTo(image);
    }

    @Then("every table of the database is created by a migration under {string}")
    public void tablesCreatedByMigrations(String directory) throws IOException {
        List<String> created = new ArrayList<>();
        for (Path migration : files(Path.of(directory), ".sql")) {
            Matcher matcher = Pattern.compile("(?i)create\\s+table\\s+(\\w+)").matcher(Files.readString(migration));
            while (matcher.find()) {
                created.add(matcher.group(1));
            }
        }
        List<String> tables = clinic.jdbc.queryForList("""
                select table_name from information_schema.tables
                where table_schema not in ('pg_catalog', 'information_schema')
                  and table_name <> 'flyway_schema_history'""", String.class);
        assertThat(tables).isNotEmpty();
        assertThat(created).containsExactlyInAnyOrderElementsOf(tables);
        assertThat(clinic.jdbc.queryForList("select script from flyway_schema_history where success", String.class))
                .containsExactlyInAnyOrderElementsOf(
                        files(MIGRATIONS, ".sql").stream().map(path -> path.getFileName().toString()).toList());
    }

    @Then("the application has no security library")
    public void noSecurityLibrary() {
        assertThat(System.getProperty("java.class.path").split(Pattern.quote(System.getProperty("path.separator"))))
                .hasSizeGreaterThan(50)
                .noneMatch(entry -> entry.matches(".*(spring-security|spring-boot-security|shiro|keycloak|pac4j).*"));
    }

    private static String pomProperty(String name) throws IOException {
        Matcher matcher = Pattern.compile("<" + Pattern.quote(name) + ">([^<]+)<")
                .matcher(Files.readString(Path.of("pom.xml")));
        assertThat(matcher.find()).as("property %s", name).isTrue();
        return matcher.group(1);
    }

    private static List<Path> files(Path directory, String suffix) throws IOException {
        try (Stream<Path> files = Files.walk(directory)) {
            return files.filter(file -> file.toString().endsWith(suffix)).toList();
        }
    }

    // ---- entity model

    @Then("the table {string} has exactly these columns:")
    public void columns(String table, DataTable expected) {
        List<String> actual = clinic.jdbc.query("""
                select a.attname,
                       replace(format_type(a.atttypid, a.atttypmod), 'character varying', 'varchar'),
                       a.attnotnull,
                       (select string_agg(c.confrelid::regclass::text, ',')
                        from pg_constraint c
                        where c.contype = 'f' and c.conrelid = a.attrelid and c.conkey = array [a.attnum])
                from pg_attribute a
                where a.attrelid = ?::regclass and a.attnum > 0 and not a.attisdropped""",
                (row, _) -> "%s %s %s %s".formatted(row.getString(1), row.getString(2),
                        row.getBoolean(3) ? "yes" : "no", row.getString(4) == null ? "" : row.getString(4)),
                table);
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected.asMaps().stream()
                .map(column -> "%s %s %s %s".formatted(column.get("attribute"), column.get("type"),
                        column.get("mandatory"), column.get("references") == null ? "" : column.get("references")))
                .toList());
    }

    @Then("the primary key of {string} is {string}")
    public void primaryKey(String table, String columns) {
        assertThat(clinic.jdbc.queryForObject("""
                select string_agg(a.attname, ', ' order by array_position(c.conkey, a.attnum))
                from pg_constraint c
                         join pg_attribute a on a.attrelid = c.conrelid and a.attnum = any (c.conkey)
                where c.contype = 'p' and c.conrelid = ?::regclass""", String.class, table)).isEqualTo(columns);
    }

    @Then("the primary key of {string} is {string}, assigned from a sequence")
    public void primaryKeyFromSequence(String table, String column) {
        primaryKey(table, column);
        assertThat(clinic.jdbc.queryForObject("select pg_get_serial_sequence(?, ?)", String.class, table, column))
                .as("sequence of %s.%s", table, column).isNotNull();
    }

    @Then("the table {string} rejects two pets of one owner whose names differ only in case")
    public void rejectsPetsDifferingInCase(String table) {
        int owner = clinic.ownerId("George Franklin");
        int type = clinic.typeId("cat");
        String insert = "insert into " + table + " (name, birth_date, type_id, owner_id) values (?, '2020-01-01', ?, ?)";
        rejectsSecond(() -> clinic.jdbc.update(insert, "Twin", type, owner),
                () -> clinic.jdbc.update(insert, "tWIN", type, owner));
    }

    @Then("the table {string} rejects two rows with the same {string}")
    public void rejectsSame(String table, String column) {
        String insert = "insert into " + table + " (" + column + ") values ('Twin')";
        rejectsSecond(() -> clinic.jdbc.update(insert), () -> clinic.jdbc.update(insert));
    }

    private void rejectsSecond(Runnable first, Runnable second) {
        new TransactionTemplate(new JdbcTransactionManager(clinic.dataSource)).executeWithoutResult(transaction -> {
            transaction.setRollbackOnly();
            first.run();
            assertThatExceptionOfType(DuplicateKeyException.class).isThrownBy(second::run);
        });
    }
}
