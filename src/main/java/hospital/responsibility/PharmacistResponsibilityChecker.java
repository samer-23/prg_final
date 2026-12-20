package hospital.responsibility;
import java.util.Set;
public class PharmacistResponsibilityChecker implements ResponsibilityChecker
{   
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
        "reviewPrescriptions",
        "checkStock",
        "dispenseMedication",
        "manageInventory",
        "manageInventory",
        "record dispensing"
    );
    @Override
    public boolean hasAccess(String action)
    {
        return action != null 
        && !action.isBlank()
        && ALLOWED_ACTIONS.contains(action);
    }    
}
