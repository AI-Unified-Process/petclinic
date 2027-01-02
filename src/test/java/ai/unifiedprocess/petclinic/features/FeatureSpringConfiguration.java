package ai.unifiedprocess.petclinic.features;

import ai.unifiedprocess.petclinic.TestcontainersConfiguration;
import com.vaadin.browserless.BrowserlessTestSpringLookupInitializer;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestExecutionListeners;

/** The application the scenarios run against: the real one, on a PostgreSQL container. */
@CucumberContextConfiguration
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestExecutionListeners(listeners = BrowserlessTestSpringLookupInitializer.class,
        mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS)
public class FeatureSpringConfiguration {
}
