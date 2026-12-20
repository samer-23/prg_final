package hospital.manager;

import hospital.model.DashboardSummary;
import hospital.model.Medication;
import hospital.model.Money;

import java.time.LocalDate;
import java.util.List;

public class ReportManager {
    private final PatientManager patientManager;
    private final AppointmentManager appointmentManager;
    private final QueueManager queueManager;
    private final ConsultationManager consultationManager;
    private final BillingManager billingManager;
    private final PharmacyManager pharmacyManager;

    public ReportManager(
            PatientManager patientManager,
            AppointmentManager appointmentManager,
            QueueManager queueManager,
            ConsultationManager consultationManager,
            BillingManager billingManager,
            PharmacyManager pharmacyManager) {
        if (patientManager == null || appointmentManager == null
                || queueManager == null || consultationManager == null
                || billingManager == null || pharmacyManager == null) {
            throw new IllegalArgumentException("Report dependencies are required");
        }
        this.patientManager = patientManager;
        this.appointmentManager = appointmentManager;
        this.queueManager = queueManager;
        this.consultationManager = consultationManager;
        this.billingManager = billingManager;
        this.pharmacyManager = pharmacyManager;
    }

    public DashboardSummary getDashboardSummary() {
        LocalDate today = LocalDate.now();
        return new DashboardSummary(
                patientManager.countActivePatients(),
                appointmentManager.countAppointmentsFor(today),
                queueManager.countWaitingPatients(),
                billingManager.getRevenueFor(today),
                consultationManager.countCompletedConsultationsFor(today),
                appointmentManager.countCancelledAppointmentsFor(today),
                pharmacyManager.countLowStockMedications()
        );
    }

    public Money getRevenueReport(LocalDate dateFrom, LocalDate dateTo) {
        return billingManager.getRevenueBetween(dateFrom, dateTo);
    }

    public List<Medication> getLowStockReport() {
        return pharmacyManager.getLowStockMedications();
    }
}
