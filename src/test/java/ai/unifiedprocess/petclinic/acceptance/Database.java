package ai.unifiedprocess.petclinic.acceptance;

import com.zaxxer.hikari.HikariDataSource;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.jooq.Record;
import org.jooq.SQLDialect;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.impl.DSL;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static ai.unifiedprocess.petclinic.jooq.Tables.OWNERS;
import static ai.unifiedprocess.petclinic.jooq.Tables.PETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.PET_TYPES;
import static ai.unifiedprocess.petclinic.jooq.Tables.SPECIALTIES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VETS;
import static ai.unifiedprocess.petclinic.jooq.Tables.VET_SPECIALTIES;
import static ai.unifiedprocess.petclinic.jooq.Tables.VISITS;

/** Puts records directly into the real database and reads them back, past the application. */
class Database {

    private static final List<Table<?>> CUSTOMER_TABLES = List.of(OWNERS, PETS, VISITS);

    private final DSLContext dsl;
    private final HikariDataSource pool;
    private final PostgreSQLContainer container;
    private boolean available = true;

    Database(DSLContext dsl, HikariDataSource pool, PostgreSQLContainer container) {
        this.dsl = dsl;
        this.pool = pool;
        this.container = container;
    }

    DSLContext dsl() {
        return dsl;
    }

