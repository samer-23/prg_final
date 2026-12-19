package Users;
import responsibility.PharmacistResponsibilityChecker;

public class Pharmacist extends User
{
    public Pharmacist(String userID,String userName,String passwordHash)
    {
        super(userID, userName, passwordHash, new PharmacistResponsibilityChecker());
    }
}
