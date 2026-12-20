package hospital;

import hospital.users.User;
import hospital.patient.Patient;
import hospital.manager.PatientManager;
import hospital.manager.DoctorManager;
import hospital.manager.AppointmentManager;
import hospital.manager.QueueManager;
import hospital.manager.ConsultationManager;
import hospital.manager.PharmacyManager;
import hospital.manager.BillingManager;
import hospital.manager.ReportManager;
import hospital.model.Money;
import hospital.model.PaymentMethod;
import hospital.model.DashboardSummary;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Hospital {
    private final PatientManager patientManager;
    private final DoctorManager doctorManager;
    private final AppointmentManager appointmentManager;
    private final QueueManager queueManager;
    private final ConsultationManager consultationManager;
    private final PharmacyManager pharmacyManager;
    private final BillingManager billingManager;
    private final ReportManager reportManager;

    public Hospital(
            PatientManager patientManager,
            DoctorManager doctorManager,
            AppointmentManager appointmentManager,
            QueueManager queueManager,
            ConsultationManager consultationManager,
            PharmacyManager pharmacyManager,
            BillingManager billingManager,
            ReportManager reportManager) {
        this.patientManager = Objects.requireNonNull(patientManager, "patientManager is required");
        this.doctorManager = Objects.requireNonNull(doctorManager, "doctorManager is required");
        this.appointmentManager = Objects.requireNonNull(appointmentManager, "appointmentManager is required");
        this.queueManager = Objects.requireNonNull(queueManager, "queueManager is required");
        this.consultationManager = Objects.requireNonNull(consultationManager, "consultationManager is required");
        this.pharmacyManager = Objects.requireNonNull(pharmacyManager, "pharmacyManager is required");
        this.billingManager = Objects.requireNonNull(billingManager, "billingManager is required");
        this.reportManager = Objects.requireNonNull(reportManager, "reportManager is required");
    }

    public void registerPatient(User user, Patient patient) {
        requireAccess(user, "registerPatient");
        patientManager.registerPatient(patient);
    }

    public List<Patient> searchPatients(User user, String criteria) {
        requireAccess(user, "searchPatient");
        return patientManager.searchPatients(criteria);
    }

    public void bookAppointment(
            User user, String patientId, String doctorId, LocalDateTime dateTime) {
        requireAccess(user, "bookAppointment");
        Patient patient = patientManager.findPatient(patientId);
        hospital.users.Doctor doctor = doctorManager.findDoctor(doctorId);
        appointmentManager.bookAppointment(patient, doctor, dateTime);
    }

    public void checkInPatient(User user, String appointmentId) {
        requireAccess(user, "checkInPatient");
        queueManager.checkInPatient(appointmentId);
    }

    public void recordDiagnosis(
            User user, String appointmentId, String diagnosis) {
        requireAccess(user, "recordDiagnosis");
        consultationManager.recordDiagnosis(
                appointmentId, "Not provided", diagnosis, "");
    }

    public boolean dispenseMedication(User user, String prescriptionId) {
        requireAccess(user, "dispenseMedication");
        return pharmacyManager.dispenseMedication(prescriptionId);
    }

    public void processPayment(
            User user, String invoiceId, Money amount, PaymentMethod method) {
        requireAccess(user, "recordPayment");
        billingManager.recordPayment(invoiceId, amount, method);
    }

    public DashboardSummary getDashboardSummary(User user) {
        requireAccess(user, "viewReports");
        return reportManager.getDashboardSummary();
    }

    public PatientManager getPatientManager() { 
        return patientManager; 
    }
    public DoctorManager getDoctorManager() { 
        return doctorManager; 
    }
    public AppointmentManager getAppointmentManager() { 
        return appointmentManager;
    }
    public QueueManager getQueueManager() { 
        return queueManager; 
    }
    public ConsultationManager getConsultationManager() { 
        return consultationManager; 
    }
    public PharmacyManager getPharmacyManager() { 
        return pharmacyManager; 
    }
    public BillingManager getBillingManager() { 
        return billingManager; 
    }
    public ReportManager getReportManager() { 
        return reportManager; 
    }

    private void requireAccess(User user, String action) {
        if (user == null || !user.hasAccess(action)) {
            throw new SecurityException(
                    "User is not authorized to perform: " + action);
        }
    }
}
