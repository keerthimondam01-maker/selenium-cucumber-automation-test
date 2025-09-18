package com.automation.tutorialninja.validators;

import java.util.HashMap;
import java.util.Map;

/**
 * Login Required Field Validator using modern Java features
 * Implements Strategy pattern for login field validation testing
 */
public class LoginRequiredFieldValidator implements Validator {
    private final String fieldName;
    private final String errorFragment;

    public LoginRequiredFieldValidator(String fieldName, String errorFragment) {
        this.fieldName = fieldName;
        this.errorFragment = errorFragment;
    }

    @Override
    public TestCase createInvalid(Map<String, String> validData) {
        var mutatedData = new HashMap<>(validData);
        mutatedData.put(fieldName, ""); // Set field to empty to trigger required field validation
        
        return new TestCase(mutatedData, errorFragment);
    }
}
