package com.showcase.driver;

import com.showcase.config.Config;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY THIS EXISTS: tests ask for "a browser" and never care which one, where it
 * runs, or how it is configured. That is decided here, from config.
 *
 * WHY ThreadLocal: with parallel tests, each thread needs its OWN browser.
 * A plain static field would let test A click in test B's window.
 *
 * Drivers are downloaded automatically by Selenium Manager - no WebDriverManager,
 * no chromedriver.exe in the repo.
 */
public final class DriverFactory {

    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    /** Starts a browser for the current thread, based on config. */
    public static WebDriver startDriver() {
        if (DRIVER.get() != null) {
            log.warn("Driver already running on this thread - reusing it");
            return DRIVER.get();
        }
        BrowserType browser = BrowserType.from(Config.browser());
        AbstractDriverOptions<?> options = optionsFor(browser);
        Optional<String> gridUrl = Config.gridUrl();

        WebDriver driver =
                gridUrl.isPresent() ? new RemoteWebDriver(toUrl(gridUrl.get()), options) : startLocal(browser, options);

        // Explicit waits only: implicit waits mixed with explicit ones give unpredictable timeouts.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Config.pageLoadTimeout());
        driver.manage().window().setSize(new Dimension(Config.windowWidth(), Config.windowHeight()));

        DRIVER.set(driver);
        log.info("Started {} (headless={}, where={})", browser, Config.headless(), gridUrl.orElse("local"));
        return driver;
    }

    /** The browser of the current thread. Fails loudly if the test never started one. */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No browser on thread '"
                    + Thread.currentThread().getName() + "'. Does the test extend BaseUiTest?");
        }
        return driver;
    }

    /** For listeners: a browser may or may not exist (API tests have none). */
    public static Optional<WebDriver> currentDriver() {
        return Optional.ofNullable(DRIVER.get());
    }

    /** Always clears the ThreadLocal, even if quit() fails, so the next test on this thread starts clean. */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
            log.info("Browser closed");
        } catch (RuntimeException e) {
            log.warn("Browser did not close cleanly: {}", e.getMessage());
        } finally {
            DRIVER.remove();
        }
    }

    private static WebDriver startLocal(BrowserType browser, AbstractDriverOptions<?> options) {
        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
        };
    }

    private static AbstractDriverOptions<?> optionsFor(BrowserType browser) {
        boolean headless = Config.headless();
        // Browser console logging is enabled so the failure listener can attach it.
        Map<String, String> consoleLogging = Map.of(LogType.BROWSER, "ALL");
        return switch (browser) {
            case CHROME -> {
                ChromeOptions chrome = new ChromeOptions();
                if (headless) {
                    chrome.addArguments("--headless=new");
                }
                chrome.setCapability("goog:loggingPrefs", consoleLogging);
                yield chrome;
            }
            case EDGE -> {
                EdgeOptions edge = new EdgeOptions();
                if (headless) {
                    edge.addArguments("--headless=new");
                }
                edge.setCapability("ms:loggingPrefs", consoleLogging);
                yield edge;
            }
            case FIREFOX -> {
                FirefoxOptions firefox = new FirefoxOptions();
                if (headless) {
                    firefox.addArguments("-headless");
                }
                yield firefox;
            }
        };
    }

    private static URL toUrl(String gridUrl) {
        try {
            return URI.create(gridUrl).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("grid.url is not a valid URL: " + gridUrl, e);
        }
    }
}
