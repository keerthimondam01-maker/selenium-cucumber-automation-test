package com.automation.tutorialninja.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.Optional;

public class LoginPage {
    private final WebDriver driver;
    public LoginPage(WebDriver driver) { this.driver = driver; }

    public void open() {
        driver.get("https://tutorialsninja.com/demo/index.php?route=account/login");
    }

    public void setEmail(String email) {
        driver.findElement(By.name("email")).clear();
        driver.findElement(By.name("email")).sendKeys(email);
    }

    public void setPassword(String pwd) {
        driver.findElement(By.name("password")).clear();
        driver.findElement(By.name("password")).sendKeys(pwd);
    }

    public void clickLogin() { driver.findElement(By.cssSelector("input[value='Login']")).click(); }

    public Optional<String> getPageError() {
        return driver.findElements(By.cssSelector(".alert.alert-danger")).stream().findFirst().map(e -> e.getText());
    }
}
