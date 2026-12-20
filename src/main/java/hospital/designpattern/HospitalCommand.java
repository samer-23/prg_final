package hospital.designpattern;

/** A user operation packaged as an executable command. */
@FunctionalInterface
public interface HospitalCommand {
    void execute();
}
