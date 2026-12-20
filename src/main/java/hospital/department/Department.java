package hospital.department;
public class Department 
{
    private String departmentID;
    private String name;

    public Department(String departmentID,String name)
    {
        if(departmentID==null || departmentID.isBlank())
            throw new IllegalArgumentException("Invalid Department ID");
        this.departmentID = departmentID;
        if(name == null || name.isBlank())
            throw new IllegalArgumentException("Invalid Name");
        this.name = name;
    }

    public String getDepartmentID(){
        return this.departmentID;
    }
    public String getName(){
        return this.name;
    }

    public void setDepartmentID(String departmentID)
    {
        if(departmentID==null || departmentID.isBlank())
            throw new IllegalArgumentException("Invalid Department ID");
        this.departmentID = departmentID;
    }
    public void setName(String name)
    {
        if(name == null || name.isBlank())
            throw new IllegalArgumentException("Invalid Name");
        this.name = name;
    }
}
