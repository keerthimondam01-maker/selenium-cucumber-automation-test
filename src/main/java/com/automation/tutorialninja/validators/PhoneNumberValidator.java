package com.automation.tutorialninja.validators;

import java.util.HashMap;
import java.util.Map;

public class PhoneNumberValidator implements Validator {
    private final String fieldName;
    public PhoneNumberValidator(String fieldName) { this.fieldName = fieldName; }
    @Override
    public TestCase createInvalid(Map<String, String> validData) {
        Map<String,String> mutated = new HashMap<>(validData);
        mutated.put(fieldName, "12"); // too short
        return new TestCase(mutated, "Telephone must be between");
    }
}
