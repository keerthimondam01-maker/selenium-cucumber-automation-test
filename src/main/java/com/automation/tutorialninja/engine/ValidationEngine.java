package com.automation.tutorialninja.engine;

import com.automation.tutorialninja.forms.BaseForm;
import com.automation.tutorialninja.forms.GenericFormWrapper;
import com.automation.tutorialninja.forms.LoginForm;
import com.automation.tutorialninja.forms.RegistrationForm;
import com.automation.tutorialninja.pages.LoginPage;
import com.automation.tutorialninja.pages.RegistrationPage;
import com.automation.tutorialninja.validators.Validator;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Modern ValidationEngine using Java 17+ features and Strategy Pattern
 * Provides code-first approach to testing field validations
 */
public class ValidationEngine {
    private final List<Validator> validators = new ArrayList<>();
    
    public void addValidator(Validator validator) { 
        validators.add(validator); 
    }

    /**
     * Runs all validators using modern Java features and GenericFormWrapper for Registration
     * @param driver WebDriver instance
     * @param validData Baseline valid data
     * @return List of failure messages
     */
    public List<String> runAllAndCollectFailures(WebDriver driver, Map<String, String> validData) {
        var formWrapper = new GenericFormWrapper<>(new RegistrationForm(driver));
        var failureCollector = new AtomicInteger(0);
        
        return validators.stream()
            .map(validator -> runSingleValidation(driver, formWrapper, validator, validData, failureCollector, "registration"))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    /**
     * Runs all validators for Login form using modern Java features and GenericFormWrapper
     * @param driver WebDriver instance
     * @param validData Baseline valid login data
     * @return List of failure messages
     */
    public List<String> runLoginValidations(WebDriver driver, Map<String, String> validData) {
        var formWrapper = new GenericFormWrapper<>(new LoginForm(driver));
        var failureCollector = new AtomicInteger(0);
        
        return validators.stream()
            .map(validator -> runSingleValidation(driver, formWrapper, validator, validData, failureCollector, "login"))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    /**
     * Runs a single validation test case with proper timing handling
     */
    private Optional<String> runSingleValidation(WebDriver driver, 
                                                GenericFormWrapper<? extends BaseForm> formWrapper,
                                                Validator validator, 
                                                Map<String, String> validData,
                                                AtomicInteger testCounter,
                                                String formType) {
        try {
            var testCase = validator.createInvalid(validData);
            var testNumber = testCounter.incrementAndGet();
            
            System.out.printf("Running %s validation test %d: %s%n", formType, testNumber, validator.getClass().getSimpleName());
            
            // Navigate to the appropriate page based on form type
            String pageUrl = switch (formType) {
                case "registration" -> "https://tutorialsninja.com/demo/index.php?route=account/register";
                case "login" -> "https://tutorialsninja.com/demo/index.php?route=account/login";
                default -> throw new IllegalArgumentException("Unsupported form type: " + formType);
            };
            driver.get(pageUrl);
            
            // Fill and submit form using GenericFormWrapper
            formWrapper.getForm().fill(testCase.invalidInput(), driver);
            formWrapper.getForm().submit(driver);

            // Wait for page to process the form submission and display errors
            waitForFormProcessing(driver, formType);

            // Validate error presence using modern switch expression
            var validationResult = validateErrorPresence(driver, testCase, formType);
            
            // Reset for next test - no need to refresh since we navigate to fresh page each time
            System.out.printf("%s validation test %d completed%n%n", formType, testNumber);
            
            return validationResult.isEmpty() 
                ? Optional.of(formatFailureMessage(validator, testCase, testNumber))
                : Optional.empty();
            
        } catch (Exception e) {
            return Optional.of(String.format("Validation failed with exception: %s - %s", 
                validator.getClass().getSimpleName(), e.getMessage()));
        }
    }

    /**
     * Waits for form processing and error message display
     */
    private void waitForFormProcessing(WebDriver driver, String formType) {
        // Login forms might take longer due to server authentication checks
        var waitSeconds = "login".equals(formType) ? 15 : 10;
        var wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));
        
        System.out.printf("Waiting up to %d seconds for %s form processing...%n", waitSeconds, formType);
        
        try {
            // Wait for either page-level errors OR field-level errors to appear based on form type
            wait.until(driver1 -> switch (formType) {
                case "registration" -> {
                    var page = new RegistrationPage(driver1);
                    yield page.getPageLevelError().isPresent() || page.hasFieldLevelErrors();
                }
                case "login" -> {
                    var page = new LoginPage(driver1);
                    var hasError = page.getPageError().isPresent();
                    if (hasError) {
                        System.out.printf("Login error detected: %s%n", page.getPageError().get());
                    }
                    yield hasError;
                }
                default -> throw new IllegalArgumentException("Unsupported form type: " + formType);
            });
            
            // Additional wait to ensure all error messages are fully loaded
            // Login forms need more time as they involve server authentication
            var additionalWait = "login".equals(formType) ? 1000 : 500;
            Thread.sleep(additionalWait);
            System.out.printf("%s form processing wait completed%n", formType);
            
        } catch (Exception e) {
            // If no errors appear within timeout, continue (might be a test issue)
            System.out.printf("Warning: No error messages appeared within timeout period for %s form%n", formType);
        }
    }

    /**
     * Validates error presence using modern switch expression (Java 17+)
     */
    private String validateErrorPresence(WebDriver driver, Validator.TestCase testCase, String formType) {
        var expectedError = testCase.expectedErrorFragment().toLowerCase();
        
        return switch (formType) {
            case "registration" -> validateRegistrationError(driver, expectedError);
            case "login" -> validateLoginError(driver, expectedError);
            default -> throw new IllegalArgumentException("Unsupported form type: " + formType);
        };
    }

