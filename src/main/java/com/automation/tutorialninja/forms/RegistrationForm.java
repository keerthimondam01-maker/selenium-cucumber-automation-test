package com.automation.tutorialninja.forms;

import com.automation.tutorialninja.pages.RegistrationPage;
import org.openqa.selenium.WebDriver;

import java.util.Map;

public class RegistrationForm implements BaseForm {
    private final RegistrationPage page;

    public RegistrationForm(WebDriver driver) {
        this.page = new RegistrationPage(driver);
    }

    @Override
    public void fill(Map<String, String> values, WebDriver driver) {
        // Only open the page if fill is called with empty values (navigation purpose)
        if (values.isEmpty()) {
            page.open();
            return;
        }
        
        // Fill form fields
        page.setFirstName(values.getOrDefault("firstname", ""));
        page.setLastName(values.getOrDefault("lastname", ""));
        page.setEmail(values.getOrDefault("email", ""));
        page.setTelephone(values.getOrDefault("telephone", ""));
        page.setPassword(values.getOrDefault("password", ""));
        page.setConfirm(values.getOrDefault("confirm", ""));
        page.acceptPrivacy(Boolean.parseBoolean(values.getOrDefault("privacy", "false")));
        
        // Debug logging for privacy checkbox
        String privacyValue = values.getOrDefault("privacy", "false");
        System.out.printf("Setting privacy checkbox to: %s%n", privacyValue);
    }

    @Override
    public void submit(WebDriver driver) {
        page.clickContinue();
    }
}
