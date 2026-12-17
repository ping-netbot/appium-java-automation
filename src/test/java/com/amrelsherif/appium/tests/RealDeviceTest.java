package com.amrelsherif.appium.tests;

import com.amrelsherif.appium.base.BaseTest;
import com.amrelsherif.appium.utils.WaitUtils;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Phase 3 - the same built-in app test, run against a physical device.
 *
 * Run it with: mvn test -Preal-device -Ddevice.name=<id from adb devices>
 * The test records which device served the session so the run log shows it was hardware, not an AVD.
 */
public class RealDeviceTest extends BaseTest {

    private static final By SETTINGS_LIST = By.id("com.android.settings:id/recycler_view");
    private static final By SEARCH_BUTTON = By.id("com.android.settings:id/search_action_bar");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        options.setAppPackage("com.android.settings");
        options.setAppActivity(".Settings");
        // udid pins the session to one physical device when several are attached over USB.
        options.setUdid(DEVICE_NAME);
        return options;
    }

    @Test(description = "Settings opens on the physical device and the session reports its device details")
    public void settingsShouldOpenOnPhysicalDevice() {
        WaitUtils.visible(driver, SETTINGS_LIST, 20);
        Assert.assertTrue(driver.findElement(SEARCH_BUTTON).isDisplayed(), "Search bar should be visible");

        Object deviceInfo = driver.executeScript("mobile: deviceInfo");
        System.out.println("Device under test: " + deviceInfo);
        Assert.assertNotNull(deviceInfo, "Appium should report device information for the session");
    }
}
