package db;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/semester_planner",
                "root",
                "parth123"
            );
            System.out.println("Connected!");
        } catch(Exception e) {
            e.printStackTrace();
        }
        return con;
    }
}
