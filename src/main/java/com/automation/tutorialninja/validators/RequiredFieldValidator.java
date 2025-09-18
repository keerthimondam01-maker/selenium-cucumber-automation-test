package com.automation.tutorialninja.validators;

import java.util.HashMap;
import java.util.Map;

public class RequiredFieldValidator implements Validator {
    private final String fieldName;
    private final String errorFragment;

    public RequiredFieldValidator(String fieldName, String errorFragment) {
        this.fieldName = fieldName;
        this.errorFragment = errorFragment;
    }

    @Override
    public TestCase createInvalid(Map<String, String> validData) {
        Map<String,String> mutated = new HashMap<>(validData);
        mutated.put(fieldName, "");
        return new TestCase(mutated, errorFragment);
    }
}
