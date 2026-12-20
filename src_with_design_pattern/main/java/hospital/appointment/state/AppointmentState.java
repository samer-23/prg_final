package hospital.appointment.state;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;

public interface AppointmentState {
    void transitionTo(Appointment appointment, AppointmentStatus target);
}
