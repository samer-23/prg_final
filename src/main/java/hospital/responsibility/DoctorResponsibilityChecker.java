package hospital.responsibility;
public class DoctorResponsibilityChecker implements ResponsibilityChecker
{
    @Override
    public boolean hasAccess(String action)
    {
        if(action==null || action.isBlank())
            return false;
        if("viewSchedule".equals(action) || "viewPatientHistory".equals(action) || "recordDiagnosis".equals(action) || 
            "addConsultationNotes".equals(action) || "requestTest".equals(action) || "prescribeMedication".equals(action) || "completeConsultation".equals(action) || "examinePatient".equals(action))
        {
            return true;
        }
        return false;
    }
}