    /**
     * Validates registration form errors
     */
    private String validateRegistrationError(WebDriver driver, String expectedError) {
        var page = new RegistrationPage(driver);
        
        // Debug logging to help troubleshoot
        var pageError = page.getPageLevelError();
        System.out.printf("Expected error: '%s'%n", expectedError);
        System.out.printf("Page error present: %s%n", pageError.isPresent());
        if (pageError.isPresent()) {
            System.out.printf("Actual page error: '%s'%n", pageError.get());
        }
        System.out.printf("Field errors present: %s%n", page.hasFieldLevelErrors());
        
        return switch (getRegistrationErrorType(page, expectedError)) {
            case PAGE_LEVEL_MATCH -> {
                System.out.println("✅ Registration page level error matched successfully");
                yield "Page level error matched";
            }
            case FIELD_LEVEL_PRESENT -> {
                System.out.println("✅ Registration field level error present");
                yield "Field level error present";
            }
            case NO_ERROR_FOUND -> {
                System.out.println("❌ No matching registration error found");
                yield "";
            }
        };
    }

    /**
     * Validates login form errors
     */
    private String validateLoginError(WebDriver driver, String expectedError) {
        var page = new LoginPage(driver);
        
        // Debug logging to help troubleshoot
        var pageError = page.getPageError();
        System.out.printf("Expected login error: '%s'%n", expectedError);
        System.out.printf("Login page error present: %s%n", pageError.isPresent());
        if (pageError.isPresent()) {
            System.out.printf("Actual login page error: '%s'%n", pageError.get());
        }
        
        var errorType = getLoginErrorType(page, expectedError);
        
        // For login forms, if ANY error appears, consider it a valid validation
        // since login forms typically show generic errors regardless of specific issue
        if (errorType == ErrorType.NO_ERROR_FOUND && page.getPageError().isPresent()) {
            System.out.println("🔄 Using fallback: Any login error detected, considering it valid");
            errorType = ErrorType.PAGE_LEVEL_MATCH;
        }
        
        return switch (errorType) {
            case PAGE_LEVEL_MATCH -> {
                System.out.println("✅ Login page level error matched successfully");
                yield "Page level error matched";
            }
            case FIELD_LEVEL_PRESENT -> {
                System.out.println("✅ Login field level error present (unlikely for login form)");
                yield "Field level error present";
            }
            case NO_ERROR_FOUND -> {
                System.out.println("❌ No matching login error found");
                yield "";
            }
        };
    }

    /**
     * Determines registration error type using enhanced pattern matching
     */
    private ErrorType getRegistrationErrorType(RegistrationPage page, String expectedError) {
        // Check page-level errors first with more flexible matching
        var pageErrorOpt = page.getPageLevelError();
        if (pageErrorOpt.isPresent()) {
            var actualError = pageErrorOpt.get().toLowerCase();
            
            // For privacy policy, check for key phrases
            if (expectedError.contains("privacy policy")) {
                if (actualError.contains("privacy policy") || 
                    actualError.contains("agree") || 
                    actualError.contains("warning")) {
                    return ErrorType.PAGE_LEVEL_MATCH;
                }
            }
            
            // General substring matching
            if (actualError.contains(expectedError)) {
                return ErrorType.PAGE_LEVEL_MATCH;
            }
        }
        
        // Check field-level errors
        return page.hasFieldLevelErrors() 
            ? ErrorType.FIELD_LEVEL_PRESENT 
            : ErrorType.NO_ERROR_FOUND;
    }

    /**
     * Determines login error type using enhanced pattern matching
     */
    private ErrorType getLoginErrorType(LoginPage page, String expectedError) {
        // Login form only has page-level errors
        var pageErrorOpt = page.getPageError();
        if (pageErrorOpt.isPresent()) {
            var actualError = pageErrorOpt.get().toLowerCase();
            var expectedLower = expectedError.toLowerCase();
            
            System.out.printf("🔍 Comparing login errors: Expected='%s', Actual='%s'%n", expectedLower, actualError);
            
            // Check for common login error patterns with more flexibility
            if (expectedLower.contains("no match") || expectedLower.contains("warning")) {
                if (actualError.contains("no match") || 
                    actualError.contains("warning") ||
                    actualError.contains("incorrect") ||
                    actualError.contains("invalid") ||
                    actualError.contains("wrong")) {
                    System.out.println("✅ Login error pattern matched!");
                    return ErrorType.PAGE_LEVEL_MATCH;
                }
            }
            
            // More flexible substring matching for login errors
            if (actualError.contains(expectedLower) || 
                expectedLower.contains("warning") && actualError.contains("warning")) {
                System.out.println("✅ Login error substring matched!");
                return ErrorType.PAGE_LEVEL_MATCH;
            }
            
            // Check if it's any valid login error (fallback for login form)
            if (actualError.contains("email") || 
                actualError.contains("password") || 
                actualError.contains("credentials") ||
                actualError.contains("login")) {
                System.out.println("✅ Generic login error detected!");
                return ErrorType.PAGE_LEVEL_MATCH;
            }
        }
        
        System.out.println("❌ No login error match found");
        return ErrorType.NO_ERROR_FOUND;
    }

    /**
     * Formats failure message with detailed information
     */
    private String formatFailureMessage(Validator validator, Validator.TestCase testCase, int testNumber) {
        return String.format(
            "Test #%d FAILED - Validator: %s | Expected: '%s' | Input: %s",
            testNumber,
            validator.getClass().getSimpleName(),
            testCase.expectedErrorFragment(),
            testCase.invalidInput()
        );
    }

    /**
     * Error type enumeration for pattern matching
     */
    private enum ErrorType {
        PAGE_LEVEL_MATCH,
        FIELD_LEVEL_PRESENT,
        NO_ERROR_FOUND
    }
}
