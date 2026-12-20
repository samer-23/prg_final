package hospital.responsibility;
import java.util.Set;

public class AdministratorResponsibilityChecker implements ResponsibilityChecker
{   
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
        "manageUsers",
        "manageDoctors",
        "manageDepartments",
        "manageStaff",
        "managePermissions",
        "viewReports",
        "manageConfiguration"
    );
    @Override
    public boolean hasAccess(String action)
    {
        return action!=null && !action.isBlank() && ALLOWED_ACTIONS.contains(action);
    }
}
