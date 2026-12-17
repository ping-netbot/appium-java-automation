package com.amrelsherif.appium.utils;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;

/**
 * The four core gestures, built on the W3C Actions API that Appium 2 speaks.
 * Coordinates come from element rectangles or from the screen size, never from hard-coded pixels.
 */
public final class GestureUtils {

    private GestureUtils() {
    }

    /** Tap: a single short press and release at the centre of an element. */
    public static void tap(AndroidDriver driver, WebElement element) {
        org.openqa.selenium.Rectangle r = element.getRect();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(),
                r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(new Pause(finger, Duration.ofMillis(120)));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
    }

    /** Long press: press, hold, release. Used for context menus and drag initiation. */
    public static void longPress(AndroidDriver driver, WebElement element, int holdMillis) {
        org.openqa.selenium.Rectangle r = element.getRect();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence press = new Sequence(finger, 1);
        press.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(),
                r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2));
        press.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        press.addAction(new Pause(finger, Duration.ofMillis(holdMillis)));
        press.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(press));
    }

    /** Scroll: a vertical swipe from the lower third to the upper third of the screen. */
    public static void scroll(AndroidDriver driver, boolean down) {
        Dimension size = driver.manage().window().getSize();
        int centreX = size.width / 2;
        int startY = down ? (int) (size.height * 0.75) : (int) (size.height * 0.25);
        int endY = down ? (int) (size.height * 0.25) : (int) (size.height * 0.75);
        swipe(driver, centreX, startY, centreX, endY, 600);
    }

    /** Slide: a slow horizontal drag, as used on a seek bar or a carousel. */
    public static void slide(AndroidDriver driver, WebElement track, double fromFraction, double toFraction) {
        org.openqa.selenium.Rectangle r = track.getRect();
        int y = r.getY() + r.getHeight() / 2;
        int startX = r.getX() + (int) (r.getWidth() * fromFraction);
        int endX = r.getX() + (int) (r.getWidth() * toFraction);
        swipe(driver, startX, y, endX, y, 900);
    }

    /** Drag and drop: press on the source, move in steps to the target, release. */
    public static void dragAndDrop(AndroidDriver driver, WebElement source, WebElement target) {
        org.openqa.selenium.Rectangle s = source.getRect();
        org.openqa.selenium.Rectangle t = target.getRect();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 1);
        drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(),
                s.getX() + s.getWidth() / 2, s.getY() + s.getHeight() / 2));
        drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(new Pause(finger, Duration.ofMillis(400)));
        // Move in steps so the app sees a drag, not a teleport.
        int steps = 20;
        int startX = s.getX() + s.getWidth() / 2;
        int startY = s.getY() + s.getHeight() / 2;
        int endX = t.getX() + t.getWidth() / 2;
        int endY = t.getY() + t.getHeight() / 2;
        for (int i = 1; i <= steps; i++) {
            int x = startX + (endX - startX) * i / steps;
            int y = startY + (endY - startY) * i / steps;
            drag.addAction(finger.createPointerMove(Duration.ofMillis(16), PointerInput.Origin.viewport(), x, y));
        }
        drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(drag));
    }

    private static void swipe(AndroidDriver driver, int startX, int startY, int endX, int endY, int durationMillis) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(durationMillis),
                PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(swipe));
    }
}
