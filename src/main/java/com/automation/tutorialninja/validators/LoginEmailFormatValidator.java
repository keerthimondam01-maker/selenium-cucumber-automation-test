package com.automation.tutorialninja.validators;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Login Email Format Validator using modern Java features
 * Implements Strategy pattern for login email validation testing
 * Note: Login forms typically don't validate email format separately - 
 * they just return "no match" for any invalid credentials
 */
public class LoginEmailFormatValidator implements Validator {
    private final String fieldName;
    private static final RandomGenerator random = RandomGenerator.getDefault();
    
    // Invalid email patterns for login testing
    private static final List<String> INVALID_EMAIL_PATTERNS = List.of(
        "bad-email-format",
        "missing@domain",
        "@missing-local.com",
        "double@@domain.com",
        "spaces in@email.com"
    );
    
    public LoginEmailFormatValidator(String fieldName) { 
        this.fieldName = fieldName; 
    }
    
    @Override
    public TestCase createInvalid(Map<String, String> validData) {
        var mutatedData = new HashMap<>(validData);
        var invalidEmail = selectRandomInvalidEmail();
        mutatedData.put(fieldName, invalidEmail);
        
        // Login forms typically return generic "no match" error for invalid emails
        return new TestCase(mutatedData, "Warning: No match for E-Mail");
    }
    
    /**
     * Selects a random invalid email pattern for variety in testing
     */
    private String selectRandomInvalidEmail() {
        return INVALID_EMAIL_PATTERNS.get(random.nextInt(INVALID_EMAIL_PATTERNS.size()));
    }
}
