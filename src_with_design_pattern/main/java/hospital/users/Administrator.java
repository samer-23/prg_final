package hospital.users;
import hospital.responsibility.AdministratorResponsibilityChecker;

public class Administrator extends User
{
    public Administrator(String userID,String userName,String passwordHash)
    {
        super(userID, userName, passwordHash, new AdministratorResponsibilityChecker());
    }    
}
