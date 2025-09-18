package com.automation.tutorialninja.steps;

import com.automation.tutorialninja.core.DriverFactory;
import com.automation.tutorialninja.engine.ValidationEngine;
import com.automation.tutorialninja.forms.GenericFormWrapper;
import com.automation.tutorialninja.forms.LoginForm;
import com.automation.tutorialninja.pages.LoginPage;
import com.automation.tutorialninja.utils.TestDataStore;
import com.automation.tutorialninja.validators.LoginEmailFormatValidator;
import com.automation.tutorialninja.validators.LoginRequiredFieldValidator;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.And;
import org.testng.Assert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Modern LoginSteps using Java 17+ features and best practices
 */
public class LoginSteps {
    // Removed class-level driver for fresh instances per scenario

    @When("I navigate to Login page")
    public void navigateToLoginPage() {
        // Navigate to the login page using GenericFormWrapper
        var form = new GenericFormWrapper<>(new LoginForm(DriverFactory.getDriver()));
        form.getForm().fill(new HashMap<>(), DriverFactory.getDriver()); // This opens the login page
        System.out.println("Navigated to Login page");
    }

    @When("I login with created account")
    public void loginCreated() {
        WebDriver driver = DriverFactory.getDriver();
        String email = TestDataStore.getEmail();
        String pwd = TestDataStore.getPassword();
        Assert.assertNotNull(email, "No created account found - ensure registration ran first");

        Map<String,String> creds = Map.of(
            "email", email,
            "password", pwd
        );

        var formWrapper = new GenericFormWrapper<>(new LoginForm(driver));
        formWrapper.getForm().fill(creds, driver);
        formWrapper.getForm().submit(driver);
        
        System.out.printf("Login attempted with created account: %s%n", email);
    }

    @When("I login with email {string} and password {string}")
    public void loginWithCredentials(String email, String password) {
        WebDriver driver = DriverFactory.getDriver();
        
        // Handle special cases for dynamic data
        String actualEmail = switch (email) {
            case "CREATED_ACCOUNT_EMAIL" -> {
                String createdEmail = TestDataStore.getEmail();
                Assert.assertNotNull(createdEmail, "No created account found - ensure registration ran first");
                yield createdEmail;
            }
            case "RANDOM_INVALID_EMAIL" -> "invalid" + System.currentTimeMillis() + "@nonexistent.com";
            default -> email;
        };
        
        String actualPassword = switch (password) {
            case "CREATED_ACCOUNT_PASSWORD" -> {
                String createdPassword = TestDataStore.getPassword();
                Assert.assertNotNull(createdPassword, "No created account password found");
                yield createdPassword;
            }
            case "RANDOM_INVALID_PASSWORD" -> "invalid" + System.currentTimeMillis();
            default -> password;
        };

        Map<String, String> credentials = Map.of(
            "email", actualEmail,
            "password", actualPassword
        );

        var formWrapper = new GenericFormWrapper<>(new LoginForm(driver));
        formWrapper.getForm().fill(credentials, driver);
        formWrapper.getForm().submit(driver);
        
        System.out.printf("Login attempted with email: %s, password: %s%n", actualEmail, "***");
    }

    @Then("I should be logged in")
    public void shouldBeLoggedIn() {
        WebDriver driver = DriverFactory.getDriver();
        
        // Wait for login to complete and page to load
        var wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(webDriver -> 
            webDriver.getPageSource().contains("My Account") || 
            webDriver.getPageSource().contains("Logout") ||
            webDriver.getTitle().toLowerCase().contains("account")
        );
        
        boolean isLoggedIn = driver.getPageSource().contains("My Account") || 
                           driver.getPageSource().contains("Logout") ||
                           driver.getTitle().toLowerCase().contains("account");
        
        Assert.assertTrue(isLoggedIn, "Expected to be logged in but login indicators not found");
        System.out.println("✅ Successfully logged in");
    }

    @Then("I should see login error")
    public void shouldSeeLoginError() {
        WebDriver driver = DriverFactory.getDriver();
        
        // Wait for error message to appear
        var wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(webDriver -> {
            var page = new LoginPage(webDriver);
            return page.getPageError().isPresent();
        });
        
        var loginPage = new LoginPage(driver);
        Optional<String> errorMessage = loginPage.getPageError();
        
        Assert.assertTrue(errorMessage.isPresent(), "Expected login error message but none found");
        System.out.printf("✅ Login error displayed: %s%n", errorMessage.get());
    }

    @And("I should see error message containing {string}")
    public void shouldSeeErrorMessageContaining(String expectedErrorFragment) {
        WebDriver driver = DriverFactory.getDriver();
        
        var loginPage = new LoginPage(driver);
        Optional<String> errorMessage = loginPage.getPageError();
        
        Assert.assertTrue(errorMessage.isPresent(), "Expected error message but none found");
        
        String actualError = errorMessage.get().toLowerCase();
        String expectedFragment = expectedErrorFragment.toLowerCase();
        
        Assert.assertTrue(actualError.contains(expectedFragment), 
            String.format("Expected error to contain '%s' but got '%s'", expectedErrorFragment, errorMessage.get()));
        
        System.out.printf("✅ Error message validation passed: %s%n", errorMessage.get());
    }

    @When("I run code-first login validations")
    public void runCodeFirstLoginValidations() {
        WebDriver driver = DriverFactory.getDriver();
        
        // Define valid baseline login data
        Map<String, String> validLoginData = Map.of(
            "email", "valid" + System.currentTimeMillis() + "@example.com",
            "password", "ValidPassword123"
        );

        // Create ValidationEngine with login-specific validators using strategy pattern
        ValidationEngine engine = new ValidationEngine();
        engine.addValidator(new LoginRequiredFieldValidator("email", "Warning: No match for E-Mail"));
        engine.addValidator(new LoginRequiredFieldValidator("password", "Warning: No match for E-Mail"));
        engine.addValidator(new LoginEmailFormatValidator("email"));

        // Run all login validations and collect failures
        List<String> failures = engine.runLoginValidations(driver, validLoginData);
        Assert.assertTrue(failures.isEmpty(), "Login validators failed: " + String.join(", ", failures));
        
        System.out.printf("Code-first login validation completed with %d validators%n", 3);
    }

    @Then("I should see no login validation misses")
    public void shouldSeeNoLoginValidationMisses() {
        // This verification is handled in the code-first login validation step
        System.out.println("Code-first login validation completed successfully");
    }

}
