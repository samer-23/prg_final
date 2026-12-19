package Pharmacy;

public class Prescription 
{
    private final String prescriptionID;
    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String instructions;
    private PrescriptionStatus status;

    public  Prescription(String prescriptionID,String medicationName,String dosage
        ,String frequency,int durationDays,String instructions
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
        this.prescriptionID = prescriptionID;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions;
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

    public void updateStatus(PrescriptionStatus updatedStatus)
    {
        if(updatedStatus==null)
            throw new IllegalArgumentException("Invalid Status");
        this.status = updatedStatus;
    }
    
}
