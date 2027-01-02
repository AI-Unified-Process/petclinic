package ai.unifiedprocess.petclinic.acceptance;

import com.zaxxer.hikari.HikariDataSource;
import io.cucumber.spring.ScenarioScope;
import org.jooq.DSLContext;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The helpers of the step definitions. Most of them live as long as one scenario. */
@TestConfiguration(proxyBeanMethods = false)
public class AcceptanceTestConfiguration {

    @Bean
    Database clinicDatabase(DSLContext dsl, HikariDataSource pool, PostgreSQLContainer container) {
        return new Database(dsl, pool, container);
    }

    @Bean
    LoadedRows loadedRows() {
        return new LoadedRows();
    }

    @Bean
    @ScenarioScope
    Desk desk(ApplicationContext context) {
        return new Desk(context);
    }

    @Bean
    @ScenarioScope
    RealBrowser realBrowser(Environment environment) {
        return new RealBrowser(environment);
    }

    @Bean
    @ScenarioScope
    Memory memory() {
        return new Memory();
    }
}
