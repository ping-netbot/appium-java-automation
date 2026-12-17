# Run status

Honest record of what has been executed and what has not.

## Executed (real output in `evidence/`)

| Command | Result | Evidence |
| --- | --- | --- |
| `mvn clean test-compile` | BUILD SUCCESS, 13 source files compiled, javac target 11 | `evidence/BUILD.txt` |
| `mvn test` | 16 test executions discovered; all fail at session creation with `Connection refused` | `evidence/TEST-ATTEMPT.txt` |

The second line matters: the suite is wired correctly enough to be discovered and invoked, and it
fails at the first step that needs a device. No assertion ran, so nothing here is evidence that
the app behaves correctly - only that the framework compiles and starts.

## Not executed, and why

The build environment has no Android SDK, no platform-tools (`adb` is not installed), no emulator
image, and no `/dev/kvm`, so an AVD cannot run either. Appium itself is not installed there.

## What the brief asks for, and how to produce each item

Attach one physical Android device with USB debugging on, or start one AVD, then:

1. **appium-doctor screenshot**
   `npm i -g appium-doctor && appium-doctor --android` - capture the terminal with every check
   green. Save as `screenshots/01-appium-doctor.png`.
2. **Built-in app test on the emulator**
   `mvn test -Dtest=BuiltInAppTest -Ddevice.name=<avd>` - capture the console with the two PASS
   lines plus the emulator window. Save as `screenshots/02-built-in-app.png`.
3. **APK test on the emulator**
   Put `ApiDemos-debug.apk` in `apps/`, run `mvn test -Dtest=ApkTest` - capture the console and
   the ApiDemos screen. Save as `screenshots/03-apk.png`.
4. **Real device run**
   `adb devices` to get the id, then `mvn test -Preal-device -Ddevice.name=<id> -Dtest=RealDeviceTest`
   - capture the console showing the `Device under test:` line. Save as `screenshots/04-real-device.png`.
5. **Four gestures**
   `mvn test -Dtest=TapTest,ScrollTest,SlideTest,DragAndDropTest` - capture the device after each
   gesture (the opened screen, the scrolled list, the moved slider, the "Dropped!" text). Save as
   `screenshots/05a-tap.png` through `05d-drag-drop.png`.
6. **Chrome web test**
   `mvn test -Dtest=ChromeWebTest` - capture the phone showing the Wikipedia Appium article.
   Save as `screenshots/06-chrome.png`.

Any failure writes its own screenshot into `screenshots/` automatically through
`ScreenshotUtils`, so a failing run still leaves evidence.
