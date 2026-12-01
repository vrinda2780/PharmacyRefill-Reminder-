
CREATE DATABASE PharmacyRefillReminderDB;

USE PharmacyRefillReminderDB;

USE PharmacyRefillReminderDB;

CREATE TABLE Patients (
    patient_id INT PRIMARY KEY AUTO_INCREMENT,
    patient_name VARCHAR(100) NOT NULL,
    age INT,
    phone VARCHAR(15)
);

CREATE TABLE Medicines (
    medicine_id INT PRIMARY KEY AUTO_INCREMENT,
    patient_id INT NOT NULL,
    medicine_name VARCHAR(100) NOT NULL,
    quantity_issued INT NOT NULL,
    dosage_per_day INT NOT NULL,
    issue_date DATE NOT NULL,
    refill_threshold INT DEFAULT 5,

    FOREIGN KEY (patient_id)
    REFERENCES Patients(patient_id)
);

CREATE TABLE RefillReminders (
    reminder_id INT PRIMARY KEY AUTO_INCREMENT,
    medicine_id INT NOT NULL,
    expected_refill_date DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',

    FOREIGN KEY (medicine_id)
    REFERENCES Medicines(medicine_id)
);
USE PharmacyRefillReminderDB;

CREATE TABLE RefillHistory (
    history_id INT PRIMARY KEY AUTO_INCREMENT,
    medicine_id INT NOT NULL,
    quantity_issued INT NOT NULL,
    dosage_per_day INT NOT NULL,
    issue_date DATE NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES Medicines(medicine_id)
);
INSERT INTO RefillHistory
(medicine_id, quantity_issued, dosage_per_day, issue_date)
SELECT medicine_id, quantity_issued, dosage_per_day, issue_date
FROM Medicines;
S
