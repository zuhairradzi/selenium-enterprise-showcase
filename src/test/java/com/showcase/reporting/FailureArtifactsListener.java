package com.showcase.reporting;

import com.showcase.driver.DriverFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

/**
 * WHY THIS EXISTS: "it failed in CI" is useless without evidence. When a TestNG
 * UI test fails, this attaches a screenshot, the page source and the browser
 * console log to Allure (see FailureEvidence). Cucumber scenarios get the same
 * evidence from steps/Hooks.
 *
 * WHY afterInvocation (not onTestFailure): it runs straight after the test
 * method, BEFORE @AfterMethod closes the browser, while Allure still has the
 * test open. Registered for all tests in META-INF/services - no annotation needed.
 *
 * WHY re-label network failures: a page that never loaded fails as "wait timed out",
 * which Allure would file under "Test defects". If the console proves the site's own
 * files did not load, the failure message says so, and categories.json files it
 * under "Infrastructure problems" - nobody wastes an hour debugging a locator.
 */
public class FailureArtifactsListener implements IInvokedMethodListener {

    /** Keeps the original failure as the cause, so its stack trace is still in the report. */
    static final class InfrastructureFailure extends RuntimeException {
        InfrastructureFailure(String networkError, Throwable original) {
            super(
                    "Page did not load - " + networkError.replaceFirst("^\\[[^]]*] ", "") + System.lineSeparator()
                            + "Original failure: " + (original == null ? "" : original.getMessage()),
                    original);
        }
    }

    private static final Logger log = LoggerFactory.getLogger(FailureArtifactsListener.class);

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod() || result.getStatus() != ITestResult.FAILURE) {
            return;
        }
        // API tests have no browser - nothing to capture, and that is fine.
        DriverFactory.currentDriver().ifPresent(driver -> {
            log.error("Test '{}' failed - attaching browser evidence", result.getName());
            FailureEvidence.attachAll(driver)
                    .filter(e -> !alreadyNamesTheNetwork(result))
                    .ifPresent(networkError -> {
                        log.error("Infrastructure, not the test: {}", networkError);
                        result.setThrowable(new InfrastructureFailure(networkError, result.getThrowable()));
                    });
        });
    }

    private static boolean alreadyNamesTheNetwork(ITestResult result) {
        Throwable t = result.getThrowable();
        return t != null && t.getMessage() != null && t.getMessage().contains("net::ERR_");
    }
}
