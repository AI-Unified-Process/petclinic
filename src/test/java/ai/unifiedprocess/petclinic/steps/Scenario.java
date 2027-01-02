package ai.unifiedprocess.petclinic.steps;

import ai.unifiedprocess.petclinic.PetclinicApplication;
import ai.unifiedprocess.petclinic.support.Browser;
import ai.unifiedprocess.petclinic.support.ClinicData;
import ai.unifiedprocess.petclinic.support.TestDatabase;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.spring.CucumberContextConfiguration;
import io.cucumber.spring.ScenarioScope;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ScopedProxyMode;

/** Every scenario starts with the data of a fresh installation and one open browser window. */
@CucumberContextConfiguration
@SpringBootTest(classes = PetclinicApplication.class)
@Import({TestDatabase.class, ClinicData.class, Scenario.Window.class})
public class Scenario {

    private final ClinicData data;

    public Scenario(ClinicData data) {
        this.data = data;
    }

    @Before
    public void freshInstallation() {
        data.reset();
    }

    @After
    public void repairDatabase() {
        data.makeReadable();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Window {

        @Bean(destroyMethod = "close")
        @ScenarioScope(proxyMode = ScopedProxyMode.NO)
        Browser browser(ApplicationContext spring) {
            return new Browser(spring);
        }
    }
}
