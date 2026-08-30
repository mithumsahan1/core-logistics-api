package main.java.com.logistics.api;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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

                String response = "{\"status\": \"running\"}";
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();

            }else if ("POST".equalsIgnoreCase(method)) {
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes());
                System.out.println("Recieved Payload: " + body );

                String response = "{\"status\": \"created\"}";
                exchange.sendResponseHeaders(201, response.getBytes().length);
                
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            } else {

                exchange.sendResponseHeaders(405, -1);
                exchange.getResponseBody().close();;
                


            }
        });
        server.setExecutor(null); 
        server.start();
        System.out.println("Logistics API server started on http://localhost:8080/api/logistics");
    }
    
}
