package ai.unifiedprocess.petclinic.acceptance;

import ai.unifiedprocess.petclinic.PetClinicApplication;
import ai.unifiedprocess.petclinic.TestcontainersConfiguration;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@CucumberContextConfiguration
@SpringBootTest(
        classes = PetClinicApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.hikari.connection-timeout=1000",
                "vaadin.devmode.devTools.enabled=false"})
@Import({TestcontainersConfiguration.class, AcceptanceTestConfiguration.class})
public class CucumberSpringConfiguration {
}
