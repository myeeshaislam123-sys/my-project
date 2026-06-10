package util;

import java.util.regex.Pattern;

/**
 * Validator.java
 * All validation logic in ONE place.
 * Call these from your GUI before saving anything to the database.
 */
public class Validator {

    // ── Patterns ────────────────────────────────────────────────────────
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^01[3-9]\\d{8}$");   // Bangladeshi mobile

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%]).{8,}$");

    // ── Public methods ───────────────────────────────────────────────────

    public static boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isNullOrEmpty(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) return false;
        String digits = phone.replaceAll("[^0-9]", "");
        return PHONE_PATTERN.matcher(digits).matches();
    }

    public static boolean isValidPassword(String password) {
        return !isNullOrEmpty(password) && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static boolean isPositiveAmount(String amountStr) {
        try {
            double amount = Double.parseDouble(amountStr.replace(",", ""));
            return amount > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Returns error message or empty string if OK */
    public static String validateCustomer(String firstName, String lastName,
                                          String email, String phone) {
        if (isNullOrEmpty(firstName))   return "First name is required.";
        if (isNullOrEmpty(lastName))    return "Last name is required.";
        if (!isValidEmail(email))       return "Invalid email address.";
        if (!isValidPhone(phone))       return "Invalid Bangladeshi phone number.";
        return "";
    }

    public static String validateDeposit(String amountStr, double currentBalance) {
        if (!isPositiveAmount(amountStr))    return "Enter a valid positive amount.";
        double amount = Double.parseDouble(amountStr);
        if (amount > 1_000_000)              return "Single deposit limit is 10,00,000.";
        return "";
    }

    public static String validateWithdrawal(String amountStr, double currentBalance) {
        if (!isPositiveAmount(amountStr))    return "Enter a valid positive amount.";
        double amount = Double.parseDouble(amountStr);
        if (amount > currentBalance)         return "Insufficient balance!";
        if (currentBalance - amount < 500)   return "Minimum balance of 500 must be maintained.";
        return "";
    }
}