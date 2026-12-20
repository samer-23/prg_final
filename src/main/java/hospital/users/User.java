
package hospital.users;
import hospital.responsibility.ResponsibilityChecker;

public abstract class User
{
    private final String  userID;
    private String userName;
    private String passwordHash;
    private boolean active;
    private boolean loggedIn;
    private final ResponsibilityChecker responsibilityChecker;

    protected User(String userID,String userName,String passwordHash,ResponsibilityChecker responsibilityChecker)
    {
        if(userID==null || userID.isBlank())
            throw new IllegalArgumentException("Invalid UserID");
        this.userID = userID.trim();
        if(userName==null || userName.isBlank())
            throw new IllegalArgumentException("Invalid UserName");
        this.userName = userName.trim();
        if(passwordHash==null || passwordHash.isBlank())
            throw new IllegalArgumentException("Invalid Password Hash");
        this.passwordHash = passwordHash;
        this.active = true;
        if(responsibilityChecker==null)
            throw new IllegalArgumentException("Invald Responsibility Checker");
        this.responsibilityChecker = responsibilityChecker;
        this.loggedIn = false;
    }

    public String getUserID(){
        return this.userID;
    }
    public String getUserName(){
        return this.userName;
    }
    public String getPasswordHash(){
        return this.passwordHash;
    }
    public boolean isActive(){
        return this.active;
    }
    public boolean isLoggedIn(){
        return this.loggedIn;
    }

    public void setUserName(String userName){
        if(userName==null || userName.isBlank())
            throw new IllegalArgumentException("Invalid UserName");
        this.userName = userName;
    }
    public void setPasswordHash(String passwordHash){
        if(passwordHash==null || passwordHash.isBlank())
            throw new IllegalArgumentException("Invalid Password Hash");
        this.passwordHash = passwordHash;
    }
    public void activate(){
        if(this.active)
            return ;
        this.active = true;
    }
    public void deactivate(){
        if(!this.active)
            return ;
        this.active = false;
        this.loggedIn = false;
    }

    public boolean login(String password)
    {   
        if(password==null || password.isBlank())
            return false;
        if(!isActive())
            return false;
        if (this.passwordHash.equals(password))
        {
            loggedIn = true;
            return true;
        }
        return false;
    }

    public void logout()
    {
        loggedIn = false;
    }

    public boolean hasAccess(String action)
    {
        if(!isActive() || !isLoggedIn())
            return false;
        if(action==null || action.isBlank())
            return false;
        return this.responsibilityChecker.hasAccess(action);
    }
}
