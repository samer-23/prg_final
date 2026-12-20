package hospital.manager;

import hospital.enums.AvailabilityStatus;
import hospital.enums.PrescriptionStatus;
import hospital.model.Prescription;
import hospital.model.Medication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import hospital.persistence.FileHandler;
import hospital.model.Money;

public class PharmacyManager {
    private final Map<String, Integer> inventory = new HashMap<>();
    private final Map<String, Prescription> prescriptions = new HashMap<>();
    private final Map<String, Medication> medications = new HashMap<>();
    private final FileHandler fileHandler;

    public PharmacyManager() { this(null); }

    public PharmacyManager(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        if (fileHandler != null) loadSavedData();
    }

    public List<Prescription> getPendingPrescriptions() {
        List<Prescription> pending = new ArrayList<>();

        for (Prescription prescription : prescriptions.values()) {
            if (prescription.getStatus() == PrescriptionStatus.PENDING
                    || prescription.getStatus()
                    == PrescriptionStatus.PARTIALLY_DISPENSED) {
                pending.add(prescription);
            }
        }

        return pending;
    }

    public AvailabilityStatus checkAvailability(String medicationId) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID is required");
        }

        if (!inventory.containsKey(medicationId)) {
            return AvailabilityStatus.NOT_FOUND;
        }

        if (inventory.get(medicationId) == 0) {
            return AvailabilityStatus.OUT_OF_STOCK;
        }

        return AvailabilityStatus.AVAILABLE;
    }

    public boolean dispenseMedication(String prescriptionId, int quantity) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            throw new IllegalArgumentException("Prescription ID is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Prescription prescription = prescriptions.get(prescriptionId);
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription not found");
        }

        if (prescription.getStatus() == PrescriptionStatus.DISPENSED
                || prescription.getStatus() == PrescriptionStatus.REJECTED) {
            throw new IllegalStateException(
                    "Prescription cannot be dispensed in its current status");
        }
        if (quantity > prescription.getRemainingQuantity()) {
            throw new IllegalArgumentException(
                    "Quantity exceeds remaining prescribed quantity");
        }

        String medicationId = prescription.getMedicationName();
        AvailabilityStatus availability = checkAvailability(medicationId);

        if (availability == AvailabilityStatus.NOT_FOUND) {
            throw new IllegalArgumentException("Medication does not exist");
        }
        if (availability == AvailabilityStatus.OUT_OF_STOCK
                || inventory.get(medicationId) < quantity) {
            return false;
        }

        prescription.recordDispensing(quantity);
        inventory.put(medicationId, inventory.get(medicationId) - quantity);
        Medication medication = medications.get(medicationId);
        if (medication != null) medication.reduceStock(quantity);
        persist();
        return true;
    }

    public boolean dispenseMedication(String prescriptionId) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            throw new IllegalArgumentException("Prescription ID is required");
        }
        Prescription prescription = prescriptions.get(prescriptionId);
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription not found");
        }
        return dispenseMedication(prescriptionId, prescription.getRemainingQuantity());
    }

    public void updateInventory(String medicationId, int quantity) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID is required");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Inventory quantity cannot be negative");
        }

        inventory.put(medicationId, quantity);
        Medication medication = medications.get(medicationId);
        if (medication != null && medication.getStock() != quantity) {
            int difference = quantity - medication.getStock();
            if (difference > 0) medication.addStock(difference);
            else if (difference < 0) medication.reduceStock(-difference);
        }
        persist();
    }

    public void addMedication(Medication medication) {
        if (medication == null || medication.getMedicationID() == null
                || medication.getMedicationID().isBlank()) {
            throw new IllegalArgumentException("Valid medication is required");
        }
        if (medications.containsKey(medication.getMedicationID())) {
            throw new IllegalArgumentException("Medication ID already exists");
        }
        medications.put(medication.getMedicationID(), medication);
        inventory.put(medication.getMedicationID(), medication.getStock());
        persist();
    }

    public int countLowStockMedications() {
        return getLowStockMedications().size();
    }

    public List<Medication> getLowStockMedications() {
        List<Medication> lowStock = new ArrayList<>();
        for (Medication medication : medications.values()) {
            int stock = inventory.getOrDefault(medication.getMedicationID(), 0);
            if (stock <= medication.getReorderLevel()) lowStock.add(medication);
        }
        return lowStock;
    }

    public List<Medication> getAllMedications() { return new ArrayList<>(medications.values()); }

    public List<Prescription> getAllPrescriptions() { return new ArrayList<>(prescriptions.values()); }

    public void removeMedication(String medicationId) {
        if (medicationId == null || medicationId.isBlank())
            throw new IllegalArgumentException("Medication ID is required");
        Medication medication = medications.get(medicationId);
        if (medication == null) throw new IllegalArgumentException("Medication not found: " + medicationId);
        for (Prescription prescription : prescriptions.values()) {
            if (prescription.getMedicationName().equals(medicationId))
                throw new IllegalStateException("Cannot remove medication referenced by a prescription");
        }
        medications.remove(medicationId);
        inventory.remove(medicationId);
        persist();
    }

    public void addPrescription(Prescription prescription) {
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription is required");
        }
        if (prescriptions.containsKey(prescription.getPrescriptionID())) {
            throw new IllegalArgumentException(
                    "Prescription ID already exists");
        }

        prescriptions.put(prescription.getPrescriptionID(), prescription);
        persist();
    }

    public int getStockQuantity(String medicationId) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID is required");
        }
        if (!inventory.containsKey(medicationId)) {
            throw new IllegalArgumentException("Medication does not exist");
        }

        return inventory.get(medicationId);
    }

    private void persist() {
        if (fileHandler == null) return;
        List<List<String>> medicationRows = new ArrayList<>();
        for (Medication m : medications.values()) medicationRows.add(List.of(m.getMedicationID(), m.getName(),
                m.getCategory(), Integer.toString(inventory.getOrDefault(m.getMedicationID(), 0)),
                Integer.toString(m.getReorderLevel()), m.getUnitPrice().getAmount().toPlainString()));
        List<List<String>> prescriptionRows = new ArrayList<>();
        for (Prescription p : prescriptions.values()) prescriptionRows.add(List.of(p.getPrescriptionID(),
                p.getMedicationName(), p.getDosage(), p.getFrequency(), Integer.toString(p.getDurationDays()),
                p.getInstructions() == null ? "" : p.getInstructions(), Integer.toString(p.getPrescribedQuantity()),
                Integer.toString(p.getDispensedQuantity()), p.getStatus().name()));
        fileHandler.saveRecords("medications.csv", medicationRows);
        fileHandler.saveRecords("prescriptions.csv", prescriptionRows);
    }

    private void loadSavedData() {
        for (List<String> row : fileHandler.loadRecords("medications.csv")) {
            Medication m = new Medication(row.get(0), row.get(1), row.get(2), Integer.parseInt(row.get(3)),
                    Integer.parseInt(row.get(4)), new Money(new java.math.BigDecimal(row.get(5))));
            medications.put(m.getMedicationID(), m);
            inventory.put(m.getMedicationID(), m.getStock());
        }
        for (List<String> row : fileHandler.loadRecords("prescriptions.csv")) {
            Prescription p = new Prescription(row.get(0), row.get(1), row.get(2), row.get(3),
                    Integer.parseInt(row.get(4)), row.get(5), Integer.parseInt(row.get(6)));
            int dispensed = Integer.parseInt(row.get(7)); if (dispensed > 0) p.recordDispensing(dispensed);
            if (hospital.enums.PrescriptionStatus.REJECTED.name().equals(row.get(8)))
                p.updateStatus(hospital.enums.PrescriptionStatus.REJECTED);
            prescriptions.put(p.getPrescriptionID(), p);
        }
    }
}
