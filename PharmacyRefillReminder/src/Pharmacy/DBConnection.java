package Pharmacy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/PharmacyRefillReminderDB";

    private static final String USERNAME = "root";

    private static final String PASSWORD = "Vrinda2547@";

    public static Connection getConnection() throws SQLException {

        Connection con = DriverManager.getConnection(
                URL, USERNAME, PASSWORD
        );

        System.out.println("Database connected Successfully");

        return con;
    }
    }

