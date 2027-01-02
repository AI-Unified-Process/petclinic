package ai.unifiedprocess.petclinic.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Properties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The real PostgreSQL behind the tests and behind a local start (NFR-007, C-005). */
@TestConfiguration(proxyBeanMethods = false)
public class TestDatabase {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer(buildProperty("database.image"));
    }

    @Bean
    FetchCounter fetchCounter() {
        return new FetchCounter();
    }

    /** A value of the pom. */
    public static String buildProperty(String name) {
        var properties = new Properties();
        try (var in = TestDatabase.class.getResourceAsStream("/build.properties")) {
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return properties.getProperty(name);
    }
}
