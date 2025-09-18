package com.automation.tutorialninja.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ScreenshotUtil {
    private ScreenshotUtil(){}
    
    public static String take(WebDriver driver, String name) {
        try {
            File src = ((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);
            Path dest = Path.of("target/extent-reports/screenshots/" + name + ".png").toAbsolutePath();
            Files.createDirectories(dest.getParent());
            Files.copy(src.toPath(), dest);
            return dest.toString();
        } catch(IOException e) {
            return null;
        }
    }
    
    /**
     * Takes a screenshot and returns it as byte array for Cucumber scenario attachment
     * @param driver WebDriver instance
     * @return byte array of the screenshot, or null if an error occurs
     */
    public static byte[] takeScreenshot(WebDriver driver) {
        try {
            if (driver != null) {
                return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            }
        } catch (Exception e) {
            System.err.println("Failed to take screenshot: " + e.getMessage());
        }
        return null;
    }
}
