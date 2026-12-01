package Pharmacy;
public class Patient {

    private int patientId;
    private String patientName;
    private int age;
    private String phone;

    // Constructor
    public Patient(int patientId, String patientName, int age, String phone) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.age = age;
        this.phone = phone;
    }

    // Getters
    public int getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public int getAge() {
        return age;
    }

    public String getPhone() {
        return phone;
    }

    // Setters
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
