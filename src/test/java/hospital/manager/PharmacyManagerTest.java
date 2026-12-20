package hospital.manager;

import hospital.enums.AvailabilityStatus;
import hospital.enums.PrescriptionStatus;
import hospital.model.Prescription;

/** Standalone edge-case checks for prescription fulfillment. */
public final class PharmacyManagerTest {
    private PharmacyManagerTest() { }

    public static void main(String[] args) {
        PharmacyManager pharmacy = new PharmacyManager();
        Prescription prescription = new Prescription(
                "RX-1", "MED-1", "1 tablet", "daily", 10, "", 10);
        pharmacy.addPrescription(prescription);

        check(pharmacy.checkAvailability("missing") == AvailabilityStatus.NOT_FOUND,
                "Unknown medication should be distinct");
        pharmacy.updateInventory("MED-1", 0);
        check(pharmacy.checkAvailability("MED-1") == AvailabilityStatus.OUT_OF_STOCK,
                "Zero stock should be out of stock");
        pharmacy.updateInventory("MED-1", 20);
        check(pharmacy.checkAvailability("MED-1") == AvailabilityStatus.AVAILABLE,
                "Positive stock should be available");

        check(pharmacy.dispenseMedication("RX-1", 4), "Partial dispense should succeed");
        check(prescription.getDispensedQuantity() == 4, "Dispensed quantity should update");
        check(prescription.getRemainingQuantity() == 6, "Remaining quantity should update");
        check(prescription.getStatus() == PrescriptionStatus.PARTIALLY_DISPENSED,
                "Partial dispense should set partial status");

        expect(IllegalArgumentException.class,
                () -> pharmacy.dispenseMedication("RX-1", 7));
        check(prescription.getDispensedQuantity() == 4,
                "Rejected over-dispense must not change prescription");

        check(pharmacy.dispenseMedication("RX-1", 6), "Remaining dispense should succeed");
        check(prescription.getStatus() == PrescriptionStatus.DISPENSED,
                "Final dispense should set dispensed status");
        expect(IllegalStateException.class,
                () -> pharmacy.dispenseMedication("RX-1", 1));
        expect(IllegalArgumentException.class,
                () -> pharmacy.dispenseMedication("RX-1", 0));
        expect(IllegalArgumentException.class,
                () -> pharmacy.dispenseMedication("unknown", 1));

        System.out.println("PharmacyManager edge-case checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (type.isInstance(thrown)) return;
            throw new AssertionError("Expected " + type.getSimpleName(), thrown);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
