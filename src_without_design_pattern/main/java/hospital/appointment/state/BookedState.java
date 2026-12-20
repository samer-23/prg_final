package hospital.appointment.state;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;

public class BookedState implements AppointmentState {
    @Override
    public void transitionTo(Appointment appointment, AppointmentStatus target) {
        requireArguments(appointment, target);
        switch (target) {
            case CHECKED_IN:
                appointment.setState(new CheckedInState());
                return;
            case CANCELLED:
                appointment.setState(new CancelledState());
                return;
            case NO_SHOW:
                appointment.setState(new NoShowState());
                return;
            default:
                throw invalid(target);
        }
    }

    private static void requireArguments(Appointment appointment, AppointmentStatus target) {
        if (appointment == null || target == null) throw new IllegalArgumentException("Appointment and target are required");
    }

    private static IllegalStateException invalid(AppointmentStatus target) {
        return new IllegalStateException("Cannot transition from BOOKED to " + target);
    }
}
