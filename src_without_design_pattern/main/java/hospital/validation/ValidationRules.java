package hospital.validation;

import hospital.model.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/** Shared validation helpers implemented with direct checks (no validation pattern). */
public final class ValidationRules {
    private static final Pattern PERSON_NAME = Pattern.compile("[\\p{L}\\p{M}]+(?:[ .,\\u0027-]+[\\p{L}\\p{M}]+)*");
    private static final Pattern DEPARTMENT_NAME = Pattern.compile("[\\p{L}\\p{M}\\d]+(?:[ .,&\\u0027-]+[\\p{L}\\p{M}\\d]+)*");
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_-]{0,39}");
    private static final Pattern PHONE = Pattern.compile("[+0-9() .-]+");
    private ValidationRules() { }

    public static String personName(String value, String field) {
        String normalized = normalizeText(value, field, 100);
        requireMatch(normalized, PERSON_NAME, field + " can contain letters, spaces, commas, apostrophes, periods, or hyphens only");
        return normalized;
    }
    public static String departmentName(String value) {
        String normalized = normalizeText(value, "Department name", 100);
        requireMatch(normalized, DEPARTMENT_NAME, "Department name can contain letters, numbers, spaces, ampersands, commas, apostrophes, periods, or hyphens only");
        return normalized;
    }
    public static String identifier(String value, String field) {
        String normalized = normalizeText(value, field, 40);
        requireMatch(normalized, IDENTIFIER, field + " must start with a letter or number and contain only letters, numbers, hyphens, or underscores");
        return normalized;
    }
    public static String requiredText(String value, String field, int maxLength) { return normalizeText(value, field, maxLength); }
    public static String phone(String value, String field) {
        String normalized = normalizeText(value, field, 25);
        requireMatch(normalized, PHONE, field + " can contain digits, spaces, +, parentheses, periods, or hyphens only");
        long digits = normalized.chars().filter(Character::isDigit).count();
        if (digits < 4 || digits > 15) throw new IllegalArgumentException(field + " must contain between 4 and 15 digits");
        return normalized;
    }
    /** Emergency contact can be either a phone number or a contact person's name. */
    public static String emergencyContact(String value) {
        try { return phone(value, "Emergency contact"); }
        catch (IllegalArgumentException notPhoneNumber) { return personName(value, "Emergency contact"); }
    }
    public static LocalDate dateOfBirth(LocalDate value) {
        if (value == null) throw new IllegalArgumentException("Date of birth is required");
        if (value.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date of birth cannot be in the future");
        return value;
    }
    public static void nonNegative(int value, String field) { if (value < 0) throw new IllegalArgumentException(field + " cannot be negative"); }
    public static void positive(int value, String field) { if (value <= 0) throw new IllegalArgumentException(field + " must be positive"); }
    public static void nonNegative(double value, String field) {
        if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException(field + " must be a non-negative finite number");
    }
    public static void nonNegative(Money value, String field) {
        if (value == null) throw new IllegalArgumentException(field + " is required");
        if (value.getAmount().compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException(field + " cannot be negative");
    }
    public static void appointmentSlot(LocalDateTime start, int durationMinutes, int openingHour, int closingHour) {
        if (start == null) throw new IllegalArgumentException("Appointment time is required");
        if (durationMinutes <= 0) throw new IllegalArgumentException("Appointment duration must be positive");
        if (start.isBefore(LocalDateTime.now())) throw new IllegalArgumentException("Appointment cannot be in the past");
        LocalDateTime opening = start.toLocalDate().atTime(openingHour, 0);
        LocalDateTime closing = start.toLocalDate().atTime(closingHour, 0);
        if (start.isBefore(opening) || start.plusMinutes(durationMinutes).isAfter(closing))
            throw new IllegalArgumentException("Appointment must be within working hours (09:00-17:00)");
    }
    private static String normalizeText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        if (value.length() > maxLength) throw new IllegalArgumentException(field + " cannot exceed " + maxLength + " characters");
        if (value.chars().anyMatch(Character::isISOControl)) throw new IllegalArgumentException(field + " contains an invalid control character");
        return value.trim().replaceAll("\\s+", " ");
    }
    private static void requireMatch(String value, Pattern pattern, String message) {
        if (!pattern.matcher(value).matches()) throw new IllegalArgumentException(message);
    }
}
