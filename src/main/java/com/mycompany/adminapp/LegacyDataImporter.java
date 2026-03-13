package com.mycompany.adminapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class LegacyDataImporter extends JFrame {

    private static final String DB_URL = "jdbc:sqlite:PaymentSystem.db";
    
    // Default amounts for columns that only have years at the top
    private static final double DEFAULT_SANYAOLU_AMOUNT = 5000.00;
    private static final double DEFAULT_YEARLY_DUES = 10000.00;

    private JTextArea logArea;
    private Map<String, Integer> databaseMembers;

    public LegacyDataImporter() {
        setTitle("NIS OGUN Smart Data Importer");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(20, 20, 10, 20));
        JLabel title = new JLabel("Smart Historical Payments Importer");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JButton importBtn = new JButton("Select CSV File");
        importBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        importBtn.setBackground(new Color(59, 130, 246));
        importBtn.setForeground(Color.WHITE);
        importBtn.setFocusPainted(false);
        importBtn.addActionListener(e -> selectAndProcessFile());
        header.add(importBtn, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(new EmptyBorder(0, 20, 20, 20));
        add(scroll, BorderLayout.CENTER);

        loadMembersFromDatabase();
    }

    private void loadMembersFromDatabase() {
        databaseMembers = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, full_name FROM Members")) {
             
            while (rs.next()) {
                databaseMembers.put(cleanNameForMatching(rs.getString("full_name")), rs.getInt("id"));
            }
            log("✅ Loaded " + databaseMembers.size() + " members from database ready for matching.");
        } catch (Exception e) {
            log("❌ Error loading members from database: " + e.getMessage());
        }
    }

    private String cleanNameForMatching(String rawName) {
        if (rawName == null) return "";
        return rawName.toLowerCase()
                .replace("surv.", "")
                .replace("surv .", "")
                .replace("\"", "")
                .replace(",", "")
                .trim();
    }

    private void selectAndProcessFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select the CSV File");
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            new Thread(() -> processCSV(file)).start();
        }
    }

    private void processCSV(File file) {
        log("--------------------------------------------------");
        log("🚀 Starting SMART import for: " + file.getName());

        try (BufferedReader br = new BufferedReader(new FileReader(file));
             Connection conn = DriverManager.getConnection(DB_URL)) {

            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            String insertSQL = "INSERT INTO Payments (member_id, payment_type, payment_year, amount, payment_date) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);

            String line;
            String[] categories = new String[250]; 
            double[] columnAmounts = new double[250]; 
            String[] columnYears = new String[250]; 
            
            String currentCategory = "General";
            int nameColIdx = -1;
            boolean headersFound = false;
            boolean amountsFound = false;

            while ((line = br.readLine()) != null) {
                // Ignore completely empty lines
                if (line.replace(",", "").trim().isEmpty()) continue;

                // Split by commas, preserving trailing empty columns, ignoring commas inside quotes
                String[] cols = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                int safeLength = Math.min(cols.length, 250); // Prevent array bounds errors
                for (int i = 0; i < safeLength; i++) cols[i] = cols[i].replace("\"", "").trim();

                // STEP 1: DYNAMICALLY FIND HEADERS AND THE NAME COLUMN
                if (!headersFound && (line.contains("BUILDING LEVY") || line.contains("MEMBERS"))) {
                    for (int i = 0; i < safeLength; i++) {
                        if (cols[i].contains("MEMBERS")) {
                            nameColIdx = i; // Found exactly which column holds the names!
                        }
                    }
                    if (nameColIdx != -1) {
                        for (int i = nameColIdx + 1; i < safeLength; i++) {
                            if (!cols[i].isEmpty()) currentCategory = cols[i];
                            categories[i] = currentCategory;
                        }
                        headersFound = true;
                        log("📌 Detected Names in Column: " + nameColIdx);
                    }
                    continue;
                }

                // STEP 2: DYNAMICALLY FIND AMOUNTS AND YEARS
                if (headersFound && !amountsFound && (line.contains("#") || line.contains("₦") || line.matches(".*20[12]\\d.*"))) {
                    for (int i = nameColIdx + 1; i < safeLength; i++) {
                        String val = cols[i];
                        if (val.contains("#") || val.contains("₦")) {
                            try { columnAmounts[i] = Double.parseDouble(val.replaceAll("[^0-9.]", "")); } catch (Exception e) {}
                            columnYears[i] = "All-Time";
                        } else if (val.matches("\\d{4}")) {
                            columnYears[i] = val;
                            if (categories[i] != null && categories[i].contains("SANYAOLU")) columnAmounts[i] = DEFAULT_SANYAOLU_AMOUNT;
                            else if (categories[i] != null && categories[i].contains("YEARLY")) columnAmounts[i] = DEFAULT_YEARLY_DUES;
                        }
                    }
                    amountsFound = true;
                    continue;
                }

                // STEP 3: PROCESS THE ACTUAL MEMBERS AND PAYMENTS
                if (headersFound && amountsFound && safeLength > nameColIdx) {
                    String rawName = cols[nameColIdx];
                    
                    // Skip if the name column is empty or just says "S/N"
                    if (rawName.isEmpty() || rawName.equalsIgnoreCase("S/N") || rawName.matches("\\d+")) {
                        continue; 
                    }

                    int memberId = findMemberId(cleanNameForMatching(rawName));
                    if (memberId == -1) {
                        log("⚠️ Unmatched Member, skipping: " + rawName);
                        continue;
                    }

                    int paymentsAdded = 0;

                    // Scan all payment columns to the right of the name
                    for (int i = nameColIdx + 1; i < safeLength; i++) {
                        String cell = cols[i].toLowerCase();
                        
                        // "pai" catches "paid", "part payment", and Excel corruptions like "pai+C225"
                        if (cell.contains("pai")) {
                            double amountToLog = columnAmounts[i];
                            String yearToLog = columnYears[i] != null ? columnYears[i] : "All-Time";
                            String typeToLog = categories[i] != null ? categories[i] : "General Payment";

                            if (cell.contains("20k")) amountToLog = 20000.00;
                            else if (cell.contains("10k")) amountToLog = 10000.00;
                            else if (cell.contains("5k")) amountToLog = 5000.00;

                            pstmt.setInt(1, memberId);
                            pstmt.setString(2, typeToLog);
                            pstmt.setString(3, yearToLog);
                            pstmt.setDouble(4, amountToLog);
                            pstmt.setString(5, currentDate);
                            pstmt.executeUpdate();
                            
                            paymentsAdded++;
                        }
                    }
                    if(paymentsAdded > 0) log("✅ Processed " + paymentsAdded + " payments for: " + rawName);
                }
            }
            log("==================================================");
            log("🎉 IMPORT COMPLETE FOR: " + file.getName());
            JOptionPane.showMessageDialog(this, "Import Complete for " + file.getName() + "!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            log("❌ ERROR during import: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private int findMemberId(String cleanName) {
        if (databaseMembers.containsKey(cleanName)) return databaseMembers.get(cleanName);
        for (String dbName : databaseMembers.keySet()) {
            if (dbName.contains(cleanName) || cleanName.contains(dbName)) return databaseMembers.get(dbName);
        }
        return -1; 
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LegacyDataImporter().setVisible(true));
    }
}