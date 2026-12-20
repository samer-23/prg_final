package hospital.designpattern;

/** Observer notified about successful hospital operations. */
@FunctionalInterface
public interface HospitalEventObserver {
    void onHospitalEvent(HospitalEvent event);
}
