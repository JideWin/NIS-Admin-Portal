package com.mycompany.adminapp;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class DataImporter { // Notice this now matches your file name!

    private static final String DB_URL = "jdbc:sqlite:PaymentSystem.db";

    public static void main(String[] args) {
        // We define the EXACT file names, their categories, and the specific column index where the names live
        String[][] filesToImport = {
            {"Associate.csv", "Associate", "1"},
            {"Fellow.csv", "Fellow", "2"},
            {"Full Member.csv", "Full Member", "3"},
            {"Probationer.csv", "Probationer", "1"},
            {"Students.csv", "Student", "1"}
        };

        System.out.println("Starting Master Import...\n");

        // Loop through each file and process it
        for (String[] fileData : filesToImport) {
            String fileName = fileData[0];
            String category = fileData[1];
            int nameColumnIndex = Integer.parseInt(fileData[2]);
            
            importMembers(fileName, category, nameColumnIndex);
        }
        
        System.out.println("\nALL IMPORTS COMPLETE! The Database is fully loaded.");
    }

    public static void importMembers(String fileLocation, String category, int nameColumnIndex) {
        String insertSQL = "INSERT INTO Members (full_name, membership_category) VALUES (?, ?)";
        String commaSplitter = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)"; 

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(insertSQL);
             BufferedReader br = new BufferedReader(new FileReader(fileLocation))) {

            String line;
            int importCount = 0;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] columns = line.split(commaSplitter, -1);
                
                // Ensure the row has enough columns to contain a name
                if (columns.length > nameColumnIndex) {
                    // Extract the name, remove quotes, and clear surrounding spaces
                    String name = columns[nameColumnIndex].replace("\"", "").trim(); 
                    
                    // Filter out headers, empty cells, numbers, or "LATE" markers
                    if(!name.isEmpty() && 
                       !name.equalsIgnoreCase("LATE") && 
                       !name.contains("MEMBERS") && 
                       !name.contains("YEARLY DUES") &&
                       !name.matches("\\d+")) { // ignores standalone numbers like "2020"
                        
                        pstmt.setString(1, name);
                        pstmt.setString(2, category);
                        pstmt.executeUpdate();
                        importCount++;
                    }
                }
            }
            System.out.println("SUCCESS! Imported " + importCount + " records from " + fileLocation);

        } catch (Exception e) {
            System.out.println("FAILED on file [" + fileLocation + "]: " + e.getMessage());
        }
    }
}