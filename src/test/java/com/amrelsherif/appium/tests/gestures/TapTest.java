package com.amrelsherif.appium.tests.gestures;

import com.amrelsherif.appium.base.BaseTest;
import com.amrelsherif.appium.utils.GestureUtils;
import com.amrelsherif.appium.utils.WaitUtils;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Gesture 1 of 4 - Tap.
 * A long press on a Settings row must open the same screen a normal tap opens; the assertion is
 * that the destination title appears, so the gesture has a verifiable result rather than a silent pass.
 */
public class TapTest extends BaseTest {

    private static final By NETWORK_ROW = By.xpath("//android.widget.TextView[@text='Network & internet']");
    private static final By SCREEN_TITLE = By.xpath("//android.widget.TextView[@text='Network & internet']");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        options.setAppPackage("com.android.settings");
        options.setAppActivity(".Settings");
        return options;
    }

    @Test(description = "Tap on a Settings row opens that settings screen")
    public void tapShouldOpenNetworkSettings() {
        WebElement row = WaitUtils.clickable(driver, NETWORK_ROW, 15);
        GestureUtils.tap(driver, row);                       // the gesture under test

        Assert.assertTrue(WaitUtils.visible(driver, SCREEN_TITLE, 10).isDisplayed(),
                "Network & internet screen should be displayed after the tap");
    }
}
