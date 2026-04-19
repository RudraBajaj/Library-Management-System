import java.sql.*;

public class DBTest {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/library";
        String user = "Isha";
        String password = "Isha@26082005";

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to MySQL!");
            conn.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}