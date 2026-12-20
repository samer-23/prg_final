package hospital;

import hospital.manager.AppointmentManager;
import hospital.manager.BillingManager;
import hospital.manager.ConsultationManager;
import hospital.manager.DoctorManager;
import hospital.manager.PatientManager;
import hospital.manager.PharmacyManager;
import hospital.manager.QueueManager;
import hospital.manager.ReportManager;
import hospital.persistence.FileHandler;

import java.nio.file.Path;

/** Application entry point and composition root for the hospital services. */
public final class HospitalApplication {
    private static final int DEFAULT_APPOINTMENT_DURATION_MINUTES = 30;

    private HospitalApplication() { }

    public static Hospital create(Path dataDirectory) {
        FileHandler files = new FileHandler(dataDirectory);

        PatientManager patients = new PatientManager(files);

        // DoctorManager needs an AppointmentManager at construction time.
        // It is connected to the real, persistent manager immediately below.
        AppointmentManager initialAppointments =
                new AppointmentManager(DEFAULT_APPOINTMENT_DURATION_MINUTES);
        DoctorManager doctors = new DoctorManager(initialAppointments, files);

        AppointmentManager appointments = new AppointmentManager(
                DEFAULT_APPOINTMENT_DURATION_MINUTES, files, patients, doctors);
        patients.connectAppointmentManager(appointments);
        doctors.connectAppointmentManager(appointments);

        QueueManager queue = new QueueManager(appointments, files);
        ConsultationManager consultations = new ConsultationManager(appointments, files);
        PharmacyManager pharmacy = new PharmacyManager(files);
        BillingManager billing = new BillingManager(appointments, files);
        ReportManager reports = new ReportManager(patients, appointments, queue,
                consultations, billing, pharmacy);

        return new Hospital(patients, doctors, appointments, queue, consultations,
                pharmacy, billing, reports);
    }

    private static Path defaultDataDirectory() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isBlank())
            return Path.of(appData, "SmartHospital", "data");
        return Path.of(System.getProperty("user.home"), ".smart-hospital", "data");
    }

    public static void main(String[] args) {
        Path dataDirectory = args.length == 0 ? defaultDataDirectory() : Path.of(args[0]);
        javax.swing.SwingUtilities.invokeLater(() -> {
            System.setProperty("hospital.dataDirectory", dataDirectory.toString());
            new hospital.gui.LoginFrame().setVisible(true);
        });
    }
}
