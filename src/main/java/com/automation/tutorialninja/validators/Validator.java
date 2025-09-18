package com.automation.tutorialninja.validators;

import java.util.Map;

public interface Validator {
    record TestCase(Map<String,String> invalidInput, String expectedErrorFragment) {}
    TestCase createInvalid(Map<String,String> validData);
}
