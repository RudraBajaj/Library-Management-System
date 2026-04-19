import java.sql.*;
import java.util.Scanner;

public class IssueBook {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/library";
        String user = "Isha";
        String password = "Isha@26082005";

        Scanner sc = new Scanner(System.in);

        try {
            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.print("Enter Book ID: ");
            int bookId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Student Name: ");
            String student = sc.nextLine();

            // Insert into issued_books
            String issueQuery = "INSERT INTO issued_books (book_id, student_name) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(issueQuery);
            ps.setInt(1, bookId);
            ps.setString(2, student);
            ps.executeUpdate();

            // Update book availability
            String updateQuery = "UPDATE books SET available = false WHERE book_id = ?";
            PreparedStatement ps2 = conn.prepareStatement(updateQuery);
            ps2.setInt(1, bookId);
            ps2.executeUpdate();

            System.out.println("Book Issued Successfully!");

            conn.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}