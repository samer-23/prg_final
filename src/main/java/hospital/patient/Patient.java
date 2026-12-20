package hospital.patient;
import java.time.LocalDate;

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
        if(patientID==null || patientID.isBlank())
            throw new IllegalArgumentException("Invalid ID");
        this.patientID = patientID;
        if(name==null || name.isBlank())
            throw new IllegalArgumentException("Invalid Name");
        this.name = name;

        if(phone==null || phone.isBlank())
            throw new IllegalArgumentException("Invalid Number of Phone");
        this.phone = phone;

        if(address==null || address.isBlank())
            throw new IllegalArgumentException("Invalid Address");
        this.address = address;

        if(dateOfBirth==null || dateOfBirth.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Invalid Date Of Birth");
        this.dateOfBirth = dateOfBirth;

        if(emergencyContact==null || emergencyContact.isBlank())
            throw new IllegalArgumentException("Invalid Emergency Contact");
        this.emergencyContact = emergencyContact;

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
        if(newPhone==null || newPhone.isBlank())
            throw new IllegalArgumentException("Invalid Number of Phone");
        this.phone = newPhone;
    }

    public void setName(String newName)
    {
        if(newName==null || newName.isBlank())
            throw new IllegalArgumentException("Invalid Name");
        this.name = newName;
    }

    public void setDateOfBirth(LocalDate dateOfBirth)
    {
        if(dateOfBirth==null || dateOfBirth.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Invalid Date Of Birth");
        this.dateOfBirth = dateOfBirth;
    }

    public void setAddress(String newAddress)
    {
        if(newAddress==null || newAddress.isBlank())
            throw new IllegalArgumentException("Invalid Address");
        this.address = newAddress;
    }

    public void setEmergencyContact(String newEmergencyContact)
    {
        if(newEmergencyContact==null || newEmergencyContact.isBlank())
            throw new IllegalArgumentException("Invalid Emergency Contact");
        this.emergencyContact = newEmergencyContact;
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
