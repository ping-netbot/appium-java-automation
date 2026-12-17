package com.amrelsherif.appium.tests.gestures;

import com.amrelsherif.appium.base.BaseTest;
import com.amrelsherif.appium.utils.GestureUtils;
import com.amrelsherif.appium.utils.WaitUtils;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Gesture 2 of 4 - Scroll.
 * The About phone entry sits below the fold on a phone screen, so it is only reachable by scrolling.
 * Reaching it is the verifiable result.
 */
public class ScrollTest extends BaseTest {

    private static final By ABOUT_PHONE = By.xpath("//android.widget.TextView[@text='About phone']");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        options.setAppPackage("com.android.settings");
        options.setAppActivity(".Settings");
        return options;
    }

    @Test(description = "Scrolling the Settings list reveals About phone")
    public void scrollShouldRevealAboutPhone() {
        boolean found = false;
        for (int attempt = 0; attempt < 6 && !found; attempt++) {
            if (!driver.findElements(ABOUT_PHONE).isEmpty()) {
                found = true;
                break;
            }
            GestureUtils.scroll(driver, true);               // the gesture under test
        }
        Assert.assertTrue(found, "About phone should be reachable by scrolling the Settings list");
        Assert.assertTrue(WaitUtils.clickable(driver, ABOUT_PHONE, 10).isDisplayed(),
                "About phone row should be displayed once scrolled into view");
    }
}
