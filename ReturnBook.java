import java.sql.*;
import java.util.Scanner;

public class ReturnBook {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/library";
        String user = "Isha";
        String password = "Isha@26082005";

        Scanner sc = new Scanner(System.in);

        try {
            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.print("Enter Book ID to return: ");
            int bookId = sc.nextInt();

            // Delete from issued_books
            String deleteQuery = "DELETE FROM issued_books WHERE book_id = ?";
            PreparedStatement ps = conn.prepareStatement(deleteQuery);
            ps.setInt(1, bookId);
            ps.executeUpdate();

            // Update book availability
            String updateQuery = "UPDATE books SET available = true WHERE book_id = ?";
            PreparedStatement ps2 = conn.prepareStatement(updateQuery);
            ps2.setInt(1, bookId);
            ps2.executeUpdate();

            System.out.println("Book Returned Successfully!");

            conn.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}