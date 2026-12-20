package hospital.users;
import hospital.responsibility.PharmacistResponsibilityChecker;

public class Pharmacist extends User
{
    public Pharmacist(String userID,String userName,String passwordHash)
    {
        super(userID, userName, passwordHash, new PharmacistResponsibilityChecker());
    }
}
