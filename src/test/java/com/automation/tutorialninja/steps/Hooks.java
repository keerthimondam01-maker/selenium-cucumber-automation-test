package com.automation.tutorialninja.steps;

import com.automation.tutorialninja.core.DriverFactory;
import com.automation.tutorialninja.utils.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;

/**
 * Hooks class for managing test setup and teardown operations
 * This class handles driver lifecycle, screenshots, and other cross-cutting concerns
 */
public class Hooks {

    /**
     * Executed before each scenario
     * Initializes a fresh WebDriver instance to ensure test isolation
     */
    @Before
    public void setUp(Scenario scenario) {
        System.out.println("Starting scenario: " + scenario.getName());
        
        // Ensure we start with a fresh driver instance for complete test isolation
        DriverFactory.quitDriver(); // Clean up any existing driver
        
        // Initialize a new WebDriver instance
        WebDriver driver = DriverFactory.getDriver();
        System.out.println("Driver initialized successfully for scenario: " + scenario.getName());
        
        // Navigate to the application base URL
        driver.get("https://tutorialsninja.com/demo/index.php");
        System.out.println("Navigated to application homepage");
    }

    /**
     * Executed after each scenario
     * Handles cleanup operations including screenshots for failed tests
     */
    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverFactory.getDriver();
        
        try {
            // Take screenshot for failed scenarios
            if (scenario.isFailed() && driver != null) {
                System.out.println("Scenario failed: " + scenario.getName() + ". Taking screenshot...");
                byte[] screenshot = ScreenshotUtil.takeScreenshot(driver);
                if (screenshot != null) {
                    scenario.attach(screenshot, "image/png", "Screenshot_" + scenario.getName());
                    System.out.println("Screenshot attached to scenario: " + scenario.getName());
                }
            }
            
            // Log scenario completion status
            if (scenario.isFailed()) {
                System.out.println("❌ FAILED: " + scenario.getName());
            } else {
                System.out.println("✅ PASSED: " + scenario.getName());
            }
            
        } catch (Exception e) {
            System.err.println("Error during teardown for scenario: " + scenario.getName());
            e.printStackTrace();
        } finally {
            // Always quit the driver to ensure cleanup
            DriverFactory.quitDriver();
            System.out.println("Driver quit successfully for scenario: " + scenario.getName());
            System.out.println("----------------------------------------");
        }
    }

}
