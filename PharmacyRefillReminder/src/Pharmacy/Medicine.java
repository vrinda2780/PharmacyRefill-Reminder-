package Pharmacy;


import java.time.LocalDate;

public class Medicine {

    private int medicineId;
    private int patientId;
    private String medicineName;
    private int quantityIssued;
    private int dosagePerDay;
    private LocalDate issueDate;
    private int refillThreshold;

    // Constructor
    public Medicine(int medicineId, int patientId,
            String medicineName, int quantityIssued,
            int dosagePerDay, LocalDate issueDate,
            int refillThreshold) {

        this.medicineId = medicineId;
        this.patientId = patientId;
        this.medicineName = medicineName;
        this.quantityIssued = quantityIssued;
        this.dosagePerDay = dosagePerDay;
        this.issueDate = issueDate;
        this.refillThreshold = refillThreshold;
    }

    // Getters
    public int getMedicineId() {
        return medicineId;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public int getQuantityIssued() {
        return quantityIssued;
    }

    public int getDosagePerDay() {
        return dosagePerDay;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public int getRefillThreshold() {
        return refillThreshold;
    }

    // Calculate expected refill date
    public LocalDate getExpectedRefillDate() {

        int days = quantityIssued / dosagePerDay;

        return issueDate.plusDays(days);
    }
}


