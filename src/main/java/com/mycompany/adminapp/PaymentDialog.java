package com.mycompany.adminapp;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.time.Year;
import java.util.Date;

public class PaymentDialog extends JDialog {

    private static final String DB_URL = "jdbc:sqlite:PaymentSystem.db";
    private int memberId;
    
    private JComboBox<String> typeBox;
    private JComboBox<String> fromYearBox;
    private JComboBox<String> toYearBox;
    private JTextField amountField;

    public PaymentDialog(JFrame parent, int memberId, String memberName, String memberCategory) {
        super(parent, "Process Payment", true);
        this.memberId = memberId;
        
        setSize(480, 480); // Slightly wider and taller to fit the new side-by-side layout nicely
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(9, 9, 11));
        header.setBorder(new EmptyBorder(20, 25, 20, 25));
        
        JLabel title = new JLabel("New Payment");
        title.setFont(FontManager.getPoppinsBold(20f));
        title.setForeground(Color.WHITE);
        
        JLabel sub = new JLabel(memberName + " (" + memberCategory + ")");
        sub.setFont(FontManager.getPoppinsRegular(12f));
        sub.setForeground(new Color(161, 161, 170));
        
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Form Body
        JPanel body = new JPanel(new GridLayout(3, 1, 10, 15));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(25, 30, 25, 30));

        // 1. Payment Type 
        JPanel typePanel = new JPanel(new BorderLayout(0, 5));
        typePanel.setOpaque(false);
        JLabel typeLbl = new JLabel("Payment Type:");
        typeLbl.setFont(FontManager.getPoppinsBold(13f));
        typeBox = new JComboBox<>(new String[]{"Yearly Dues", "Building Levy", "Conference Fee", "Donation", "Registration Fee"});
        typeBox.setFont(FontManager.getPoppinsRegular(14f));
        typePanel.add(typeLbl, BorderLayout.NORTH);
        typePanel.add(typeBox, BorderLayout.CENTER);

        // 2. Dynamic Covering Year(s) - MULTIPLE YEARS UPGRADE
        JPanel yearWrap = new JPanel(new GridLayout(1, 2, 15, 0));
        yearWrap.setOpaque(false);
        
        int currentYear = Year.now().getValue();
        String[] years = new String[21]; // Range: 10 years ago to 10 years in the future
        int index = 0;
        for (int i = currentYear - 10; i <= currentYear + 10; i++) {
            years[index++] = String.valueOf(i);
        }
        
        // FROM YEAR Dropdown
        JPanel fromP = new JPanel(new BorderLayout(0, 5));
        fromP.setOpaque(false);
        JLabel fromLbl = new JLabel("From Year:");
        fromLbl.setFont(FontManager.getPoppinsBold(13f));
        fromYearBox = new JComboBox<>(years);
        fromYearBox.setSelectedItem(String.valueOf(currentYear)); 
        fromYearBox.setFont(FontManager.getPoppinsRegular(14f));
        fromP.add(fromLbl, BorderLayout.NORTH);
        fromP.add(fromYearBox, BorderLayout.CENTER);

        // TO YEAR Dropdown
        JPanel toP = new JPanel(new BorderLayout(0, 5));
        toP.setOpaque(false);
        JLabel toLbl = new JLabel("To Year:");
        toLbl.setFont(FontManager.getPoppinsBold(13f));
        toYearBox = new JComboBox<>(years);
        toYearBox.setSelectedItem(String.valueOf(currentYear)); 
        toYearBox.setFont(FontManager.getPoppinsRegular(14f));
        toP.add(toLbl, BorderLayout.NORTH);
        toP.add(toYearBox, BorderLayout.CENTER);

        yearWrap.add(fromP);
        yearWrap.add(toP);

        // 3. Amount
        JPanel amountPanel = new JPanel(new BorderLayout(0, 5));
        amountPanel.setOpaque(false);
        JLabel amountLbl = new JLabel("Amount Paid (NGN):");
        amountLbl.setFont(FontManager.getPoppinsBold(13f));
        amountField = new JTextField();
        amountField.setFont(FontManager.getPoppinsRegular(14f));
        amountField.putClientProperty("JTextField.leadingIcon", FontIcon.of(FontAwesomeSolid.MONEY_BILL, 14, new Color(161, 161, 170)));
        amountPanel.add(amountLbl, BorderLayout.NORTH);
        amountPanel.add(amountField, BorderLayout.CENTER);

        body.add(typePanel);
        body.add(yearWrap); // Added the new side-by-side year selectors
        body.add(amountPanel);
        add(body, BorderLayout.CENTER);

        // Footer Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        footer.setBackground(new Color(250, 250, 250));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(228, 228, 231)));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(FontManager.getPoppinsBold(13f));
        cancelBtn.setBackground(new Color(244, 244, 245));
        cancelBtn.setForeground(new Color(24, 24, 27));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = new JButton(" Submit Payment ");
        saveBtn.setFont(FontManager.getPoppinsBold(13f));
        saveBtn.setIcon(FontIcon.of(FontAwesomeSolid.CHECK, 13, Color.WHITE));
        saveBtn.setIconTextGap(8);
        saveBtn.setBackground(new Color(16, 185, 129));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.setPreferredSize(new Dimension(170, 40));
        saveBtn.addActionListener(e -> processPayment());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void processPayment() {
        String amountText = amountField.getText().trim();
        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double amount = Double.parseDouble(amountText.replace(",", "")); 
            String type = (String) typeBox.getSelectedItem();
            
            // LOGIC TO COMBINE THE MULTIPLE YEARS
            String fYear = (String) fromYearBox.getSelectedItem();
            String tYear = (String) toYearBox.getSelectedItem();
            String finalYearRange;
            
            if (fYear.equals(tYear)) {
                // If they pick the same year (e.g., From 2024 to 2024), just save "2024"
                finalYearRange = fYear;
            } else {
                // If they pick a range (e.g., From 2022 to 2026), combine them beautifully!
                finalYearRange = fYear + " - " + tYear;
            }
            
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

            String sql = "INSERT INTO Payments (member_id, payment_type, payment_year, amount, payment_date) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, memberId);
                pstmt.setString(2, type);
                pstmt.setString(3, finalYearRange); // Passes "2022 - 2026" safely to database!
                pstmt.setDouble(4, amount);
                pstmt.setString(5, date);
                
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Payment successfully recorded!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose(); 
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for the amount.", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
        }
    }
}