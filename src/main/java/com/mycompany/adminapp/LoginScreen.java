package com.mycompany.adminapp;

import com.formdev.flatlaf.themes.FlatMacLightLaf;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.sql.*;
import java.net.URL;

public class LoginScreen extends JFrame {

    private static final String DB_URL = "jdbc:sqlite:PaymentSystem.db";
    private JTextField userField;
    private JPasswordField passField;

    public LoginScreen() {
        initializeSecurityDatabase();

        setTitle("NIS OGUN Workspace | Secure Login");
        setSize(850, 550); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // --- LEFT BRANDING PANEL ---
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(9, 9, 11));
        leftPanel.setPreferredSize(new Dimension(380, 550));
        leftPanel.setBorder(new EmptyBorder(80, 40, 20, 40));

        // SUPER LOGO LOADER
        JLabel logoLabel = new JLabel();
        Image logoImg = null;
        try {
            File[] possiblePaths = {
                new File("recourse/Image/logo.png"),
                new File("src/recourse/Image/logo.png"),
                new File("resources/Image/logo.png"),
                new File("src/main/resources/Image/logo.png"),
                new File("src/main/recourse/Image/logo.png")
            };
            for (File f : possiblePaths) {
                if (f.exists()) {
                    logoImg = new ImageIcon(f.getAbsolutePath()).getImage();
                    break;
                }
            }
            if (logoImg == null) {
                URL imgURL = getClass().getResource("/Image/logo.png");
                if (imgURL == null) imgURL = getClass().getResource("/images/logo.png");
                if (imgURL != null) logoImg = new ImageIcon(imgURL).getImage();
            }
        } catch (Exception e) {}

        if (logoImg != null) {
            logoLabel.setIcon(new ImageIcon(logoImg.getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
        } else {
            logoLabel.setIcon(FontIcon.of(FontAwesomeSolid.SHIELD_ALT, 80, new Color(59, 130, 246)));
        }
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandLabel = new JLabel("NIS OGUN SYSTEM");
        brandLabel.setFont(FontManager.getPoppinsBold(28f));
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandLabel.setBorder(new EmptyBorder(25, 0, 5, 0));

        JLabel subBrand = new JLabel("SECURE ADMIN PORTAL");
        subBrand.setFont(FontManager.getPoppinsRegular(12f));
        subBrand.setForeground(new Color(161, 161, 170));
        subBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(logoLabel);
        leftPanel.add(brandLabel);
        leftPanel.add(subBrand);

        // --- RIGHT FORM PANEL ---
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);
        formContainer.setPreferredSize(new Dimension(320, 400));

        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(FontManager.getPoppinsBold(26f));
        welcomeLabel.setForeground(new Color(24, 24, 27));

        JLabel instr = new JLabel("Please enter your credentials.");
        instr.setFont(FontManager.getPoppinsRegular(14f));
        instr.setForeground(new Color(161, 161, 170));
        instr.setBorder(new EmptyBorder(0, 0, 35, 0));

        userField = new JTextField();
        userField.putClientProperty("JTextField.placeholderText", "Username");
        userField.putClientProperty("JTextField.leadingIcon", FontIcon.of(FontAwesomeSolid.USER, 14, new Color(161, 161, 170)));
        userField.setPreferredSize(new Dimension(800, 48));
        userField.setMaximumSize(new Dimension(800, 48));

        passField = new JPasswordField();
        passField.putClientProperty("JTextField.placeholderText", "Password");
        passField.putClientProperty("JTextField.leadingIcon", FontIcon.of(FontAwesomeSolid.LOCK, 14, new Color(161, 161, 170)));
        passField.putClientProperty("JTextField.showRevealButton", true);
        passField.setPreferredSize(new Dimension(800, 48));
        passField.setMaximumSize(new Dimension(800, 48));

        JButton loginBtn = new JButton("Secure Login");
        loginBtn.setFont(FontManager.getPoppinsBold(14f));
        loginBtn.setBackground(new Color(59, 130, 246));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setPreferredSize(new Dimension(200, 48));
        loginBtn.setMaximumSize(new Dimension(200, 48));
        
        loginBtn.addActionListener(e -> attemptLogin());
        passField.addActionListener(e -> attemptLogin()); 
        
        // --- THIS WRAPPER CENTERS THE BUTTON ---
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrapper.setOpaque(false);
        btnWrapper.add(loginBtn);

        formContainer.add(welcomeLabel);
        formContainer.add(instr);
        formContainer.add(userField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        formContainer.add(passField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 30)));
        formContainer.add(btnWrapper); // Add the centered wrapper instead of the raw button!

        rightPanel.add(formContainer);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
        
        getRootPane().setDefaultButton(loginBtn); // Let Enter key trigger login
    }

    private void initializeSecurityDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS Users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password TEXT NOT NULL)");
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Users");
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement pstmt = conn.prepareStatement("INSERT INTO Users (username, password) VALUES (?, ?)");
                pstmt.setString(1, "admin");
                pstmt.setString(2, "admin123");
                pstmt.executeUpdate();
            }
        } catch (SQLException e) { System.out.println(e.getMessage()); }
    }

    private void attemptLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword()).trim();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Users WHERE username = ? AND password = ?")) {
            pstmt.setString(1, u);
            pstmt.setString(2, p);
            if (pstmt.executeQuery().next()) {
                this.dispose(); 
                new MainDashboard().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.", "Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) { System.out.println(e.getMessage()); }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatMacLightLaf()); 
            UIManager.put("Button.arc", 999); 
            UIManager.put("TextComponent.arc", 999); 
        } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
    }
}