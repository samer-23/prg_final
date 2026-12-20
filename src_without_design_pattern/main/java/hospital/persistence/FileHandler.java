package hospital.persistence;

import hospital.department.Department;
import hospital.patient.Patient;
import hospital.users.Doctor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

/** CSV file persistence for hospital patients, departments, and doctors. */
public final class FileHandler {
    private final Path dataDirectory;

    public FileHandler() { this(Path.of("data")); }

    public FileHandler(Path dataDirectory) {
        if (dataDirectory == null) throw new IllegalArgumentException("Data directory is required");
        this.dataDirectory = dataDirectory;
    }

    public Path getDataDirectory() { return dataDirectory; }

    /** Writes ordinary text records as encoded CSV fields. */
    public void saveRecords(String fileName, List<List<String>> records) {
        if (fileName == null || fileName.isBlank() || records == null)
            throw new IllegalArgumentException("File name and records are required");
        List<String> rows = new ArrayList<>();
        rows.add("record");
        for (List<String> record : records) {
            if (record == null) throw new IllegalArgumentException("Record cannot be null");
            rows.add(row(record.toArray(new String[0])));
        }
        write(fileName, rows);
    }

    /** Reads encoded CSV records. Each returned row contains plain text fields. */
    public List<List<String>> loadRecords(String fileName) {
        if (fileName == null || fileName.isBlank())
            throw new IllegalArgumentException("File name is required");
        Path file = dataDirectory.resolve(fileName);
        if (!Files.exists(file)) return Collections.emptyList();
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<List<String>> result = new ArrayList<>();
            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) continue;
                String[] encoded = lines.get(index).split(",", -1);
                List<String> record = new ArrayList<>();
                for (String field : encoded) record.add(decode(field));
                result.add(record);
            }
            return result;
        } catch (IOException | IllegalArgumentException exception) {
            throw new IllegalStateException("Failed to load " + fileName, exception);
        }
    }

    public void savePatients(List<Patient> patients) {
        if (patients == null) throw new IllegalArgumentException("Patients cannot be null");
        List<String> rows = new ArrayList<>();
        rows.add("patientId,name,phone,address,dateOfBirth,emergencyContact,active");
        for (Patient patient : patients) {
            if (patient == null) throw new IllegalArgumentException("Patient cannot be null");
            rows.add(row(patient.getPatientID(), patient.getName(), patient.getPhone(),
                    patient.getAddress(), patient.getDateOfBirth().toString(),
                    patient.getEmergencyContact(), Boolean.toString(patient.isActive())));
        }
        write("patients.csv", rows);
    }

    public List<Patient> loadPatients() {
        List<Patient> result = new ArrayList<>();
        for (String[] row : read("patients.csv", 7)) {
            Patient patient = new Patient(row[0], row[1], row[2], row[3],
                    LocalDate.parse(row[4]), row[5]);
            if (!Boolean.parseBoolean(row[6])) patient.deactivate();
            result.add(patient);
        }
        return result;
    }

    public void saveDepartments(List<Department> departments) {
        if (departments == null) throw new IllegalArgumentException("Departments cannot be null");
        List<String> rows = new ArrayList<>();
        rows.add("departmentId,name");
        for (Department department : departments) {
            if (department == null) throw new IllegalArgumentException("Department cannot be null");
            rows.add(row(department.getDepartmentID(), department.getName()));
        }
        write("departments.csv", rows);
    }

    public List<Department> loadDepartments() {
        List<Department> result = new ArrayList<>();
        for (String[] row : read("departments.csv", 2)) result.add(new Department(row[0], row[1]));
        return result;
    }

    public void saveDoctors(List<Doctor> doctors) {
        if (doctors == null) throw new IllegalArgumentException("Doctors cannot be null");
        List<String> rows = new ArrayList<>();
        rows.add("userId,userName,passwordHash,doctorId,name,specialty,fee,departmentId,active");
        for (Doctor doctor : doctors) {
            if (doctor == null) throw new IllegalArgumentException("Doctor cannot be null");
            rows.add(row(doctor.getUserID(), doctor.getUserName(), doctor.getPasswordHash(),
                    doctor.getDoctorID(), doctor.getName(), doctor.getSpecialty(),
                    Double.toString(doctor.getConsultationFee()),
                    doctor.getDepartment().getDepartmentID(), Boolean.toString(doctor.isActive())));
        }
        write("doctors.csv", rows);
    }

    public List<Doctor> loadDoctors() {
        Map<String, Department> departments = new HashMap<>();
        for (Department department : loadDepartments()) departments.put(department.getDepartmentID(), department);
        List<Doctor> result = new ArrayList<>();
        for (String[] row : read("doctors.csv", 9)) {
            Department department = departments.get(row[7]);
            if (department == null) throw new IllegalStateException("Missing department " + row[7] + " for doctor " + row[3]);
            Doctor doctor = new Doctor(row[0], row[1], row[2], row[3], row[4], row[5],
                    Double.parseDouble(row[6]), department);
            if (!Boolean.parseBoolean(row[8])) doctor.deactivate();
            result.add(doctor);
        }
        return result;
    }

    private void write(String filename, List<String> rows) {
        Path target = dataDirectory.resolve(filename);
        Path temporary = dataDirectory.resolve(filename + ".tmp");
        try {
            Files.createDirectories(dataDirectory);
            Files.write(temporary, rows, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            try { Files.deleteIfExists(temporary); } catch (IOException cleanup) { exception.addSuppressed(cleanup); }
            throw new IllegalStateException("Failed to save " + filename, exception);
        }
    }

    private List<String[]> read(String filename, int expectedFields) {
        Path file = dataDirectory.resolve(filename);
        if (!Files.exists(file)) return new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<String[]> result = new ArrayList<>();
            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) continue;
                String[] encoded = lines.get(index).split(",", -1);
                if (encoded.length != expectedFields) {
                    throw new IllegalStateException("Malformed " + filename + " row " + (index + 1));
                }
                String[] decoded = new String[expectedFields];
                for (int field = 0; field < expectedFields; field++) decoded[field] = decode(encoded[field]);
                result.add(decoded);
            }
            return result;
        } catch (IOException | IllegalArgumentException exception) {
            throw new IllegalStateException("Failed to load " + filename, exception);
        }
    }

    private static String row(String... fields) {
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < fields.length; index++) {
            if (index > 0) result.append(',');
            result.append(encode(fields[index]));
        }
        return result.toString();
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
