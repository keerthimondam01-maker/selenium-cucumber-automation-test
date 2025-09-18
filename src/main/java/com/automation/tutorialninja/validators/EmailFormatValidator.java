package com.automation.tutorialninja.validators;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Email Format Validator using modern Java features
 * Implements Strategy pattern for email validation testing
 */
public class EmailFormatValidator implements Validator {
    private final String fieldName;
    private static final RandomGenerator random = RandomGenerator.getDefault();
    
    // Invalid email patterns for comprehensive testing
    private static final List<String> INVALID_EMAIL_PATTERNS = List.of(
        "bad-email-format",
        "missing@domain",
        "@missing-local.com",
        "double@@domain.com",
        "spaces in@email.com",
        "special!chars@domain",
        "toolong" + "x".repeat(100) + "@domain.com"
    );
    
    public EmailFormatValidator(String fieldName) { 
        this.fieldName = fieldName; 
    }
    
    @Override
    public TestCase createInvalid(Map<String, String> validData) {
        var mutatedData = new HashMap<>(validData);
        var invalidEmail = selectRandomInvalidEmail();
        mutatedData.put(fieldName, invalidEmail);
        
        return new TestCase(mutatedData, "E-Mail Address does not appear to be valid");
    }
    
    /**
     * Selects a random invalid email pattern for variety in testing
     */
    private String selectRandomInvalidEmail() {
        return INVALID_EMAIL_PATTERNS.get(random.nextInt(INVALID_EMAIL_PATTERNS.size()));
    }
}
