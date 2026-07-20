package app.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL =
        "jdbc:mariadb://localhost:3306/inventory_system";
    private static final String USER = "root";
    private static final String PASSWORD = "123";

    static {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection createConnection() {
        try {
//            System.out.println("[DB] Creating new connection...");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.out.println("[DB ERROR] Cannot create connection");
            e.printStackTrace();
            return null;
        }
    }

}
