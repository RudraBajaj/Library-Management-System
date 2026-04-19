import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.*;
import java.util.Scanner;

public class LibraryAPIServer {

    static final String DB_URL = "jdbc:mysql://localhost:3306/library";
    static final String DB_USER = "Isha";
    static final String DB_PASSWORD = "Isha@26082005";

    public static void main(String[] args) throws Exception {
        // Create server on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Define API endpoints
        server.createContext("/api/books", new BooksHandler());
        server.createContext("/api/issue", new IssueHandler());
        server.createContext("/api/return", new ReturnHandler());

        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("Backend API Server is running on http://localhost:8080");
        System.out.println("Press Ctrl+C to stop.");
    }

    // Helper to send JSON responses
    private static void sendJsonResponse(HttpExchange exchange, int statusCode, String jsonResponse) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        byte[] bytes = jsonResponse.getBytes("UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    // Helper for CORS preflight
    private static boolean handlePreflight(HttpExchange exchange) throws IOException {
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            exchange.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    // Helper to read request body
    private static String getRequestBody(HttpExchange exchange) {
        try (InputStream is = exchange.getRequestBody();
             Scanner scanner = new Scanner(is, "UTF-8")) {
            return scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
        } catch (Exception e) {
            return "";
        }
    }

    // Simple JSON value extractor
    private static String extractJsonValue(String json, String key) {
        int keyIndex = json.indexOf("\"" + key + "\"");
        if (keyIndex == -1) return null;
        int colonIndex = json.indexOf(":", keyIndex);
        
        // Find the first non-whitespace character after the colon
        int startValIndex = -1;
        for (int i = colonIndex + 1; i < json.length(); i++) {
            if (!Character.isWhitespace(json.charAt(i))) {
                startValIndex = i;
                break;
            }
        }
        if (startValIndex == -1) return null;

        if (json.charAt(startValIndex) == '"') {
            // It's a string
            int endIndex = json.indexOf("\"", startValIndex + 1);
            return json.substring(startValIndex + 1, endIndex);
        } else {
            // It's a number or boolean
            int commaIndex = json.indexOf(",", startValIndex);
            int braceIndex = json.indexOf("}", startValIndex);
            int endIndex;
            if (commaIndex == -1) {
                endIndex = braceIndex;
            } else if (braceIndex == -1) {
                endIndex = commaIndex;
            } else {
                endIndex = Math.min(commaIndex, braceIndex);
            }
            if (endIndex == -1) return json.substring(startValIndex).trim();
            return json.substring(startValIndex, endIndex).trim();
        }
    }

    static class BooksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handlePreflight(exchange)) return;

            if ("GET".equals(exchange.getRequestMethod())) {
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                     Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT * FROM books")) {

                    StringBuilder jsonBuilder = new StringBuilder("[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) jsonBuilder.append(",");
                        jsonBuilder.append("{")
                                .append("\"book_id\":").append(rs.getInt("book_id")).append(",")
                                .append("\"title\":\"").append(rs.getString("title").replace("\"", "\\\"")).append("\",")
                                .append("\"author\":\"").append(rs.getString("author").replace("\"", "\\\"")).append("\",")
                                .append("\"available\":").append(rs.getBoolean("available"))
                                .append("}");
                        first = false;
                    }
                    jsonBuilder.append("]");
                    sendJsonResponse(exchange, 200, jsonBuilder.toString());

                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
                }
            } else if ("POST".equals(exchange.getRequestMethod())) {
                String body = getRequestBody(exchange);
                String title = extractJsonValue(body, "title");
                String author = extractJsonValue(body, "author");

                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                     PreparedStatement ps = conn.prepareStatement("INSERT INTO books (title, author, available) VALUES (?, ?, true)")) {
                    
                    ps.setString(1, title);
                    ps.setString(2, author);
                    ps.executeUpdate();
                    
                    sendJsonResponse(exchange, 200, "{\"message\":\"Book added successfully!\"}");
                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
                }
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    static class IssueHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handlePreflight(exchange)) return;

            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getRequestBody(exchange);
                String idStr = extractJsonValue(body, "book_id");
                String student = extractJsonValue(body, "student_name");

                try {
                    int bookId = Integer.parseInt(idStr);

                    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                        // Check if available
                        PreparedStatement checkPs = conn.prepareStatement("SELECT available FROM books WHERE book_id = ?");
                        checkPs.setInt(1, bookId);
                        ResultSet rs = checkPs.executeQuery();
                        if (rs.next()) {
                            if (!rs.getBoolean("available")) {
                                sendJsonResponse(exchange, 400, "{\"error\":\"Book is not available!\"}");
                                return;
                            }
                        } else {
                            sendJsonResponse(exchange, 404, "{\"error\":\"Book not found!\"}");
                            return;
                        }

                        PreparedStatement ps = conn.prepareStatement("INSERT INTO issued_books (book_id, student_name) VALUES (?, ?)");
                        PreparedStatement ps2 = conn.prepareStatement("UPDATE books SET available = false WHERE book_id = ?");

                        ps.setInt(1, bookId);
                        ps.setString(2, student);
                        ps.executeUpdate();

                        ps2.setInt(1, bookId);
                        ps2.executeUpdate();

                        sendJsonResponse(exchange, 200, "{\"message\":\"Book issued successfully!\"}");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
                }
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    static class ReturnHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handlePreflight(exchange)) return;

            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getRequestBody(exchange);
                String idStr = extractJsonValue(body, "book_id");

                try {
                    int bookId = Integer.parseInt(idStr);

                    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                        PreparedStatement ps = conn.prepareStatement("DELETE FROM issued_books WHERE book_id = ?");
                        PreparedStatement ps2 = conn.prepareStatement("UPDATE books SET available = true WHERE book_id = ?");

                        ps.setInt(1, bookId);
                        int rows = ps.executeUpdate();
                        
                        if(rows == 0) {
                             sendJsonResponse(exchange, 400, "{\"error\":\"Book was not issued!\"}");
                             return;
                        }

                        ps2.setInt(1, bookId);
                        ps2.executeUpdate();

                        sendJsonResponse(exchange, 200, "{\"message\":\"Book returned successfully!\"}");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
                }
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }
}
