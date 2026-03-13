package com.mycompany.adminapp;

import com.formdev.flatlaf.themes.FlatMacLightLaf;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MainDashboard extends JFrame {

    private static final String DB_URL = "jdbc:sqlite:PaymentSystem.db";
    private final CardLayout cardLayout;
    private final JPanel mainContentCards;

    private DefaultTableModel membersTableModel, receiptsTableModel, reportsTableModel;
    private JTable membersTable, receiptsTable, reportsTable;
    
    private JLabel totalMembersLabel, totalRevenueLabel, totalReceiptsLabel, reportSumLabel, reportTitleLabel;
    private JTextField memberSearchField, receiptSearchField, reportSearchField;
    private JButton editBtn, deleteBtn, payBtn, reprintBtn, deleteReceiptBtn;

    private JList<String> memberReportList;
    private DefaultListModel<String> memberListModel;
    private List<String> fullMemberList; 
    
    private JComboBox<String> adminUserCombo; 

    // --- NEW: PROGRESS BAR & STATUS ---
    private JLabel statusLabel;
    private JProgressBar progressBar;

    public MainDashboard() {
        setTitle("NIS OGUN Workspace | Admin Portal");
        setSize(1350, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        mainContentCards = new JPanel(cardLayout);
        fullMemberList = new ArrayList<>();

        mainContentCards.add(createMembersScreen(), "MEMBERS");
        mainContentCards.add(createReceiptsScreen(), "RECEIPTS");
        mainContentCards.add(createReportsScreen(), "REPORTS"); 
        mainContentCards.add(createSettingsScreen(), "SETTINGS");

        add(createSidebar(), BorderLayout.WEST);
        add(mainContentCards, BorderLayout.CENTER);
        
        // --- ADD GLOBAL STATUS BAR AT THE BOTTOM ---
        add(createStatusBar(), BorderLayout.SOUTH);

        refreshAllData();
    }

    // --- NEW PROGRESS BAR MANAGER ---
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(244, 244, 245));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(228, 228, 231)),
            new EmptyBorder(8, 20, 8, 20)
        ));

        statusLabel = new JLabel("System Ready");
        statusLabel.setFont(FontManager.getPoppinsRegular(12f));
        statusLabel.setForeground(new Color(100, 116, 139));

        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(200, 10));
        progressBar.setVisible(false); // Hidden by default until needed

        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(progressBar, BorderLayout.EAST);
        return statusBar;
    }

    public void showProgress(String message, boolean isWorking) {
        statusLabel.setText(message);
        progressBar.setVisible(isWorking);
        progressBar.setIndeterminate(isWorking);
        if (!isWorking) statusLabel.setText("System Ready");
    }

    private void refreshAllData() {
        performMemberSearch("");
        performReceiptSearch("");
        loadMembersForReports(); 
        updateDashboardMetrics();
        refreshUserCombo(); 
    }

    // ==========================================
    // SIDEBAR NAVIGATION
    // ==========================================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(9, 9, 11));
        
        sidebar.setPreferredSize(new Dimension(290, 850));
        sidebar.setMinimumSize(new Dimension(290, 850));
        sidebar.setBorder(new EmptyBorder(40, 0, 20, 0)); 

        JLabel brandLabel = new JLabel("NIS OGUN SYSTEM");
        brandLabel.setFont(FontManager.getPoppinsBold(26f));
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(brandLabel);

        JLabel subBrand = new JLabel("ADMIN PORTAL");
        subBrand.setFont(FontManager.getPoppinsRegular(11f));
        subBrand.setForeground(new Color(161, 161, 170));
        subBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
        subBrand.setBorder(new EmptyBorder(2, 0, 40, 0));
        sidebar.add(subBrand);

        sidebar.add(createNavButton("Members Database", FontAwesomeSolid.USERS, "MEMBERS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5))); 
        sidebar.add(createNavButton("Receipt History", FontAwesomeSolid.RECEIPT, "RECEIPTS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Financial Reports", FontAwesomeSolid.CHART_PIE, "REPORTS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("System Settings", FontAwesomeSolid.COG, "SETTINGS"));

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton createNavButton(String text, FontAwesomeSolid icon, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(FontManager.getPoppinsBold(14f));
        btn.setForeground(new Color(161, 161, 170)); 
        btn.setBackground(new Color(9, 9, 11)); 
        btn.setIcon(FontIcon.of(icon, 18, new Color(161, 161, 170))); 
        btn.setIconTextGap(15); 
        
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.setAlignmentX(Component.CENTER_ALIGNMENT); 
        btn.setMaximumSize(new Dimension(290, 50)); 
        btn.setMinimumSize(new Dimension(290, 50));
        btn.setPreferredSize(new Dimension(290, 50));
        btn.setHorizontalAlignment(SwingConstants.LEFT); 
        
        btn.setBorder(new EmptyBorder(0, 40, 0, 0)); 
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(39, 39, 42)); 
                btn.setForeground(Color.WHITE);
                btn.setIcon(FontIcon.of(icon, 18, Color.WHITE));
                btn.setBorder(new EmptyBorder(0, 48, 0, 0)); 
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(9, 9, 11));
                btn.setForeground(new Color(161, 161, 170));
                btn.setIcon(FontIcon.of(icon, 18, new Color(161, 161, 170)));
                btn.setBorder(new EmptyBorder(0, 40, 0, 0)); 
            }
        });

        btn.addActionListener(e -> {
            cardLayout.show(mainContentCards, cardName);
            refreshAllData();
        });
        
        return btn;
    }

    // ==========================================
    // SCREEN 1: MEMBERS DATABASE
    // ==========================================
    private JPanel createMembersScreen() {
        JPanel panel = new JPanel(new BorderLayout(30, 30));
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(new EmptyBorder(40, 45, 40, 45));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 25, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.add(createSummaryCard("Total Members", FontAwesomeSolid.USERS, "0", new Color(59, 130, 246)));
        cardsPanel.add(createSummaryCard("Total Revenue", FontAwesomeSolid.MONEY_BILL_WAVE, "NGN 0.00", new Color(16, 185, 129)));
        cardsPanel.add(createSummaryCard("Receipts Issued", FontAwesomeSolid.FILE_INVOICE_DOLLAR, "0", new Color(139, 92, 246)));

        JPanel tableCard = new JPanel(new BorderLayout(0, 20));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 228, 231), 1, true), new EmptyBorder(25, 25, 25, 25)));

        memberSearchField = new JTextField();
        memberSearchField.setPreferredSize(new Dimension(350, 42));
        memberSearchField.putClientProperty("JTextField.placeholderText", "Search member database...");
        memberSearchField.putClientProperty("JTextField.leadingIcon", FontIcon.of(FontAwesomeSolid.SEARCH, 14, new Color(161, 161, 170)));
        memberSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { performMemberSearch(memberSearchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { performMemberSearch(memberSearchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { performMemberSearch(memberSearchField.getText()); }
        });

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setOpaque(false);
        editBtn = createActionButton("Edit", FontAwesomeSolid.EDIT, new Color(244, 244, 245), new Color(24, 24, 27));
        deleteBtn = createActionButton("Delete", FontAwesomeSolid.TRASH, new Color(254, 242, 242), new Color(220, 38, 38));
        payBtn = createActionButton("Pay Fee", FontAwesomeSolid.CREDIT_CARD, new Color(59, 130, 246), Color.WHITE);
        JButton addBtn = createActionButton("Add Member", FontAwesomeSolid.USER_PLUS, new Color(16, 185, 129), Color.WHITE);

        editBtn.addActionListener(e -> editSelectedMember());
        deleteBtn.addActionListener(e -> deleteSelectedMember());
        payBtn.addActionListener(e -> openPaymentWindowFromTable());
        addBtn.addActionListener(e -> showAddMemberDialog());

        actionBtns.add(editBtn); actionBtns.add(deleteBtn); actionBtns.add(payBtn); actionBtns.add(addBtn);
        
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(memberSearchField, BorderLayout.WEST); toolbar.add(actionBtns, BorderLayout.EAST);

        membersTableModel = new DefaultTableModel(new String[]{"ID No.", "Full Name", "Category", "Date Joined"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        membersTable = setupStyledTable(membersTableModel);
        membersTable.getSelectionModel().addListSelectionListener(e -> {
            boolean sel = membersTable.getSelectedRow() != -1;
            editBtn.setEnabled(sel); deleteBtn.setEnabled(sel); payBtn.setEnabled(sel);
        });

        JScrollPane tableScroll = new JScrollPane(membersTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder()); 
        tableScroll.getViewport().setBackground(Color.WHITE);

        tableCard.add(toolbar, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        
        panel.add(cardsPanel, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // SCREEN 2: RECEIPTS
    // ==========================================
    private JPanel createReceiptsScreen() {
        JPanel panel = new JPanel(new BorderLayout(30, 30));
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(new EmptyBorder(40, 45, 40, 45));

        receiptSearchField = new JTextField();
        receiptSearchField.setPreferredSize(new Dimension(350, 42));
        receiptSearchField.putClientProperty("JTextField.placeholderText", "Search payee...");
        receiptSearchField.putClientProperty("JTextField.leadingIcon", FontIcon.of(FontAwesomeSolid.SEARCH, 14, new Color(161, 161, 170)));
        receiptSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { performReceiptSearch(receiptSearchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { performReceiptSearch(receiptSearchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { performReceiptSearch(receiptSearchField.getText()); }
        });

        reprintBtn = createActionButton("Preview Receipt", FontAwesomeSolid.FILE_INVOICE, new Color(59, 130, 246), Color.WHITE);
        reprintBtn.setEnabled(false);
        reprintBtn.addActionListener(e -> reprintSelectedReceipt());

        deleteReceiptBtn = createActionButton("Delete Payment", FontAwesomeSolid.TRASH, new Color(254, 242, 242), new Color(220, 38, 38));
        deleteReceiptBtn.setEnabled(false);
        deleteReceiptBtn.addActionListener(e -> deleteSelectedReceipt());

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setOpaque(false);
        actionBtns.add(deleteReceiptBtn);
        actionBtns.add(reprintBtn);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false); 
        toolbar.add(receiptSearchField, BorderLayout.WEST); 
        toolbar.add(actionBtns, BorderLayout.EAST);

        receiptsTableModel = new DefaultTableModel(new String[]{"No.", "Payee", "Type", "Year", "Amount (NGN)", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        receiptsTable = setupStyledTable(receiptsTableModel);
        receiptsTable.getSelectionModel().addListSelectionListener(e -> {
            boolean sel = receiptsTable.getSelectedRow() != -1;
            reprintBtn.setEnabled(sel);
            deleteReceiptBtn.setEnabled(sel);
        });

        JScrollPane tableScroll = new JScrollPane(receiptsTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(Color.WHITE);

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(Color.WHITE); 
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 228, 231), 1, true), new EmptyBorder(25, 25, 25, 25)));
        card.add(toolbar, BorderLayout.NORTH); 
        card.add(tableScroll, BorderLayout.CENTER);
        
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // SCREEN 3: FINANCIAL REPORTS 
    // ==========================================
    private JPanel createReportsScreen() {
        JPanel panel = new JPanel(new BorderLayout(30, 30));
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(new EmptyBorder(40, 45, 40, 45));

        JLabel title = new JLabel("Lifetime Financial Statements");
        title.setFont(FontManager.getPoppinsBold(30f));
        panel.add(title, BorderLayout.NORTH);

        JPanel splitView = new JPanel(new BorderLayout(25, 0));
        splitView.setOpaque(false);

        JPanel leftCard = new JPanel(new BorderLayout(0, 15));
        leftCard.setBackground(Color.WHITE);
        leftCard.setPreferredSize(new Dimension(320, 0));
        leftCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 228, 231), 1, true), new EmptyBorder(20, 20, 20, 20)));

        reportSearchField = new JTextField();
        reportSearchField.setPreferredSize(new Dimension(0, 42));
        reportSearchField.putClientProperty("JTextField.placeholderText", "Search members...");
        reportSearchField.putClientProperty("JTextField.leadingIcon", FontIcon.of(FontAwesomeSolid.SEARCH, 14, new Color(161, 161, 170)));
        reportSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterReportMembers(reportSearchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterReportMembers(reportSearchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterReportMembers(reportSearchField.getText()); }
        });

        memberListModel = new DefaultListModel<>();
        memberReportList = new JList<>(memberListModel);
        memberReportList.setFont(FontManager.getPoppinsRegular(14f));
        memberReportList.setFixedCellHeight(40);
        memberReportList.setSelectionBackground(new Color(240, 249, 255));
        memberReportList.setSelectionForeground(new Color(15, 23, 42));
        memberReportList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = memberReportList.getSelectedValue();
                if (selected != null) generateFinancialReport(selected);
            }
        });

        JScrollPane listScroll = new JScrollPane(memberReportList);
        listScroll.setBorder(BorderFactory.createEmptyBorder());

        leftCard.add(reportSearchField, BorderLayout.NORTH);
        leftCard.add(listScroll, BorderLayout.CENTER);

        JPanel rightCard = new JPanel(new BorderLayout(0, 20));
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 228, 231), 1, true), new EmptyBorder(25, 25, 25, 25)));

        JPanel rightHeader = new JPanel(new BorderLayout());
        rightHeader.setOpaque(false);
        
        reportTitleLabel = new JLabel("Select a member to view statement");
        reportTitleLabel.setFont(FontManager.getPoppinsBold(18f));

        JButton printBtn = createActionButton("Preview & Print", FontAwesomeSolid.FILE_INVOICE, new Color(139, 92, 246), Color.WHITE);
        printBtn.addActionListener(e -> {
            showProgress("Generating Statement...", true);
            Timer t = new Timer(500, evt -> { openPrintPreview(); showProgress("", false); });
            t.setRepeats(false); t.start();
        });

        rightHeader.add(reportTitleLabel, BorderLayout.WEST);
        rightHeader.add(printBtn, BorderLayout.EAST);

        reportsTableModel = new DefaultTableModel(new String[]{"Date Paid", "Payee Name", "Description", "Year", "Amount (NGN)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        reportsTable = setupStyledTable(reportsTableModel);
        
        JScrollPane tableScroll = new JScrollPane(reportsTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(Color.WHITE);

        reportSumLabel = new JLabel("Total Contributions: NGN 0.00");
        reportSumLabel.setFont(FontManager.getPoppinsBold(20f));
        reportSumLabel.setForeground(new Color(16, 185, 129));

        rightCard.add(rightHeader, BorderLayout.NORTH);
        rightCard.add(tableScroll, BorderLayout.CENTER);
        rightCard.add(reportSumLabel, BorderLayout.SOUTH);

        splitView.add(leftCard, BorderLayout.WEST);
        splitView.add(rightCard, BorderLayout.CENTER);

        panel.add(splitView, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // SCREEN 4: SETTINGS 
    // ==========================================
    private JPanel createSettingsScreen() {
        JPanel panel = new JPanel(new BorderLayout(30, 30));
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(new EmptyBorder(40, 45, 40, 45));

        JPanel grid = new JPanel(new GridLayout(2, 2, 30, 30)); 
        grid.setOpaque(false);

        JPanel pCard = new JPanel(new BorderLayout(0, 15));
        pCard.setBackground(Color.WHITE); 
        pCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 228, 231), 1, true), new EmptyBorder(30, 30, 30, 30)));
        
        JPanel pForm = new JPanel(new GridLayout(4, 1, 5, 5));
        pForm.setOpaque(false);
        JTextField newUserField = new JTextField(); 
        JPasswordField newPassField = new JPasswordField();
        pForm.add(new JLabel("New Administrator Username:")); 
        pForm.add(newUserField); 
        pForm.add(new JLabel("Account Password:")); 
        pForm.add(newPassField);
        
        JButton s = createActionButton("Create Account", FontAwesomeSolid.USER_PLUS, new Color(16, 185, 129), Color.WHITE);
        s.addActionListener(e -> createNewSystemUser(newUserField.getText(), new String(newPassField.getPassword()), newUserField, newPassField));
        
        JPanel sWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); 
        sWrap.setOpaque(false); sWrap.add(s); 
        
        pCard.add(pForm, BorderLayout.CENTER);
        pCard.add(sWrap, BorderLayout.SOUTH);

        JPanel dCard = new JPanel(new BorderLayout(0, 15));
        dCard.setBackground(Color.WHITE); 
        dCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 228, 231), 1, true), new EmptyBorder(30, 30, 30, 30)));
        
        JPanel dForm = new JPanel(new GridLayout(4, 1, 5, 5));
        dForm.setOpaque(false);
        dForm.add(new JLabel("Select Administrator to Remove:")); 
        
        adminUserCombo = new JComboBox<>();
        adminUserCombo.setFont(FontManager.getPoppinsRegular(14f));
        dForm.add(adminUserCombo); 
        dForm.add(new JLabel("")); 
        dForm.add(new JLabel(""));
        
        JButton dBtn = createActionButton("Delete Account", FontAwesomeSolid.TRASH, new Color(254, 242, 242), new Color(220, 38, 38));
        dBtn.addActionListener(e -> deleteSelectedSystemUser());
        
        JPanel dWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); 
        dWrap.setOpaque(false); dWrap.add(dBtn); 
        
        dCard.add(dForm, BorderLayout.CENTER);
        dCard.add(dWrap, BorderLayout.SOUTH);

        JPanel bCard = new JPanel(new BorderLayout(0, 15));
        bCard.setBackground(Color.WHITE); 
        bCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 228, 231), 1, true), new EmptyBorder(30, 30, 30, 30)));
        
        JLabel bInfo = new JLabel("<html><b>System Data Backup:</b><br><br>Regularly create a secure local copy of your database to an external drive to prevent data loss.</html>");
        bInfo.setFont(FontManager.getPoppinsRegular(13f));
        bInfo.setForeground(new Color(100, 116, 139));
        
        JButton b = createActionButton("Backup Database", FontAwesomeSolid.DATABASE, new Color(59, 130, 246), Color.WHITE);
        b.addActionListener(e -> backupDatabase());
        JPanel bWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); 
        bWrap.setOpaque(false); bWrap.add(b); 

        bCard.add(bInfo, BorderLayout.CENTER);
        bCard.add(bWrap, BorderLayout.SOUTH);

        grid.add(pCard); 
        grid.add(dCard);
        grid.add(bCard);
        
        JPanel emptyPanel = new JPanel(); 
        emptyPanel.setOpaque(false);
        grid.add(emptyPanel);
        
        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setOpaque(false);
        topWrapper.add(grid, BorderLayout.NORTH);
        
        panel.add(topWrapper, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // CORE LOGIC 
    // ==========================================

    private void updateDashboardMetrics() {
        SwingUtilities.invokeLater(() -> {
            try (Connection conn = DriverManager.getConnection(DB_URL); Statement stmt = conn.createStatement()) {
                ResultSet r1 = stmt.executeQuery("SELECT COUNT(id) FROM Members"); 
                if (r1.next()) totalMembersLabel.setText(r1.getString(1));
                
                ResultSet r2 = stmt.executeQuery("SELECT COALESCE(SUM(amount), 0) FROM Payments"); 
                if (r2.next()) totalRevenueLabel.setText("NGN " + String.format("%,.2f", r2.getDouble(1)));
                
                ResultSet r3 = stmt.executeQuery("SELECT COUNT(receipt_no) FROM Payments"); 
                if (r3.next()) totalReceiptsLabel.setText(r3.getString(1));
            } catch (Exception e) {}
        });
    }

    private void loadMembersForReports() {
        fullMemberList.clear();
        fullMemberList.add("All Members"); 
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT full_name FROM Members ORDER BY full_name ASC")) {
            while (rs.next()) fullMemberList.add(rs.getString(1));
        } catch (Exception e) {}
        
        filterReportMembers(""); 
        memberReportList.setSelectedIndex(0); 
    }

    private void filterReportMembers(String searchText) {
        memberListModel.clear();
        String lowerSearch = searchText.toLowerCase();
        for (String name : fullMemberList) {
            if (name.toLowerCase().contains(lowerSearch)) memberListModel.addElement(name);
        }
    }

    private void generateFinancialReport(String selectedName) {
        if (selectedName == null) return;
        
        reportsTableModel.setRowCount(0);
        double total = 0;
        boolean isAllMembers = selectedName.equals("All Members");
        
        reportTitleLabel.setText(isAllMembers ? "Organization Lifetime Records" : "Statement for: " + selectedName);

        String sql = isAllMembers 
            ? "SELECT p.payment_date, m.full_name, p.payment_type, p.payment_year, p.amount FROM Payments p JOIN Members m ON p.member_id = m.id ORDER BY p.payment_date DESC"
            : "SELECT p.payment_date, m.full_name, p.payment_type, p.payment_year, p.amount FROM Payments p JOIN Members m ON p.member_id = m.id WHERE m.full_name = ? ORDER BY p.payment_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (!isAllMembers) pstmt.setString(1, selectedName);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                double a = rs.getDouble("amount");
                total += a;
                reportsTableModel.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), "NGN " + String.format("%,.2f", a)});
            }
            reportSumLabel.setText("Total Contributions: NGN " + String.format("%,.2f", total));
        } catch (Exception e) {}
    }

    private void openPrintPreview() {
        String name = memberReportList.getSelectedValue();
        if (name == null) name = "All Members";
        
        List<String[]> data = new ArrayList<>();
        for (int i = 0; i < reportsTableModel.getRowCount(); i++) {
            data.add(new String[]{
                reportsTableModel.getValueAt(i, 2).toString(), 
                reportsTableModel.getValueAt(i, 3).toString(), 
                reportsTableModel.getValueAt(i, 4).toString().replace("NGN ", "").replace("NGN", "") 
            });
        }
        
        String category = "All Profiles";
        if (!name.equals("All Members")) {
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement ps = conn.prepareStatement("SELECT membership_category FROM Members WHERE full_name = ? LIMIT 1")) {
                 ps.setString(1, name);
                 ResultSet rs = ps.executeQuery();
                 if(rs.next()) category = rs.getString(1);
            } catch(Exception e) {}
        }

        new StatementPreviewDialog(this, name, category, data).setVisible(true);
    }

    private void performMemberSearch(String t) {
        membersTableModel.setRowCount(0);
        String sql = "SELECT id, full_name, membership_category, date_joined FROM Members WHERE full_name LIKE ? ORDER BY id DESC";
        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement p = conn.prepareStatement(sql)) {
            p.setString(1, "%" + t + "%"); ResultSet rs = p.executeQuery();
            while (rs.next()) {
                String joinDate = rs.getString("date_joined");
                if (joinDate == null || joinDate.trim().isEmpty() || joinDate.equals("null")) joinDate = "Legacy Record";
                membersTableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("full_name"), rs.getString("membership_category"), joinDate});
            }
        } catch (Exception e) {
            try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement p = conn.prepareStatement("SELECT * FROM Members WHERE full_name LIKE ? ORDER BY id DESC")) {
                p.setString(1, "%" + t + "%"); ResultSet rs = p.executeQuery();
                while (rs.next()) membersTableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("full_name"), rs.getString("membership_category"), "Legacy Record"});
            } catch (Exception ex) {}
        }
    }

    private void performReceiptSearch(String t) {
        receiptsTableModel.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement p = conn.prepareStatement("SELECT p.receipt_no, m.full_name, p.payment_type, p.payment_year, p.amount, p.payment_date FROM Payments p JOIN Members m ON p.member_id = m.id WHERE m.full_name LIKE ? ORDER BY p.receipt_no DESC")) {
            p.setString(1, "%" + t + "%"); ResultSet rs = p.executeQuery();
            while (rs.next()) receiptsTableModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), "NGN " + String.format("%,.2f", rs.getDouble(5)), rs.getString(6)});
        } catch (Exception e) {}
    }

    // ==========================================
    // UI HELPERS
    // ==========================================
    private JTable setupStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model); 
        t.setRowHeight(48); 
        t.setFont(FontManager.getPoppinsRegular(14f)); 
        t.getTableHeader().setFont(FontManager.getPoppinsBold(12f));
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(244, 244, 245));
        t.setIntercellSpacing(new Dimension(10, 10)); 
        t.putClientProperty("JTable.showAlternateRowColor", true); 
        return t;
    }

    private JButton createActionButton(String text, FontAwesomeSolid icon, Color bg, Color fg) {
        JButton b = new JButton(" " + text + " ");
        b.setFont(FontManager.getPoppinsBold(13f));
        b.setIcon(FontIcon.of(icon, 13, fg));
        b.setBackground(bg); b.setForeground(fg);
        
        int calculatedWidth = Math.max(130, b.getPreferredSize().width + 20);
        b.setPreferredSize(new Dimension(calculatedWidth, 42)); 
        
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false); b.setBorderPainted(false);
        return b;
    }

    private JPanel createSummaryCard(String title, FontAwesomeSolid icon, String val, Color acc) {
        JPanel c = new JPanel(new BorderLayout(0, 8)); 
        c.setBackground(Color.WHITE); 
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(4, 1, 1, 1, acc), 
            new EmptyBorder(20, 25, 20, 25)
        ));
        
        JLabel t = new JLabel(title.toUpperCase()); 
        t.setFont(FontManager.getPoppinsBold(11f)); 
        t.setIcon(FontIcon.of(icon, 12, Color.GRAY));
        
        JLabel v = new JLabel(val); 
        v.setFont(FontManager.getPoppinsBold(28f));
        
        if (title.contains("Members")) totalMembersLabel = v;
        if (title.contains("Revenue")) totalRevenueLabel = v;
        if (title.contains("Receipts")) totalReceiptsLabel = v;
        
        c.add(t, BorderLayout.NORTH); 
        c.add(v, BorderLayout.CENTER);
        return c;
    }

   private void showAddMemberDialog() {
        // --- CREATE A CUSTOM, SPACIOUS PANEL ---
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setPreferredSize(new Dimension(380, 220)); // Make the dialog much bigger!
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel nameLabel = new JLabel("Member's Full Name:");
        nameLabel.setFont(FontManager.getPoppinsBold(14f));
        
        JTextField nameField = new JTextField();
        nameField.setFont(FontManager.getPoppinsRegular(15f));
        nameField.putClientProperty("JTextField.placeholderText", "e.g. Adebayo, A. Babajide");
        
        JLabel catLabel = new JLabel("Membership Category:");
        catLabel.setFont(FontManager.getPoppinsBold(14f));
        
        JComboBox<String> catBox = new JComboBox<>(new String[]{"Fellow", "Full Member", "Associate", "Probationer", "Student"});
        catBox.setFont(FontManager.getPoppinsRegular(15f));

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(catLabel);
        panel.add(catBox);

        // PLAIN_MESSAGE removes the default blue '?' icon for a cleaner, modern look
        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String joinDate = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
            
            try (Connection conn = DriverManager.getConnection(DB_URL); Statement stmt = conn.createStatement()) {
                try { stmt.execute("ALTER TABLE Members ADD COLUMN date_joined TEXT"); } catch (Exception ignored) {} 
                
                String sql = "INSERT INTO Members (full_name, membership_category, date_joined) VALUES (?, ?, ?)";
                try (PreparedStatement p = conn.prepareStatement(sql)) {
                    p.setString(1, name); 
                    p.setString(2, (String) catBox.getSelectedItem()); 
                    p.setString(3, joinDate); 
                    
                    p.executeUpdate(); 
                    
                    JOptionPane.showMessageDialog(this, "New member added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData(); 
                }
            } catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); 
            }
        }
    }

    private void editSelectedMember() {
        int r = membersTable.getSelectedRow(); if (r == -1) return;
        int mR = membersTable.convertRowIndexToModel(r);
        JTextField n = new JTextField(membersTableModel.getValueAt(mR,1).toString());
        if (JOptionPane.showConfirmDialog(this, new Object[]{"New Name:", n}, "Edit", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement p = conn.prepareStatement("UPDATE Members SET full_name = ? WHERE id = ?")) {
                p.setString(1, n.getText()); p.setInt(2, (int)membersTableModel.getValueAt(mR,0)); p.executeUpdate(); performMemberSearch("");
            } catch (Exception e) {}
        }
    }

    private void deleteSelectedMember() {
        int r = membersTable.getSelectedRow(); if (r == -1) return;
        int mR = membersTable.convertRowIndexToModel(r);
        int memberId = (int)membersTableModel.getValueAt(mR,0);
        String memberName = membersTableModel.getValueAt(mR,1).toString();
        
        if (JOptionPane.showConfirmDialog(this, "WARNING: This will delete " + memberName + " AND all of their recorded payments.\n\nProceed?", "Delete Member & Records", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL); 
                 PreparedStatement delPayments = conn.prepareStatement("DELETE FROM Payments WHERE member_id = ?");
                 PreparedStatement delMember = conn.prepareStatement("DELETE FROM Members WHERE id = ?")) {
                delPayments.setInt(1, memberId); delPayments.executeUpdate();
                delMember.setInt(1, memberId); delMember.executeUpdate();
                JOptionPane.showMessageDialog(this, "Member and all associated payments deleted.");
                refreshAllData(); 
            } catch (Exception e) {}
        }
    }

    private void openPaymentWindowFromTable() {
        int r = membersTable.getSelectedRow(); if (r != -1) {
            int mR = membersTable.convertRowIndexToModel(r);
            new PaymentDialog(this, (int)membersTableModel.getValueAt(mR,0), membersTableModel.getValueAt(mR,1).toString(), membersTableModel.getValueAt(mR,2).toString()).setVisible(true);
            refreshAllData();
        }
    }

    private void deleteSelectedReceipt() {
        int r = receiptsTable.getSelectedRow(); if (r == -1) return;
        int mR = receiptsTable.convertRowIndexToModel(r);
        int receiptNo = (int) receiptsTableModel.getValueAt(mR, 0);
        String payeeName = receiptsTableModel.getValueAt(mR, 1).toString();
        String amount = receiptsTableModel.getValueAt(mR, 4).toString();
        
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this payment of " + amount + " for " + payeeName + "?", "Delete Payment", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement p = conn.prepareStatement("DELETE FROM Payments WHERE receipt_no = ?")) {
                p.setInt(1, receiptNo); p.executeUpdate(); 
                JOptionPane.showMessageDialog(this, "Payment successfully deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData(); 
                String selectedReport = memberReportList.getSelectedValue();
                if (selectedReport != null) generateFinancialReport(selectedReport);
            } catch (Exception e) {}
        }
    }

   // --- UPDATED PROGRESS BAR HOOK FOR PREVIEWING RECEIPTS ---
    private void reprintSelectedReceipt() {
        int r = receiptsTable.getSelectedRow(); 
        if (r != -1) {
            int mR = receiptsTable.convertRowIndexToModel(r);
            
            // 1. GATHER ALL REQUIRED PHYSICAL DATA
            String recNo = receiptsTableModel.getValueAt(mR,0).toString();
            String payeeName = receiptsTableModel.getValueAt(mR,1).toString();
            String type = receiptsTableModel.getValueAt(mR,2).toString();
            String year = receiptsTableModel.getValueAt(mR,3).toString();
            String amount = receiptsTableModel.getValueAt(mR,4).toString().replace("NGN ","").replace(",","");
            String date = receiptsTableModel.getValueAt(mR,5).toString();

            // 2. Lookup the Payee's category based on their name from the Members table
            String payeeCategory = "Legacy Record"; // Fallback
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement ps = conn.prepareStatement("SELECT membership_category FROM Members WHERE full_name = ?")) {
                 ps.setString(1, payeeName);
                 ResultSet rs = ps.executeQuery();
                 if(rs.next()) payeeCategory = rs.getString(1);
            } catch(Exception e) {}

            showProgress("Loading Receipt Preview...", true);
            
            // 3. Simulates UI loading time for a premium feel
            // Capture the category in final strings so they work inside the timer thread
            final String fCat = payeeCategory;
            Timer timer = new Timer(600, e -> {
                showProgress("", false);
                // Open the new Preview screen with the category!
                new ReceiptPreviewDialog(this, recNo, payeeName, fCat, type, year, amount, date).setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void refreshUserCombo() {
        if (adminUserCombo == null) return;
        adminUserCombo.removeAllItems();
        try (Connection conn = DriverManager.getConnection(DB_URL); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT username FROM Users ORDER BY username ASC")) {
            while (rs.next()) {
                String u = rs.getString("username");
                if (!u.equalsIgnoreCase("admin")) adminUserCombo.addItem(u);
            }
        } catch (Exception e) {}
    }

    private void createNewSystemUser(String user, String pass, JTextField uf, JPasswordField pf) {
        if (user.trim().isEmpty() || pass.trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Username and Password cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE); return; }
        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement p = conn.prepareStatement("INSERT INTO Users (username, password) VALUES (?, ?)")) {
            p.setString(1, user.trim()); p.setString(2, pass.trim()); p.executeUpdate(); 
            JOptionPane.showMessageDialog(this, "New administrator account '" + user.trim() + "' created successfully!", "Account Created", JOptionPane.INFORMATION_MESSAGE);
            uf.setText(""); pf.setText(""); refreshUserCombo(); 
        } catch (Exception e) {}
    }

    private void deleteSelectedSystemUser() {
        String selUser = (String) adminUserCombo.getSelectedItem();
        if (selUser == null) return;
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to permanently delete '" + selUser + "'?", "Delete Administrator", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement p = conn.prepareStatement("DELETE FROM Users WHERE username = ?")) {
                p.setString(1, selUser); p.executeUpdate(); 
                JOptionPane.showMessageDialog(this, "User '" + selUser + "' deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshUserCombo(); 
            } catch (Exception e) {}
        }
    }

    private void backupDatabase() {
        showProgress("Generating Database Backup...", true);
        JFileChooser f = new JFileChooser(); f.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if(f.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { 
                Files.copy(new File("PaymentSystem.db").toPath(), new File(f.getSelectedFile(), "Backup_"+System.currentTimeMillis()+".db").toPath()); 
                JOptionPane.showMessageDialog(this, "Backup Success!"); 
            } catch (Exception e) {}
        }
        showProgress("", false);
    }

    public static void main(String[] args) {
        try { 
            UIManager.setLookAndFeel(new FlatMacLightLaf()); 
            UIManager.put("defaultFont", FontManager.getPoppinsRegular(14f));
            UIManager.put("Button.arc", 999); 
            UIManager.put("Component.arc", 20); 
            UIManager.put("TextComponent.arc", 999); 
            UIManager.put("Table.cellMargins", new Insets(5, 15, 5, 15));
            UIManager.put("JTextField.showClearButton", true);
        } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new MainDashboard().setVisible(true));
    }
} 
