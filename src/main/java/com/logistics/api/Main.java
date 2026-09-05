package com.logistics.api;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.*;

public class Main {

    public static Connection getConnection() throws SQLException {

        String url = "jdbc:postgresql://localhost:5432/core_logistics_db";
        String userName = "midumdewsahan";
        String password = "";

        Connection conn = DriverManager.getConnection(url,userName,password);
        return conn;
    }

    public static void main(String[] args)throws IOException {

        try {
            Connection testConn = getConnection();
            System.out.println("Connected to PostgreSQL successfully!");
            testConn.close();

            } catch (SQLException e) {
        System.out.println("Database connection failed: " + e.getMessage());
             }
    

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/logistics", exchange -> {
            String method = exchange.getRequestMethod();
            
            if ("GET".equalsIgnoreCase(method)) {

                try {
                
                    Connection conn = getConnection();
                    PreparedStatement stmt = conn.prepareStatement("SELECT id, tracking_number, status, weight, destination FROM shipments;");
                    ResultSet rs = stmt.executeQuery();
                    StringBuilder json = new StringBuilder("[");

                while(rs.next()) {
                    int id = rs.getInt("id");
                    String trackingNumber = rs.getString("tracking_number");
                    String status = rs.getString("status");
                    double weight = rs.getDouble("weight");
                    String destination = rs.getString("destination");

                    json.append("{")
                        .append("\"id\":").append(id).append(",")
                        .append("\"trackingNumber\":\"").append(trackingNumber).append("\",")
                        .append("\"status\":\"").append(status).append("\",")
                        .append("\"weight\":").append(weight).append(",")
                        .append("\"destination\":\"").append(destination).append("\"")
                        .append("},");
                }

                if (json.length() > 1) {
                    json.setLength(json.length() - 1);

                }
                json.append("]");
                String response = json.toString();
                byte[] bytes = response.getBytes();

                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();

                rs.close();
                stmt.close();
                conn.close();

                } catch (SQLException e) {
                        e.printStackTrace();
                        exchange.sendResponseHeaders(500, -1);
                        exchange.getResponseBody().close();
                    }
                

            
            } else if ("POST".equalsIgnoreCase(method)) {
                
                try {
                
                    Connection conn = getConnection();
                    String sql = "INSERT INTO shipments (tracking_number, status, weight, destination) VALUES (?, ?, ?, ?);";

                    PreparedStatement stmt = conn.prepareStatement(sql);

                    
                   
                    stmt.setString(1, "LOG-2002");      // tracking_number
                    stmt.setString(2, "IN_TRANSIT");    // status
                    stmt.setDouble(3, 18.4);             // weight
                    stmt.setString(4, "Berlin");         // destination
                    
                    int rowsInserted = stmt.executeUpdate();

                    String response = "{\"status\": \"created\", \"rowsInserted\": " + rowsInserted + "}";
                    exchange.sendResponseHeaders(201, response.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();

                    stmt.close();
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                    exchange.sendResponseHeaders(500, -1);
                    exchange.getResponseBody().close();
                }

            } else {
                exchange.sendResponseHeaders(405, -1);
                exchange.getResponseBody().close();
            }
       }); 

        server.setExecutor(null);
        server.start();
        System.out.println("Logistics API server started on http://localhost:8080/api/logistics");
    }
}