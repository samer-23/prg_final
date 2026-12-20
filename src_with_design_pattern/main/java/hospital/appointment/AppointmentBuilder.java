package hospital.appointment;
import hospital.patient.Patient;
import hospital.users.Doctor;
import hospital.enums.AppointmentStatus;
import java.time.LocalDateTime;
public class AppointmentBuilder 
{
    private Patient patient;
    private Doctor doctor;
    private String appointmentID;
    private LocalDateTime dateTime;
    private int durationMinutes;

    public AppointmentBuilder withPatient(Patient patient)
    {
        this.patient = patient;
        return this;
    }
    public AppointmentBuilder withDoctor(Doctor doctor)
    {
        this.doctor = doctor;
        return this;
    }
    public AppointmentBuilder withAppointmentID(String appointmentID)
    {
        this.appointmentID = appointmentID;
        return this;
    }
    public AppointmentBuilder withDateTime(LocalDateTime dateTime)
    {
        this.dateTime = dateTime;
        return this;
    }
    public AppointmentBuilder withDuration(int durationMinutes)
    {
        this.durationMinutes = durationMinutes;
        return this;
    }
    public Appointment build()
    {
        return new Appointment(this.patient,
                                this.doctor,
                                this.appointmentID,
                                this.dateTime,
                                this.durationMinutes,
                                AppointmentStatus.BOOKED);
    }

}
