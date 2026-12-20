package hospital.persistence;

import hospital.department.Department;
import hospital.manager.AppointmentManager;
import hospital.manager.DoctorManager;
import hospital.manager.PatientManager;
import hospital.patient.Patient;
import hospital.users.Doctor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public final class FileHandlerTest {
    private FileHandlerTest() { }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("hospital-store-test");
        try {
            FileHandler storage = new FileHandler(directory);
            PatientManager patients = new PatientManager(storage);
            Patient patient = new Patient("P-1", "Ali, Hassan", "555-1",
                    "Main, Street", LocalDate.of(1990, 1, 1), "555-2");
            patients.registerPatient(patient);
            patients.deactivatePatient("P-1");

            PatientManager restoredPatients = new PatientManager(storage);
            check(restoredPatients.findPatient("P-1").getName().equals("Ali, Hassan"),
                    "Patient CSV escaping/round trip");
            check(!restoredPatients.findPatient("P-1").isActive(),
                    "Patient active flag round trip");

            AppointmentManager appointments = new AppointmentManager(30);
            DoctorManager doctors = new DoctorManager(appointments, storage);
            doctors.addDepartment(new Department("DEP-1", "Heart, Care"));
            doctors.addDoctor(new Doctor("U-1", "doc", "hash", "D-1",
                    "Doctor", "Cardiology", 125.0,
                    new Department("DEP-1", "Heart, Care")));

            DoctorManager restoredDoctors = new DoctorManager(appointments, storage);
            check(restoredDoctors.findDoctor("D-1").getDepartment().getName()
                    .equals("Heart, Care"), "Doctor/department round trip");

            System.out.println("FileHandler persistence checks passed.");
        } finally {
            try (var paths = Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder())
                        .forEach(path -> {
                            try { Files.deleteIfExists(path); }
                            catch (java.io.IOException exception) {
                                throw new java.io.UncheckedIOException(exception);
                            }
                        });
            }
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
