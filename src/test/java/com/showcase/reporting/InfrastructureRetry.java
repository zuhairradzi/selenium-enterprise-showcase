package com.showcase.reporting;

import com.showcase.config.Config;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * FLAKY-TEST POLICY: retry ONLY infrastructure failures, never anything else.
 *
 * WHY NOT "retry everything twice": a blanket retry turns a real, intermittent bug
 * (a race condition, a slow query) into a green build - the bug ships. And a test
 * with a bad wait "passes on retry" forever instead of being fixed.
 *
 * WHY RETRY AT ALL: the public practice sites and the CI network sometimes drop a
 * connection. That says nothing about the product or the test, and a red build for
 * it teaches the team to ignore red builds - which is worse.
 *
 * So: infrastructure failure (same rule as the Allure category, see InfrastructureFailures)
 * -> retry up to retry.max times (config per environment). Assertion failures and
 * broken tests -> never retried, reported at once. Every retry is logged and stays
 * visible in Allure (the "Retries" tab), so a flaky environment cannot hide.
 *
 * Applied to every test by RetryPolicy - no test opts in or out by itself.
 */
public class InfrastructureRetry implements IRetryAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(InfrastructureRetry.class);

    /** Parallel-safe: tests on many threads share this map; each key is one test + its parameters. */
    private static final Map<String, AtomicInteger> RETRIES = new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult result) {
        if (!InfrastructureFailures.isInfrastructure(result.getThrowable())) {
            return false; // product or test defect: report it, never hide it
        }
        int retriesSoFar =
                RETRIES.computeIfAbsent(key(result), k -> new AtomicInteger()).getAndIncrement();
        int maxRetries = Config.retryMax();
        if (retriesSoFar >= maxRetries) {
            log.warn(
                    "'{}' still fails on infrastructure after {} retries - reporting it", result.getName(), maxRetries);
            return false;
        }
        log.warn(
                "RETRY {}/{} of '{}' - infrastructure failure: {}",
                retriesSoFar + 1,
                maxRetries,
                result.getName(),
                firstLine(result.getThrowable()));
        return true;
    }

    private static String key(ITestResult result) {
        return result.getMethod().getQualifiedName() + Arrays.deepToString(result.getParameters());
    }

    private static String firstLine(Throwable failure) {
        String message = String.valueOf(failure.getMessage());
        int newline = message.indexOf('\n');
        return newline < 0 ? message : message.substring(0, newline).trim();
    }
}
