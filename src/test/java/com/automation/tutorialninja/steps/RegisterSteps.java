package com.automation.tutorialninja.steps;

import com.automation.tutorialninja.core.DriverFactory;
import com.automation.tutorialninja.engine.ValidationEngine;
import com.automation.tutorialninja.forms.GenericFormWrapper;
import com.automation.tutorialninja.forms.RegistrationForm;
import com.automation.tutorialninja.pages.AccountSuccessPage;
import com.automation.tutorialninja.pages.RegistrationPage;
import com.automation.tutorialninja.utils.TestDataStore;
import com.automation.tutorialninja.validators.*;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.And;
import org.testng.Assert;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RegisterSteps {

    @When("I navigate to Registration page")
    public void iNavigateToRegistrationPage() {
        // Navigate to the registration page using GenericFormWrapper
        var form = new GenericFormWrapper<>(new RegistrationForm(DriverFactory.getDriver()));
        form.getForm().fill(new HashMap<>(), DriverFactory.getDriver()); // This opens the registration page
        System.out.println("Navigated to Registration page");
    }

    @When("I run code-first registration validations")
    public void runCodeFirstValidations() {
        WebDriver driver = DriverFactory.getDriver();
        
        // Define valid baseline data
        Map<String, String> validData = Map.of(
            "firstname", "ValidFirst",
            "lastname", "ValidLast", 
            "email", "valid" + System.currentTimeMillis() + "@example.com",
            "telephone", "1234567890",
            "password", "Password123",
            "confirm", "Password123",
            "privacy", "true"
        );

        // Create ValidationEngine with all validators using strategy pattern
        ValidationEngine engine = new ValidationEngine();
        engine.addValidator(new RequiredFieldValidator("firstname", "First Name must be between"));
        engine.addValidator(new RequiredFieldValidator("lastname", "Last Name must be between"));
        engine.addValidator(new EmailFormatValidator("email"));
        engine.addValidator(new PhoneNumberValidator("telephone"));
        engine.addValidator(new PasswordMatchValidator("password", "confirm"));
        engine.addValidator(new AgreementValidator());

        // Run all validations and collect failures
        List<String> failures = engine.runAllAndCollectFailures(driver, validData);
        Assert.assertTrue(failures.isEmpty(), "Validators failed: " + String.join(", ", failures));
    }

    @Then("I should see no validation misses")
    public void shouldSeeNoValidationMisses() {
        System.out.println("Code-first validation completed successfully");
    }

    @Then("I should see account success page")
    public void shouldSeeSuccess() {
        AccountSuccessPage p = new AccountSuccessPage(DriverFactory.getDriver());
        Assert.assertTrue(p.isSuccess(), "Expected account success page");
    }

    // New parameterized step definitions
    @When("I register with firstname {string}, lastname {string}, email {string}, telephone {string}, password {string}, confirm password {string}, and privacy {string}")
    public void registerWithParameters(String firstname, String lastname, String email, String telephone, String password, String confirm, String privacy) {

        // Handle special email case for unique emails
        if ("RANDOM_EMAIL".equals(email)) {
            email = "automation" + System.currentTimeMillis() + "@testmail.local";
        }

        Map<String, String> formData = new HashMap<>();
        formData.put("firstname", firstname);
        formData.put("lastname", lastname);
        formData.put("email", email);
        formData.put("telephone", telephone);
        formData.put("password", password);
        formData.put("confirm", confirm);
        formData.put("privacy", privacy);

        RegistrationForm form = new RegistrationForm(DriverFactory.getDriver());
        GenericFormWrapper<RegistrationForm> wrapper = new GenericFormWrapper<>(form);
        wrapper.getForm().fill(formData, DriverFactory.getDriver());
        wrapper.getForm().submit(DriverFactory.getDriver());

        // Store the created account for successful registrations
        if ("true".equals(privacy) && 
            !firstname.trim().isEmpty() && 
            !lastname.trim().isEmpty() && 
            !email.trim().isEmpty() && 
            !telephone.trim().isEmpty() && 
            !password.trim().isEmpty() && 
            !confirm.trim().isEmpty() && 
            password.equals(confirm) &&
            email.contains("@") &&
            telephone.length() >= 3) {
            TestDataStore.setCreatedAccount(email, password);
        }
    }

    @Then("I should see {string}")
    public void shouldSeeResult(String expectedResult) {
        WebDriver driver = DriverFactory.getDriver();
        
        if ("success".equals(expectedResult)) {
            AccountSuccessPage successPage = new AccountSuccessPage(driver);
            Assert.assertTrue(successPage.isSuccess(), "Expected account success page but it was not displayed");
        } else if ("error".equals(expectedResult)) {
            RegistrationPage regPage = new RegistrationPage(driver);
            Optional<String> errorMessage = regPage.getAnyErrorMessage();
            Assert.assertTrue(errorMessage.isPresent(), "Expected error message but none was found");
        }
    }

    @And("I should see error message {string}")
    public void shouldSeeErrorMessage(String expectedErrorMessage) {
        WebDriver driver = DriverFactory.getDriver();
        
        if (expectedErrorMessage == null || expectedErrorMessage.trim().isEmpty()) {
            // No error message expected - verify no errors are present
            RegistrationPage regPage = new RegistrationPage(driver);
            Optional<String> errorMessage = regPage.getAnyErrorMessage();
            Assert.assertFalse(errorMessage.isPresent(), 
                "Expected no error message but found: " + errorMessage.orElse(""));
        } else {
            // Specific error message expected
            RegistrationPage regPage = new RegistrationPage(driver);
            Assert.assertTrue(regPage.hasSpecificError(expectedErrorMessage), 
                "Expected error message containing '" + expectedErrorMessage + "' but found: " + 
                regPage.getAnyErrorMessage().orElse("no error"));
        }
    }
}
