package com.automation.tutorialninja.forms;

import org.openqa.selenium.WebDriver;
import java.util.Map;

public interface BaseForm {
    void fill(Map<String, String> values, WebDriver driver);
    void submit(WebDriver driver);
}
