import java.sql.*;

public class ViewBooks {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/library";
        String user = "Isha";
        String password = "Isha@26082005";

        try {
            Connection conn = DriverManager.getConnection(url, user, password);

            String query = "SELECT * FROM books";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(query);

            System.out.println("Books in Library:\n");

            while (rs.next()) {
                int id = rs.getInt("book_id");
                String title = rs.getString("title");
                String author = rs.getString("author");
                boolean available = rs.getBoolean("available");

                System.out.println(id + " | " + title + " | " + author + " | " + available);
            }

            conn.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}