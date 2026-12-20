package hospital.appointment;

import hospital.department.Department;
import hospital.enums.AppointmentStatus;
import hospital.patient.Patient;
import hospital.users.Doctor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Standalone transition test; run with java -ea hospital.appointment.AppointmentStateTest. */
public final class AppointmentStateTest {
    private AppointmentStateTest() { }

    public static void main(String[] args) {
        AppointmentStatus[] statuses = AppointmentStatus.values();
        for (AppointmentStatus current : statuses) {
            for (AppointmentStatus target : statuses) {
                checkTransition(current, target);
            }
        }
        System.out.println("Appointment state transition checks passed.");
    }

    private static void checkTransition(
            AppointmentStatus current, AppointmentStatus target) {
        Appointment appointment = appointmentInState(current);
        boolean shouldBeAllowed = isAllowed(current, target);

        try {
            appointment.transitionTo(target);
            if (!shouldBeAllowed) {
                throw new AssertionError(
                        "Expected invalid transition: " + current + " -> " + target);
            }
            if (appointment.getState() != target) {
                throw new AssertionError(
                        "State did not change to " + target + " from " + current);
            }
        } catch (IllegalStateException exception) {
            if (shouldBeAllowed) {
                throw new AssertionError(
                        "Expected valid transition: " + current + " -> " + target,
                        exception);
            }
            if (appointment.getState() != current) {
                throw new AssertionError(
                        "Invalid transition changed appointment state");
            }
        }
    }

    private static boolean isAllowed(
            AppointmentStatus current, AppointmentStatus target) {
        switch (current) {
            case BOOKED:
                return target == AppointmentStatus.CHECKED_IN
                        || target == AppointmentStatus.CANCELLED
                        || target == AppointmentStatus.NO_SHOW;
            case CHECKED_IN:
                return target == AppointmentStatus.IN_PROGRESS
                        || target == AppointmentStatus.NO_SHOW;
            case IN_PROGRESS:
                return target == AppointmentStatus.COMPLETED;
            default:
                return false;
        }
    }

    private static Appointment appointmentInState(AppointmentStatus status) {
        Patient patient = new Patient(
                "P-1", "Test Patient", "555-0100", "Test Address",
                LocalDate.of(1990, 1, 1), "555-0101");
        Department department = new Department("D-1", "General");
        Doctor doctor = new Doctor(
                "U-1", "doctor", "hash", "DOC-1", "Test Doctor",
                "General", 100.0, department);
        return new Appointment(patient, doctor, "A-1",
                LocalDateTime.of(2030, 1, 1, 10, 0), 30, status);
    }
}
