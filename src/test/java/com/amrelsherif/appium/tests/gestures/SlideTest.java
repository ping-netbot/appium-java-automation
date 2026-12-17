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
 * Gesture 3 of 4 - Slide.
 * A media volume slider is slid from 30% to 80% of its track; the assertion reads the slider's
 * reported value before and after, so the gesture result is measured, not assumed.
 */
public class SlideTest extends BaseTest {

    private static final By SOUND_ROW = By.xpath("//android.widget.TextView[@text='Sound & vibration']");
    private static final By MEDIA_SLIDER = By.xpath("//android.widget.SeekBar[contains(@resource-id,'media_volume')]");

    @Override
    protected UiAutomator2Options optionsForTest() {
        UiAutomator2Options options = baseOptions();
        options.setAppPackage("com.android.settings");
        options.setAppActivity(".Settings");
        return options;
    }

    @Test(description = "Sliding the media volume slider changes its value")
    public void slideShouldChangeMediaVolume() {
        WaitUtils.clickable(driver, SOUND_ROW, 15).click();

        WebElement slider = WaitUtils.visible(driver, MEDIA_SLIDER, 10);
        String before = slider.getAttribute("text");

        GestureUtils.slide(driver, slider, 0.30, 0.80);       // the gesture under test
        String after = driver.findElement(MEDIA_SLIDER).getAttribute("text");

        Assert.assertNotEquals(after, before, "Slider value should change after sliding it");
    }
}
