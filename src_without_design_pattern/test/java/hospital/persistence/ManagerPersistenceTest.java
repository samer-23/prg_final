package hospital.persistence;

import hospital.department.Department;
import hospital.enums.AppointmentStatus;
import hospital.manager.AppointmentManager;
import hospital.manager.BillingManager;
import hospital.manager.ConsultationManager;
import hospital.manager.DoctorManager;
import hospital.manager.PatientManager;
import hospital.manager.PharmacyManager;
import hospital.manager.QueueManager;
import hospital.model.CashPayment;
import hospital.model.Money;
import hospital.model.Prescription;
import hospital.model.VitalSigns;
import hospital.model.StoredPaymentMethod;
import hospital.patient.Patient;
import hospital.users.Doctor;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Checks that manager-owned data survives closing and reopening the managers. */
public final class ManagerPersistenceTest {
    private ManagerPersistenceTest() { }

    public static void main(String[] args) throws Exception {
        var directory = Files.createTempDirectory("hospital-manager-data-");
        FileHandler files = new FileHandler(directory);

        PatientManager patients = new PatientManager(files);
        Patient patient = new Patient("P-1", "Ali", "0100", "Alexandria",
                LocalDate.of(2000, 1, 1), "0111");
        patients.registerPatient(patient);

        AppointmentManager placeholder = new AppointmentManager(30);
        DoctorManager doctors = new DoctorManager(placeholder, files);
        Department department = new Department("DEP-1", "General");
        doctors.addDepartment(department);
        Doctor doctor = new Doctor("U-1", "doctor1", "hash", "D-1", "Doctor",
                "General", 250, department);
        doctors.addDoctor(doctor);

        AppointmentManager appointments = new AppointmentManager(30, files, patients, doctors);
        patients.connectAppointmentManager(appointments);
        doctors.connectAppointmentManager(appointments);
        LocalDateTime slot = LocalDate.now().plusDays(2).atTime(10, 0);
        appointments.bookAppointment(patient, doctor, slot);
        String appointmentId = appointments.getPatientAppointments("P-1").get(0).getAppointmentID();

        QueueManager queue = new QueueManager(appointments, files);
        queue.checkInPatient(appointmentId);
        ConsultationManager consultations = new ConsultationManager(appointments, files);
        consultations.recordVitals(appointmentId, new VitalSigns("120/80", 70, 36.7, 98));
        consultations.recordDiagnosis(appointmentId, "Cough", "Cold", "Rest");
        var consultation = consultations.openMedicalFile("P-1").get(0);
        consultations.createPrescription(consultation.getConsultationId(), "MED-1", "1 tablet",
                "Twice daily", 5, "After meals", 10);
        Prescription prescription = consultation.getPrescriptions().get(0);

        PharmacyManager pharmacy = new PharmacyManager(files);
        pharmacy.addMedication(new hospital.model.Medication("MED-1", "Medicine", "General", 20,
                3, new Money(new BigDecimal("5.00"))));
        pharmacy.addPrescription(prescription);
        check(pharmacy.dispenseMedication(prescription.getPrescriptionID(), 4), "Dispense stock");

        BillingManager billing = new BillingManager(appointments, files);
        var invoice = billing.generateInvoice(appointmentId);
        billing.recordPayment(invoice.getInvoiceID(), new Money(new BigDecimal("50.00")), new CashPayment());
        billing.recordPayment(invoice.getInvoiceID(), new Money(new BigDecimal("25.00")), amount -> true);

        PatientManager loadedPatients = new PatientManager(new FileHandler(directory));
        AppointmentManager loadedPlaceholder = new AppointmentManager(30);
        DoctorManager loadedDoctors = new DoctorManager(loadedPlaceholder, new FileHandler(directory));
        AppointmentManager loadedAppointments = new AppointmentManager(30, new FileHandler(directory),
                loadedPatients, loadedDoctors);
        loadedPatients.connectAppointmentManager(loadedAppointments);
        loadedDoctors.connectAppointmentManager(loadedAppointments);
        check(loadedAppointments.getAppointment(appointmentId).getState() == AppointmentStatus.CHECKED_IN,
                "Appointment state restored");
        QueueManager loadedQueue = new QueueManager(loadedAppointments, new FileHandler(directory));
        check(loadedQueue.countWaitingPatients() == 1, "Queue restored");
        ConsultationManager loadedConsultations = new ConsultationManager(loadedAppointments,
                new FileHandler(directory));
        check(loadedConsultations.openMedicalFile("P-1").get(0).getPrescriptions().get(0)
                .getDispensedQuantity() == 4, "Consultation and prescription restored");
        PharmacyManager loadedPharmacy = new PharmacyManager(new FileHandler(directory));
        check(loadedPharmacy.getStockQuantity("MED-1") == 16, "Inventory restored");
        BillingManager loadedBilling = new BillingManager(loadedAppointments, new FileHandler(directory));
        check(loadedBilling.getPaymentHistory(invoice.getInvoiceID()).size() == 2,
                "Invoice payment restored");
        check(loadedBilling.getPaymentHistory(invoice.getInvoiceID()).get(1).getMethod()
                instanceof StoredPaymentMethod, "Custom payment method label restored");

        System.out.println("Manager persistence checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
