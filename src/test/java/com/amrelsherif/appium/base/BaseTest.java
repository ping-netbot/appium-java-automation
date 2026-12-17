package com.amrelsherif.appium.base;

import com.amrelsherif.appium.utils.ScreenshotUtils;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Shared driver lifecycle for every test class.
 *
 * The Appium server URL and the device name come from system properties so the same
 * suite runs unchanged against an emulator, a physical device or CI:
 *
 *   mvn test -Dappium.server.url=http://127.0.0.1:4723 -Ddevice.name=Pixel_7_API_34
 */
@Listeners(com.amrelsherif.appium.listeners.TestListener.class)
public abstract class BaseTest {

    protected static final String SERVER_URL =
            System.getProperty("appium.server.url", "http://127.0.0.1:4723");
    protected static final String DEVICE_NAME =
            System.getProperty("device.name", "Pixel_7_API_34");

    protected AndroidDriver driver;

    /** Common UiAutomator2 capabilities shared by every test in the suite. */
    protected UiAutomator2Options baseOptions() {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");                 // platformName: the OS under test
        options.setAutomationName("UiAutomator2");           // UiAutomator2 is the Android driver backend
        options.setDeviceName(DEVICE_NAME);                  // matches "adb devices" id, or the AVD name
        options.setNoReset(true);                            // keep app state between tests unless a test resets it
        options.setNewCommandTimeout(Duration.ofSeconds(120)); // fail fast if the server stops answering
        options.setAutoGrantPermissions(true);               // accept runtime permission dialogs automatically
        return options;
    }

    @BeforeMethod(alwaysRun = true)
    public void startDriver() {
        try {
            driver = new AndroidDriver(new URL(SERVER_URL), optionsForTest());
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid Appium server URL: " + SERVER_URL, e);
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @AfterMethod(alwaysRun = true)
    public void stopDriver(ITestResult result) {
        if (driver == null) {
            return;
        }
        if (result.getStatus() == ITestResult.FAILURE) {
            ScreenshotUtils.capture(driver, result.getMethod().getMethodName());
        }
        driver.quit();
    }

    /**
     * Each test class supplies the capabilities that differ: the app under test, or the
     * browser, plus any app-specific switches.
     */
    protected abstract UiAutomator2Options optionsForTest();
}
