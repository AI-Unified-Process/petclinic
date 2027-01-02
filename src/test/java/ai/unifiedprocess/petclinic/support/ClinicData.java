package ai.unifiedprocess.petclinic.support;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

/** What is on record: arranges it, reads it, and tells what a scenario changed. Talks SQL, not to the application. */
@Component
public class ClinicData {

    private static final List<String> TABLES =
            List.of("owners", "pets", "visits", "types", "vets", "specialties", "vet_specialties");

    private final DataSource dataSource;
    private final JdbcTemplate jdbc;
    private Map<String, Map<String, String>> baseline;
    private String hiddenTable;

    ClinicData(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbc = new JdbcTemplate(dataSource);
    }

    public JdbcTemplate jdbc() {
        return jdbc;
    }

    // --- arrange -----------------------------------------------------------------------------------------------

    /** The state a fresh installation has: the data of the migration. */
    public void reset() {
        jdbc.execute("TRUNCATE " + String.join(", ", TABLES) + " RESTART IDENTITY");
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V2__reference_data.sql")).execute(dataSource);
        remember();
    }

    public void putOwner(String fullName, String address, String city, String telephone) {
        var name = fullName.split(" ", 2);
        int updated = jdbc.update(
                "UPDATE owners SET address = ?, city = ?, telephone = ? WHERE first_name = ? AND last_name = ?",
                address, city, telephone, name[0], name[1]);
        if (updated == 0) {
            jdbc.update("INSERT INTO owners (first_name, last_name, address, city, telephone) VALUES (?, ?, ?, ?, ?)",
                    name[0], name[1], address, city, telephone);
        }
        remember();
    }

    public void removeOwnersExcept(String fullName) {
        var others = "SELECT id FROM owners WHERE first_name || ' ' || last_name <> ?";
        jdbc.update("DELETE FROM visits WHERE pet_id IN (SELECT id FROM pets WHERE owner_id IN (" + others + "))",
                fullName);
        jdbc.update("DELETE FROM pets WHERE owner_id IN (" + others + ")", fullName);
        jdbc.update("DELETE FROM owners WHERE id IN (" + others + ")", fullName);
        remember();
    }

    public void removePets(String owner) {
        int ownerId = ownerId(owner);
        jdbc.update("DELETE FROM visits WHERE pet_id IN (SELECT id FROM pets WHERE owner_id = ?)", ownerId);
        jdbc.update("DELETE FROM pets WHERE owner_id = ?", ownerId);
        remember();
    }

    public void addPet(String owner, String name, String birthDate, String type) {
        jdbc.update("INSERT INTO pets (name, birth_date, type_id, owner_id) VALUES (?, ?, ?, ?)",
                name, LocalDate.parse(birthDate), id("SELECT id FROM types WHERE name = ?", type), ownerId(owner));
        remember();
    }

    public void removeVisits(String owner, String pet) {
        jdbc.update("DELETE FROM visits WHERE pet_id = ?", petId(owner, pet));
        remember();
    }

    public void addVisit(String owner, String pet, String date, String description) {
        jdbc.update("INSERT INTO visits (visit_date, description, pet_id) VALUES (?, ?, ?)",
                LocalDate.parse(date), description, petId(owner, pet));
        remember();
    }

    public void setPetTypes(List<String> names) {
        names.forEach(name -> jdbc.update("INSERT INTO types (name) VALUES (?) ON CONFLICT (name) DO NOTHING", name));
        jdbc.update("DELETE FROM types WHERE name <> ALL (?)", (Object) names.toArray(String[]::new));
        remember();
    }

    public void removeVets() {
        jdbc.update("DELETE FROM vet_specialties");
        jdbc.update("DELETE FROM vets");
        remember();
    }

    public void addVet(String firstName, String lastName, List<String> specialties) {
        int vetId = id("INSERT INTO vets (first_name, last_name) VALUES (?, ?) RETURNING id", firstName, lastName);
        for (var specialty : specialties) {
            jdbc.update("INSERT INTO specialties (name) VALUES (?) ON CONFLICT (name) DO NOTHING", specialty);
            jdbc.update("INSERT INTO vet_specialties SELECT ?, id FROM specialties WHERE name = ?", vetId, specialty);
        }
        remember();
    }

