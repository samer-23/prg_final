package hospital.manager;

import hospital.department.Department;
import hospital.users.Doctor;
import hospital.appointment.Appointment;
import hospital.persistence.FileHandler;

import java.util.ArrayList;
import java.util.List;

public class DoctorManager {
    private final List<Doctor> doctors = new ArrayList<>();
    private final List<Department> departments = new ArrayList<>();
    private AppointmentManager appointmentManager;
    private final FileHandler fileHandler;

    public DoctorManager(AppointmentManager appointmentManager) {
        this(appointmentManager, null);
    }

    public DoctorManager(AppointmentManager appointmentManager, FileHandler fileHandler) {
        if (appointmentManager == null) {
            throw new IllegalArgumentException("AppointmentManager is required");
        }
        this.appointmentManager = appointmentManager;
        this.fileHandler = fileHandler;
        if (fileHandler != null) {
            departments.addAll(fileHandler.loadDepartments());
            doctors.addAll(fileHandler.loadDoctors());
        }
    }

    public void addDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor is required");
        }
        if (findById(doctor.getDoctorID()) != null) {
            throw new IllegalArgumentException("Doctor ID already exists");
        }
        if (!doctor.isActive()) {
            throw new IllegalArgumentException("Cannot add an inactive doctor");
        }
        doctors.add(doctor);
        persist();
    }

    public void updateDoctor(String doctorId, Doctor details) {
        if (details == null) {
            throw new IllegalArgumentException("Doctor details are required");
        }

        Doctor existing = getRequiredDoctor(doctorId);
        existing.setName(details.getName());
        existing.setSpecialty(details.getSpecialty());
        existing.setConsultationFee(details.getConsultationFee());
        existing.setDepartment(details.getDepartment());
        persist();
    }

    public void deactivateDoctor(String doctorId) {
        getRequiredDoctor(doctorId).deactivate();
        persist();
    }

    public void activateDoctor(String doctorId) {
        getRequiredDoctor(doctorId).activate();
        persist();
    }

    public void addDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department is required");
        }
        if (findDepartmentById(department.getDepartmentID()) != null) {
            throw new IllegalArgumentException("Department ID already exists");
        }
        for (Department existing : departments) {
            if (existing.getName().equalsIgnoreCase(department.getName()))
                throw new IllegalArgumentException("Department name already exists");
        }
        departments.add(department);
        persist();
    }

    public void deleteDepartment(String departmentId) {
        Department department = findDepartmentById(departmentId);
        if (department == null) throw new IllegalArgumentException("Department not found: " + departmentId);
        for (Doctor doctor : doctors) {
            if (doctor.getDepartment().getDepartmentID().equals(departmentId))
                throw new IllegalStateException("Cannot delete a department assigned to a doctor");
        }
        departments.remove(department);
        persist();
    }

    public List<Appointment> getDoctorSchedule(String doctorId) {
        getRequiredDoctor(doctorId);
        if (appointmentManager == null) throw new IllegalStateException("AppointmentManager is not connected");
        return appointmentManager.getDoctorAppointments(doctorId);
    }

    public void connectAppointmentManager(AppointmentManager appointmentManager) {
        if (appointmentManager == null) throw new IllegalArgumentException("AppointmentManager is required");
        this.appointmentManager = appointmentManager;
    }

    public Doctor findDoctor(String doctorId) {
        return getRequiredDoctor(doctorId);
    }

    public List<Doctor> getAllDoctors() { return new ArrayList<>(doctors); }

    public List<Department> getAllDepartments() { return new ArrayList<>(departments); }

    private Doctor getRequiredDoctor(String doctorId) {
        Doctor doctor = findById(doctorId);
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor not found: " + doctorId);
        }
        return doctor;
    }

    private Doctor findById(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            return null;
        }

        for (Doctor doctor : doctors) {
            if (doctor.getDoctorID().equals(doctorId)) {
                return doctor;
            }
        }

        return null;
    }

    private Department findDepartmentById(String departmentId) {
        if (departmentId == null || departmentId.isBlank()) {
            return null;
        }

        for (Department department : departments) {
            if (department.getDepartmentID().equals(departmentId)) {
                return department;
            }
        }

        return null;
    }

    private void persist() {
        if (fileHandler != null) {
            fileHandler.saveDepartments(departments);
            fileHandler.saveDoctors(doctors);
        }
    }
}
