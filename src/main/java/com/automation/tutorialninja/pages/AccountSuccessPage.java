package com.automation.tutorialninja.pages;

import org.openqa.selenium.WebDriver;

public class AccountSuccessPage {

    private final WebDriver driver;


    public AccountSuccessPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isSuccess() {
        return driver.getPageSource().contains("Your Account Has Been Created") || driver.getTitle().contains("Success");
    }
}
