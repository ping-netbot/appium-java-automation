package com.amrelsherif.appium.utils;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Saves a PNG per failure so a run leaves evidence behind, not just a stack trace. */
public final class ScreenshotUtils {

    private static final Path DIR = Paths.get("screenshots");

    private ScreenshotUtils() {
    }

    public static String capture(AndroidDriver driver, String label) {
        try {
            Files.createDirectories(DIR);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path target = DIR.resolve(label + "-" + stamp + ".png");
            Files.copy(source.toPath(), target);
            return target.toAbsolutePath().toString();
        } catch (IOException | RuntimeException e) {
            return "screenshot failed: " + e.getMessage();
        }
    }
}
