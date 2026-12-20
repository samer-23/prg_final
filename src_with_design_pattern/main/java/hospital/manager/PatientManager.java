package hospital.manager;

import hospital.appointment.Appointment;
import hospital.patient.Patient;
import hospital.persistence.FileHandler;

import java.util.ArrayList;
import java.util.List;

public class PatientManager {
    private final List<Patient> patients = new ArrayList<>();
    private AppointmentManager appointmentManager;
    private final FileHandler fileHandler;

    public PatientManager() {
        this.appointmentManager = null;
        this.fileHandler = null;
    }

    public PatientManager(AppointmentManager appointmentManager) {
        if (appointmentManager == null) throw new IllegalArgumentException("AppointmentManager is required");
        this.appointmentManager = appointmentManager;
        this.fileHandler = null;
    }

    public PatientManager(FileHandler fileHandler) {
        this(null, fileHandler);
    }

    public PatientManager(AppointmentManager appointmentManager, FileHandler fileHandler) {
        if (appointmentManager == null && fileHandler == null) {
            throw new IllegalArgumentException("AppointmentManager or FileHandler is required");
        }
        this.appointmentManager = appointmentManager;
        this.fileHandler = fileHandler;
        if (fileHandler != null) patients.addAll(fileHandler.loadPatients());
    }

    public void registerPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient is required");
        }

        if (findById(patient.getPatientID()) != null) {
            throw new IllegalArgumentException("Patient ID already exists");
        }

        patients.add(patient);
        persist();
    }

    public void updatePatient(String patientId, Patient details) {
        if (details == null) {
            throw new IllegalArgumentException("Patient details are required");
        }

        Patient existing = getRequiredPatient(patientId);
        existing.setName(details.getName());
        existing.setPhone(details.getPhone());
        existing.setAddress(details.getAddress());
        existing.setDateOfBirth(details.getDateOfBirth());
        existing.setEmergencyContact(details.getEmergencyContact());
        persist();
    }

    public List<Patient> searchPatients(String criteria) {
        if (criteria == null || criteria.isBlank()) {
            return new ArrayList<>(patients);
        }

        String query = criteria.trim().toLowerCase();

        List<Patient> results = new ArrayList<>();
        for (Patient patient : patients) {
            if (patient.isActive()
                    && (patient.getPatientID().toLowerCase().contains(query)
                    || patient.getName().toLowerCase().contains(query)
                    || patient.getPhone().toLowerCase().contains(query))) {
                results.add(patient);
            }
        }

        return results;
    }

    public int countActivePatients() {
        int count = 0;
        for (Patient patient : patients) {
            if (patient.isActive()) count++;
        }
        return count;
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients);
    }

    public List<Appointment> getPatientAppointments(String patientId) {
        getRequiredPatient(patientId);
        if (appointmentManager == null) {
            throw new IllegalStateException(
                    "PatientManager must be connected to AppointmentManager to retrieve appointments");
        }
        return appointmentManager.getPatientAppointments(patientId);
    }

    public void connectAppointmentManager(AppointmentManager appointmentManager) {
        if (appointmentManager == null) throw new IllegalArgumentException("AppointmentManager is required");
        this.appointmentManager = appointmentManager;
    }

    public void deactivatePatient(String patientId) {
        getRequiredPatient(patientId).deactivate();
        persist();
    }

    public void activatePatient(String patientId) {
        getRequiredPatient(patientId).setActive(true);
        persist();
    }

    public Patient findPatient(String patientId) {
        return getRequiredPatient(patientId);
    }

    private Patient getRequiredPatient(String patientId) {
        Patient patient = findById(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found: " + patientId);
        }
        return patient;
    }

    private Patient findById(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return null;
        }

        for (Patient patient : patients) {
            if (patient.getPatientID().equals(patientId)) {
                return patient;
            }
        }

        return null;
    }

    private void persist() {
        if (fileHandler != null) fileHandler.savePatients(patients);
    }
}
