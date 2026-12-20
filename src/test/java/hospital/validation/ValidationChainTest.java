package hospital.validation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public final class ValidationChainTest {
    public static void main(String[] args) {
        shouldRunRulesInOrderAndStopAtFirstFailure();
        shouldAcceptValidNamesAndIdentifiers();
        shouldRejectInvalidPhonesAndFutureBirthDates();
        shouldAcceptValidAppointmentSlotAndRejectOutsideHours();
        System.out.println("ValidationChainTest passed");
    }

    private static void shouldRunRulesInOrderAndStopAtFirstFailure() {
        AtomicInteger calls = new AtomicInteger();
        ValidationChain<String> chain = new ValidationChain<String>()
                .addRule(value -> calls.incrementAndGet())
                .addRule(value -> { throw new IllegalArgumentException("stop"); })
                .addRule(value -> calls.incrementAndGet());
        expect(IllegalArgumentException.class, () -> chain.validate("x"));
        if (calls.get() != 1) throw new AssertionError("Chain did not stop after the failing rule");
    }

    private static void shouldAcceptValidNamesAndIdentifiers() {
        equal("Ali, Hassan", ValidationRules.personName(" Ali,  Hassan ", "Name"));
        equal("P-123_4", ValidationRules.identifier("P-123_4", "ID"));
        equal("Cardiology & Surgery", ValidationRules.departmentName("Cardiology & Surgery"));
    }

    private static void shouldRejectInvalidPhonesAndFutureBirthDates() {
        expect(IllegalArgumentException.class, () -> ValidationRules.phone("555-12x", "Phone"));
        expect(IllegalArgumentException.class, () -> ValidationRules.phone("12", "Phone"));
        expect(IllegalArgumentException.class, () -> ValidationRules.dateOfBirth(LocalDate.now().plusDays(1)));
        expect(IllegalArgumentException.class, () -> ValidationRules.personName("Ali7", "Name"));
    }

    private static void shouldAcceptValidAppointmentSlotAndRejectOutsideHours() {
        LocalDateTime tomorrow = LocalDate.now().plusDays(1).atTime(10, 0);
        ValidationRules.appointmentSlot(tomorrow, 30, 9, 17);
        expect(IllegalArgumentException.class,
                () -> ValidationRules.appointmentSlot(tomorrow.withHour(8), 30, 9, 17));
        expect(IllegalArgumentException.class,
                () -> ValidationRules.appointmentSlot(tomorrow.withHour(16).withMinute(45), 30, 9, 17));
        expect(IllegalArgumentException.class,
                () -> ValidationRules.appointmentSlot(tomorrow, 0, 9, 17));
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("Expected " + expected + " but got " + actual);
    }

    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); }
        catch (Throwable error) {
            if (type.isInstance(error)) return;
            throw new AssertionError("Expected " + type.getSimpleName() + " but got " + error, error);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
