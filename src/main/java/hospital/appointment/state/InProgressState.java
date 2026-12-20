package hospital.appointment.state;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;

public class InProgressState implements AppointmentState {
    @Override
    public void transitionTo(Appointment appointment, AppointmentStatus target) {
        if (appointment == null || target == null) throw new IllegalArgumentException("Appointment and target are required");
        if (target == AppointmentStatus.COMPLETED) {
            appointment.setState(new CompletedState());
            return;
        }
        throw new IllegalStateException("Cannot transition from IN_PROGRESS to " + target);
    }
}
