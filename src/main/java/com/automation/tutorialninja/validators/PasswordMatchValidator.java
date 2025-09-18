package com.automation.tutorialninja.validators;

import java.util.HashMap;
import java.util.Map;

public class PasswordMatchValidator implements Validator {
    private final String pwdField;
    private final String confirmField;
    public PasswordMatchValidator(String pwdField, String confirmField) { this.pwdField = pwdField; this.confirmField = confirmField; }
    @Override
    public TestCase createInvalid(Map<String, String> validData) {
        Map<String,String> mutated = new HashMap<>(validData);
        mutated.put(pwdField, "Password123");
        mutated.put(confirmField, "Different123");
        return new TestCase(mutated, "Password confirmation does not match password");
    }
}
