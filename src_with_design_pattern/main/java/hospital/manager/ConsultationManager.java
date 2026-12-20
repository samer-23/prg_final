package hospital.manager;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;
import hospital.model.Consultation;
import hospital.model.Prescription;
import hospital.model.VitalSigns;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import hospital.persistence.FileHandler;

public class ConsultationManager {
    private final AppointmentManager appointmentManager;
    private final Map<String, Consultation> consultationsByAppointment =
            new HashMap<>();
    private int nextConsultationId = 1;
    private int nextPrescriptionId = 1;
    private final Set<String> completedAppointmentIds = new HashSet<>();
    private final Map<LocalDate, Integer> completedCountsByDate = new HashMap<>();
    private final Map<String, LocalDate> completionDatesByAppointment = new HashMap<>();
    private final FileHandler fileHandler;

    public ConsultationManager(AppointmentManager appointmentManager) {
        this(appointmentManager, null);
    }

    public ConsultationManager(AppointmentManager appointmentManager, FileHandler fileHandler) {
        if (appointmentManager == null) {
            throw new IllegalArgumentException(
                    "AppointmentManager is required");
        }
        this.appointmentManager = appointmentManager;
        this.fileHandler = fileHandler;
        if (fileHandler != null) loadSavedConsultations();
    }

    public List<Consultation> openMedicalFile(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("Patient ID is required");
        }

        List<Consultation> result = new ArrayList<>();

        for (Appointment appointment :
                appointmentManager.getPatientAppointments(patientId)) {
            Consultation consultation =
                    consultationsByAppointment.get(
                            appointment.getAppointmentID());

            if (consultation != null) {
                result.add(consultation);
            }
        }