    /** A connection of its own, outside the connection pool of the application. */
    Connection connect(String databaseName) throws SQLException {
        var url = "jdbc:postgresql://%s:%d/%s".formatted(
                container.getHost(), container.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT), databaseName);
        return DriverManager.getConnection(url, container.getUsername(), container.getPassword());
    }

    String password() {
        return container.getPassword();
    }

    String name() {
        return container.getDatabaseName();
    }

    /** Brings the database into the state of a new installation. */
    void reset() {
        dsl.execute("TRUNCATE visits, pets, owners, vet_specialties, vets, specialties, pet_types RESTART IDENTITY");
        try (var script = getClass().getResourceAsStream("/db/migration/V2__load_reference_data.sql")) {
            dsl.execute(new String(script.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    boolean isAvailable() {
        return available;
    }

    /** Closes the database for the application, or opens it again. It is the database that refuses, not a mock. */
    void setAvailable(boolean available) {
        this.available = available;
        try (var connection = connect("postgres")) {
            var admin = DSL.using(connection, SQLDialect.POSTGRES);
            admin.execute("ALTER DATABASE {0} ALLOW_CONNECTIONS {1}", DSL.name(name()), DSL.inline(available));
            if (available) {
                pool.getHikariPoolMXBean().softEvictConnections();
            } else {
                admin.fetch("SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = {0}",
                        DSL.inline(name()));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    // Owners

    long insertOwner(String fullName) {
        return insertOwner(fullName, Map.of());
    }

    /** Details that the scenario does not name get a valid value. */
    long insertOwner(String fullName, Map<String, String> details) {
        var firstName = fullName.substring(0, fullName.indexOf(' '));
        var lastName = fullName.substring(fullName.indexOf(' ') + 1);
        return dsl.insertInto(OWNERS)
                .set(OWNERS.FIRST_NAME, firstName)
                .set(OWNERS.LAST_NAME, lastName)
                .set(OWNERS.ADDRESS, details.getOrDefault("Address", "1 Main St."))
                .set(OWNERS.CITY, details.getOrDefault("City", "Springfield"))
                .set(OWNERS.TELEPHONE, details.getOrDefault("Telephone", "6085550100"))
                .returningResult(OWNERS.ID)
                .fetchSingle(OWNERS.ID);
    }

    /** Registers owners whose order in the list is the order of their numbers. */
    void insertOwners(int count) {
        dsl.execute("""
                INSERT INTO owners (first_name, last_name, address, city, telephone)
                SELECT 'Test', 'Owner' || lpad(n::text, 6, '0'), '1 Main St.', 'Springfield', '6085550100'
                FROM generate_series(1, {0}) AS n""", DSL.inline(count));
    }

    void deleteCustomers() {
        dsl.deleteFrom(VISITS).execute();
        dsl.deleteFrom(PETS).execute();
        dsl.deleteFrom(OWNERS).execute();
    }

    /** The number of the owner, or of the one who was registered first if several have the same name. */
    long ownerId(String fullName) {
        var ids = ownerIds(fullName);
        if (ids.isEmpty()) {
            throw new AssertionError("No owner \"%s\" is stored".formatted(fullName));
        }
        return ids.getFirst();
    }

    List<Long> ownerIds(String fullName) {
        return dsl.select(OWNERS.ID)
                .from(OWNERS)
                .where(DSL.concat(OWNERS.FIRST_NAME, DSL.inline(" "), OWNERS.LAST_NAME).eq(fullName))
                .orderBy(OWNERS.ID)
                .fetch(OWNERS.ID);
    }

    long newestOwnerId() {
        return dsl.select(DSL.max(OWNERS.ID)).from(OWNERS).fetchSingle(DSL.max(OWNERS.ID));
    }

    Map<String, String> owner(long id) {
        return dsl.selectFrom(OWNERS).where(OWNERS.ID.eq(id)).fetchSingle(owner -> ordered(
                "First Name", owner.getFirstName(),
                "Last Name", owner.getLastName(),
                "Address", owner.getAddress(),
                "City", owner.getCity(),
                "Telephone", owner.getTelephone()));
    }

    // Pets and visits

    long insertPet(long ownerId, String name) {
        return insertPet(ownerId, name, LocalDate.of(2010, 9, 7), "cat");
    }

    long insertPet(long ownerId, String name, LocalDate birthDate, String type) {
        return dsl.insertInto(PETS)
                .set(PETS.OWNER_ID, ownerId)
                .set(PETS.NAME, name)
                .set(PETS.BIRTH_DATE, birthDate)
                .set(PETS.TYPE_ID, dsl.select(PET_TYPES.ID).from(PET_TYPES).where(PET_TYPES.NAME.eq(type))
                        .fetchSingle(PET_TYPES.ID))
                .returningResult(PETS.ID)
                .fetchSingle(PETS.ID);
    }

    /** The number of the only pet with this name. */
    long petId(String name) {
        return dsl.select(PETS.ID).from(PETS).where(PETS.NAME.eq(name)).fetchSingle(PETS.ID);
    }

    long ownerIdOfPet(long petId) {
        return dsl.select(PETS.OWNER_ID).from(PETS).where(PETS.ID.eq(petId)).fetchSingle(PETS.OWNER_ID);
    }

    List<String> petNames(long ownerId) {
        return dsl.select(PETS.NAME).from(PETS).where(PETS.OWNER_ID.eq(ownerId)).orderBy(PETS.NAME).fetch(PETS.NAME);
    }

    Map<String, String> pet(long id) {
        return dsl.select(PETS.NAME, PETS.BIRTH_DATE, PETS.petTypes().NAME)
                .from(PETS)
                .where(PETS.ID.eq(id))
                .fetchSingle(pet -> ordered(
                        "Name", pet.value1(),
                        "Birth Date", pet.value2().toString(),
                        "Type", pet.value3()));
    }

    void insertVisit(long petId, LocalDate date, String description) {
        dsl.insertInto(VISITS)
                .set(VISITS.PET_ID, petId)
                .set(VISITS.VISIT_DATE, date)
                .set(VISITS.DESCRIPTION, description)
                .execute();
    }

    /** The visits of a pet as rows with date and description, in the order in which they were recorded. */
    List<List<String>> visits(long petId) {
        return dsl.select(VISITS.VISIT_DATE, VISITS.DESCRIPTION)
                .from(VISITS)
                .where(VISITS.PET_ID.eq(petId))
                .orderBy(VISITS.ID)
                .fetch(Records.mapping((date, description) -> List.of(date.toString(), description)));
    }

    // Reference data

    /**
     * Makes these the only pet types, loaded in the given order. A type that a pet already has stays as it is.
     */
    void setPetTypes(List<String> names) {
        dsl.deleteFrom(PET_TYPES)
                .where(PET_TYPES.ID.notIn(DSL.select(PETS.TYPE_ID).from(PETS)))
                .execute();
        names.forEach(name -> dsl.insertInto(PET_TYPES)
                .set(PET_TYPES.NAME, name)
                .onConflict(PET_TYPES.NAME).doNothing()
                .execute());
        var loaded = dsl.select(PET_TYPES.NAME).from(PET_TYPES).fetchSet(PET_TYPES.NAME);
        if (!loaded.equals(Set.copyOf(names))) {
            throw new IllegalStateException("The pet types are " + loaded);
        }
    }

    void deleteVets() {
        dsl.deleteFrom(VET_SPECIALTIES).execute();
        dsl.deleteFrom(VETS).execute();
    }

    long insertVet(String firstName, String lastName) {
        return dsl.insertInto(VETS)
                .set(VETS.FIRST_NAME, firstName)
                .set(VETS.LAST_NAME, lastName)
                .returningResult(VETS.ID)
                .fetchSingle(VETS.ID);
    }

    void insertVets(int count) {
        dsl.execute("""
                INSERT INTO vets (first_name, last_name)
                SELECT 'Test', 'Vet' || lpad(n::text, 6, '0')
                FROM generate_series(1, {0}) AS n""", DSL.inline(count));
    }

    void insertVetSpecialty(long vetId, String specialty) {
        dsl.insertInto(VET_SPECIALTIES)
                .set(VET_SPECIALTIES.VET_ID, vetId)
                .set(VET_SPECIALTIES.SPECIALTY_ID, dsl.select(SPECIALTIES.ID).from(SPECIALTIES)
                        .where(SPECIALTIES.NAME.eq(specialty)).fetchSingle(SPECIALTIES.ID))
                .execute();
    }

    <R extends Record> void insertName(Table<R> table, TableField<R, String> column, String name) {
        dsl.insertInto(table).set(column, name).execute();
    }

    /** The complete content of the customer register, to find out whether anything was changed. */
    Map<String, Object> customerRecords() {
        var records = new LinkedHashMap<String, Object>();
        CUSTOMER_TABLES.forEach(table -> records.put(table.getName(),
                dsl.selectFrom(table).orderBy(table.field("id")).fetch().intoMaps()));
        return records;
    }

    private static Map<String, String> ordered(String... labelsAndValues) {
        var map = new LinkedHashMap<String, String>();
        for (int i = 0; i < labelsAndValues.length; i += 2) {
            map.put(labelsAndValues[i], labelsAndValues[i + 1]);
        }
        return map;
    }
}
