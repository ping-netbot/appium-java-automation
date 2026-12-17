package com.amrelsherif.appium.tests.web;

import com.amrelsherif.appium.base.BaseTest;
import com.amrelsherif.appium.utils.WaitUtils;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Phase 4 - a web test on Chrome for Android, driven by Appium.
 *
 * No app path and no appPackage here: browserName switches the session to Chrome, and the same
 * driver then speaks the normal Selenium API against a web page.
 */
public class ChromeWebTest extends BaseTest {

    private static final By SEARCH_INPUT = By.id("searchInput");
    private static final By SEARCH_BUTTON = By.xpath("//button[@type='submit']");
    private static final By FIRST_HEADING = By.id("firstHeading");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        options.withBrowserName("chrome");          // browserName: chrome, as the brief requires
        options.setChromedriverUseSystemExecutable(false); // let Appium resolve the matching chromedriver
        return options;
    }

    @Test(description = "Chrome opens Wikipedia, a search is typed and the article heading appears")
    public void chromeShouldSearchWikipedia() {
        driver.get("https://en.wikipedia.org/wiki/Main_Page");

        WebElement search = WaitUtils.visible(driver, SEARCH_INPUT, 20);
        search.sendKeys("Appium");                  // interact with a web element
        WaitUtils.clickable(driver, SEARCH_BUTTON, 10).click();

        WebElement heading = WaitUtils.visible(driver, FIRST_HEADING, 20);
        Assert.assertTrue(heading.getText().toLowerCase().contains("appium"),
                "Wikipedia article heading should be about Appium, was: " + heading.getText());
    }
}
