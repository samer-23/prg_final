package hospital.responsibility;
public class AdministratorResponsibilityChecker implements ResponsibilityChecker
{
    @Override
    public boolean hasAccess(String action)
    {
        if(action==null || action.isBlank())
            return false;
        if("manageUsers".equals(action) || "manageDoctors".equals(action) || "manageDepartments".equals(action) || 
        "manageStaff".equals(action) || "managePermissions".equals(action) || "viewReports".equals(action) || "manageConfiguration".equals(action))
        {
            return true;
        }
        return false;
    }
}
