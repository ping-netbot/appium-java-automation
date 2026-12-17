package com.amrelsherif.appium.tests;

import com.amrelsherif.appium.base.BaseTest;
import com.amrelsherif.appium.utils.WaitUtils;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Paths;

/**
 * Phase 2b - a real APK (the Appium ApiDemos sample app).
 *
 * The app path is resolved relative to the project root so the same command works on any machine.
 * UiAutomator2 installs the APK before the session starts when app is set and noReset is false.
 */
public class ApkTest extends BaseTest {

    private static final By ACCESSIBILITY_ROW = By.xpath("//android.widget.TextView[@text='Accessibility']");
    private static final By NODE_PROVIDER_ROW = By.xpath("//android.widget.TextView[@text='Accessibility Node Provider']");
    private static final By CONTENT_TEXT = By.id("io.appium.android.apis:id/text");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        // app: absolute path to the APK; Appium installs it and launches appPackage/appActivity.
        options.setApp(Paths.get("apps", "ApiDemos-debug.apk").toAbsolutePath().toString());
        options.setAppPackage("io.appium.android.apis");
        options.setAppActivity(".ApiDemos");
        options.setNoReset(false);           // install clean and let the session manage state
        return options;
    }

    @Test(description = "APK installs, launches and two elements can be interacted with")
    public void apkInstallsAndTwoElementsRespond() {
        // Element 1: open a category from the list.
        WebElement accessibility = WaitUtils.clickable(driver, ACCESSIBILITY_ROW, 20);
        accessibility.click();

        // Element 2: open a screen inside that category and read its content.
        WaitUtils.clickable(driver, NODE_PROVIDER_ROW, 10).click();
        WebElement content = WaitUtils.visible(driver, CONTENT_TEXT, 10);

        Assert.assertTrue(content.isDisplayed(), "Content screen of the Accessibility demo should be displayed");
    }
}
