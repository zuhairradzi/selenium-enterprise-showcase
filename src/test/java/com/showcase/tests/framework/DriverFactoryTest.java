package com.showcase.tests.framework;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.driver.DriverFactory;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Test;

/**
 * Self-test for the driver layer: parallel threads must never share a browser.
 * (BasePage actions are exercised by the real page objects in tests/ui.)
 */
@Epic(Epics.FRAMEWORK)
@Feature("Driver management")
public class DriverFactoryTest extends BaseUiTest {

    private static final Set<String> SESSION_IDS = ConcurrentHashMap.newKeySet();

    @Story("Parallel isolation")
    @Severity(SeverityLevel.CRITICAL)
    @Test(
            groups = "framework",
            invocationCount = 3,
            threadPoolSize = 3,
            description = "Parallel threads never share a browser")
    public void eachThreadGetsItsOwnBrowser() {
        RemoteWebDriver driver = (RemoteWebDriver) DriverFactory.getDriver();
        String sessionId = driver.getSessionId().toString();

        assertThat(SESSION_IDS.add(sessionId))
                .as("session %s must be unique to this thread", sessionId)
                .isTrue();
    }
}
