package com.automation.tutorialninja.steps;

import io.cucumber.java.en.Given;

/**
 * Common steps that can be reused across different feature files
 */
public class CommonSteps {

    @Given("I launch the application")
    public void launchApplication() {
        // Driver initialization and cleanup is now handled by Hooks class
        // This step can be used for additional application-specific setup if needed
        System.out.println("Application launch step - driver already initialized by Hooks");
    }
}
