package hospital.users;
import hospital.department.Department;

public class DoctorBuilder 
{
    private String doctorID;
    private String name;
    private String specialty;
    private double consultationFee;  
    private Department department;
    
    public DoctorBuilder withDoctorID(String doctorID)
    {
        this.doctorID = doctorID;
        return this;
    }
    public DoctorBuilder withName(String name)
    {
        this.name = name;
        return this;
    }
    public DoctorBuilder withDepartment(Department department)
    {
        this.department = department;
        return this;
    }
    public DoctorBuilder withSpecialty(String specialty)
    {
        this.specialty = specialty;
        return this;
    }
    public DoctorBuilder withConsultationFee(double consultationFee)
    {
        this.consultationFee = consultationFee;
        return this;
    }
    public Doctor build(String userID,String userName,String passwordHash)
    {
        return new Doctor(userID, userName, passwordHash, this.doctorID, this.name, this.specialty, this.consultationFee, this.department);
    }
}
