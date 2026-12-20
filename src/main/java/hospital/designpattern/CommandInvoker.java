package hospital.designpattern;

/** Invokes commands submitted by the user interface. */
public final class CommandInvoker {
    public void execute(HospitalCommand command) {
        if (command == null) throw new IllegalArgumentException("Command is required");
        command.execute();
    }
}
