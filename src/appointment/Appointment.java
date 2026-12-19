package appointment;
import patient.Patient;
import Users.Doctor;
import java.time.LocalDateTime;

public class Appointment
{   
    private Patient patient;
    private Doctor doctor;
    private String appointmentID;
    private LocalDateTime dateTime;
    private int durationMinutes;
    private AppointmentStatus state;

    public Appointment(Patient patient,Doctor doctor,String appointmentID,LocalDateTime dateTime,int durationMinutes)
    {   
        if(patient==null)
            throw new IllegalArgumentException("Invalid Patient Data");
        this.patient = patient;
        if(doctor==null)
            throw new IllegalArgumentException("Invalid Doctor Data");
        this.doctor = doctor;
        if(appointmentID==null || appointmentID.isBlank())
            throw new IllegalArgumentException("Invalid Appointment ID");
        this.appointmentID = appointmentID;
        if(dateTime==null)
            throw new IllegalArgumentException("Invalid Date Time");
        this.dateTime = dateTime;
        if(durationMinutes <= 0)
            throw new IllegalArgumentException("Invalid Durations");
        this.durationMinutes = durationMinutes;
        this.state = AppointmentStatus.BOOKED;
    }

    public Patient getPatient(){
        return this.patient;
    }
    public Doctor getDoctor(){
        return this.doctor;
    }
    public String getAppointmentID(){
        return this.appointmentID;
    }
    public LocalDateTime getDateTime(){
        return this.dateTime;
    }
    public int getDurationMinutes(){
        return this.durationMinutes;
    }
    public AppointmentStatus getState(){
        return this.state;
    }

    public void setDateTime(LocalDateTime dateTime)
    {
        if(dateTime==null)
            throw new IllegalArgumentException("Invalid Date Time");
        this.dateTime = dateTime;
    }
    public void setDurationMinutes(int durationMinutes)
    {
        if(durationMinutes <= 0)
            throw new IllegalArgumentException("Invalid Durations");
        this.durationMinutes = durationMinutes;
    }
}