package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Runs the specification: every scenario of every {@code *.feature} under
 * {@code docs/}. The step definitions are in the {@code features} package.
 */
@Suite(failIfNoTests = false) // a run of the sensors only (-Dgroups=sensor) filters every scenario out
@IncludeEngines("cucumber")
@SelectDirectories("docs")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "ai.unifiedprocess.petclinic.features")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "not @status:Obsolete")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "html:target/features.html, json:target/features.json")
@ConfigurationParameter(key = "cucumber.publish.quiet", value = "true")
@ConfigurationParameter(key = "cucumber.junit-platform.naming-strategy", value = "long")
class FeaturesTest {
}
