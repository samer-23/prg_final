package hospital.responsibility;
import java.util.Set;
public class ReceptionistResponsibilityChecker implements ResponsibilityChecker
{   
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
        "registerPatient",
        "updatePatient",
        "searchPatient",
        "bookAppointment",
        "rescheduleAppointment",
        "cancelAppointment",
        "checkInPatient",
        "manageQueue"
    );
    @Override
    public boolean hasAccess(String action)
    {
        return action!=null
        && !action.isBlank() 
        && ALLOWED_ACTIONS.contains(action); 
    }    
}
