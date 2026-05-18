import java.sql.Connection;
import java.sql.DriverManager;


public class DBConnection {
private static final String URL = "jdbc:sqlite:students.db";


public static Connection connect() {
try {
return DriverManager.getConnection(URL);
} catch (Exception e) {
System.out.println("Database Connection Failed");
e.printStackTrace();
return null;
}
}
}