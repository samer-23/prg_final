package hospital.manager;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;
import hospital.patient.Patient;
import hospital.users.Doctor;
import hospital.persistence.FileHandler;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentManager {
    private static final int OPENING_HOUR = 9;
    private static final int CLOSING_HOUR = 17;
    private final List<Appointment> appointments = new ArrayList<>();
    private final int defaultDurationMinutes;
    private final FileHandler fileHandler;
    private final PatientManager patientManager;
    private final DoctorManager doctorManager;

    public AppointmentManager(int defaultDurationMinutes) {
        this(defaultDurationMinutes, null, null, null);
    }

    public AppointmentManager(int defaultDurationMinutes, FileHandler fileHandler,
                              PatientManager patientManager, DoctorManager doctorManager) {
        if (defaultDurationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        this.defaultDurationMinutes = defaultDurationMinutes;
        this.fileHandler = fileHandler;
        this.patientManager = patientManager;
        this.doctorManager = doctorManager;
        if (fileHandler != null) {
            if (patientManager == null || doctorManager == null)
                throw new IllegalArgumentException("PatientManager and DoctorManager are required for appointment storage");
            for (List<String> row : fileHandler.loadRecords("appointments.csv")) {
                appointments.add(new Appointment(patientManager.findPatient(row.get(1)),
                        doctorManager.findDoctor(row.get(2)), row.get(0),
                        LocalDateTime.parse(row.get(3)), Integer.parseInt(row.get(4)),
                        AppointmentStatus.valueOf(row.get(5))));
            }
        }
    }

    public void bookAppointment(
            Patient patient,
            Doctor doctor,
            LocalDateTime dateTime) {

        if (patient == null || doctor == null || dateTime == null) {
            throw new IllegalArgumentException(
                    "Patient, doctor, and date/time are required");
        }
        if (!patient.isActive() || !doctor.isActive()) {
            throw new IllegalArgumentException(
                    "Patient and doctor must be active");
        }
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment cannot be booked in the past");
        }

        ensureSlotAvailable(doctor, dateTime, defaultDurationMinutes, null);

        String appointmentId = "APT-" + (appointments.size() + 1);
        appointments.add(new Appointment(
                patient,
                doctor,
                appointmentId,
                dateTime,
                defaultDurationMinutes,
                AppointmentStatus.BOOKED
        ));
        persist();
    }

    public void rescheduleAppointment(
            String appointmentId,
            LocalDateTime newDateTime) {

        Appointment appointment = getRequiredAppointment(appointmentId);
        if (newDateTime == null) {
            throw new IllegalArgumentException("New date/time is required");
        }
        if (newDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment cannot be rescheduled into the past");
        }
        if (appointment.getState() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException(
                    "Only booked appointments can be rescheduled");
        }

        ensureSlotAvailable(
                appointment.getDoctor(),
                newDateTime,
                appointment.getDurationMinutes(),
                appointmentId
        );
        appointment.reschedule(newDateTime);
        persist();
    }

    public void cancelAppointment(String appointmentId) {
        Appointment appointment = getRequiredAppointment(appointmentId);
        appointment.transitionTo(AppointmentStatus.CANCELLED);
        persist();
    }

    public List<LocalDateTime> getAvailableSlots(
            String doctorId,
            LocalDate date) {

        if (doctorId == null || doctorId.isBlank() || date == null) {
            throw new IllegalArgumentException("Doctor ID and date are required");
        }

        List<LocalDateTime> availableSlots = new ArrayList<>();
        LocalDateTime slot = date.atTime(OPENING_HOUR, 0);
        LocalDateTime closingTime = date.atTime(CLOSING_HOUR, 0);

        while (!slot.plusMinutes(defaultDurationMinutes).isAfter(closingTime)) {
            if (isSlotAvailable(doctorId, slot, defaultDurationMinutes, null)) {
                availableSlots.add(slot);
            }
            slot = slot.plusMinutes(defaultDurationMinutes);
        }

        return availableSlots;
    }

    public void updateStatus(String appointmentId, AppointmentStatus status) {
        Appointment appointment = getRequiredAppointment(appointmentId);
        appointment.transitionTo(status);
        persist();
    }

    public List<Appointment> getPatientAppointments(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("Patient ID is required");
        }
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getPatient().getPatientID().equals(patientId)) {
                result.add(appointment);
            }
        }
        return result;
    }

    public List<Appointment> getDoctorAppointments(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID is required");
        }
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getDoctor().getDoctorID().equals(doctorId)) {
                result.add(appointment);
            }
        }
        return result;
    }

    public int countAppointmentsFor(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Date is required");
        int count = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getDateTime().toLocalDate().equals(date)
                    && appointment.getState() != AppointmentStatus.CANCELLED
                    && appointment.getState() != AppointmentStatus.NO_SHOW) {
                count++;
            }
        }
        return count;
    }

    public int countCancelledAppointmentsFor(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Date is required");
        int count = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getDateTime().toLocalDate().equals(date)
                    && appointment.getState() == AppointmentStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    public Appointment getAppointment(String appointmentId) {
        return getRequiredAppointment(appointmentId);
    }

    void persist() {
        if (fileHandler == null) return;
        List<List<String>> rows = new ArrayList<>();
        for (Appointment appointment : appointments) rows.add(List.of(
                appointment.getAppointmentID(), appointment.getPatient().getPatientID(),
                appointment.getDoctor().getDoctorID(), appointment.getDateTime().toString(),
                Integer.toString(appointment.getDurationMinutes()), appointment.getState().name()));
        fileHandler.saveRecords("appointments.csv", rows);
    }

    private Appointment getRequiredAppointment(String appointmentId) {
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentID().equals(appointmentId)) {
                return appointment;
            }
        }
        throw new IllegalArgumentException(
                "Appointment not found: " + appointmentId);
    }

    private void ensureSlotAvailable(
            Doctor doctor,
            LocalDateTime start,
            int durationMinutes,
            String excludedAppointmentId) {

        if (start == null || durationMinutes <= 0) {
            throw new IllegalArgumentException("Valid appointment time and duration are required");
        }
        LocalDateTime opening = start.toLocalDate().atTime(OPENING_HOUR, 0);
        LocalDateTime closing = start.toLocalDate().atTime(CLOSING_HOUR, 0);
        if (start.isBefore(opening) || start.plusMinutes(durationMinutes).isAfter(closing)) {
            throw new IllegalArgumentException("Appointment must be within working hours (09:00-17:00)");
        }
        if (!isSlotAvailable(
                doctor.getDoctorID(), start, durationMinutes, excludedAppointmentId)) {
            throw new IllegalStateException(
                    "Doctor already has an appointment during this time");
        }
    }

    private boolean isSlotAvailable(
            String doctorId,
            LocalDateTime start,
            int durationMinutes,
            String excludedAppointmentId) {

        if (start == null || durationMinutes <= 0) {
            throw new IllegalArgumentException("Valid start time and duration are required");
        }
        LocalDateTime end = start.plusMinutes(durationMinutes);

        for (Appointment existing : appointments) {
            if (existing.getAppointmentID().equals(excludedAppointmentId)
                    || !existing.getDoctor().getDoctorID().equals(doctorId)
                    || existing.getState() == AppointmentStatus.CANCELLED
                    || existing.getState() == AppointmentStatus.NO_SHOW) {
                continue;
            }

            LocalDateTime existingStart = existing.getDateTime();
            LocalDateTime existingEnd =
                    existingStart.plusMinutes(existing.getDurationMinutes());

            if (start.isBefore(existingEnd) && existingStart.isBefore(end)) {
                return false;
            }
        }

        return true;
    }
}
