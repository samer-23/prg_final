package hospital.model;

public final class DashboardSummary {
    private final int totalPatients;
    private final int todaysAppointments;
    private final int waitingPatients;
    private final Money revenueToday;
    private final int completedConsultations;
    private final int cancellations;
    private final int lowStockMedicationCount;

    public DashboardSummary(
            int totalPatients,
            int todaysAppointments,
            int waitingPatients,
            Money revenueToday,
            int completedConsultations,
            int cancellations,
            int lowStockMedicationCount) {
        if (totalPatients < 0 || todaysAppointments < 0 || waitingPatients < 0
                || completedConsultations < 0 || cancellations < 0
                || lowStockMedicationCount < 0) {
            throw new IllegalArgumentException("Dashboard counts cannot be negative");
        }
        if (revenueToday == null) {
            throw new IllegalArgumentException("Revenue is required");
        }

        this.totalPatients = totalPatients;
        this.todaysAppointments = todaysAppointments;
        this.waitingPatients = waitingPatients;
        this.revenueToday = revenueToday;
        this.completedConsultations = completedConsultations;
        this.cancellations = cancellations;
        this.lowStockMedicationCount = lowStockMedicationCount;
    }

    public int getTotalPatients() {
        return totalPatients;
    }
    public int getTodaysAppointments() { 
        return todaysAppointments; 
    }
    public int getWaitingPatients() { 
        return waitingPatients; 
    }
    public Money getRevenueToday() { 
        return revenueToday; 
    }
    public int getCompletedConsultations() { 
        return completedConsultations; 
    }
    public int getCancellations() { 
        return cancellations; 
    }
    public int getLowStockMedicationCount() { 
        return lowStockMedicationCount; 
    }
}
