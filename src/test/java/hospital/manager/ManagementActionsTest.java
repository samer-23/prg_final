package hospital.manager;

import hospital.department.Department;
import hospital.model.Medication;
import hospital.model.Money;
import hospital.model.Prescription;
import hospital.patient.Patient;
import hospital.users.Doctor;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Covers name validation and activate/delete management actions. */
public final class ManagementActionsTest {
    private ManagementActionsTest() { }

    public static void main(String[] args) {
        expect(IllegalArgumentException.class, () -> new Patient("P-X", "Ali7", "0100", "Alex",
                LocalDate.of(2000, 1, 1), "0111"));
        Patient arabicName = new Patient("P-1", "أحمد علي", "0100", "Alex",
                LocalDate.of(2000, 1, 1), "0111");

        PatientManager patients = new PatientManager();
        patients.registerPatient(arabicName);
        patients.deactivatePatient("P-1");
        patients.activatePatient("P-1");
        check(patients.findPatient("P-1").isActive(), "Patient can be reactivated");

        AppointmentManager appointments = new AppointmentManager(30);
        DoctorManager doctors = new DoctorManager(appointments);
        Department used = new Department("DEP-1", "General Medicine");
        Department unused = new Department("DEP-2", "Cardiology");
        doctors.addDepartment(used);
        doctors.addDepartment(unused);
        Doctor doctor = new Doctor("U-1", "doctor1", "hash", "D-1", "Dr. Ali",
                "Cardiology", 100, used);
        doctors.addDoctor(doctor);
        doctors.deactivateDoctor("D-1");
        check(!doctor.isActive(), "Doctor can be deactivated");
        doctors.activateDoctor("D-1");
        check(doctor.isActive(), "Doctor can be reactivated");
        expect(IllegalStateException.class, () -> doctors.deleteDepartment("DEP-1"));
        doctors.deleteDepartment("DEP-2");
        check(doctors.getAllDepartments().size() == 1, "Unused department can be deleted");

        PharmacyManager pharmacy = new PharmacyManager();
        pharmacy.addMedication(new Medication("MED-1", "Tablet", "General", 4, 1,
                new Money(new BigDecimal("2.00"))));
        pharmacy.addPrescription(new Prescription("RX-1", "MED-1", "1 tablet", "daily", 1, "", 1));
        expect(IllegalStateException.class, () -> pharmacy.removeMedication("MED-1"));
        pharmacy.addMedication(new Medication("MED-2", "Unused", "General", 2, 1,
                new Money(new BigDecimal("1.00"))));
        pharmacy.removeMedication("MED-2");
        expect(IllegalArgumentException.class, () -> pharmacy.getStockQuantity("MED-2"));

        System.out.println("Management action and name validation checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); }
        catch (Throwable thrown) {
            if (type.isInstance(thrown)) return;
            throw new AssertionError("Expected " + type.getSimpleName(), thrown);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
