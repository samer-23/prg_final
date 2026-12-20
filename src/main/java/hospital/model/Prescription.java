package hospital.model;

import hospital.enums.PrescriptionStatus;

public class Prescription 
{
    private final String prescriptionID;
    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String instructions;
    private final int prescribedQuantity;
    private int dispensedQuantity;
    private PrescriptionStatus status;

    public  Prescription(String prescriptionID,String medicationName,String dosage
        ,String frequency,int durationDays,String instructions,int prescribedQuantity
    )
    {
        if(prescriptionID==null || prescriptionID.isBlank())
            throw new IllegalArgumentException("Invalid Prescription ID");
        if(medicationName==null || medicationName.isBlank())
            throw new IllegalArgumentException("Invalid Medication Name");
        if(dosage==null || dosage.isBlank())
            throw new IllegalArgumentException("Invalid Dosage");
        if(frequency==null || frequency.isBlank())
            throw new IllegalArgumentException("Invlaid Frequency");
        if(durationDays <= 0)
            throw new IllegalArgumentException("Invalid durationDays");
        if(prescribedQuantity <= 0)
            throw new IllegalArgumentException("Prescribed quantity must be positive");
        this.prescriptionID = prescriptionID;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions;
        this.prescribedQuantity = prescribedQuantity;
        this.dispensedQuantity = 0;
        this.status = PrescriptionStatus.PENDING;
    }

    public String getPrescriptionID(){
        return this.prescriptionID;
    }
    public String getMedicationName(){
        return this.medicationName;
    }
    public String getDosage(){
        return this.dosage;
    }
    public String getFrequency(){
        return this.frequency;
    }
    public int getDurationDays(){
        return this.durationDays;
    }
    public String getInstructions(){
        return this.instructions;
    }
    public PrescriptionStatus getStatus(){
        return this.status;
    }

    public int getPrescribedQuantity() { return prescribedQuantity; }
    public int getDispensedQuantity() { return dispensedQuantity; }
    public int getRemainingQuantity() { return prescribedQuantity - dispensedQuantity; }

    public void recordDispensing(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (status == PrescriptionStatus.REJECTED || status == PrescriptionStatus.DISPENSED)
            throw new IllegalStateException("Prescription is not open for dispensing");
        if (quantity > getRemainingQuantity())
            throw new IllegalArgumentException("Quantity exceeds remaining prescribed quantity");
        dispensedQuantity += quantity;
        status = dispensedQuantity == prescribedQuantity
                ? PrescriptionStatus.DISPENSED : PrescriptionStatus.PARTIALLY_DISPENSED;
    }

    public void updateStatus(PrescriptionStatus updatedStatus)
    {
        if(updatedStatus==null)
            throw new IllegalArgumentException("Invalid Status");
        this.status = updatedStatus;
    }
    
}
