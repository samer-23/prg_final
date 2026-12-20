package hospital.manager;

import hospital.enums.QueuePriority;
import hospital.enums.QueueStatus;
import java.time.Duration;
import java.time.LocalDateTime;

/** A patient's place in the waiting queue. */
public final class QueueEntry {
    private final String token;
    private final String appointmentId;
    private final String doctorId;
    private final QueuePriority priority;
    private final LocalDateTime checkInTime;
    private QueueStatus status;

    public QueueEntry(String token, String appointmentId, String doctorId,
                      QueuePriority priority, LocalDateTime checkInTime,
                      QueueStatus status) {
        if (token == null || token.isBlank() || appointmentId == null || appointmentId.isBlank()
                || doctorId == null || doctorId.isBlank()
                || checkInTime == null || status == null) {
            throw new IllegalArgumentException("Queue entry fields are required");
        }
        this.token = token;
        this.appointmentId = appointmentId;
        this.doctorId = doctorId;
        this.priority = priority;
        this.checkInTime = checkInTime;
        this.status = status;
    }

    public String getToken() { return token; }
    public String getAppointmentId() { return appointmentId; }
    public String getDoctorId() { return doctorId; }
    public QueuePriority getPriority() { return priority; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public QueueStatus getStatus() { return status; }
    public void setStatus(QueueStatus status) {
        if (status == null) throw new IllegalArgumentException("Queue status is required");
        this.status = status;
    }
    public long getWaitMinutes() {
        return Duration.between(checkInTime, LocalDateTime.now()).toMinutes();
    }
}
