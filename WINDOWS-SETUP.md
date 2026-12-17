# Environment setup on Windows for Android + Appium

Phase 1 of the task: a complete, working setup. Written as the steps I follow, in order, with the
check that tells you each step worked before you move on.

## 1. Java (JDK 11 or 17)

1. Install Eclipse Temurin JDK 17 from https://adoptium.net.
2. Set `JAVA_HOME`:
   - Win + R -> `sysdm.cpl` -> Advanced -> Environment Variables -> New (System):
     `JAVA_HOME = C:\Program Files\Eclipse Adoptium\jdk-17...`
   - Edit `Path` -> New -> `%JAVA_HOME%\bin`
3. Verify: `java -version` and `echo %JAVA_HOME%` in a new terminal.

## 2. Node.js and Appium

1. Install Node.js LTS from https://nodejs.org (tick "Add to PATH").
2. Verify: `node -v`, `npm -v`.
3. Install Appium 2 globally: `npm install -g appium`
4. Install the Android driver: `appium driver install uiautomator2`
5. Verify: `appium -v`, `appium driver list --installed`
6. Start the server: `appium` (listens on http://127.0.0.1:4723). Leave this terminal open.

## 3. Android Studio, SDK and an AVD

1. Install Android Studio from https://developer.android.com/studio.
2. SDK Manager -> install: Android SDK Platform (API 34), Android SDK Platform-Tools,
   Android SDK Build-Tools, Android Emulator, an Intel or ARM system image for API 34.
3. Note the SDK path, normally `C:\Users\<you>\AppData\Local\Android\Sdk`.
4. Environment variables:
   - `ANDROID_HOME = C:\Users\<you>\AppData\Local\Android\Sdk`
   - `Path` -> add `%ANDROID_HOME%\platform-tools` and `%ANDROID_HOME%\emulator`
5. Device Manager -> Create device -> Pixel 7, API 34 -> start it.
6. Verify: `adb devices` lists `emulator-5554   device`.

## 4. Appium Inspector

1. Download Appium Inspector from its GitHub releases page.
2. Remote host `127.0.0.1`, port `4723`, path `/`.
3. Capabilities JSON:

```json
{
  "platformName": "Android",
  "appium:automationName": "UiAutomator2",
  "appium:deviceName": "Pixel_7_API_34",
  "appium:appPackage": "com.android.settings",
  "appium:appActivity": ".Settings"
}
```

4. Start session, tap an element, read its `resource-id`, `content-desc` and XPath from the panel
   on the right. Those are the locators the tests use.

## 5. appium-doctor

```bash
npm install -g appium-doctor
appium-doctor --android
```

Every line should be a green check: Node, Appium, `ANDROID_HOME`, `JAVA_HOME`, `adb`, `emulator`,
`bin` on PATH. A red line names the variable that is wrong - fix it before writing tests.
Screenshot the clean output for the submission.

## 6. Physical device (Phase 3)

1. Settings -> About phone -> tap Build number 7 times to unlock Developer options.
2. Developer options -> USB debugging on.
3. Connect by USB, choose "Allow" on the RSA fingerprint dialog.
4. Verify: `adb devices` shows the serial with `device` (not `unauthorized`).
5. Use that serial as `-Ddevice.name=<serial>`.

## 7. Build and run the framework

```bash
git clone <this repository>
cd appium-java-framework
mvn clean test-compile          # compiles; catches a broken setup before a device is involved
mvn test -Pemulator -Ddevice.name=Pixel_7_API_34
```

## Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| `Connection refused` when tests start | Appium server not running | Start `appium` in its own terminal, check the port in `-Dappium.server.url` |
| `adb devices` empty | platform-tools not on PATH, or driver missing | Add `%ANDROID_HOME%\platform-tools` to `Path`; on Windows install the OEM USB driver |
| `unauthorized` device | RSA dialog not accepted | Unplug, replug, accept the prompt on the phone |
| `Could not find a connected Android device` | wrong `-Ddevice.name` | Copy the exact serial from `adb devices` |
| `No such element` on Settings | OEM skin renamed the IDs | Inspect the screen in Appium Inspector and update the `By.id` / `By.xpath` in the test |
| Chrome test opens Chrome but not the page | Chrome first-run screens | Accept Chrome's first-run prompts once on the device, then re-run |
