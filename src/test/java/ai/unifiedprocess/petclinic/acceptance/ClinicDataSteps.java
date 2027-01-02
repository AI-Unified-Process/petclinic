package ai.unifiedprocess.petclinic.acceptance;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.flywaydb.core.Flyway;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.SQLDialect;
import org.jooq.exception.IntegrityConstraintViolationException;
import org.jooq.impl.DSL;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static ai.unifiedprocess.petclinic.jooq.Tables.OWNERS;
import static ai.unifiedprocess.petclinic.jooq.Tables.PETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.PET_TYPES;
import static ai.unifiedprocess.petclinic.jooq.Tables.SPECIALTIES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.VET_SPECIALTIES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VISITS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

/** Compares the catalog of the real database with the specification of the data. */
public class ClinicDataSteps {

    private static final Map<String, String> TABLES = Map.of(
            "owner", "owners",
            "pet", "pets",
            "visit", "visits",
            "veterinarian", "vets",
            "specialty", "specialties",
            "pet type", "pet_types");

    private static final String NEW_INSTALLATION = "new_installation";

    private final Database database;
    private Throwable refusal;
    private Connection connectionToNewInstallation;
    private DSLContext newInstallation;

    public ClinicDataSteps(Database database) {
        this.database = database;
    }

    private static String recordKept(String table) {
        return TABLES.entrySet().stream().filter(entry -> entry.getValue().equals(table))
                .map(Map.Entry::getKey).findFirst().orElse(table);
    }

    // Details

    @Then("^the stored details of an? (.+) are exactly:$")
    public void theStoredDetailsAreExactly(String record, DataTable details) {
        assertThat(storedDetails(TABLES.get(record))).containsExactlyInAnyOrderElementsOf(details.asMaps());
    }

    private List<Map<String, String>> storedDetails(String table) {
        var references = foreignKeys().stream().filter(key -> key.table().equals(table))
                .collect(Collectors.toMap(ForeignKey::column, ForeignKey::referencedTable));
        return database.dsl().fetch("""
                        SELECT column_name, data_type, character_maximum_length, is_nullable, is_identity
                        FROM information_schema.columns
                        WHERE table_schema = 'public' AND table_name = {0}""", DSL.inline(table))
                .map(column -> {
                    var name = column.get("column_name", String.class);
                    var details = new LinkedHashMap<String, String>();
                    details.put("Detail", detail(name));
                    details.put("Kind", kind(column, references.get(name)));
                    details.put("Maximum Length", column.get("character_maximum_length", String.class));
                    details.put("Mandatory", column.get("is_nullable", String.class).equals("NO") ? "yes" : "no");
                    return details;
                });
    }

