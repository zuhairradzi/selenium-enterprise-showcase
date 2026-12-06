package com.showcase.tests.framework;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.CsvData;
import com.showcase.reporting.Epics;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

/** The CSV reader feeds data-driven tests: a silent mistake here would skip test cases. */
@Epic(Epics.FRAMEWORK)
@Feature("Test data")
public class TestDataTest {

    @Story("CSV test data")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "framework", description = "CSV rows are read without the header, one String per column")
    public void csvRowsAreReadWithoutHeader() {
        Object[][] rows = CsvData.rows("login-rejections.csv");

        assertThat(rows).hasDimensions(3, 4);
        assertThat(rows[0])
                .containsExactly("user is unknown", "unknown", "unknown", "Username and password do not match");
    }
}
