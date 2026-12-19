package appointment;

import java.time.LocalDateTime;

import Users.Doctor;
import patient.Patient;

public class Appointment
{
    private Patient patient;
    private Doctor doctor;
    private final String appointmentID;
    private LocalDateTime dateTime;
    private int durationMinutes;
    private AppointmentStatus state;

    public Appointment(Patient patient, Doctor doctor, String appointmentID,
        LocalDateTime dateTime, int durationMinutes, AppointmentStatus state)
    {
        if(patient == null)
            throw new IllegalArgumentException("Invalid Patient");
        this.patient = patient;

        if(doctor == null)
            throw new IllegalArgumentException("Invalid Doctor");
        this.doctor = doctor;

        if(appointmentID == null || appointmentID.isBlank())
            throw new IllegalArgumentException("Invalid Appointment ID");
        this.appointmentID = appointmentID;

        if(dateTime == null)
            throw new IllegalArgumentException("Invalid date time");
        this.dateTime = dateTime;

        if(durationMinutes <= 0)
            throw new IllegalArgumentException("Invalid DurationMinutes");
        this.durationMinutes = durationMinutes;

        if(state == null)
            throw new IllegalArgumentException("Invalid State");
        this.state = state;
    }

    public Patient getPatient() { return this.patient; }
    public Doctor getDoctor() { return this.doctor; }
    public String getAppointmentID() { return this.appointmentID; }
    public LocalDateTime getDateTime() { return this.dateTime; }
    public int getDurationMinutes() { return this.durationMinutes; }
    public AppointmentStatus getState() { return this.state; }

    public void transitionTo(AppointmentStatus target) {
        this.state.transitionTo(this, target);
    }

    void setState(AppointmentStatus state) {
        if(state == null)
            throw new IllegalArgumentException("Invalid State");

        this.state = state;
    }
}
