package hospital.department;
public class DepartmentBuilder 
{
    private String departmentID;
    private String name;

    public DepartmentBuilder withDepartmentID(String departmentID)
    {
        this.departmentID = departmentID;
        return this;
    }
    public DepartmentBuilder withName(String name)
    {
        this.name = name;
        return this;
    }

    public Department build()
    {
        return new Department(this.departmentID,this.name);
    }
}
