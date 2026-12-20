package hospital.appointment.state;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;

public class CancelledState implements AppointmentState {
    @Override
    public void transitionTo(Appointment appointment, AppointmentStatus target) {
        if (appointment == null || target == null) 
            {
                throw new IllegalArgumentException("Appointment and target are required");
            }
        throw new IllegalStateException("Cannot transition from CANCELLED to " + target);
    }
}
