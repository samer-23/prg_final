package hospital.department;
import hospital.validation.NameValidator;
import hospital.validation.ValidationRules;
public class Department 
{
    private String departmentID;
    private String name;

    public Department(String departmentID,String name)
    {
        this.departmentID = ValidationRules.identifier(departmentID, "Department ID");
        this.name = NameValidator.requireDepartmentName(name);
    }

    public String getDepartmentID(){
        return this.departmentID;
    }
    public String getName(){
        return this.name;
    }

    public void setDepartmentID(String departmentID)
    {
        this.departmentID = ValidationRules.identifier(departmentID, "Department ID");
    }
    public void setName(String name)
    {
        this.name = NameValidator.requireDepartmentName(name);
    }
}
