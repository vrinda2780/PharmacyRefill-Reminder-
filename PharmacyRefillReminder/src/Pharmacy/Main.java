package Pharmacy;

import java.util.Scanner;
import java.time.LocalDate;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        PharmacyService service = new PharmacyService();
        try {
            DBConnection.getConnection().close();
            System.out.println("Database connected Successfully");
        } catch (Exception e) {
            System.out.println("Database Connection Failed");
            e.printStackTrace();
            return;
        }

        int choice;

        do {
            System.out.println("\n===== PHARMACY REFILL REMINDER =====");
            System.out.println("1. Display All Patients");
            System.out.println("2. Display All Medicines");
            System.out.println("3. Display Pending Reminders");
            System.out.println("4. Mark Refill Completed");
            System.out.println("5. Patient-wise Refill Schedule");
            System.out.println("6. Medicine Consumption Summary");
            System.out.println("7. Display Sorted Medicines");
            System.out.println("8. Add New Patient");
            System.out.println("9. Add New Medicine");
            System.out.println("10. Check Refill Threshold");
            System.out.println("11. Display Refill History");
            System.out.println("0. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1: {
                    service.displayPatients();
                    break;
                }

                case 2: {
                    service.displayMedicines();
                    break;
                }

                case 3: {
                    service.displayPendingReminders();
                    break;
                }

                case 4: {
                    System.out.print("Enter Reminder ID: ");
                    int reminderId = sc.nextInt();

                    System.out.print("Enter New Medicine Quantity: ");
                    int newQuantity = sc.nextInt();

                    System.out.print("Enter New Issue Date (YYYY-MM-DD): ");
                    String newDate = sc.next();

                    service.markRefillCompleted(
                        reminderId,
                        newQuantity,
                        LocalDate.parse(newDate)
                    );

                    break;
                }

                case 5: {
                    System.out.print("Enter Patient ID: ");
                    int patientId = sc.nextInt();

                    service.displayPatientRefillSchedule(patientId);
                    break;
                }

                case 6: {
                    service.displayConsumptionSummary();
                    break;
                }

                case 7: {
                    service.displaySortedMedicines();
                    break;
                }

                case 8: {
                    System.out.print("Enter Patient Name: ");
                    sc.nextLine();
                    String name = sc.nextLine();

                    System.out.print("Enter Age: ");
                    int age = sc.nextInt();

                    System.out.print("Enter Phone: ");
                    String phone = sc.next();

                    Patient patient = new Patient(0, name, age, phone);
                    service.addPatient(patient);

                    break;
                }

                case 9: {
                    System.out.print("Enter Patient ID: ");
                    int pId = sc.nextInt();

                    System.out.print("Enter Medicine Name: ");
                    String medName = sc.next();

                    System.out.print("Enter Quantity Issued: ");
                    int quantity = sc.nextInt();

                    System.out.print("Enter Dosage Per Day: ");
                    int dosage = sc.nextInt();

                    System.out.print("Enter Refill Threshold: ");
                    int threshold = sc.nextInt();

                    System.out.print("Enter Issue Date (YYYY-MM-DD): ");
                    String date = sc.next();

                    Medicine medicine = new Medicine(
                        0, pId, medName, quantity, dosage,
                        LocalDate.parse(date), threshold
                    );

                    service.addMedicine(medicine);
                    break;
                }

                case 10: {
                    System.out.print("Enter Medicine ID: ");
                    int medId = sc.nextInt();

                    service.checkRefillThreshold(medId);
                    break;
                }
                case 11: {
                    service.displayRefillHistory();
                    break;
                }

                case 0: {
                    System.out.println(
                        "Thank you for using Pharmacy Refill Reminder!"
                    );
                    break;
                }

                default: {
                    System.out.println("Invalid Choice!");
                }
            }

        } while (choice != 0);

        sc.close();
    }
}
