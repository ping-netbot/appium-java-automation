# Appium Java cheat sheet

Every entry is a snippet I have used in this framework. Java 11, Appium Java client 9.x, Appium 2.

## 1. Desired capabilities

```java
UiAutomator2Options options = new UiAutomator2Options();
options.setPlatformName("Android");                    // OS under test
options.setAutomationName("UiAutomator2");             // Android driver backend
options.setDeviceName("Pixel_7_API_34");               // AVD name, or the adb serial
options.setUdid("R58M123456A");                        // pin a physical device
options.setAppPackage("com.android.settings");         // built-in app to launch
options.setAppActivity(".Settings");
options.setApp("/abs/path/app-debug.apk");             // install this APK for the session
options.setNoReset(true);                              // keep app data between sessions
options.setFullReset(false);                           // uninstall instead of clearing data
options.setAutoGrantPermissions(true);                 // accept runtime permission dialogs
options.setNewCommandTimeout(Duration.ofSeconds(120)); // server-side idle timeout
options.withBrowserName("chrome");                     // web test on Chrome for Android
```

```java
AndroidDriver driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), options);
```

## 2. Element locators

```java
By.id("com.android.settings:id/search_action_bar");            // resource-id, most stable
By.xpath("//android.widget.TextView[@text='About phone']");    // text match
By.xpath("//*[@resource-id='x']//android.widget.TextView");    // relative path
AppiumBy.accessibilityId("Navigate up");                        // content-desc, best for icon buttons
AppiumBy.androidUIAutomator("new UiSelector().text(\"Battery\")"); // UiAutomator selector
AppiumBy.className("android.widget.SeekBar");
By.cssSelector("#searchInput");                                 // web views only
```

Locator strategy in practice: `id` first, `accessibilityId` for icon-only controls,
UiAutomator selector for text inside a scrollable list, XPath last because it is the slowest and
the most brittle.

## 3. Common driver commands

```java
driver.getPageSource();                       // full UI tree, useful when a locator fails
driver.getCurrentActivity();                  // foreground activity name
driver.getCurrentPackage();
driver.getOrientation();                      // PORTRAIT / LANDSCAPE
driver.rotate(ScreenOrientation.LANDSCAPE);
driver.hideKeyboard();
driver.pressKey(new KeyEvent(AndroidKey.BACK));
driver.openNotifications();
driver.getScreenshotAs(OutputType.FILE);      // save a PNG per step
driver.quit();                                // always quit, or the port stays busy
driver.terminateApp("com.android.settings");
driver.activateApp("com.android.settings");
driver.executeScript("mobile: deviceInfo");   // driver-specific mobile commands
```

## 4. Waits

```java
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("x")));
wait.until(ExpectedConditions.elementToBeClickable(By.id("x")));
wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("x"), "Done"));
```

## 5. Gestures (W3C Actions)

```java
PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

// Tap
Sequence tap = new Sequence(finger, 1);
tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
tap.addAction(new Pause(finger, Duration.ofMillis(120)));
tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
driver.perform(Collections.singletonList(tap));

// Long press: same as tap, Pause 800-1500 ms before the release
// Scroll: swipe vertically from 75% to 25% of the screen height, 600 ms
// Slide: slow horizontal move inside an element's rectangle, 900 ms
// Drag and drop: pointerDown on the source, move in ~20 steps to the target, pointerUp

driver.perform(Collections.singletonList(sequence));   // every gesture ends here
```

Simpler alternatives that exist but give you less control: `driver.executeScript("mobile: scroll",
Map.of("direction", "down"))`, `"mobile: swipeGesture"`, `"mobile: dragGesture"`,
`"mobile: tap"`.

## 6. Web testing on Chrome for Android

```java
UiAutomator2Options options = new UiAutomator2Options();
options.withBrowserName("chrome");
options.setChromedriverUseSystemExecutable(false);   // let Appium resolve the matching driver
AndroidDriver driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), options);

driver.get("https://en.wikipedia.org/wiki/Main_Page");
driver.findElement(By.id("searchInput")).sendKeys("Appium");
driver.findElement(By.xpath("//button[@type='submit']")).click();
driver.findElement(By.id("firstHeading")).getText();
```

## 7. Maven commands

```bash
mvn clean test-compile                              # compile only, no device needed
mvn test -Pemulator -Ddevice.name=Pixel_7_API_34    # full suite on the emulator
mvn test -Preal-device -Ddevice.name=R58M123456A    # full suite on a physical device
mvn test -Dtest=TapTest                             # one class
mvn test -Dtest=BuiltInAppTest#settingsScreenShouldOpen   # one method
mvn test -Dappium.server.url=http://10.0.0.5:4723   # remote Appium server
```

## 8. Inspecting a failing test

```bash
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml   # UI tree from the device
adb logcat -d | findstr /i appium                                      # server log, Windows
appium --log-level debug                                               # verbose server output
```
