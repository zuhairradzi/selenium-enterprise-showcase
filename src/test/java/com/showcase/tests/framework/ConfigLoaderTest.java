package com.showcase.tests.framework;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.showcase.config.Config;
import com.showcase.config.ConfigLoader;
import com.showcase.reporting.Epics;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

/**
 * WHY: the framework is code too, so it has its own tests (group "framework").
 * These check the config rules without changing global state, so they are
 * safe to run in parallel with everything else.
 */
@Epic(Epics.FRAMEWORK)
@Feature("Configuration")
public class ConfigLoaderTest {

    @Story("Environment files")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "framework", description = "The file chosen by -Denv is the one loaded")
    public void loadsTheSelectedEnvironmentFile() {
        assertThat(ConfigLoader.environment()).isEqualTo(System.getProperty("env", "dev"));
        assertThat(Config.uiBaseUrl()).startsWith("https://");
        assertThat(Config.explicitTimeout()).isPositive();
    }

    @Story("Override order")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "framework", description = "-D beats env var beats .env beats properties file")
    public void firstNonBlankSourceWins() {
        assertThat(ConfigLoader.firstNonBlank("fromSystemProperty", "fromEnvVar", "fromDotenv", "fromFile"))
                .contains("fromSystemProperty");
        assertThat(ConfigLoader.firstNonBlank(null, " ", "fromDotenv", "fromFile"))
                .contains("fromDotenv");
        assertThat(ConfigLoader.firstNonBlank(null, null, null, "")).isEmpty();
    }

    @Story("Override order")
    @Severity(SeverityLevel.MINOR)
    @Test(groups = "framework", description = "Keys map to conventional environment variable names")
    public void keysMapToEnvironmentVariableNames() {
        assertThat(ConfigLoader.toEnvVarName("ui.base.url")).isEqualTo("UI_BASE_URL");
        assertThat(ConfigLoader.toEnvVarName("timeout.page-load")).isEqualTo("TIMEOUT_PAGE_LOAD");
    }

    @Story("Error messages")
    @Severity(SeverityLevel.MINOR)
    @Test(groups = "framework", description = "A missing key explains how to fix it")
    public void missingKeyGivesAHelpfulError() {
        assertThatThrownBy(() -> ConfigLoader.get("key.that.does.not.exist"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Add it to config/");
    }
}
