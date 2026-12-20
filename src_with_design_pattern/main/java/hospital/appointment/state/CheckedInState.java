package hospital.appointment.state;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;

public class CheckedInState implements AppointmentState {

    @Override
    public void transitionTo(Appointment appointment, AppointmentStatus target) {
        if (appointment == null || target == null) {
            throw new IllegalArgumentException("Appointment and target are required");
        }

        switch (target) {
            case IN_PROGRESS:
                appointment.setState(new InProgressState());
                return;

            case NO_SHOW:
                appointment.setState(new NoShowState());
                return;

            default:
                throw new IllegalStateException("Cannot transition from CHECKED_IN to " + target);
        }
    }
}