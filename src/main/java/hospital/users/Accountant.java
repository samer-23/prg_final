package hospital.users;
import hospital.responsibility.AccountantResponsibilityChecker;

public class Accountant extends User
{
    public Accountant(String userID,String userName,String passwordHash)
    {
        super(userID, userName, passwordHash, new AccountantResponsibilityChecker());
    }
}
