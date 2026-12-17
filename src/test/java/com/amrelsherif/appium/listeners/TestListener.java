package com.amrelsherif.appium.listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;

/** Prints a one-line verdict per test so a console log is readable at a glance. */
public class TestListener implements ITestListener {

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("PASS  " + result.getTestClass().getName() + "#" + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("FAIL  " + result.getTestClass().getName() + "#" + result.getMethod().getMethodName()
                + " -> " + result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("SKIP  " + result.getTestClass().getName() + "#" + result.getMethod().getMethodName());
    }
}
