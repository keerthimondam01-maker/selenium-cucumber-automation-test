package com.automation.tutorialninja.validators;

import java.util.HashMap;
import java.util.Map;

public class AgreementValidator implements Validator {
    @Override
    public TestCase createInvalid(Map<String, String> validData) {
        Map<String,String> mutated = new HashMap<>(validData);
        mutated.put("privacy", "false");
        return new TestCase(mutated, "Warning: You must agree to the Privacy Policy!");
    }
}
