package com.showcase.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Named *Test so Maven Surefire picks it up like any other test class.
 *
 * WHY THIS EXISTS: Cucumber scenarios run INSIDE TestNG, so one "mvn test" runs
 * both kinds of test, with one report, one listener set and one parallel pool.
 *
 * HOW FILTERING WORKS (both are set together by every Maven profile):
 *   - TestNG groups pick WHICH TestNG methods run. This runner method belongs to
 *     every suite group, so it is included in -Psmoke, -Papi, -Pui ...
 *   - The Cucumber tag expression (-Dcucumber.filter.tags) then picks WHICH
 *     scenarios this runner executes: @smoke, @api, @ui ...
 *   Example: mvn test -Psmoke = TestNG methods in group "smoke" + scenarios tagged @smoke.
 */
@CucumberOptions(
        features = "classpath:features",
        glue = "com.showcase.steps",
        // "summary", not "pretty": pretty interleaves lines when scenarios run in parallel.
        plugin = {"summary", "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"})
public class RunCucumberTest extends AbstractTestNGCucumberTests {

    /** One TestNG invocation per scenario. Groups = every suite, so tags alone decide. */
    @Override
    @Test(
            groups = {"cucumber", "smoke", "regression", "ui", "api", "hybrid"},
            dataProvider = "scenarios",
            description = "Runs one Cucumber scenario")
    public void runScenario(PickleWrapper pickleWrapper, FeatureWrapper featureWrapper) {
        super.runScenario(pickleWrapper, featureWrapper);
    }

    /** parallel = true: scenarios run on the shared pool (-Dthreads) like TestNG tests. */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
