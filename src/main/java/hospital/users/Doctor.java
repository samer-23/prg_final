package hospital.users;
import hospital.department.Department;
import hospital.responsibility.DoctorResponsibilityChecker;

public class Doctor extends User
{
    private final String doctorID;
    private String name;
    private String specialty;
    private double consultationFee;
    private Department department;

    public Doctor(String userID,String userName,String passwordHash
        ,String doctorID,String name,String specialty,double consultationFee,Department department)
    {
        super(userID, userName, passwordHash,new DoctorResponsibilityChecker());
        if(doctorID==null || doctorID.isBlank())
            throw new IllegalArgumentException("Invalid Doctor ID");
        this.doctorID = doctorID;
        if(name==null || name.isBlank())
            throw new IllegalArgumentException("Invalid Name");
        this.name = name;
        if(specialty==null || specialty.isBlank())
            throw new IllegalArgumentException("Invalid specialty");
        this.specialty = specialty;
        if(!Double.isFinite(consultationFee) || consultationFee < 0)
            throw new IllegalArgumentException("Invalid consultationFee , cannot be negative");
        this.consultationFee = consultationFee;
        if(department==null)
            throw new IllegalArgumentException("Invalid Department");
        this.department = department;
    }

    public String getDoctorID(){
        return this.doctorID;
    }
    public String getName(){
        return this.name;
    }
    public String getSpecialty(){
        return this.specialty;
    }
    public double getConsultationFee(){
        return this.consultationFee;
    }
    public Department getDepartment(){
        return this.department;
    }

    public void setName(String name)
    {
        if(name==null || name.isBlank())
            throw new IllegalArgumentException("Invalid Name");
        this.name = name;
    }
    public void setSpecialty(String specialty)
    {
        if(specialty==null || specialty.isBlank())
            throw new IllegalArgumentException("Invalid specialty");
        this.specialty = specialty;
    }    
    public void setConsultationFee(double consultationFee)
    {
        if(!Double.isFinite(consultationFee) || consultationFee < 0)
            throw new IllegalArgumentException("Invalid consultationFee , cannot be negative");
        this.consultationFee = consultationFee;
    }
    public void setDepartment(Department department)
    {
        if(department==null)
            throw new IllegalArgumentException("Invalid Department");
        this.department = department;
    }
}
