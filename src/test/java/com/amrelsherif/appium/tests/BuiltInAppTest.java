package com.amrelsherif.appium.tests;

import com.amrelsherif.appium.base.BaseTest;
import com.amrelsherif.appium.utils.WaitUtils;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Phase 2a - a built-in Android app (Settings).
 *
 * Built-in apps need no APK and no installation step, which makes them the right first target:
 * if this test passes, the driver, the device and the locator strategy all work.
 */
public class BuiltInAppTest extends BaseTest {

    private static final By SEARCH_BUTTON = By.id("com.android.settings:id/search_action_bar");
    private static final By SEARCH_INPUT = By.id("android:id/search_src_text");
    private static final By RESULTS_LIST = By.id("com.android.settings:id/list");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        // appPackage + appActivity launch a pre-installed app; no app path is needed.
        options.setAppPackage("com.android.settings");
        options.setAppActivity(".Settings");
        return options;
    }

    @Test(description = "Settings opens and shows its top-level list")
    public void settingsScreenShouldOpen() {
        WebElement searchBar = WaitUtils.visible(driver, SEARCH_BUTTON, 15);
        Assert.assertTrue(searchBar.isDisplayed(), "Settings search bar should be visible on launch");
    }

    @Test(description = "Search inside Settings returns results for a query")
    public void searchInsideSettingsShouldReturnResults() {
        WaitUtils.clickable(driver, SEARCH_BUTTON, 15).click();
        WebElement input = WaitUtils.visible(driver, SEARCH_INPUT, 10);
        input.sendKeys("battery");                       // action: type a query into the field
        Assert.assertTrue(WaitUtils.visible(driver, RESULTS_LIST, 10).isDisplayed(),
                "Results list should be displayed after searching for battery");
    }
}
