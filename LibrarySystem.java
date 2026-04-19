import java.sql.*;
import java.util.Scanner;

public class LibrarySystem {
    static final String url = "jdbc:mysql://localhost:3306/library";
    static final String user = "Isha";
    static final String password = "Isha@26082005";

    public static void main(String[] args) {

        try (
            Scanner sc = new Scanner(System.in);
            Connection conn = DriverManager.getConnection(url, user, password)
        ) {

            while (true) {
                System.out.println("\n===== Library Menu =====");
                System.out.println("1. Add Book");
                System.out.println("2. View Books");
                System.out.println("3. Issue Book");
                System.out.println("4. Return Book");
                System.out.println("5. Exit");

                System.out.print("Enter choice: ");
                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1) {
                    System.out.print("Enter title: ");
                    String title = sc.nextLine();

                    System.out.print("Enter author: ");
                    String author = sc.nextLine();

                    String query = "INSERT INTO books (title, author, available) VALUES (?, ?, true)";
                    PreparedStatement ps = conn.prepareStatement(query);
                    ps.setString(1, title);
                    ps.setString(2, author);
                    ps.executeUpdate();

                    System.out.println("Book Added!");
                }

                else if (choice == 2) {
                    String query = "SELECT * FROM books";
                    Statement st = conn.createStatement();
                    ResultSet rs = st.executeQuery(query);

                    System.out.println("\nBooks in Library:\n");

                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("book_id") + " | " +
                            rs.getString("title") + " | " +
                            rs.getString("author") + " | " +
                            rs.getBoolean("available")
                        );
                    }
                }

                else if (choice == 3) {
                    System.out.print("Enter Book ID: ");
                    int bookId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Student Name: ");
                    String student = sc.nextLine();

                    String issueQuery = "INSERT INTO issued_books (book_id, student_name) VALUES (?, ?)";
                    PreparedStatement ps = conn.prepareStatement(issueQuery);
                    ps.setInt(1, bookId);
                    ps.setString(2, student);
                    ps.executeUpdate();

                    String updateQuery = "UPDATE books SET available = false WHERE book_id = ?";
                    PreparedStatement ps2 = conn.prepareStatement(updateQuery);
                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();

                    System.out.println("Book Issued!");
                }

                else if (choice == 4) {
                    System.out.print("Enter Book ID: ");
                    int bookId = sc.nextInt();

                    String deleteQuery = "DELETE FROM issued_books WHERE book_id = ?";
                    PreparedStatement ps = conn.prepareStatement(deleteQuery);
                    ps.setInt(1, bookId);
                    ps.executeUpdate();

                    String updateQuery = "UPDATE books SET available = true WHERE book_id = ?";
                    PreparedStatement ps2 = conn.prepareStatement(updateQuery);
                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();

                    System.out.println("Book Returned!");
                }

                else if (choice == 5) {
                    System.out.println("Exiting...");
                    break;
                }

                else {
                    System.out.println("Invalid choice!");
                }
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}