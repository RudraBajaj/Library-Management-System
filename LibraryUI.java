import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LibraryUI {
    static final String url = "jdbc:mysql://localhost:3306/library";
    static final String user = "Isha";
    static final String password = "Isha@26082005";

    public static void main(String[] args) {

        JFrame frame = new JFrame("Library System");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(5, 1));

        JButton addBtn = new JButton("Add Book");
        JButton viewBtn = new JButton("View Books");
        JButton issueBtn = new JButton("Issue Book");
        JButton returnBtn = new JButton("Return Book");
        JButton exitBtn = new JButton("Exit");

        frame.add(addBtn);
        frame.add(viewBtn);
        frame.add(issueBtn);
        frame.add(returnBtn);
        frame.add(exitBtn);

        // ADD BOOK
        addBtn.addActionListener(e -> {
            String title = JOptionPane.showInputDialog("Enter Title:");
            String author = JOptionPane.showInputDialog("Enter Author:");

            try (Connection conn = DriverManager.getConnection(url, user, password);
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO books (title, author, available) VALUES (?, ?, true)")) {
                ps.setString(1, title);
                ps.setString(2, author);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Book Added!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // VIEW BOOKS
        viewBtn.addActionListener(e -> {
            try (Connection conn = DriverManager.getConnection(url, user, password);
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM books")) {

                String data = "";
                while (rs.next()) {
                    data += rs.getInt("book_id") + " | " +
                            rs.getString("title") + " | " +
                            rs.getString("author") + " | " +
                            rs.getBoolean("available") + "\n";
                }

                JOptionPane.showMessageDialog(frame, data);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // ISSUE BOOK
        issueBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog("Enter Book ID:");
            String student = JOptionPane.showInputDialog("Enter Student Name:");

            try {
                int bookId = Integer.parseInt(idStr);
                try (Connection conn = DriverManager.getConnection(url, user, password);
                     PreparedStatement ps = conn.prepareStatement("INSERT INTO issued_books (book_id, student_name) VALUES (?, ?)");
                     PreparedStatement ps2 = conn.prepareStatement("UPDATE books SET available = false WHERE book_id = ?")) {

                    ps.setInt(1, bookId);
                    ps.setString(2, student);
                    ps.executeUpdate();

                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();

                    JOptionPane.showMessageDialog(frame, "Book Issued!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // RETURN BOOK
        returnBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog("Enter Book ID:");

            try {
                int bookId = Integer.parseInt(idStr);
                try (Connection conn = DriverManager.getConnection(url, user, password);
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM issued_books WHERE book_id = ?");
                     PreparedStatement ps2 = conn.prepareStatement("UPDATE books SET available = true WHERE book_id = ?")) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();

                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();

                    JOptionPane.showMessageDialog(frame, "Book Returned!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // EXIT
        exitBtn.addActionListener(e -> System.exit(0));

        frame.setVisible(true);
    }
}