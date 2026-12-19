package Users;
import responsibility.ReceptionistResponsibilityChecker;

public class Receptionist extends User
{
    public Receptionist(String userID,String userName,String passwordHash)
    {
        super(userID, userName, passwordHash, new ReceptionistResponsibilityChecker());
    }    
}
