package hospital.responsibility;
public class PharmacistResponsibilityChecker implements ResponsibilityChecker
{
    @Override
    public boolean hasAccess(String action)
    {
        if(action==null || action.isBlank())
            return false;
        if("reviewPrescriptions".equals(action) || "checkStock".equals(action) || "dispenseMedication".equals(action) || 
            "manageInventory".equals(action) || "recordDispensing".equals(action))
            {
                return true;
            }
            return false;
    }    
}
