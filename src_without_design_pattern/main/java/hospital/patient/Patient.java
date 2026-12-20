package hospital.patient;
import java.time.LocalDate;
import hospital.validation.NameValidator;
import hospital.validation.ValidationRules;

public class Patient
{   
    // fields
    private final String patientID;
    private String name;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private String emergencyContact;
    private boolean active;

    // constructor
    public Patient(String patientID,String name,String phone,String address,LocalDate dateOfBirth,String emergencyContact)
    {   
        this.patientID = ValidationRules.identifier(patientID, "Patient ID");
        this.name = NameValidator.requireValid(name, "Patient name");
        this.phone = ValidationRules.phone(phone, "Phone number");
        this.address = ValidationRules.requiredText(address, "Address", 250);
        this.dateOfBirth = ValidationRules.dateOfBirth(dateOfBirth);
        this.emergencyContact = ValidationRules.phone(emergencyContact, "Emergency contact");

        this.active = true;
    }
    
    // Getters
    public String getPatientID(){
        return this.patientID;
    }
    public String getName(){
        return this.name;
    }
    public String getPhone(){
        return this.phone;
    }
    public String getAddress(){
        return this.address;
    }
    public LocalDate getDateOfBirth(){
        return this.dateOfBirth;
    }
    public String getEmergencyContact(){
        return this.emergencyContact;
    }
    public boolean isActive(){
        return this.active;
    }
    
    // setters
    public void setPhone(String newPhone)
    {
        this.phone = ValidationRules.phone(newPhone, "Phone number");
    }

    public void setName(String newName)
    {
        this.name = NameValidator.requireValid(newName, "Patient name");
    }

    public void setDateOfBirth(LocalDate dateOfBirth)
    {
        this.dateOfBirth = ValidationRules.dateOfBirth(dateOfBirth);
    }

    public void setAddress(String newAddress)
    {
        this.address = ValidationRules.requiredText(newAddress, "Address", 250);
    }

    public void setEmergencyContact(String newEmergencyContact)
    {
        this.emergencyContact = ValidationRules.phone(newEmergencyContact, "Emergency contact");
    }

    public void setActive(boolean active)
    {
        this.active = active;
    }

    public void deactivate()
    {
        this.active = false;
    }
    
}
