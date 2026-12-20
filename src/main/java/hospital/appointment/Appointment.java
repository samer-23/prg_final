package hospital.appointment;

import java.time.LocalDateTime;

import hospital.appointment.state.AppointmentState;
import hospital.appointment.state.BookedState;
import hospital.appointment.state.CheckedInState;
import hospital.appointment.state.InProgressState;
import hospital.appointment.state.CompletedState;
import hospital.appointment.state.CancelledState;
import hospital.appointment.state.NoShowState;
import hospital.enums.AppointmentStatus;
import hospital.users.Doctor;
import hospital.patient.Patient;

public class Appointment
{
    private Patient patient;
    private Doctor doctor;
    private final String appointmentID;
    private LocalDateTime dateTime;
    private int durationMinutes;
    private AppointmentState state;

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
        this.state = stateFor(state);
    }

    public Patient getPatient() {
        return this.patient;
    }
    public Doctor getDoctor() { 
        return this.doctor;
    }
    public String getAppointmentID() { 
        return this.appointmentID; 
    }
    public LocalDateTime getDateTime() {
        return this.dateTime;
    }
    public int getDurationMinutes() { 
        return this.durationMinutes; 
    }
    public AppointmentStatus getState() {
        if (state instanceof BookedState) return AppointmentStatus.BOOKED;
        if (state instanceof CheckedInState) return AppointmentStatus.CHECKED_IN;
        if (state instanceof InProgressState) return AppointmentStatus.IN_PROGRESS;
        if (state instanceof CompletedState) return AppointmentStatus.COMPLETED;
        if (state instanceof CancelledState) return AppointmentStatus.CANCELLED;
        if (state instanceof NoShowState) return AppointmentStatus.NO_SHOW;
        throw new IllegalStateException("Unknown appointment state");
    }

    public void transitionTo(AppointmentStatus target) {
        if (target == null) throw new IllegalArgumentException("Target state is required");
        state.transitionTo(this, target);
    }

    public void reschedule(LocalDateTime newDateTime) {
        if (newDateTime == null) throw new IllegalArgumentException("Invalid date time");
        if (getState() != AppointmentStatus.BOOKED) throw new IllegalStateException("Only booked appointments can be rescheduled");
        this.dateTime = newDateTime;
    }

    /** Changes the state object after a concrete state approves a transition. */
    public void setState(AppointmentState state) {
        if (state == null) throw new IllegalArgumentException("Invalid State");
        this.state = state;
    }

    private static AppointmentState stateFor(AppointmentStatus status) {
        if (status == null) throw new IllegalArgumentException("Invalid State");
        switch (status) {
            case BOOKED: return new BookedState();
            case CHECKED_IN: return new CheckedInState();
            case IN_PROGRESS: return new InProgressState();
            case COMPLETED: return new CompletedState();
            case CANCELLED: return new CancelledState();
            case NO_SHOW: return new NoShowState();
            default: throw new IllegalArgumentException("Invalid State");
        }
    }
}
