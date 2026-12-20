package hospital.validation;

/** Compatibility facade for the shared name-validation chain. */
public final class NameValidator {
    private NameValidator() { }

    public static String requireValid(String value, String fieldName) {
        return ValidationRules.personName(value, fieldName);
    }

    public static String requireDepartmentName(String value) {
        return ValidationRules.departmentName(value);
    }
}
