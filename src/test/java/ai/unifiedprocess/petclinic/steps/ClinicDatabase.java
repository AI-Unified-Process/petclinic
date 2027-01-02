package ai.unifiedprocess.petclinic.steps;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The clinic's data, prepared and read with plain SQL, past the application. Knows the state the user's actions are
 * compared with: the one after the last preparation.
 */
public class ClinicDatabase {

    static final List<String> TABLES =
            List.of("owners", "pets", "visits", "types", "vets", "specialties", "vet_specialties");

    final DataSource dataSource;
    final JdbcTemplate jdbc;

    private final List<String> unreadable = new ArrayList<>();
    private Map<String, List<String>> before;

    public ClinicDatabase(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbc = new JdbcTemplate(dataSource);
    }

    /** The state the application ships with. */
    void reset() {
        jdbc.execute("truncate " + String.join(", ", TABLES) + " restart identity");
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V2__reference_data.sql")).execute(dataSource);
        prepared();
    }

    void prepared() {
        before = snapshot();
    }

    Map<String, List<String>> before() {
        return before;
    }

    Map<String, List<String>> snapshot() {
        Map<String, List<String>> rows = new LinkedHashMap<>();
        TABLES.forEach(table -> rows.put(table, jdbc.queryForList(
                "select to_jsonb(t)::text from " + table + " t order by 1", String.class)));
        return rows;
    }

    List<String> added(String table) {
        List<String> added = new ArrayList<>(snapshot().get(table));
        added.removeAll(before.get(table));
        return added;
    }

    /** Nothing changed or disappeared; only the given number of rows per table was added. */
    void assertOnlyAdded(Map<String, Integer> expected) {
        Map<String, List<String>> now = snapshot();
        TABLES.forEach(table -> {
            assertThat(now.get(table)).as("rows kept in %s", table).containsAll(before.get(table));
            assertThat(now.get(table)).as("rows in %s", table)
                    .hasSize(before.get(table).size() + expected.getOrDefault(table, 0));
        });
    }

    /** Exactly one row changed, and it is this one. */
    void assertOnlyChanged(String table, int id) {
        Map<String, List<String>> now = snapshot();
        TABLES.forEach(each -> {
            if (!each.equals(table)) {
                assertThat(now.get(each)).as(each).isEqualTo(before.get(each));
            }
        });
        String row = "{\"id\": " + id + ",";
        assertThat(now.get(table)).hasSameSizeAs(before.get(table));
        List<String> changed = new ArrayList<>(now.get(table));
        changed.removeAll(before.get(table));
        assertThat(changed).as("changed rows in %s", table).hasSize(1);
        assertThat(changed.getFirst()).startsWith(row);
    }

    void makeUnreadable(String table) {
        jdbc.execute("alter table " + table + " rename to " + table + "_unreadable");
        unreadable.add(table);
    }

    void makeReadable() {
        unreadable.forEach(table -> jdbc.execute("alter table " + table + "_unreadable rename to " + table));
        unreadable.clear();
    }

    // owners

    int ownerId(String name) {
        List<Integer> ids = ownerIds(name);
        assertThat(ids).as("owners called %s", name).hasSize(1);
        return ids.getFirst();
    }

    private List<Integer> ownerIds(String name) {
        return jdbc.queryForList(
                "select id from owners where first_name || ' ' || last_name = ?", Integer.class, name);
    }

    /** Creates the owner, or gives the one on record these contact details. */
    void owner(String name, String address, String city, String telephone) {
        if (ownerIds(name).isEmpty()) {
            int space = name.indexOf(' ');
            jdbc.update("insert into owners (first_name, last_name, address, city, telephone) values (?, ?, ?, ?, ?)",
                    name.substring(0, space), name.substring(space + 1), address, city, telephone);
        } else {
            jdbc.update("update owners set address = ?, city = ?, telephone = ? where id = ?",
                    address, city, telephone, ownerId(name));
        }
    }

    void removeOwnersExcept(String name) {
        int keep = name == null ? -1 : ownerId(name);
        jdbc.update("delete from visits where pet_id in (select id from pets where owner_id <> ?)", keep);
        jdbc.update("delete from pets where owner_id <> ?", keep);
        jdbc.update("delete from owners where id <> ?", keep);
    }

    // pets

    int petId(String name, String owner) {
        return jdbc.queryForObject("select id from pets where name = ? and owner_id = ?", Integer.class,
                name, ownerId(owner));
    }

    int typeId(String name) {
        return jdbc.queryForObject("select id from types where name = ?", Integer.class, name);
    }

    void pet(String name, LocalDate birthDate, String type, String owner) {
        jdbc.update("insert into pets (name, birth_date, type_id, owner_id) values (?, ?, ?, ?)",
                name, birthDate, typeId(type), ownerId(owner));
    }

    void removePets(String owner) {
        int ownerId = ownerId(owner);
        jdbc.update("delete from visits where pet_id in (select id from pets where owner_id = ?)", ownerId);
        jdbc.update("delete from pets where owner_id = ?", ownerId);
    }

    void visit(LocalDate date, String description, int petId) {
        jdbc.update("insert into visits (visit_date, description, pet_id) values (?, ?, ?)", date, description, petId);
    }

    int unknownId(String table) {
        return jdbc.queryForObject("select coalesce(max(id), 0) + 1000 from " + table, Integer.class);
    }

    // vets

    void removeVets() {
        jdbc.update("delete from vet_specialties");
        jdbc.update("delete from vets");
    }

    void vet(String firstName, String lastName, List<String> specialties) {
        int id = jdbc.queryForObject("insert into vets (first_name, last_name) values (?, ?) returning id",
                Integer.class, firstName, lastName);
        specialties.forEach(specialty -> assertThat(jdbc.update(
                "insert into vet_specialties (vet_id, specialty_id) select ?, id from specialties where name = ?",
                id, specialty)).as("specialty %s", specialty).isEqualTo(1));
    }
}
