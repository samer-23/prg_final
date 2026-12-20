package hospital.patient;
import java.time.LocalDate;

public class PatientBuilder 
{
    private String patientID;
    private String name;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private String emergencyContact;

    public PatientBuilder withPatientID(String patientID)
    {
        this.patientID = patientID;
        return this;
    }
    public PatientBuilder withName(String name)
    {
        this.name = name;
        return this;
    }
    public PatientBuilder withPhone(String phone)
    {
        this.phone = phone;
        return this;
    }
    public PatientBuilder withAddress(String address)
    {
        this.address = address;
        return this;
    }
    public PatientBuilder withDateOfBirth(LocalDate dateOfBirth)
    {
        this.dateOfBirth = dateOfBirth;
        return this;
    }
    public PatientBuilder withEmergencyContact(String emergencyContact)
    {
        this.emergencyContact = emergencyContact;
        return this;
    }
    public Patient build()
    {
        return new Patient(this.patientID, this.name, this.phone, this.address, this.dateOfBirth, this.emergencyContact);
    }
}
