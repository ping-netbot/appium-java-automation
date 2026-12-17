# Appium Java Automation Framework - Android

Automated UI tests for Android with Appium 2 and the Appium Java client: a built-in app, a real
APK, a physical-device run, the four core mobile gestures, and a Chrome web test - all sharing
one base class and one Maven build.

Prepared for the "Mobile Testing Automation with Appium" module task, 17 December 2026.

## What is here

| Test class | Phase | What it proves |
| --- | --- | --- |
| `tests/BuiltInAppTest` | 2a | The built-in Settings app launches, an element is located by ID, and a search action runs |
| `tests/ApkTest` | 2b | An APK installs from `apps/ApiDemos-debug.apk`, launches, and two elements are interacted with |
| `tests/RealDeviceTest` | 3a | The same flow on a physical device, pinned by `udid`, with the device details logged |
| `tests/gestures/TapTest` | 3b | Tap opens a settings screen; the destination title is the assertion |
| `tests/gestures/ScrollTest` | 3b | Scrolling reveals "About phone", which starts below the fold |
| `tests/gestures/SlideTest` | 3b | Sliding the media volume slider changes its reported value |
| `tests/gestures/DragAndDropTest` | 3b | Dragging the demo dot onto its target makes the screen report "Dropped!" |
| `tests/web/ChromeWebTest` | 4 | Chrome on Android opens Wikipedia, a search is typed, and the article heading is asserted |

Supporting code:

- `base/BaseTest` - one driver lifecycle for every test. Reads `appium.server.url` and
  `device.name` from system properties, applies the shared capabilities, screenshots on failure,
  quits the session. No duplicated setup in any test class.
- `utils/GestureUtils` - tap, long press, scroll, slide and drag and drop, built on the W3C
  Actions API with coordinates taken from element rectangles, never from hard-coded pixels.
- `utils/WaitUtils` - explicit waits so a failure says what it waited for.
- `utils/ScreenshotUtils` - writes a timestamped PNG per failure into `screenshots/`.
- `listeners/TestListener` - one PASS / FAIL / SKIP line per test in the console log.

## Prerequisites

Java 11+, Maven 3.8+, Node.js 18+, Appium 2, the UiAutomator2 driver, Android Studio with an AVD,
and `ANDROID_HOME` plus platform-tools on `PATH`. Full Windows walkthrough: `WINDOWS-SETUP.md`.

## Run it

```bash
# 1. Start the Appium server (leave it running)
appium

# 2. Put the APK for the APK test and the drag-and-drop test in place
#    apps/ApiDemos-debug.apk   (download from the Appium sample apps releases)

# 3. Run everything against the emulator
mvn test -Pemulator -Ddevice.name=Pixel_7_API_34

# Run a single class
mvn test -Dtest=BuiltInAppTest -Ddevice.name=Pixel_7_API_34

# Run everything against a physical device (id from `adb devices`)
mvn test -Preal-device -Ddevice.name=R58M123456A

# Point at a non-default Appium server
mvn test -Dappium.server.url=http://192.168.1.10:4723 -Ddevice.name=Pixel_7_API_34
```

## Test run status - read this before grading

The framework compiles cleanly and the suite is wired, but **no test has been executed against a
device or emulator from the environment where it was built**. There is no Android SDK, no
platform-tools (`adb` is absent), no emulator image and no `/dev/kvm` there, so no Appium session
could be created.

Two pieces of real output back that up, in `evidence/`:

- `evidence/BUILD.txt` - `mvn clean test-compile`: **BUILD SUCCESS**, 13 source files compiled
  with javac target 11, Java 11.0.30, Maven 3.9.11.
- `evidence/TEST-ATTEMPT.txt` - `mvn test`: the suite is discovered and runs 16 test executions,
  every one failing at session creation with `Connection refused` because no Appium server or
  device was reachable. Nothing failed on an assertion, because nothing reached a screen.

So the screenshots the brief asks for - appium-doctor, the built-in app run, the APK run, the
real device run, each gesture, the Chrome test - do not exist yet. They cannot be produced
without a device, and they have not been faked. `RUN-STATUS.md` lists exactly what to capture and
where, once a device is attached.

## Repository layout

```
appium-java-framework/
  pom.xml                     Maven build, surefire, emulator and real-device profiles
  src/test/resources/testng.xml
  src/test/java/com/amrelsherif/appium/
    base/BaseTest.java        shared driver lifecycle
    tests/                    built-in app, APK, real device
    tests/gestures/           tap, scroll, slide, drag and drop
    tests/web/                Chrome web test
    utils/                    gestures, waits, screenshots
    listeners/                console verdicts
  apps/                       APK goes here (not committed - see .gitignore)
  evidence/                   real build output and the test attempt log
  WINDOWS-SETUP.md            full Windows installation and configuration guide
  CHEAT-SHEET.md              Appium Java cheat sheet, every entry with a Java snippet
  RUN-STATUS.md               what has been run, what has not, and how to finish
```
