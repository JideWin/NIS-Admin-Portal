package com.mycompany.adminapp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseSetup {

    private static final String DB_URL = "jdbc:sqlite:PaymentSystem.db";

    public static void main(String[] args) {
        // SQL command to create the Members (Payees) table
        String createMembersTable = "CREATE TABLE IF NOT EXISTS Members ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "full_name TEXT NOT NULL, "
                + "membership_category TEXT, " // e.g., 'Fellow', 'Full Member', 'Student'
                + "contact_info TEXT, "
                + "date_added DATE DEFAULT CURRENT_DATE"
                + ");";

        // SQL command to create the Payments (Receipts) table
        String createPaymentsTable = "CREATE TABLE IF NOT EXISTS Payments ("
                + "receipt_no INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "member_id INTEGER NOT NULL, "
                + "payment_type TEXT NOT NULL, " // e.g., 'Yearly Dues', 'Building Levy', 'Library Levy'
                + "payment_year TEXT, "          // e.g., '2021', '2022'
                + "amount REAL, "
                + "payment_status TEXT DEFAULT 'Paid', " 
                + "payment_date DATE DEFAULT CURRENT_DATE, "
                + "FOREIGN KEY (member_id) REFERENCES Members(id)"
                + ");";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            // Execute the commands to build the tables
            stmt.execute(createMembersTable);
            stmt.execute(createPaymentsTable);
            
            System.out.println("SUCCESS! Database tables have been created.");
            
        } catch (SQLException e) {
            System.out.println("Error creating tables:");
            System.out.println(e.getMessage());
        }
    }
}