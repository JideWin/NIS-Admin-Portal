// This first line is the crucial fix! It tells Java exactly where this file lives.
package com.mycompany.adminapp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionTest {
    public static void main(String[] args) {
        // The path to your embedded database file
        String databaseUrl = "jdbc:sqlite:PaymentSystem.db";

        try {
            // Attempt to build the connection bridge
            Connection conn = DriverManager.getConnection(databaseUrl);
            
            if (conn != null) {
                System.out.println("SUCCESS! Java is connected to SQLite.");
                
                conn.close(); 
            }
        } catch (SQLException e) {
            System.out.println("FAILED. Something went wrong:");
            System.out.println(e.getMessage());
        }
    }
}