package hospital.manager;

import hospital.appointment.Appointment;
import hospital.department.Department;
import hospital.enums.AppointmentStatus;
import hospital.model.Money;
import hospital.patient.Patient;
import hospital.users.Doctor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Standalone boundary checks for patient, appointment, and billing managers. */
public final class CoreManagersTest {
    private CoreManagersTest() { }

    public static void main(String[] args) {
        AppointmentManager appointments = new AppointmentManager(30);
        Patient patient = patient("P-1");
        Doctor doctor = doctor("D-1", 100.0);
        LocalDate day = LocalDate.now().plusDays(2);
        LocalDateTime slot = day.atTime(10, 0);

        appointments.bookAppointment(patient, doctor, slot);
        Appointment booked = appointments.getDoctorAppointments("D-1").get(0);
        check(booked.getState() == AppointmentStatus.BOOKED, "New booking state");
        expect(IllegalStateException.class,
                () -> appointments.bookAppointment(patient, doctor, slot.plusMinutes(15)));
        expect(IllegalArgumentException.class,
                () -> appointments.bookAppointment(patient, doctor, day.atTime(8, 30)));
        expect(IllegalArgumentException.class,
                () -> appointments.bookAppointment(patient("P-2"), doctor, null));

        appointments.updateStatus(booked.getAppointmentID(), AppointmentStatus.CHECKED_IN);
        appointments.updateStatus(booked.getAppointmentID(), AppointmentStatus.IN_PROGRESS);
        appointments.updateStatus(booked.getAppointmentID(), AppointmentStatus.COMPLETED);
        expect(IllegalStateException.class,
                () -> appointments.cancelAppointment(booked.getAppointmentID()));

        BillingManager billing = new BillingManager(appointments);
        var invoice = billing.generateInvoice(booked.getAppointmentID());
        billing.recordPayment(invoice.getInvoiceID(),
                new Money(new BigDecimal("40.00")), amount -> true);
        check(billing.getBalance(invoice.getInvoiceID()).getAmount()
                .compareTo(new BigDecimal("60.00")) == 0,
                "Partial payment balance");
        billing.recordPayment(invoice.getInvoiceID(),
                new Money(new BigDecimal("60.00")), amount -> true);
        check(billing.getBalance(invoice.getInvoiceID()).getAmount().signum() == 0,
                "Full payment balance");
        check(billing.getPaymentHistory(invoice.getInvoiceID()).size() == 2,
                "Payment history count");
        expect(IllegalArgumentException.class,
                () -> billing.recordPayment(invoice.getInvoiceID(),
                        new Money(new BigDecimal("1.00")), amount -> true));
        expect(IllegalArgumentException.class,
                () -> billing.recordPayment(invoice.getInvoiceID(),
                        Money.zero(), amount -> true));
        expect(IllegalArgumentException.class,
                () -> billing.getBalance("missing"));

        PatientManager patients = new PatientManager(appointments);
        patients.registerPatient(patient);
        expect(IllegalArgumentException.class, () -> patients.registerPatient(patient));
        check(patients.countActivePatients() == 1, "Active patient count");
        patients.deactivatePatient("P-1");
        check(patients.countActivePatients() == 0, "Deactivated patient count");

        System.out.println("Core manager edge-case checks passed.");
    }

    private static Patient patient(String id) {
        return new Patient(id, "Patient", "555-0001", "Address",
                LocalDate.of(1990, 1, 1), "555-0002");
    }

    private static Doctor doctor(String id, double fee) {
        return new Doctor("U-" + id, "doctor" + id, "hash", id,
                "Doctor", "General", fee,
                new Department("DEP-" + id, "General"));
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (type.isInstance(thrown)) return;
            throw new AssertionError("Expected " + type.getSimpleName(), thrown);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
