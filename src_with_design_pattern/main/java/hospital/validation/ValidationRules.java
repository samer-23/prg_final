package hospital.validation;

import hospital.model.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/** Shared validation pipelines used by domain objects and managers. */
public final class ValidationRules {
    private static final Pattern PERSON_NAME = Pattern.compile(
            "[\\p{L}\\p{M}]+(?:[ .,\\u0027-]+[\\p{L}\\p{M}]+)*");
    private static final Pattern DEPARTMENT_NAME = Pattern.compile(
            "[\\p{L}\\p{M}\\d]+(?:[ .,&\\u0027-]+[\\p{L}\\p{M}\\d]+)*");
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_-]{0,39}");
    private static final Pattern PHONE = Pattern.compile("[+0-9() .-]+");

    private ValidationRules() { }

    public static String personName(String value, String field) {
        String normalized = normalizeText(value, field, 100);
        new ValidationChain<String>()
                .addRule(name -> requireMatch(name, PERSON_NAME,
                        field + " can contain letters, spaces, commas, apostrophes, periods, or hyphens only"))
                .validate(normalized);
        return normalized;
    }

    public static String departmentName(String value) {
        String normalized = normalizeText(value, "Department name", 100);
        new ValidationChain<String>()
                .addRule(name -> requireMatch(name, DEPARTMENT_NAME,
                        "Department name can contain letters, numbers, spaces, ampersands, commas, apostrophes, periods, or hyphens only"))
                .validate(normalized);
        return normalized;
    }

    public static String identifier(String value, String field) {
        String normalized = normalizeText(value, field, 40);
        new ValidationChain<String>()
                .addRule(id -> requireMatch(id, IDENTIFIER,
                        field + " must start with a letter or number and contain only letters, numbers, hyphens, or underscores"))
                .validate(normalized);
        return normalized;
    }

    public static String requiredText(String value, String field, int maxLength) {
        return normalizeText(value, field, maxLength);
    }

    public static String phone(String value, String field) {
        String normalized = normalizeText(value, field, 25);
        new ValidationChain<String>()
                .addRule(number -> requireMatch(number, PHONE,
                        field + " can contain digits, spaces, +, parentheses, periods, or hyphens only"))
                .addRule(number -> {
                    long digits = number.chars().filter(Character::isDigit).count();
                    if (digits < 4 || digits > 15)
                        throw new IllegalArgumentException(field + " must contain between 4 and 15 digits");
                })
                .validate(normalized);
        return normalized;
    }

    /** Emergency contact can be either a phone number or a contact person's name. */
    public static String emergencyContact(String value) {
        try {
            return phone(value, "Emergency contact");
        } catch (IllegalArgumentException notPhoneNumber) {
            return personName(value, "Emergency contact");
        }
    }

    public static LocalDate dateOfBirth(LocalDate value) {
        new ValidationChain<LocalDate>()
                .addRule(date -> {
                    if (date == null) throw new IllegalArgumentException("Date of birth is required");
                })
                .addRule(date -> {
                    if (date.isAfter(LocalDate.now()))
                        throw new IllegalArgumentException("Date of birth cannot be in the future");
                })
                .validate(value);
        return value;
    }

    public static void nonNegative(int value, String field) {
        new ValidationChain<Integer>().addRule(number -> {
            if (number < 0) throw new IllegalArgumentException(field + " cannot be negative");
        }).validate(value);
    }

    public static void positive(int value, String field) {
        new ValidationChain<Integer>().addRule(number -> {
            if (number <= 0) throw new IllegalArgumentException(field + " must be positive");
        }).validate(value);
    }

    public static void nonNegative(double value, String field) {
        new ValidationChain<Double>().addRule(number -> {
            if (!Double.isFinite(number) || number < 0)
                throw new IllegalArgumentException(field + " must be a non-negative finite number");
        }).validate(value);
    }

    public static void nonNegative(Money value, String field) {
        new ValidationChain<Money>()
                .addRule(amount -> {
                    if (amount == null) throw new IllegalArgumentException(field + " is required");
                })
                .addRule(amount -> {
                    if (amount.getAmount().compareTo(BigDecimal.ZERO) < 0)
                        throw new IllegalArgumentException(field + " cannot be negative");
                })
                .validate(value);
    }

    public static void appointmentSlot(LocalDateTime start, int durationMinutes,
                                       int openingHour, int closingHour) {
        Slot slot = new Slot(start, durationMinutes, openingHour, closingHour);
        new ValidationChain<Slot>()
                .addRule(value -> {
                    if (value.start == null) throw new IllegalArgumentException("Appointment time is required");
                })
                .addRule(value -> {
                    if (value.duration <= 0) throw new IllegalArgumentException("Appointment duration must be positive");
                })
                .addRule(value -> {
                    if (value.start.isBefore(LocalDateTime.now()))
                        throw new IllegalArgumentException("Appointment cannot be in the past");
                })
                .addRule(value -> {
                    LocalDateTime opening = value.start.toLocalDate().atTime(value.opening, 0);
                    LocalDateTime closing = value.start.toLocalDate().atTime(value.closing, 0);
                    if (value.start.isBefore(opening)
                            || value.start.plusMinutes(value.duration).isAfter(closing))
                        throw new IllegalArgumentException("Appointment must be within working hours (09:00-17:00)");
                })
                .validate(slot);
    }

    private static String normalizeText(String value, String field, int maxLength) {
        new ValidationChain<String>()
                .addRule(text -> {
                    if (text == null || text.isBlank()) throw new IllegalArgumentException(field + " is required");
                })
                .addRule(text -> {
                    if (text.length() > maxLength)
                        throw new IllegalArgumentException(field + " cannot exceed " + maxLength + " characters");
                })
                .addRule(text -> {
                    if (text.chars().anyMatch(Character::isISOControl))
                        throw new IllegalArgumentException(field + " contains an invalid control character");
                })
                .validate(value);
        return value.trim().replaceAll("\\s+", " ");
    }

    private static void requireMatch(String value, Pattern pattern, String message) {
        if (!pattern.matcher(value).matches()) throw new IllegalArgumentException(message);
    }

    private static final class Slot {
        private final LocalDateTime start;
        private final int duration;
        private final int opening;
        private final int closing;
        private Slot(LocalDateTime start, int duration, int opening, int closing) {
            this.start = start; this.duration = duration; this.opening = opening; this.closing = closing;
        }
    }
}
