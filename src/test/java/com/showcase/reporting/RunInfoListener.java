package com.showcase.reporting;

import com.showcase.config.Config;
import com.showcase.config.ConfigLoader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.openqa.selenium.BuildInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IExecutionListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestResult;

/**
 * WHY THIS EXISTS: a report without context ("which env? which browser?") and a
 * run without a verdict line are both half-finished. At the start of a run this
 * writes into allure-results:
 *   - environment.properties : env, browser, URLs, versions - shown on the report's front page
 *   - categories.json        : sorts failures into product defects / test defects / infrastructure
 * At the end it prints ONE line any CI log can be grepped for:
 *   RUN SUMMARY | 41 tests | 40 passed | 1 failed | 0 skipped | 2m 13s | env=dev browser=chrome
 */
public class RunInfoListener implements IExecutionListener, ISuiteListener {

    private static final Logger log = LoggerFactory.getLogger(RunInfoListener.class);
    private long startNanos;

    @Override
    public void onExecutionStart() {
        startNanos = System.nanoTime();
        Path results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        try {
            Files.createDirectories(results);
            Files.writeString(
                    results.resolve("environment.properties"), environmentProperties(), StandardCharsets.UTF_8);
            try (InputStream categories = getClass().getClassLoader().getResourceAsStream("allure/categories.json")) {
                if (categories != null) {
                    Files.copy(categories, results.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            log.warn("Could not write Allure run info: {}", e.getMessage()); // a report detail must never fail the run
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        int retried = 0; // attempts that failed on infrastructure and were run again (see InfrastructureRetry)
        for (var result : suite.getResults().values()) {
            ITestContext context = result.getTestContext();
            passed += context.getPassedTests().size();
            failed += context.getFailedTests().size();
            for (ITestResult skip : context.getSkippedTests().getAllResults()) {
                if (skip.wasRetried()) {
                    retried++;
                } else {
                    skipped++;
                }
            }
        }
        Duration took = Duration.ofNanos(System.nanoTime() - startNanos);
        String summary = String.format(
                "RUN SUMMARY | %s | %d tests | %d passed | %d failed | %d skipped | %d retried | %dm %02ds | env=%s browser=%s",
                failed > 0 ? "FAILED" : "PASSED",
                passed + failed + skipped,
                passed,
                failed,
                skipped,
                retried,
                took.toMinutes(),
                took.toSecondsPart(),
                ConfigLoader.environment(),
                Config.browser());
        System.out.println(summary); // stdout on purpose: always visible in the CI log, whatever the log level
    }

    private static String environmentProperties() {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("Environment", ConfigLoader.environment());
        env.put("Browser", Config.browser());
        env.put("Headless", String.valueOf(Config.headless()));
        env.put("Grid", Config.gridUrl().orElse("local"));
        env.put(
                "Groups",
                System.getProperty("suite.groups", "").isBlank() ? "all" : System.getProperty("suite.groups"));
        env.put("Cucumber.Tags", System.getProperty("cucumber.filter.tags", "not @wip"));
        env.put("Threads", System.getProperty("threads", "1"));
        env.put("UI.URL", Config.uiBaseUrl());
        env.put("API.URL", Config.apiBaseUrl());
        env.put("Platform.URL", Config.platformBaseUrl());
        env.put("Selenium", new BuildInfo().getReleaseLabel());
        env.put("Java", System.getProperty("java.version"));
        env.put("OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        // Escape ':' and '=' in values (URLs!) so the .properties file stays valid.
        return env.entrySet().stream()
                .map(e -> e.getKey() + "="
                        + e.getValue().replace("\\", "\\\\").replace(":", "\\:").replace("=", "\\="))
                .collect(Collectors.joining("\n", "", "\n"));
    }
}
