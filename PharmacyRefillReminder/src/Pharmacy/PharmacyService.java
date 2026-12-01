package Pharmacy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PharmacyService {

    // 1. Add Patient
    public void addPatient(Patient patient) throws SQLException {

        String sql = "INSERT INTO Patients "
                + "(patient_name, age, phone) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patient.getPatientName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getPhone());

            ps.executeUpdate();

            System.out.println("Patient Added Successfully!");
        }
    }

    // 2. Get All Patients
    public ArrayList<Patient> getAllPatients() throws SQLException {

        ArrayList<Patient> patients = new ArrayList<>();

        String sql = "SELECT * FROM Patients";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Patient patient = new Patient(
                        rs.getInt("patient_id"),
                        rs.getString("patient_name"),
                        rs.getInt("age"),
                        rs.getString("phone")
                );

                patients.add(patient);
            }
        }

        return patients;
    }

    // 3. Display All Patients
    public void displayPatients() throws SQLException {

        ArrayList<Patient> patients = getAllPatients();

        if (patients.isEmpty()) {
            System.out.println("No Patients Found!");
            return;
        }

        System.out.println("\n------ PATIENT LIST ------");

        for (Patient p : patients) {

            System.out.println(
                    "ID: " + p.getPatientId()
                    + " | Name: " + p.getPatientName()
                    + " | Age: " + p.getAge()
                    + " | Phone: " + p.getPhone()
            );
        }
    }

    // 4. Add Medicine and Save Initial Stock History
    public void addMedicine(Medicine medicine) throws SQLException {

        if (medicine.getQuantityIssued() <= 0
                || medicine.getDosagePerDay() <= 0
                || medicine.getRefillThreshold() < 0
                || medicine.getRefillThreshold()
                        >= medicine.getQuantityIssued()
                || medicine.getIssueDate() == null
                || medicine.getIssueDate().isAfter(LocalDate.now())) {

            System.out.println("Invalid Medicine Details!");
            return;
        }

        String sql = "INSERT INTO Medicines "
                + "(patient_id, medicine_name, quantity_issued, "
                + "dosage_per_day, issue_date, refill_threshold) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int medicineId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, medicine.getPatientId());
                    ps.setString(2, medicine.getMedicineName());
                    ps.setInt(3, medicine.getQuantityIssued());
                    ps.setInt(4, medicine.getDosagePerDay());
                    ps.setDate(5,
                            java.sql.Date.valueOf(medicine.getIssueDate()));
                    ps.setInt(6, medicine.getRefillThreshold());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Medicine ID could not be generated.");
                        }

                        medicineId = keys.getInt(1);
                    }
                }

                String historySQL =
                        "INSERT INTO RefillHistory "
                        + "(medicine_id, quantity_issued, "
                        + "dosage_per_day, issue_date) "
                        + "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps =
                        con.prepareStatement(historySQL)) {

                    ps.setInt(1, medicineId);
                    ps.setInt(2, medicine.getQuantityIssued());
                    ps.setInt(3, medicine.getDosagePerDay());
                    ps.setDate(4,
                            java.sql.Date.valueOf(medicine.getIssueDate()));

                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("Medicine Added Successfully!");
                System.out.println("Initial Stock History Saved!");

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // 5. Display All Medicines
    public void displayMedicines() throws SQLException {

        String sql = "SELECT * FROM Medicines";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n------ MEDICINE LIST ------");

            while (rs.next()) {

                found = true;

                System.out.println(
                        "Medicine ID: " + rs.getInt("medicine_id")
                        + " | Patient ID: " + rs.getInt("patient_id")
                        + " | Name: " + rs.getString("medicine_name")
                        + " | Quantity: " + rs.getInt("quantity_issued")
                        + " | Daily Dosage: " + rs.getInt("dosage_per_day")
                        + " | Issue Date: " + rs.getDate("issue_date")
                );
            }

            if (!found) {
                System.out.println("No Medicines Found!");
            }
        }
    }

    // 6. Check Refill Threshold and Create Reminder
    public void checkRefillThreshold(int medicineId)
            throws SQLException {

        String sql = "SELECT quantity_issued, dosage_per_day, "
                + "issue_date, refill_threshold "
                + "FROM Medicines WHERE medicine_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicineId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("Medicine Not Found!");
                    return;
                }

                int quantity = rs.getInt("quantity_issued");
                int dosage = rs.getInt("dosage_per_day");
                int threshold = rs.getInt("refill_threshold");

                LocalDate issueDate =
                        rs.getDate("issue_date").toLocalDate();

                if (quantity <= 0 || dosage <= 0
                        || threshold < 0 || threshold >= quantity) {

                    System.out.println("Invalid Medicine Details!");
                    return;
                }

                long daysPassed = Math.max(0,
                        ChronoUnit.DAYS.between(
                                issueDate, LocalDate.now()));

                long consumed = daysPassed * dosage;

                int remaining = (int) Math.max(
                        0, quantity - consumed);

                System.out.println("Remaining Stock: " + remaining);

                if (remaining <= threshold) {

                    int daysToThreshold = (int) Math.ceil(
                            (double) (quantity - threshold) / dosage);

                    LocalDate refillDate =
                            issueDate.plusDays(daysToThreshold);

                    String insertSQL =
                            "INSERT INTO RefillReminders "
                            + "(medicine_id, expected_refill_date, status) "
                            + "SELECT ?, ?, 'PENDING' "
                            + "WHERE NOT EXISTS ("
                            + "SELECT 1 FROM RefillReminders "
                            + "WHERE medicine_id = ? AND status = 'PENDING')";

                    try (PreparedStatement insert =
                            con.prepareStatement(insertSQL)) {

                        insert.setInt(1, medicineId);
                        insert.setDate(2,
                                java.sql.Date.valueOf(refillDate));
                        insert.setInt(3, medicineId);

                        insert.executeUpdate();
                    }

                    System.out.println("REFILL ALERT!");
                    System.out.println(
                            "Expected Refill Date: " + refillDate);

                } else {

                    System.out.println(
                            "Medicine Stock is Sufficient.");
                }
            }
        }
    }

    // 7. Display Pending Reminders
    public void displayPendingReminders() throws SQLException {

        String sql = "SELECT RefillReminders.reminder_id, "
                + "Patients.patient_name, Medicines.medicine_name, "
                + "RefillReminders.expected_refill_date, "
                + "RefillReminders.status "
                + "FROM RefillReminders "
                + "JOIN Medicines ON RefillReminders.medicine_id "
                + "= Medicines.medicine_id "
                + "JOIN Patients ON Medicines.patient_id "
                + "= Patients.patient_id "
                + "WHERE RefillReminders.status = 'PENDING'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println(
                        "Reminder ID: " + rs.getInt("reminder_id"));

                System.out.println(
                        "Patient: " + rs.getString("patient_name"));

                System.out.println(
                        "Medicine: " + rs.getString("medicine_name"));

                System.out.println(
                        "Expected Refill Date: "
                        + rs.getDate("expected_refill_date"));

                System.out.println(
                        "Status: " + rs.getString("status"));

                System.out.println("--------------------------");
            }

            if (!found) {
                System.out.println("No Pending Reminders Found!");
            }
        }
    }

    // 8. Mark Refill Completed and Save History
    public void markRefillCompleted(int reminderId,
            int newQuantity, LocalDate newIssueDate)
            throws SQLException {

        if (newQuantity <= 0 || newIssueDate == null
                || newIssueDate.isAfter(LocalDate.now())) {

            System.out.println("Invalid Refill Details!");
            return;
        }

        String findSQL =
                "SELECT medicine_id FROM RefillReminders "
                + "WHERE reminder_id = ? AND status = 'PENDING'";

        String historySQL =
                "INSERT INTO RefillHistory "
                + "(medicine_id, quantity_issued, dosage_per_day, issue_date) "
                + "SELECT medicine_id, ?, dosage_per_day, ? "
                + "FROM Medicines WHERE medicine_id = ?";

        String updateMedicineSQL =
                "UPDATE Medicines SET quantity_issued = ?, "
                + "issue_date = ? WHERE medicine_id = ?";

        String updateReminderSQL =
                "UPDATE RefillReminders SET status = 'COMPLETED' "
                + "WHERE reminder_id = ? AND status = 'PENDING'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int medicineId;

                try (PreparedStatement ps =
                        con.prepareStatement(findSQL)) {

                    ps.setInt(1, reminderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            System.out.println(
                                    "Pending Reminder Not Found!");

                            con.rollback();
                            return;
                        }

                        medicineId = rs.getInt("medicine_id");
                    }
                }

                // Save refill history
                try (PreparedStatement ps =
                        con.prepareStatement(historySQL)) {

                    ps.setInt(1, newQuantity);
                    ps.setDate(2,
                            java.sql.Date.valueOf(newIssueDate));
                    ps.setInt(3, medicineId);

                    int rows = ps.executeUpdate();

                    if (rows != 1) {
                        throw new SQLException(
                                "Refill History Save Failed!");
                    }
                }

                // Update current stock
                try (PreparedStatement ps =
                        con.prepareStatement(updateMedicineSQL)) {

                    ps.setInt(1, newQuantity);
                    ps.setDate(2,
                            java.sql.Date.valueOf(newIssueDate));
                    ps.setInt(3, medicineId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Medicine Stock Update Failed!");
                    }
                }

                // Complete reminder
                try (PreparedStatement ps =
                        con.prepareStatement(updateReminderSQL)) {

                    ps.setInt(1, reminderId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Reminder Update Failed!");
                    }
                }

                con.commit();

                System.out.println(
                        "Refill Completed Successfully!");

                System.out.println(
                        "New Medicine Stock Updated!");

                System.out.println(
                        "Refill History Saved Successfully!");

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // 9. Patient-wise Refill Schedule
    public void displayPatientRefillSchedule(int patientId)
            throws SQLException {

        String sql = "SELECT Patients.patient_name, "
                + "Medicines.medicine_name, "
                + "Medicines.quantity_issued, "
                + "Medicines.dosage_per_day, "
                + "RefillReminders.expected_refill_date, "
                + "RefillReminders.status "
                + "FROM Patients "
                + "JOIN Medicines ON Patients.patient_id "
                + "= Medicines.patient_id "
                + "LEFT JOIN RefillReminders "
                + "ON Medicines.medicine_id "
                + "= RefillReminders.medicine_id "
                + "WHERE Patients.patient_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println(
                            "Patient: " + rs.getString("patient_name"));

                    System.out.println(
                            "Medicine: " + rs.getString("medicine_name"));

                    System.out.println(
                            "Quantity Issued: "
                            + rs.getInt("quantity_issued"));

                    System.out.println(
                            "Dosage Per Day: "
                            + rs.getInt("dosage_per_day"));

                    java.sql.Date refillDate =
                            rs.getDate("expected_refill_date");

                    System.out.println(
                            "Expected Refill Date: "
                            + (refillDate == null
                                    ? "Not Generated"
                                    : refillDate));

                    System.out.println(
                            "Status: " + rs.getString("status"));

                    System.out.println("--------------------------");
                }

                if (!found) {
                    System.out.println(
                            "No Schedule Found for this Patient!");
                }
            }
        }
    }

    // 10. Medicine Consumption Summary
    public void displayConsumptionSummary() throws SQLException {

        String sql = "SELECT Patients.patient_name, "
                + "Medicines.medicine_name, "
                + "Medicines.quantity_issued, "
                + "Medicines.dosage_per_day, "
                + "CEILING(Medicines.quantity_issued * 1.0 / "
                + "Medicines.dosage_per_day) AS expected_days "
                + "FROM Medicines "
                + "JOIN Patients ON Medicines.patient_id "
                + "= Patients.patient_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println(
                        "Patient: " + rs.getString("patient_name"));

                System.out.println(
                        "Medicine: " + rs.getString("medicine_name"));

                System.out.println(
                        "Quantity Issued: "
                        + rs.getInt("quantity_issued"));

                System.out.println(
                        "Dosage Per Day: "
                        + rs.getInt("dosage_per_day"));

                System.out.println(
                        "Expected Days: " + rs.getInt("expected_days"));

                System.out.println("--------------------------");
            }

            if (!found) {
                System.out.println("No Consumption Records Found!");
            }
        }
    }

    // 11. Display Sorted Medicines using Comparator and Streams
    public void displaySortedMedicines() throws SQLException {

        ArrayList<Medicine> medicines = new ArrayList<>();

        String sql = "SELECT * FROM Medicines";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Medicine medicine = new Medicine(
                        rs.getInt("medicine_id"),
                        rs.getInt("patient_id"),
                        rs.getString("medicine_name"),
                        rs.getInt("quantity_issued"),
                        rs.getInt("dosage_per_day"),
                        rs.getDate("issue_date").toLocalDate(),
                        rs.getInt("refill_threshold")
                );

                medicines.add(medicine);
            }
        }

        if (medicines.isEmpty()) {
            System.out.println("No Medicines Found!");
            return;
        }

        // Comparator and Lambda
        medicines.sort(Comparator.comparing(
                Medicine::getMedicineName,
                String.CASE_INSENSITIVE_ORDER
        ));

        // Stream and Lambda
        medicines.stream().forEach(medicine -> {

            System.out.println(
                    "Medicine: " + medicine.getMedicineName());

            System.out.println(
                    "Quantity: " + medicine.getQuantityIssued());

            System.out.println("--------------------");
        });
    }

    // 12. Display Complete Refill History
    public void displayRefillHistory() throws SQLException {

        String sql = "SELECT RefillHistory.history_id, "
                + "Patients.patient_name, "
                + "Medicines.medicine_name, "
                + "RefillHistory.quantity_issued, "
                + "RefillHistory.dosage_per_day, "
                + "RefillHistory.issue_date, "
                + "RefillHistory.recorded_at "
                + "FROM RefillHistory "
                + "JOIN Medicines ON RefillHistory.medicine_id "
                + "= Medicines.medicine_id "
                + "JOIN Patients ON Medicines.patient_id "
                + "= Patients.patient_id "
                + "ORDER BY RefillHistory.history_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n------ REFILL HISTORY ------");

            while (rs.next()) {

                found = true;

                System.out.println(
                        "History ID: " + rs.getInt("history_id"));

                System.out.println(
                        "Patient: " + rs.getString("patient_name"));

                System.out.println(
                        "Medicine: " + rs.getString("medicine_name"));

                System.out.println(
                        "Quantity Issued: "
                        + rs.getInt("quantity_issued"));

                System.out.println(
                        "Dosage Per Day: "
                        + rs.getInt("dosage_per_day"));

                System.out.println(
                        "Issue Date: " + rs.getDate("issue_date"));

                System.out.println(
                        "Recorded At: " + rs.getTimestamp("recorded_at"));

                System.out.println("--------------------------");
            }

            if (!found) {
                System.out.println("No Refill History Found!");
            }
        }
    }
}
