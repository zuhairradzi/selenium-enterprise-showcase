package com.showcase.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.showcase.data.TestUsers;
import com.showcase.pages.saucedemo.InventoryPage;
import com.showcase.pages.saucedemo.InventoryPage.SortOrder;
import com.showcase.pages.saucedemo.LoginPage;
import com.showcase.reporting.Epics;
import com.showcase.tests.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.testng.annotations.Test;

@Epic(Epics.ONLINE_SHOP)
@Feature("Product catalogue")
public class InventoryTest extends BaseUiTest {

    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    @Test(
            groups = {"regression", "ui"},
            description = "Sorting by price puts the cheapest product first")
    public void sortByPriceLowToHigh() {
        InventoryPage inventory =
                new LoginPage().open().loginAs(TestUsers.sauceStandardUser()).sortBy(SortOrder.PRICE_LOW_TO_HIGH);

        List<BigDecimal> prices = inventory.productPrices();
        assertThat(prices).isNotEmpty().isSortedAccordingTo(Comparator.naturalOrder());
    }

    @Story("Sorting")
    @Severity(SeverityLevel.MINOR)
    @Test(
            groups = {"regression", "ui"},
            description = "Sorting by name Z to A reverses the alphabet")
    public void sortByNameZToA() {
        InventoryPage inventory =
                new LoginPage().open().loginAs(TestUsers.sauceStandardUser()).sortBy(SortOrder.NAME_Z_TO_A);

        assertThat(inventory.productNames()).isNotEmpty().isSortedAccordingTo(Comparator.reverseOrder());
    }
}
