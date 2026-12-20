package hospital.designpattern;

/** Subject side of the Observer pattern. */
public interface HospitalEventPublisher {
    void addObserver(HospitalEventObserver observer);
    void removeObserver(HospitalEventObserver observer);
}
