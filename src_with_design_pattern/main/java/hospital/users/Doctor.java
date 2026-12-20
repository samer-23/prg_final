package hospital.users;
import hospital.department.Department;
import hospital.responsibility.DoctorResponsibilityChecker;
import hospital.validation.NameValidator;
import hospital.validation.ValidationRules;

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
        this.doctorID = ValidationRules.identifier(doctorID, "Doctor ID");
        this.name = NameValidator.requireValid(name, "Doctor name");
        this.specialty = ValidationRules.requiredText(specialty, "Specialty", 100);
        ValidationRules.nonNegative(consultationFee, "Consultation fee");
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
        this.name = NameValidator.requireValid(name, "Doctor name");
    }
    public void setSpecialty(String specialty)
    {
        this.specialty = ValidationRules.requiredText(specialty, "Specialty", 100);
    }    
    public void setConsultationFee(double consultationFee)
    {
        ValidationRules.nonNegative(consultationFee, "Consultation fee");
        this.consultationFee = consultationFee;
    }
    public void setDepartment(Department department)
    {
        if(department==null)
            throw new IllegalArgumentException("Invalid Department");
        this.department = department;
    }
}
