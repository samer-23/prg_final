package hospital.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Consultation {

    private final String consultationId;
    private final String appointmentId;
    private final LocalDateTime consultationDate;
    private String symptoms;
    private String diagnosis;
    private String notes;
    private VitalSigns vitalSigns;
    private final List<String> requestedTests = new ArrayList<>();
    private final List<Prescription> prescriptions = new ArrayList<>();
    private boolean completed;

    public Consultation(String consultationId, String appointmentId, LocalDateTime consultationDate) {
        if (consultationId == null || consultationId.isBlank()) {
            throw new IllegalArgumentException("Consultation ID is required");
        }

        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("Appointment ID is required");
        }

        if (consultationDate == null) {
            throw new IllegalArgumentException("Consultation date is required");
        }

        this.consultationId = consultationId;
        this.appointmentId = appointmentId;
        this.consultationDate = consultationDate;
        this.notes = "";
    }

    public String getConsultationId() {
        return consultationId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getConsultationDate() {
        return consultationDate;
    }

    public VitalSigns getVitalSigns() {
        return vitalSigns;
    }

    public boolean isCompleted() {
        return completed;
    }

    public List<String> getRequestedTests() {
        return new ArrayList<>(requestedTests);
    }

    public List<Prescription> getPrescriptions() {
        return new ArrayList<>(prescriptions);
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = requireText(symptoms, "Symptoms");
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = requireText(diagnosis, "Diagnosis");
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }

    public void setVitalSigns(VitalSigns vitalSigns) {
        if (vitalSigns == null) {
            throw new IllegalArgumentException("Vital signs are required");
        }

        this.vitalSigns = vitalSigns;
    }

    public void addRequestedTest(String testName) {
        requestedTests.add(requireText(testName, "Test name"));
    }

    public void addPrescription(Prescription prescription) {
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription is required");
        }

        prescriptions.add(prescription);
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }

        return value.trim();
    }
}