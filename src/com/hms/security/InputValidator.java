package com.hms.security;

public class InputValidator {

    // Alphanumeric + underscore, 4-30 characters
    public static boolean isValidUsername(String username) {
        if (username == null) return false;
        return username.matches("^[a-zA-Z0-9_]{4,30}$");
    }

    // Letters, spaces, hyphens, max 100 characters
    public static boolean isValidName(String name) {
        if (name == null) return false;
        return name.matches("^[a-zA-Z \\-]{1,100}$");
    }

    // Digits only, 7-15 characters
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        return phone.matches("^\\d{7,15}$");
    }

    // Alphanumeric, 6-20 characters
    public static boolean isValidHealthCardNo(String cardNo) {
        if (cardNo == null) return false;
        return cardNo.matches("^[a-zA-Z0-9]{6,20}$");
    }

    // Generic length check for free-text fields
    public static boolean isWithinLength(String text, int maxLength) {
        if (text == null) return true;
        return text.length() <= maxLength;
    }

    // Null/empty guard
    public static boolean isNotBlank(String text) {
        return text != null && !text.trim().isEmpty();
    }
}