    /** Makes every query on the table fail in the database, until {@link #makeReadable()}. */
    public void makeUnreadable(String table) {
        jdbc.execute("ALTER TABLE " + table + " RENAME TO " + table + "_hidden");
        hiddenTable = table;
    }

    public void makeReadable() {
        if (hiddenTable != null) {
            jdbc.execute("ALTER TABLE " + hiddenTable + "_hidden RENAME TO " + hiddenTable);
            hiddenTable = null;
        }
    }

    /**
     * Another user's transaction inserts the pet and commits only once {@code action} waits for it in the database. So
     * the action has done all its checks without seeing the pet.
     */
    public void whileAnotherUserRecords(String owner, String pet, Runnable action) throws SQLException {
        int ownerId = ownerId(owner);
        try (Connection other = dataSource.getConnection()) {
            other.setAutoCommit(false);
            try (var insert = other.prepareStatement(
                    "INSERT INTO pets (name, birth_date, type_id, owner_id) VALUES (?, now(), (SELECT min(id) FROM types), ?)")) {
                insert.setString(1, pet);
                insert.setInt(2, ownerId);
                insert.executeUpdate();
            }
            var actionWaited = CompletableFuture.supplyAsync(() -> commitWhenWaitedFor(other));
            action.run();
            if (!actionWaited.join()) {
                throw new AssertionError("The two writes did not overlap");
            }
        }
    }

    private boolean commitWhenWaitedFor(Connection other) {
        boolean waited = false;
        try {
            for (int i = 0; i < 200 && !waited; i++) {
                Thread.sleep(25);
                waited = id("SELECT count(*) FROM pg_stat_activity WHERE wait_event_type = 'Lock' "
                        + "AND datname = current_database()") > 0;
            }
            other.commit();
        } catch (InterruptedException | SQLException e) {
            throw new IllegalStateException(e);
        }
        return waited;
    }

    // --- read --------------------------------------------------------------------------------------------------

    public int ownerId(String fullName) {
        return id("SELECT id FROM owners WHERE first_name || ' ' || last_name = ?", fullName);
    }

    public int petId(String owner, String pet) {
        return id("SELECT id FROM pets WHERE owner_id = ? AND name = ?", ownerId(owner), pet);
    }

    public int unusedId(String table) {
        return id("SELECT coalesce(max(id), 0) + 1000 FROM " + table);
    }

    public int countPets(String owner, String pet) {
        return id("SELECT count(*) FROM pets WHERE owner_id = ? AND name = ?", ownerId(owner), pet);
    }

    public List<String> ownersStartingWith(String lastName) {
        return jdbc.queryForList("SELECT first_name || ' ' || last_name FROM owners "
                + "WHERE starts_with(lower(last_name), lower(?))", String.class, lastName);
    }

    private int id(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    // --- compare -----------------------------------------------------------------------------------------------

    /** Everything up to here was arranged; what differs from now on was changed by the user under test. */
    private void remember() {
        baseline = snapshot();
    }

    public Changes changes() {
        var now = snapshot();
        var changes = new Changes(new TreeMap<>(), new TreeMap<>(), new TreeMap<>());
        for (var table : TABLES) {
            var before = baseline.get(table);
            var after = now.get(table);
            after.forEach((key, row) -> {
                if (!before.containsKey(key)) {
                    changes.added.put(table + " " + key, row);
                } else if (!before.get(key).equals(row)) {
                    changes.changed.put(table + " " + key, row);
                }
            });
            before.forEach((key, row) -> {
                if (!after.containsKey(key)) {
                    changes.removed.put(table + " " + key, row);
                }
            });
        }
        return changes;
    }

    private Map<String, Map<String, String>> snapshot() {
        return TABLES.stream().collect(Collectors.toMap(table -> table, table -> {
            var key = table.equals("vet_specialties") ? "vet_id || '-' || specialty_id" : "id::text";
            var rows = new TreeMap<String, String>();
            jdbc.query("SELECT " + key + ", t::text FROM " + table + " t",
                    row -> {
                        rows.put(row.getString(1), row.getString(2));
                    });
            return rows;
        }));
    }

    /** Rows by "table key". */
    public record Changes(Map<String, String> added, Map<String, String> changed, Map<String, String> removed) {

        public long added(String table) {
            return added.keySet().stream().filter(key -> key.startsWith(table + " ")).count();
        }
    }
}
