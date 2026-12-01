package Pharmacy;
import java.time.LocalDate;

public class RefillReminder {

    private int reminderId;
    private int medicineId;
    private LocalDate expectedRefillDate;
    private String status;

    // Constructor
    public RefillReminder(int reminderId, int medicineId,
            LocalDate expectedRefillDate, String status) {

        this.reminderId = reminderId;
        this.medicineId = medicineId;
        this.expectedRefillDate = expectedRefillDate;
        this.status = status;
    }

    // Getters
    public int getReminderId() {
        return reminderId;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public LocalDate getExpectedRefillDate() {
        return expectedRefillDate;
    }

    public String getStatus() {
        return status;
    }

    // Mark reminder as completed
    public void markCompleted() {
        this.status = "COMPLETED";
    }
}


