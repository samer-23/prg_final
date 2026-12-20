package hospital.gui.panels;

import hospital.Hospital;
import hospital.designpattern.CommandInvoker;
import hospital.designpattern.PaymentMethodFactory;
import hospital.designpattern.RecordPaymentCommand;
import hospital.appointment.Appointment;
import hospital.department.Department;
import hospital.enums.QueueStatus;
import hospital.gui.HospitalIcon;
import hospital.manager.QueueEntry;
import hospital.model.Consultation;
import hospital.model.Invoice;
import hospital.model.Medication;
import hospital.model.Money;
import hospital.model.Prescription;
import hospital.model.VitalSigns;
import hospital.patient.Patient;
import hospital.users.Doctor;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.time.format.SignStyle;
import java.util.Locale;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Reference-style panels connected to the hospital managers. */
public final class HospitalPanels {
    private static final DateTimeFormatter FLEXIBLE_DATE = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4).appendLiteral('-')
            .appendValue(ChronoField.MONTH_OF_YEAR, 1, 2, SignStyle.NOT_NEGATIVE).appendLiteral('-')
            .appendValue(ChronoField.DAY_OF_MONTH, 1, 2, SignStyle.NOT_NEGATIVE)
            .toFormatter(Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);

    private HospitalPanels() { }

    public static HospitalModulePanel patients(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Patient Directory", HospitalIcon.Type.PATIENTS,
                "Patient ID", "Name", "Phone", "Date of Birth", "Status");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Patient p : h.getPatientManager().getAllPatients()) rows.add(new Object[]{p.getPatientID(),
                    p.getName(), p.getPhone(), p.getDateOfBirth(), p.isActive() ? "Active" : "Inactive"});
            panel.setRows(rows);
        };
        panel.addAction("Add Patient", HospitalIcon.Type.PLUS, e -> {
            String id = ask("Patient ID:"); if (id == null) return;
            String name = ask("Full name:"); if (name == null) return;
            String phone = ask("Phone:"); if (phone == null) return;
            String address = ask("Address:"); if (address == null) return;
            String dob = ask("Date of birth (yyyy-M-d or yyyy-MM-dd):"); if (dob == null) return;
            String emergency = ask("Emergency contact:"); if (emergency == null) return;
            try {
                h.getPatientManager().registerPatient(new Patient(id, name, phone, address,
                        parseDate(dob), emergency));
                refresh.run(); success("Patient added.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Deactivate", HospitalIcon.Type.TRASH, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try { h.getPatientManager().deactivatePatient(id); refresh.run(); success("Patient deactivated."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Reactivate", HospitalIcon.Type.PLUS, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try { h.getPatientManager().activatePatient(id); refresh.run(); success("Patient reactivated."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Search", HospitalIcon.Type.PATIENTS, e -> {
            String query = ask("Search by ID, name, or phone:"); if (query == null) { refresh.run(); return; }
            List<Object[]> rows = new ArrayList<>();
            for (Patient p : h.getPatientManager().searchPatients(query)) rows.add(new Object[]{p.getPatientID(),
                    p.getName(), p.getPhone(), p.getDateOfBirth(), p.isActive() ? "Active" : "Inactive"});
            panel.setRows(rows);
        });
        panel.addSecondaryAction("Update", HospitalIcon.Type.DOCTOR, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try {
                Patient old = h.getPatientManager().findPatient(id);
                JTextField name = new JTextField(old.getName(), 22);
                JTextField phone = new JTextField(old.getPhone(), 22);
                JTextField address = new JTextField(old.getAddress(), 22);
                JTextField dob = new JTextField(old.getDateOfBirth().toString(), 22);
                JTextField emergency = new JTextField(old.getEmergencyContact(), 22);
                JPanel form = editForm(
                        "Patient ID:", new JLabel(old.getPatientID()),
                        "Name:", name,
                        "Phone:", phone,
                        "Address:", address,
                        "Date of birth:", dob,
                        "Emergency contact:", emergency,
                        "Status:", new JLabel(old.isActive() ? "Active" : "Inactive"));
                if (JOptionPane.showConfirmDialog(panel, form, "Update patient",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
                h.getPatientManager().updatePatient(id, new Patient(id, name.getText(), phone.getText(),
                        address.getText(), parseDate(dob.getText()), emergency.getText()));
                refresh.run(); success("Patient updated.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run();
        return panel;
    }

    public static HospitalModulePanel departments(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Department Management", HospitalIcon.Type.HOSPITAL,
                "Department ID", "Department Name");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Department d : h.getDoctorManager().getAllDepartments()) rows.add(new Object[]{d.getDepartmentID(), d.getName()});
            panel.setRows(rows);
        };
        panel.addAction("Add Department", HospitalIcon.Type.PLUS, e -> {
            String id = ask("Department ID:"); if (id == null) return;
            String name = ask("Department name:"); if (name == null) return;
            try { h.getDoctorManager().addDepartment(new Department(id, name)); refresh.run(); success("Department added."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Delete", HospitalIcon.Type.TRASH, e -> {
            String id = selected(panel, 0); if (id == null) return;
            int answer = JOptionPane.showConfirmDialog(panel,
                    "Delete this department? Departments assigned to doctors cannot be removed.",
                    "Confirm deletion", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
            try { h.getDoctorManager().deleteDepartment(id); refresh.run(); success("Department deleted."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    public static HospitalModulePanel doctors(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Doctor Management", HospitalIcon.Type.DOCTOR,
                "Doctor ID", "Name", "Specialty", "Department", "Fee", "Status");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Doctor d : h.getDoctorManager().getAllDoctors()) rows.add(new Object[]{d.getDoctorID(), d.getName(),
                    d.getSpecialty(), d.getDepartment().getName(), d.getConsultationFee(), d.isActive() ? "Active" : "Inactive"});
            panel.setRows(rows);
        };
        panel.addAction("Add Doctor", HospitalIcon.Type.PLUS, e -> {
            String id = ask("Doctor ID:"); if (id == null) return;
            String name = ask("Doctor name:"); if (name == null) return;
            String specialty = ask("Specialty:"); if (specialty == null) return;
            String feeText = ask("Consultation fee:"); if (feeText == null) return;
            List<Department> departments = h.getDoctorManager().getAllDepartments();
            if (departments.isEmpty()) { JOptionPane.showMessageDialog(panel, "Add a department first."); return; }
            Department department = chooseDepartment(panel, departments, departments.get(0));
            if (department == null) return;
            try { double fee = Double.parseDouble(feeText);
                h.getDoctorManager().addDoctor(new Doctor("USR-" + id, id.toLowerCase(), "change-me", id, name,
                        specialty, fee, department)); refresh.run(); success("Doctor added.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Deactivate", HospitalIcon.Type.TRASH, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try { h.getDoctorManager().deactivateDoctor(id); refresh.run(); success("Doctor deactivated."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Reactivate", HospitalIcon.Type.PLUS, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try { h.getDoctorManager().activateDoctor(id); refresh.run(); success("Doctor reactivated."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Update", HospitalIcon.Type.DOCTOR, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try {
                Doctor old = h.getDoctorManager().findDoctor(id);
                List<Department> departments = h.getDoctorManager().getAllDepartments();
                if (departments.isEmpty()) { JOptionPane.showMessageDialog(panel, "Add a department first."); return; }
                JTextField name = new JTextField(old.getName(), 22);
                JTextField specialty = new JTextField(old.getSpecialty(), 22);
                JTextField fee = new JTextField(Double.toString(old.getConsultationFee()), 22);
                JComboBox<Department> department = departmentChoices(departments, old.getDepartment());
                JPanel form = editForm(
                        "Doctor ID:", new JLabel(old.getDoctorID()),
                        "Name:", name,
                        "Specialty:", specialty,
                        "Consultation fee:", fee,
                        "Department:", department,
                        "Status:", new JLabel(old.isActive() ? "Active" : "Inactive"));
                if (JOptionPane.showConfirmDialog(panel, form, "Update doctor",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
                Department selectedDepartment = (Department) department.getSelectedItem();
                if (selectedDepartment == null) return;
                h.getDoctorManager().updateDoctor(id, new Doctor(old.getUserID(), old.getUserName(),
                        old.getPasswordHash(), id, name.getText(), specialty.getText(),
                        Double.parseDouble(fee.getText().trim()), selectedDepartment));
                refresh.run(); success("Doctor updated.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    public static HospitalModulePanel appointments(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Appointment Scheduling", HospitalIcon.Type.APPOINTMENT,
                "Appointment ID", "Patient", "Doctor", "Date and Time", "Status");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Appointment a : h.getAppointmentManager().getAllAppointments()) rows.add(new Object[]{a.getAppointmentID(),
                    a.getPatient().getName(), a.getDoctor().getName(), a.getDateTime(), a.getState()});
            panel.setRows(rows);
        };
        panel.addAction("Book Appointment", HospitalIcon.Type.PLUS, e -> {
            String patientId = ask("Patient ID:"); if (patientId == null) return;
            String doctorId = ask("Doctor ID:"); if (doctorId == null) return;
            String time = ask("Date/time (yyyy-MM-dd HH:mm):"); if (time == null) return;
            try { h.getAppointmentManager().bookAppointment(h.getPatientManager().findPatient(patientId),
                    h.getDoctorManager().findDoctor(doctorId), LocalDateTime.parse(time.replace(' ', 'T')));
                refresh.run(); success("Appointment booked.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Cancel", HospitalIcon.Type.TRASH, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try { h.getAppointmentManager().cancelAppointment(id); refresh.run(); success("Appointment cancelled."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Reschedule", HospitalIcon.Type.DOCTOR, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try {
                Appointment old = h.getAppointmentManager().getAppointment(id);
                JTextField time = new JTextField(old.getDateTime().toString().replace('T', ' '), 22);
                JPanel form = editForm(
                        "Appointment ID:", new JLabel(old.getAppointmentID()),
                        "Patient:", new JLabel(old.getPatient().getName()),
                        "Doctor:", new JLabel(old.getDoctor().getName()),
                        "Current status:", new JLabel(old.getState().toString()),
                        "Date and time:", time);
                if (JOptionPane.showConfirmDialog(panel, form, "Update appointment",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
                h.getAppointmentManager().rescheduleAppointment(id,
                        LocalDateTime.parse(time.getText().trim().replace(' ', 'T')));
                refresh.run(); success("Appointment rescheduled."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    public static HospitalModulePanel queue(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Live Patient Queue", HospitalIcon.Type.QUEUE,
                "Token", "Appointment", "Doctor ID", "Priority", "Checked In", "Status");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (QueueEntry q : h.getQueueManager().getAllEntries()) rows.add(new Object[]{q.getToken(), q.getAppointmentId(),
                    q.getDoctorId(), q.getPriority(), q.getCheckInTime(), q.getStatus()});
            panel.setRows(rows);
        };
        panel.addAction("Check In", HospitalIcon.Type.PLUS, e -> {
            String id = ask("Appointment ID:"); if (id == null) return;
            try { h.getQueueManager().checkInPatient(id); refresh.run(); success("Patient checked in."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Call Next", HospitalIcon.Type.DOCTOR, e -> {
            String doctorId = ask("Doctor ID:"); if (doctorId == null) return;
            try { QueueEntry q = h.getQueueManager().callNextPatient(doctorId);
                if (q == null) JOptionPane.showMessageDialog(panel, "No patient is waiting.");
                else JOptionPane.showMessageDialog(panel, "Called token " + q.getToken());
                refresh.run();
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Mark No Show", HospitalIcon.Type.TRASH, e -> {
            String appointmentId = selected(panel, 1); if (appointmentId == null) return;
            try { h.getQueueManager().markNoShow(appointmentId); refresh.run(); success("Marked as no-show."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    public static HospitalModulePanel consultations(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Consultation Workspace", HospitalIcon.Type.MEDICAL,
                "Consultation ID", "Appointment ID", "Date", "Diagnosis", "Status");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Patient p : h.getPatientManager().getAllPatients()) for (Consultation c : h.getConsultationManager().openMedicalFile(p.getPatientID()))
                rows.add(new Object[]{c.getConsultationId(), c.getAppointmentId(), c.getConsultationDate(),
                        c.getDiagnosis() == null ? "" : c.getDiagnosis(), c.isCompleted() ? "Completed" : "Open"});
            panel.setRows(rows);
        };
        panel.addAction("Record Diagnosis", HospitalIcon.Type.PLUS, e -> {
            String id = ask("Appointment ID:"); if (id == null) return;
            String symptoms = ask("Symptoms:"); if (symptoms == null) return;
            String diagnosis = ask("Diagnosis:"); if (diagnosis == null) return;
            String notes = ask("Notes:"); if (notes == null) return;
            try { h.getConsultationManager().recordDiagnosis(id, symptoms, diagnosis, notes); refresh.run(); success("Diagnosis recorded."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Request Test", HospitalIcon.Type.MEDICAL, e -> {
            String id = ask("Appointment ID:"); if (id == null) return;
            String test = ask("Test name:"); if (test == null) return;
            try { h.getConsultationManager().requestTest(id, test); refresh.run(); success("Test requested."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Prescribe Medication", HospitalIcon.Type.PHARMACY, e -> {
            String appointmentId = ask("Appointment ID:"); if (appointmentId == null) return;
            String medicationId = ask("Medication ID:"); if (medicationId == null) return;
            String dosage = ask("Dosage:"); if (dosage == null) return;
            String frequency = ask("Frequency:"); if (frequency == null) return;
            String duration = ask("Duration in days:"); if (duration == null) return;
            String quantity = ask("Prescribed quantity:"); if (quantity == null) return;
            String instructions = ask("Instructions:"); if (instructions == null) return;
            try {
                Consultation c = h.getConsultationManager().openMedicalFile(
                        h.getAppointmentManager().getAppointment(appointmentId).getPatient().getPatientID())
                        .stream().filter(item -> item.getAppointmentId().equals(appointmentId)).findFirst().orElse(null);
                if (c == null) {
                    h.getConsultationManager().recordDiagnosis(appointmentId, "Not recorded", "Pending", "");
                    c = h.getConsultationManager().openMedicalFile(
                            h.getAppointmentManager().getAppointment(appointmentId).getPatient().getPatientID())
                            .stream().filter(item -> item.getAppointmentId().equals(appointmentId)).findFirst().orElseThrow();
                }
                h.getConsultationManager().createPrescription(c.getConsultationId(), medicationId, dosage,
                        frequency, Integer.parseInt(duration), instructions, Integer.parseInt(quantity));
                h.getPharmacyManager().addPrescription(c.getPrescriptions().get(c.getPrescriptions().size() - 1));
                refresh.run(); success("Prescription created.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Record Vitals", HospitalIcon.Type.MEDICAL, e -> {
            String id = ask("Appointment ID:"); if (id == null) return;
            try { String bp = ask("Blood pressure:"); if (bp == null) return;
                int pulse = Integer.parseInt(ask("Heart rate:") );
                double temp = Double.parseDouble(ask("Temperature (C):"));
                int oxygen = Integer.parseInt(ask("Oxygen saturation:") );
                h.getConsultationManager().recordVitals(id, new VitalSigns(bp, pulse, temp, oxygen));
                refresh.run(); success("Vitals recorded.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Complete", HospitalIcon.Type.REFRESH, e -> {
            String id = selected(panel, 1); if (id == null) return;
            try {
                var appointment = h.getAppointmentManager().getAppointment(id);
                if (appointment.getState() == hospital.enums.AppointmentStatus.BOOKED)
                    h.getAppointmentManager().updateStatus(id, hospital.enums.AppointmentStatus.CHECKED_IN);
                if (h.getAppointmentManager().getAppointment(id).getState() == hospital.enums.AppointmentStatus.CHECKED_IN)
                    h.getAppointmentManager().updateStatus(id, hospital.enums.AppointmentStatus.IN_PROGRESS);
                h.getConsultationManager().completeConsultation(id); refresh.run(); success("Consultation completed.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    public static HospitalModulePanel pharmacy(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Pharmacy and Inventory", HospitalIcon.Type.PHARMACY,
                "Medication ID", "Name", "Category", "Stock", "Reorder Level", "Unit Price");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Medication m : h.getPharmacyManager().getAllMedications()) rows.add(new Object[]{m.getMedicationID(),
                    m.getName(), m.getCategory(), m.getStock(), m.getReorderLevel(), m.getUnitPrice().getAmount()});
            panel.setRows(rows);
        };
        panel.addAction("Add Medication", HospitalIcon.Type.PLUS, e -> {
            String id = ask("Medication ID:"); if (id == null) return;
            String name = ask("Name:"); if (name == null) return;
            String category = ask("Category:"); if (category == null) return;
            try { int stock = Integer.parseInt(ask("Initial stock:"));
                int reorder = Integer.parseInt(ask("Reorder level:"));
                BigDecimal price = new BigDecimal(ask("Unit price:"));
                h.getPharmacyManager().addMedication(new Medication(id, name, category, stock, reorder, new Money(price)));
                refresh.run(); success("Medication added.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Restock", HospitalIcon.Type.REFRESH, e -> {
            String id = selected(panel, 0); if (id == null) return;
            try { int stock = Integer.parseInt(ask("Set current stock to:")); h.getPharmacyManager().updateInventory(id, stock);
                refresh.run(); success("Inventory updated."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Remove Medication", HospitalIcon.Type.TRASH, e -> {
            String id = selected(panel, 0); if (id == null) return;
            int answer = JOptionPane.showConfirmDialog(panel,
                    "Remove this medication? Medication linked to a prescription cannot be removed.",
                    "Confirm removal", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
            try { h.getPharmacyManager().removeMedication(id); refresh.run(); success("Medication removed."); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Dispense Prescription", HospitalIcon.Type.MEDICAL, e -> {
            String prescriptionId = ask("Prescription ID:"); if (prescriptionId == null) return;
            try { int quantity = Integer.parseInt(ask("Quantity to dispense:"));
                if (h.getPharmacyManager().dispenseMedication(prescriptionId, quantity)) success("Medication dispensed.");
                else JOptionPane.showMessageDialog(panel, "Not enough medication in stock.", "Out of stock", JOptionPane.WARNING_MESSAGE);
                refresh.run();
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    public static HospitalModulePanel billing(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Billing and Payments", HospitalIcon.Type.BILLING,
                "Invoice ID", "Subtotal", "Discount", "Total", "Paid", "Balance", "State");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Invoice invoice : h.getBillingManager().getAllInvoices()) rows.add(new Object[]{invoice.getInvoiceID(),
                    invoice.getSubTotal().getAmount(), invoice.getDiscount().getAmount(), invoice.getTotal().getAmount(),
                    invoice.getPaidAmount().getAmount(), invoice.getRemainingBalance().getAmount(), invoice.getState()});
            panel.setRows(rows);
        };
        panel.addAction("Generate Invoice", HospitalIcon.Type.PLUS, e -> {
            String appointmentId = ask("Appointment ID:"); if (appointmentId == null) return;
            try { Invoice invoice = h.getBillingManager().generateInvoice(appointmentId); refresh.run();
                JOptionPane.showMessageDialog(panel, "Invoice created: " + invoice.getInvoiceID()); }
            catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Record Cash Payment", HospitalIcon.Type.BILLING, e -> {
            String invoiceId = selected(panel, 0); if (invoiceId == null) return;
            try { BigDecimal amount = new BigDecimal(ask("Payment amount:"));
                new CommandInvoker().execute(new RecordPaymentCommand(h.getBillingManager(), invoiceId,
                        new Money(amount), PaymentMethodFactory.create(PaymentMethodFactory.Type.CASH)));
                refresh.run(); success("Payment recorded.");
            } catch (RuntimeException ex) { error(ex); }
        });
        panel.addSecondaryAction("Refresh", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    public static HospitalModulePanel reports(Hospital h) {
        HospitalModulePanel panel = new HospitalModulePanel("Reports", HospitalIcon.Type.REPORTS,
                "Medication ID", "Medication", "Stock", "Reorder Level", "Status");
        Runnable refresh = () -> {
            List<Object[]> rows = new ArrayList<>();
            for (Medication m : h.getReportManager().getLowStockReport()) rows.add(new Object[]{m.getMedicationID(), m.getName(),
                    m.getStock(), m.getReorderLevel(), "Low stock"});
            panel.setRows(rows);
        };
        panel.addAction("Show Today's Summary", HospitalIcon.Type.DASHBOARD, e -> {
            var s = h.getReportManager().getDashboardSummary();
            JOptionPane.showMessageDialog(panel, "Active patients: " + s.getTotalPatients()
                    + "\nToday's appointments: " + s.getTodaysAppointments()
                    + "\nWaiting patients: " + s.getWaitingPatients()
                    + "\nCompleted consultations: " + s.getCompletedConsultations()
                    + "\nCancellations: " + s.getCancellations()
                    + "\nRevenue today: " + s.getRevenueToday().getAmount()
                    + "\nLow-stock medications: " + s.getLowStockMedicationCount(),
                    "Dashboard summary", JOptionPane.INFORMATION_MESSAGE);
        });
        panel.addSecondaryAction("Refresh Low Stock", HospitalIcon.Type.REFRESH, e -> refresh.run());
        refresh.run(); return panel;
    }

    private static String ask(String label) {
        String value = JOptionPane.showInputDialog(null, label);
        return value == null ? null : value.trim();
    }

    private static Department chooseDepartment(JPanel parent, List<Department> departments,
                                                Department currentDepartment) {
        JComboBox<Department> choices = departmentChoices(departments, currentDepartment);
        int result = JOptionPane.showConfirmDialog(parent, choices, "Select department",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.OK_OPTION ? (Department) choices.getSelectedItem() : null;
    }

    private static JComboBox<Department> departmentChoices(List<Department> departments,
                                                            Department currentDepartment) {
        JComboBox<Department> choices = new JComboBox<>(departments.toArray(new Department[0]));
        ListCellRenderer<? super Department> renderer = (list, department, index, selected, focus) -> {
            JLabel label = new JLabel(department == null ? "" : department.getName());
            label.setOpaque(true);
            label.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 7, 4, 7));
            label.setForeground(selected ? java.awt.Color.WHITE : new java.awt.Color(0x222222));
            label.setBackground(selected ? new java.awt.Color(0xB71C1C) : java.awt.Color.WHITE);
            return label;
        };
        choices.setRenderer(renderer);
        if (currentDepartment != null) {
            for (Department department : departments) {
                if (department.getDepartmentID().equals(currentDepartment.getDepartmentID())) {
                    choices.setSelectedItem(department);
                    break;
                }
            }
        }
        return choices;
    }

    private static JPanel editForm(Object... labelAndComponents) {
        JPanel form = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 4, 6, 4));
        for (int i = 0; i < labelAndComponents.length; i += 2) {
            form.add(new JLabel(String.valueOf(labelAndComponents[i])));
            form.add((java.awt.Component) labelAndComponents[i + 1]);
        }
        return form;
    }

    private static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Date of birth is required");
        return LocalDate.parse(text.trim(), FLEXIBLE_DATE);
    }

    private static String selected(HospitalModulePanel panel, int column) {
        int row = panel.getSelectedModelRow();
        if (row < 0) { JOptionPane.showMessageDialog(panel, "Select a row first.", "No selection", JOptionPane.WARNING_MESSAGE); return null; }
        return String.valueOf(panel.getTable().getModel().getValueAt(row, column));
    }

    private static void success(String text) { JOptionPane.showMessageDialog(null, text, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private static void error(RuntimeException exception) { JOptionPane.showMessageDialog(null,
            exception.getMessage() == null ? "The operation could not be completed." : exception.getMessage(),
            "Operation failed", JOptionPane.ERROR_MESSAGE); }
}