    /** For example "First Name" for first_name, "Owner" for owner_id, and "Number" for id. */
    private static String detail(String column) {
        return column.equals("id") ? "Number" : Arrays.stream(column.replaceFirst("_id$", "").split("_"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    private static String kind(Record column, String referencedTable) {
        if (referencedTable != null) {
            return "reference to " + recordKept(referencedTable);
        }
        var type = column.get("data_type", String.class);
        return switch (type) {
            case "character varying" -> "text";
            case "bigint" -> column.get("is_identity", String.class).equals("YES")
                    ? "number" : "number that the database does not assign";
            default -> type;
        };
    }

    // Relations

    private record ForeignKey(String table, String column, String referencedTable, boolean mandatory, boolean unique) {
    }

    private List<ForeignKey> foreignKeys() {
        return database.dsl().fetch("""
                SELECT c.conrelid::regclass::text, a.attname, c.confrelid::regclass::text, a.attnotnull,
                       EXISTS (SELECT 1 FROM pg_index i WHERE i.indrelid = c.conrelid AND i.indisunique
                                                          AND i.indnatts = 1 AND i.indkey[0] = a.attnum)
                FROM pg_constraint c
                         JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
                WHERE c.contype = 'f' AND c.connamespace = 'public'::regnamespace""")
                .map(key -> new ForeignKey(key.get(0, String.class), key.get(1, String.class),
                        key.get(2, String.class), key.get(3, Boolean.class), key.get(4, Boolean.class)));
    }

    /** How many records of the second kind one record of the first kind can have, read from the foreign keys. */
    private Map<List<String>, String> storedRelations() {
        var relations = new LinkedHashMap<List<String>, String>();
        foreignKeys().stream().filter(key -> TABLES.containsValue(key.table())).forEach(key -> {
            var record = recordKept(key.table());
            var other = recordKept(key.referencedTable());
            relations.put(List.of(record, other), key.mandatory() ? "exactly one" : "zero or one");
            relations.put(List.of(other, record), key.unique() ? "zero or one" : "zero or more");
        });
        // A table without a kind of record of its own links two kinds with each other
        foreignKeys().stream().filter(key -> !TABLES.containsValue(key.table()))
                .collect(Collectors.groupingBy(ForeignKey::table)).values()
                .forEach(keys -> {
                    assertThat(keys).hasSize(2);
                    var first = recordKept(keys.getFirst().referencedTable());
                    var second = recordKept(keys.getLast().referencedTable());
                    relations.put(List.of(first, second), keys.getFirst().unique() ? "zero or one" : "zero or more");
                    relations.put(List.of(second, first), keys.getLast().unique() ? "zero or one" : "zero or more");
                });
        return relations;
    }

    @Then("the relations between the records are exactly:")
    public void theRelationsAreExactly(DataTable relations) {
        var stored = storedRelations();
        var specified = relations.asMaps().stream().collect(Collectors.toMap(
                row -> List.of(row.get("Record"), row.get("Other Record")), row -> row.get("How Many")));

        assertThat(stored).containsAllEntriesOf(specified);
        // Every stored relation is in the specification, at least in one of its two directions
        assertThat(stored.keySet())
                .allMatch(pair -> specified.containsKey(pair) || specified.containsKey(pair.reversed()));
    }

    // Uniqueness

    @When("a second pet {string} of {string} is written directly to the database")
    public void aSecondPetIsWrittenToTheDatabase(String pet, String owner) {
        var ownerId = database.ownerId(owner);
        refusal = catchThrowable(() -> database.insertPet(ownerId, pet));
    }

    private static final Pattern NAME = Pattern.compile("(?:the|another) (specialty|pet type) \"([^\"]+)\"");
    private static final Pattern HELD_SPECIALTY =
            Pattern.compile("\"(.+)\" with the specialty \"(.+)\"|the specialty \"(.+)\" for \"(.+)\" again");

    /** The reference data of a new installation is loaded, so the step checks that the record is there. */
    @Given("^the practice has loaded ((?:the specialty|the pet type \"|\"[^\"]+\" with the specialty).*)$")
    public void thePracticeHasLoaded(String existing) {
        var duplicate = catchThrowable(() -> load(existing));
        assertThat(duplicate).as("The record is there already").isNotNull();
    }

    @When("^the practice loads (.+)$")
    public void thePracticeLoads(String duplicate) {
        refusal = catchThrowable(() -> load(duplicate));
    }

    private void load(String description) {
        var held = HELD_SPECIALTY.matcher(description);
        var name = NAME.matcher(description);
        if (held.matches()) {
            var vet = held.group(1) != null ? held.group(1) : held.group(4);
            var specialty = held.group(2) != null ? held.group(2) : held.group(3);
            database.insertVetSpecialty(vetId(vet), specialty);
        } else if (name.matches() && name.group(1).equals("specialty")) {
            database.insertName(SPECIALTIES, SPECIALTIES.NAME, name.group(2));
        } else if (name.matches()) {
            database.insertName(PET_TYPES, PET_TYPES.NAME, name.group(2));
        } else {
            throw new IllegalArgumentException(description);
        }
    }

    private long vetId(String fullName) {
        return database.dsl().select(VETS.ID).from(VETS)
                .where(VETS.FIRST_NAME.concat(" ").concat(VETS.LAST_NAME).eq(fullName))
                .fetchSingle(VETS.ID);
    }

    @Then("the database refuses it")
    public void theDatabaseRefusesIt() {
        assertThat(refusal).isInstanceOfAny(
                DataIntegrityViolationException.class, IntegrityConstraintViolationException.class);
        assertThat(refusal).hasMessageContaining("unique constraint");
    }

    // New installation

    /** Creates an empty database next to the one of the application and runs the migrations there. */
    @Given("a new installation")
    public void aNewInstallation() throws SQLException {
        dropNewInstallation();
        database.dsl().execute("CREATE DATABASE " + NEW_INSTALLATION);
        connectionToNewInstallation = database.connect(NEW_INSTALLATION);
        var metaData = connectionToNewInstallation.getMetaData();
        Flyway.configure()
                .dataSource(metaData.getURL(), metaData.getUserName(), database.password())
                .locations("classpath:db/migration")
                .load()
                .migrate();
        newInstallation = DSL.using(connectionToNewInstallation, SQLDialect.POSTGRES);
    }

    @After
    public void dropNewInstallation() throws SQLException {
        if (connectionToNewInstallation != null) {
            connectionToNewInstallation.close();
            database.dsl().execute("DROP DATABASE IF EXISTS " + NEW_INSTALLATION);
        }
    }

    @Then("the pet types are exactly {string}")
    public void thePetTypesAreExactly(String types) {
        assertThat(newInstallation.fetchValues(PET_TYPES.NAME)).containsExactlyInAnyOrder(types.split(", "));
    }

    @Then("the specialties are exactly {string}")
    public void theSpecialtiesAreExactly(String specialties) {
        assertThat(newInstallation.fetchValues(SPECIALTIES.NAME)).containsExactlyInAnyOrder(specialties.split(", "));
    }

    @Then("the veterinarians are exactly:")
    public void theVeterinariansAreExactly(DataTable vets) {
        var specialties = multiset(select(SPECIALTIES.NAME)
                .from(VET_SPECIALTIES).join(SPECIALTIES).on(SPECIALTIES.ID.eq(VET_SPECIALTIES.SPECIALTY_ID))
                .where(VET_SPECIALTIES.VET_ID.eq(VETS.ID))
                .orderBy(SPECIALTIES.NAME));
        var stored = newInstallation.select(VETS.FIRST_NAME, VETS.LAST_NAME, specialties)
                .from(VETS)
                .fetch(vet -> Arrays.asList(vet.value1(), vet.value2(),
                        vet.value3().isEmpty() ? null : String.join(", ", vet.value3().getValues(SPECIALTIES.NAME))));
        assertThat(stored).containsExactlyInAnyOrderElementsOf(vets.asLists().stream().skip(1).toList());
    }

    @Then("no owner, no pet, and no visit is stored")
    public void noCustomerIsStored() {
        assertThat(newInstallation.fetchCount(OWNERS)).isZero();
        assertThat(newInstallation.fetchCount(PETS)).isZero();
        assertThat(newInstallation.fetchCount(VISITS)).isZero();
    }
}
