package hospital.responsibility;
import java.util.Set;

public class DoctorResponsibilityChecker implements ResponsibilityChecker
{   
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
        "viewSchedule",
        "viewPatientHistory",
        "recordDiagnosis",
        "addConsultationNotes",
        "requestTest",
        "prescribeMedication",
        "completeConsultation",
        "examinePatient"
    );
    @Override
    public boolean hasAccess(String action)
    {
        return action!=null 
        && !action.isBlank() 
        && ALLOWED_ACTIONS.contains(action);
    }
}
