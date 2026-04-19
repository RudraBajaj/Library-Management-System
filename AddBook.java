import java.sql.*;
import java.util.Scanner;

public class AddBook {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/library";
        String user = "Isha";
        String password = "Isha@26082005";

        Scanner sc = new Scanner(System.in);

        try {
            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.print("Enter book title: ");
            String title = sc.nextLine();

            System.out.print("Enter author name: ");
            String author = sc.nextLine();

            String query = "INSERT INTO books (title, author, available) VALUES (?, ?, true)";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, title);
            ps.setString(2, author);

            ps.executeUpdate();

            System.out.println(" Book Added Successfully!");

            conn.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}