package com.amrelsherif.appium.tests.gestures;

import com.amrelsherif.appium.base.BaseTest;
import com.amrelsherif.appium.utils.GestureUtils;
import com.amrelsherif.appium.utils.WaitUtils;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Paths;

/**
 * Gesture 4 of 4 - Drag and drop.
 * The ApiDemos app has a dedicated drag-and-drop demo: a dot must be dragged into a target circle,
 * and the screen reports "Dropped" when it lands. That text is the verifiable result.
 */
public class DragAndDropTest extends BaseTest {

    private static final By VIEWS_ROW = By.xpath("//android.widget.TextView[@text='Views']");
    private static final By DRAG_DROP_ROW = By.xpath("//android.widget.TextView[@text='Drag and Drop']");
    private static final By SOURCE_DOT = By.id("io.appium.android.apis:id/drag_dot_1");
    private static final By TARGET = By.id("io.appium.android.apis:id/drag_dot_2");
    private static final By RESULT_TEXT = By.id("io.appium.android.apis:id/drag_result_text");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        options.setApp(Paths.get("apps", "ApiDemos-debug.apk").toAbsolutePath().toString());
        options.setAppPackage("io.appium.android.apis");
        options.setAppActivity(".ApiDemos");
        options.setNoReset(false);
        return options;
    }

    @Test(description = "Dragging the dot onto the target reports Dropped")
    public void dragAndDropShouldReportDropped() {
        WaitUtils.clickable(driver, VIEWS_ROW, 20).click();
        WaitUtils.clickable(driver, DRAG_DROP_ROW, 10).click();

        WebElement source = WaitUtils.visible(driver, SOURCE_DOT, 10);
        WebElement target = WaitUtils.visible(driver, TARGET, 10);

        GestureUtils.dragAndDrop(driver, source, target);      // the gesture under test

        String result = WaitUtils.visible(driver, RESULT_TEXT, 10).getText();
        Assert.assertEquals(result, "Dropped!", "The demo should report Dropped! after a successful drag");
    }
}
