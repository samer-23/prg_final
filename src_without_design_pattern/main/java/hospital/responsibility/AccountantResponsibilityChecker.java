package hospital.responsibility;
public class AccountantResponsibilityChecker implements ResponsibilityChecker
{
    @Override
    public boolean hasAccess(String action)
    {
        if(action==null || action.isBlank())
            return false;
        if("generateInvoice".equals(action) || "recordPayment".equals(action) || "manageUnpaidBalances".equals(action) || 
            "viewBillingReports".equals(action))
        {
            return true;
        }
        return false;
    }    
}
