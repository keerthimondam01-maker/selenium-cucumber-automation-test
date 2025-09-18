package com.automation.tutorialninja.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.Optional;

public class RegistrationPage {
    private final WebDriver driver;

    public RegistrationPage(WebDriver driver) { this.driver = driver; }

    public void open() {
        driver.get("https://tutorialsninja.com/demo/index.php?route=account/register");
    }

    public void setFirstName(String v) { send(By.name("firstname"), v); }
    public void setLastName(String v) { send(By.name("lastname"), v); }
    public void setEmail(String v) { send(By.name("email"), v); }
    public void setTelephone(String v) { send(By.name("telephone"), v); }
    public void setPassword(String v) { send(By.name("password"), v); }
    public void setConfirm(String v) { send(By.name("confirm"), v); }

    public void acceptPrivacy(boolean yes) {
        WebElement cb = driver.findElement(By.name("agree"));
        if (yes && !cb.isSelected()) cb.click();
        if (!yes && cb.isSelected()) cb.click();
    }

    public void clickContinue() {
        driver.findElement(By.cssSelector("input[value='Continue']")).click();
    }

    private void send(By by, String v) {
        WebElement el = driver.findElement(by);
        el.clear();
        el.sendKeys(v == null ? "" : v);
    }

    public Optional<String> getPageLevelError() {
        return driver.findElements(By.cssSelector(".alert.alert-danger")).stream().findFirst().map(WebElement::getText);
    }

    public boolean hasFieldLevelErrors() {
        return !driver.findElements(By.cssSelector(".text-danger")).isEmpty();
    }

    // Enhanced error validation methods
    public Optional<String> getFirstNameError() {
        return getFieldError("firstname");
    }

    public Optional<String> getLastNameError() {
        return getFieldError("lastname");
    }

    public Optional<String> getEmailError() {
        return getFieldError("email");
    }

    public Optional<String> getTelephoneError() {
        return getFieldError("telephone");
    }

    public Optional<String> getPasswordError() {
        return getFieldError("password");
    }

    public Optional<String> getConfirmPasswordError() {
        return getFieldError("confirm");
    }

    public Optional<String> getPrivacyError() {
        // Privacy policy error appears as page-level alert
        Optional<String> pageError = getPageLevelError();
        if (pageError.isPresent() && pageError.get().contains("Privacy Policy")) {
            return pageError;
        }
        return Optional.empty();
    }

    public Optional<String> getAnyErrorMessage() {
        // Check for page-level errors first
        Optional<String> pageError = getPageLevelError();
        if (pageError.isPresent()) {
            return pageError;
        }

        // Check for field-level errors
        String[] fields = {"firstname", "lastname", "email", "telephone", "password", "confirm"};
        for (String field : fields) {
            Optional<String> fieldError = getFieldError(field);
            if (fieldError.isPresent()) {
                return fieldError;
            }
        }

        return Optional.empty();
    }

    public boolean hasSpecificError(String expectedErrorMessage) {
        if (expectedErrorMessage == null || expectedErrorMessage.trim().isEmpty()) {
            return false;
        }

        Optional<String> anyError = getAnyErrorMessage();
        return anyError.isPresent() && anyError.get().contains(expectedErrorMessage);
    }

    private Optional<String> getFieldError(String fieldName) {
        try {
            // Look for error message associated with the specific field
            // First try to find the input field, then look for nearby error text
            WebElement field = driver.findElement(By.name(fieldName));
            WebElement parent = field.findElement(By.xpath(".."));
            
            // Look for error text in the parent container
            Optional<WebElement> errorElement = parent.findElements(By.cssSelector(".text-danger"))
                    .stream().findFirst();
            
            if (errorElement.isPresent()) {
                return Optional.of(errorElement.get().getText());
            }

            // Alternative: look for error text anywhere on the page that might be related
            return driver.findElements(By.cssSelector(".text-danger"))
                    .stream()
                    .map(WebElement::getText)
                    .filter(text -> !text.trim().isEmpty())
                    .findFirst();

        } catch (Exception e) {
            // If field not found or other error, return empty
            return Optional.empty();
        }
    }
}