        return result;
    }

    public void recordVitals(String appointmentId, VitalSigns vitals) {
        getOrCreateConsultation(appointmentId).setVitalSigns(vitals);
        persist();
    }

    public void recordDiagnosis(
            String appointmentId,
            String symptoms,
            String diagnosis,
            String notes) {
        Consultation consultation = getOrCreateConsultation(appointmentId);
        consultation.setSymptoms(symptoms);
        consultation.setDiagnosis(diagnosis);
        consultation.setNotes(notes);
        persist();
    }

    public void requestTest(String appointmentId, String testName) {
        getOrCreateConsultation(appointmentId).addRequestedTest(testName);
        persist();
    }

    public void createPrescription(
            String consultationId,
            String medicationId,
            String dosage,
            String frequency,
            int durationDays,
            String instructions,
            int prescribedQuantity) {
        Consultation consultation = findConsultation(consultationId);

        Prescription prescription = new Prescription(
                "RX-" + nextPrescriptionId++,
                medicationId,
                dosage,
                frequency,
                durationDays,
                instructions,
                prescribedQuantity
        );

        consultation.addPrescription(prescription);
        persist();
    }

    public void completeConsultation(String appointmentId) {
        if (completedAppointmentIds.contains(appointmentId)) return;
        Consultation consultation = getOrCreateConsultation(appointmentId);

        if (consultation.getDiagnosis() == null
                || consultation.getDiagnosis().isBlank()) {
            throw new IllegalStateException(
                    "Record a diagnosis before completing the consultation");
        }

        Appointment appointment =
                appointmentManager.getAppointment(appointmentId);
        appointment.transitionTo(AppointmentStatus.COMPLETED);
        appointmentManager.persist();
        consultation.setCompleted(true);
        completedAppointmentIds.add(appointmentId);
        LocalDate completionDate = LocalDate.now();
        completionDatesByAppointment.put(appointmentId, completionDate);
        completedCountsByDate.merge(completionDate, 1, Integer::sum);
        persist();
    }

    public int countCompletedConsultationsFor(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Date is required");
        return completedCountsByDate.getOrDefault(date, 0);
    }

    private Consultation getOrCreateConsultation(String appointmentId) {
        appointmentManager.getAppointment(appointmentId);

        return consultationsByAppointment.computeIfAbsent(
                appointmentId,
                id -> new Consultation(
                        "CON-" + nextConsultationId++,
                        appointmentId,
                        LocalDateTime.now()
                )
        );
    }

    private Consultation findConsultation(String consultationId) {
        for (Consultation consultation :
                consultationsByAppointment.values()) {
            if (consultation.getConsultationId().equals(consultationId)) {
                return consultation;
            }
        }

        throw new IllegalArgumentException(
                "Consultation not found: " + consultationId);
    }

    private void persist() {
        if (fileHandler == null) return;
        List<List<String>> consultations = new ArrayList<>();
        List<List<String>> tests = new ArrayList<>();
        List<List<String>> prescriptions = new ArrayList<>();
        List<List<String>> vitals = new ArrayList<>();
        for (Consultation c : consultationsByAppointment.values()) {
            consultations.add(List.of(c.getConsultationId(), c.getAppointmentId(),
                    c.getConsultationDate().toString(), safe(c.getSymptoms()), safe(c.getDiagnosis()),
                    safe(c.getNotes()), Boolean.toString(c.isCompleted()),
                    completionDatesByAppointment.containsKey(c.getAppointmentId())
                            ? completionDatesByAppointment.get(c.getAppointmentId()).toString() : ""));
            for (String test : c.getRequestedTests()) tests.add(List.of(c.getAppointmentId(), test));
            for (Prescription p : c.getPrescriptions()) prescriptions.add(List.of(c.getAppointmentId(),
                    p.getPrescriptionID(), p.getMedicationName(), p.getDosage(), p.getFrequency(),
                    Integer.toString(p.getDurationDays()), safe(p.getInstructions()),
                    Integer.toString(p.getPrescribedQuantity()), Integer.toString(p.getDispensedQuantity()),
                    p.getStatus().name()));
            if (c.getVitalSigns() != null) {
                VitalSigns v = c.getVitalSigns();
                vitals.add(List.of(c.getAppointmentId(), v.getBloodPressure(), Integer.toString(v.getHeartRate()),
                        Double.toString(v.getTemperatureCelsius()), Integer.toString(v.getOxygenSaturation())));
            }
        }
        fileHandler.saveRecords("consultations.csv", consultations);
        fileHandler.saveRecords("consultation-tests.csv", tests);
        fileHandler.saveRecords("consultation-prescriptions.csv", prescriptions);
        fileHandler.saveRecords("consultation-vitals.csv", vitals);
    }

    private void loadSavedConsultations() {
        for (List<String> row : fileHandler.loadRecords("consultations.csv")) {
            Consultation c = new Consultation(row.get(0), row.get(1), LocalDateTime.parse(row.get(2)));
            if (!row.get(3).isEmpty()) c.setSymptoms(row.get(3));
            if (!row.get(4).isEmpty()) c.setDiagnosis(row.get(4));
            c.setNotes(row.get(5));
            c.setCompleted(Boolean.parseBoolean(row.get(6)));
            consultationsByAppointment.put(c.getAppointmentId(), c);
            if (c.isCompleted()) {
                completedAppointmentIds.add(c.getAppointmentId());
                LocalDate completionDate = row.size() > 7 && !row.get(7).isEmpty()
                        ? LocalDate.parse(row.get(7)) : c.getConsultationDate().toLocalDate();
                completionDatesByAppointment.put(c.getAppointmentId(), completionDate);
                completedCountsByDate.merge(completionDate, 1, Integer::sum);
            }
            nextConsultationId = Math.max(nextConsultationId, sequence(c.getConsultationId(), "CON-"));
        }
        for (List<String> row : fileHandler.loadRecords("consultation-tests.csv")) {
            Consultation c = consultationsByAppointment.get(row.get(0)); if (c != null) c.addRequestedTest(row.get(1));
        }
        for (List<String> row : fileHandler.loadRecords("consultation-vitals.csv")) {
            Consultation c = consultationsByAppointment.get(row.get(0));
            if (c != null) c.setVitalSigns(new VitalSigns(row.get(1), Integer.parseInt(row.get(2)),
                    Double.parseDouble(row.get(3)), Integer.parseInt(row.get(4))));
        }
        for (List<String> row : fileHandler.loadRecords("consultation-prescriptions.csv")) {
            Consultation c = consultationsByAppointment.get(row.get(0)); if (c == null) continue;
            Prescription p = new Prescription(row.get(1), row.get(2), row.get(3), row.get(4),
                    Integer.parseInt(row.get(5)), row.get(6), Integer.parseInt(row.get(7)));
            int dispensed = Integer.parseInt(row.get(8)); if (dispensed > 0) p.recordDispensing(dispensed);
            c.addPrescription(p);
            nextPrescriptionId = Math.max(nextPrescriptionId, sequence(p.getPrescriptionID(), "RX-"));
        }
        // PharmacyManager owns dispensing updates, so merge that saved progress
        // back into the prescription objects attached to consultations.
        for (List<String> row : fileHandler.loadRecords("prescriptions.csv")) {
            String prescriptionId = row.get(0);
            int dispensed = Integer.parseInt(row.get(7));
            for (Consultation c : consultationsByAppointment.values()) {
                for (Prescription p : c.getPrescriptions()) {
                    if (p.getPrescriptionID().equals(prescriptionId)
                            && dispensed > p.getDispensedQuantity()) {
                        p.recordDispensing(dispensed - p.getDispensedQuantity());
                        if (hospital.enums.PrescriptionStatus.REJECTED.name().equals(row.get(8)))
                            p.updateStatus(hospital.enums.PrescriptionStatus.REJECTED);
                    }
                }
            }
        }
    }

    private static int sequence(String id, String prefix) {
        try { return Integer.parseInt(id.substring(prefix.length())) + 1; }
        catch (RuntimeException ignored) { return 1; }
    }
    private static String safe(String value) { return value == null ? "" : value; }
}
