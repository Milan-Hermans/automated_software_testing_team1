package be.pxl.qacademy.mobile;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/** Start alle .feature-bestanden onder resources/features. Filteren: mvn test -Dcucumber.filter.tags="@smoke". */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
public class RunCucumberTest {
}
