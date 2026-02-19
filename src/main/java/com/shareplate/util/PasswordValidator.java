package com.shareplate.util;

import org.springframework.stereotype.Component;

@Component
public class PasswordValidator {

    public boolean isValid(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean hasUpperCase = !password.equals(password.toLowerCase());
        boolean hasLowerCase = !password.equals(password.toUpperCase());
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecialChar = !password.matches("[A-Za-z0-9]*");

        return hasUpperCase && hasLowerCase && hasDigit && hasSpecialChar;
    }

    public String getRequirements() {
        return "Password must be at least 6 characters long and contain at least one uppercase letter, "
                + "one lowercase letter, one digit, and one special character.";
    }
}