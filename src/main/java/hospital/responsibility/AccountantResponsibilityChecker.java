package hospital.responsibility;

import java.util.Set;
public class AccountantResponsibilityChecker implements ResponsibilityChecker
{   
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
        "generateInvoice",
        "recordPayment",
        "manageUnpaidBalances",
        "viewBillingReports"
    );
    @Override
    public boolean hasAccess(String action)
    {
        return action!=null 
        && !action.isBlank() 
        && ALLOWED_ACTIONS.contains(action);
    }    
}
