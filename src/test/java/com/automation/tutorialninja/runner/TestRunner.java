package com.automation.tutorialninja.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
    features = {
        "src/test/resources/features/Tests.feature"
    },
    glue = {"com.automation.tutorialninja.steps"},
    plugin = {
        "pretty", 
        "json:target/cucumber.json", 
        "html:target/cucumber-report.html",
        "junit:target/cucumber-junit.xml"
    },
    tags = "not @skip"
)
public class TestRunner extends AbstractTestNGCucumberTests {
    
    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
