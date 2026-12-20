package hospital.responsibility;
public class ReceptionistResponsibilityChecker implements ResponsibilityChecker
{   
    @Override
    public boolean hasAccess(String action)
    {
        if(action==null || action.isBlank())
            return false;
        if("registerPatient".equals(action) || "updatePatient".equals(action) || "searchPatient".equals(action) || "bookAppointment".equals(action)
        || "rescheduleAppointment".equals(action) || "cancelAppointment".equals(action) || "checkInPatient".equals(action) || "manageQueue".equals(action))
        {
            return true;
        }
        return false;
    }    
}
