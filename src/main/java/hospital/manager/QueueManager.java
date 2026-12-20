package hospital.manager;

import hospital.appointment.Appointment;
import hospital.enums.AppointmentStatus;
import hospital.enums.QueueStatus;
import hospital.enums.QueuePriority;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import hospital.persistence.FileHandler;

public class QueueManager {
    private final AppointmentManager appointmentManager;
    private final Map<String, QueueEntry> entries = new LinkedHashMap<>();
    private int nextToken = 1;
    private final FileHandler fileHandler;

    public QueueManager(AppointmentManager appointmentManager) {
        this(appointmentManager, null);
    }

    public QueueManager(AppointmentManager appointmentManager, FileHandler fileHandler) {
        if (appointmentManager == null) {
            throw new IllegalArgumentException("AppointmentManager is required");
        }
        this.appointmentManager = appointmentManager;
        this.fileHandler = fileHandler;
        if (fileHandler != null) for (List<String> row : fileHandler.loadRecords("queue.csv")) {
            QueueEntry entry = new QueueEntry(row.get(0), row.get(1), row.get(2),
                    QueuePriority.valueOf(row.get(3)), LocalDateTime.parse(row.get(4)),
                    QueueStatus.valueOf(row.get(5)));
            entries.put(entry.getToken(), entry);
            if (entry.getToken().startsWith("Q-")) {
                try { nextToken = Math.max(nextToken, Integer.parseInt(entry.getToken().substring(2)) + 1); }
                catch (NumberFormatException ignored) { /* Keep generated tokens valid for custom token formats. */ }
            }
        }
    }

    public void checkInPatient(String appointmentId) {
        Appointment appointment = appointmentManager.getAppointment(appointmentId);
        if (appointment.getState() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException(
                    "Only booked appointments can check in");
        }

        appointment.transitionTo(AppointmentStatus.CHECKED_IN);
        appointmentManager.persist();
        assignToken(appointmentId);
    }

    public String assignToken(String appointmentId) {
        return assignToken(appointmentId, QueuePriority.NORMAL);
    }

    public String assignToken(String appointmentId, QueuePriority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Queue priority is required");
        }
        Appointment appointment = appointmentManager.getAppointment(appointmentId);
        if (appointment.getState() != AppointmentStatus.CHECKED_IN) {
            throw new IllegalStateException(
                    "Patient must be checked in before receiving a token");
        }

        for (QueueEntry entry : entries.values()) {
            if (entry.getAppointmentId().equals(appointmentId)) {
                return entry.getToken();
            }
        }

        String token = "Q-" + nextToken++;
        entries.put(token, new QueueEntry(token, appointmentId,
                appointment.getDoctor().getDoctorID(), priority,
                LocalDateTime.now(), QueueStatus.WAITING));
        persist();
        return token;
    }

    public QueueEntry callNextPatient(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID is required");
        }
        QueueEntry next = entries.values().stream()
                .filter(entry -> entry.getDoctorId().equals(doctorId)
                        && entry.getStatus() == QueueStatus.WAITING)
                .sorted((left, right) -> {
                    int priorityOrder = Integer.compare(
                            right.getPriority().ordinal(), left.getPriority().ordinal());
                    if (priorityOrder != 0) return priorityOrder;
                    return left.getCheckInTime().compareTo(right.getCheckInTime());
                })
                .findFirst().orElse(null);
        if (next == null) return null;
        next.setStatus(QueueStatus.CALLED);
        persist();
        return next;
    }

    public void markNoShow(String appointmentId) {
        Appointment appointment = appointmentManager.getAppointment(appointmentId);
        QueueEntry entry = findEntry(appointmentId);

        if (entry == null || (entry.getStatus() != QueueStatus.WAITING
                && entry.getStatus() != QueueStatus.CALLED)) {
            throw new IllegalStateException(
                    "Patient is not waiting in the queue");
        }

        entry.setStatus(QueueStatus.NO_SHOW);
        appointment.transitionTo(AppointmentStatus.NO_SHOW);
        appointmentManager.persist();
        persist();
    }

    public List<QueueEntry> getWaitingQueue(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID is required");
        }
        List<QueueEntry> result = new ArrayList<>();
        for (QueueEntry entry : entries.values()) {
            if (entry.getDoctorId().equals(doctorId)
                    && entry.getStatus() == QueueStatus.WAITING) {
                result.add(entry);
            }
        }
        return result;
    }

    public int countWaitingPatients() {
        int count = 0;
        for (QueueEntry entry : entries.values()) {
            if (entry.getStatus() == QueueStatus.WAITING) count++;
        }
        return count;
    }

    public List<QueueEntry> getAllEntries() { return new ArrayList<>(entries.values()); }

    public boolean recordNoResponse(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Queue token is required");
        }
        QueueEntry entry = entries.get(token);
        if (entry == null || entry.getStatus() != QueueStatus.CALLED) return false;
        markNoShow(entry.getAppointmentId());
        return true;
    }

    private QueueEntry findEntry(String appointmentId) {
        for (QueueEntry entry : entries.values()) {
            if (entry.getAppointmentId().equals(appointmentId)) {
                return entry;
            }
        }
        return null;
    }

    private void persist() {
        if (fileHandler == null) return;
        List<List<String>> rows = new ArrayList<>();
        for (QueueEntry entry : entries.values()) rows.add(List.of(entry.getToken(),
                entry.getAppointmentId(), entry.getDoctorId(), entry.getPriority().name(),
                entry.getCheckInTime().toString(), entry.getStatus().name()));
        fileHandler.saveRecords("queue.csv", rows);
    }

}
