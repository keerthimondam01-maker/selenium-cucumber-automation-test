package com.automation.tutorialninja.forms;

import com.automation.tutorialninja.pages.LoginPage;
import org.openqa.selenium.WebDriver;

import java.util.Map;

public class LoginForm implements BaseForm {
    private final LoginPage page;

    public LoginForm(WebDriver driver) { this.page = new LoginPage(driver); }

    @Override
    public void fill(Map<String, String> values, WebDriver driver) {
        // Only open the page if fill is called with empty values (navigation purpose)
        if (values.isEmpty()) {
            page.open();
            return;
        }
        
        // Fill login form fields
        page.setEmail(values.getOrDefault("email", ""));
        page.setPassword(values.getOrDefault("password", ""));
        
        System.out.printf("Login form filled with email: %s%n", values.getOrDefault("email", ""));
    }

    @Override
    public void submit(WebDriver driver) { page.clickLogin(); }
}
