package com.mycompany.adminapp;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;

public class ReceiptPreviewDialog extends JDialog {

    public ReceiptPreviewDialog(MainDashboard parent, String receiptNo, String payee, String payeeCategory, String type, String year, String amount, String date) {
        super(parent, "Receipt Print Preview", true);
        setSize(450, 650); 
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(250, 250, 250));

        // --- SMART TITLE LOGIC ---
        // Automatically add "Surv." for Fellows and Full Members
        String formattedPayee = payee;
        if (payeeCategory != null && (payeeCategory.equalsIgnoreCase("Fellow") || payeeCategory.equalsIgnoreCase("Full Member"))) {
            // Failsafe: Prevent double "Surv." if it was already typed in the database
            if (!formattedPayee.toLowerCase().startsWith("surv")) {
                formattedPayee = "Surv. " + formattedPayee.trim();
            }
        }
        
        // Lock the variable so the Print button can use it safely
        final String nameToPrint = formattedPayee;

        // --- RECEIPT PAPER PANEL ---
        JPanel paper = new JPanel(new BorderLayout());
        paper.setBackground(Color.WHITE);
        paper.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(20, 20, 20, 20),
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(228, 228, 231), 1, true),
                        new EmptyBorder(30, 30, 30, 30)
                )
        ));

        // Header with Logo
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(228, 228, 231)));
        
        JLabel title = new JLabel("NIS OGUN RECEIPT", SwingConstants.CENTER);
        title.setFont(FontManager.getPoppinsBold(20f));
        title.setBorder(new EmptyBorder(0, 0, 15, 0));

        // Smart Logo Loader
        Image logoImg = null;
        try {
            File[] possiblePaths = {
                new File("recourse/Image/logo.png"),
                new File("src/recourse/Image/logo.png"),
                new File("resources/Image/logo.png"),
                new File("src/main/resources/Image/logo.png")
            };
            for (File f : possiblePaths) {
                if (f.exists()) { logoImg = new ImageIcon(f.getAbsolutePath()).getImage(); break; }
            }
            if (logoImg == null) {
                java.net.URL imgURL = getClass().getResource("/Image/logo.png");
                if (imgURL != null) logoImg = new ImageIcon(imgURL).getImage();
            }
        } catch (Exception e) {}

        if (logoImg != null) {
            title.setIcon(new ImageIcon(logoImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH)));
        } else {
            title.setIcon(FontIcon.of(FontAwesomeSolid.RECEIPT, 30, new Color(59, 130, 246)));
        }
        title.setIconTextGap(15);
        header.add(title, BorderLayout.CENTER);

        // Body Details
        JPanel body = new JPanel(new GridLayout(7, 1, 0, 15));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(25, 0, 25, 0));

        body.add(createDetailRow("Receipt No:", "#" + receiptNo));
        body.add(createDetailRow("Date:", date));
        
        // DISPLAY THE FORMATTED NAME WITH "Surv." IF APPLICABLE
        body.add(createDetailRow("Received From:", nameToPrint)); 
        
        body.add(createDetailRow("Payee Category:", payeeCategory)); 
        body.add(createDetailRow("Payment Type:", type));
        body.add(createDetailRow("Covering Year:", year));
        
        JPanel amtRow = createDetailRow("Amount Paid:", "NGN " + String.format("%,.2f", Double.parseDouble(amount)));
        amtRow.getComponent(1).setFont(FontManager.getPoppinsBold(16f)); 
        amtRow.getComponent(1).setForeground(new Color(16, 185, 129));
        body.add(amtRow);

        // Signature
        JPanel footerInfo = new JPanel(new BorderLayout());
        footerInfo.setOpaque(false);
        JLabel sigLine = new JLabel("______________________", SwingConstants.RIGHT);
        JLabel sigText = new JLabel("Financial Secretary", SwingConstants.RIGHT);
        sigText.setFont(FontManager.getPoppinsRegular(12f));
        sigText.setForeground(Color.GRAY);
        footerInfo.add(sigLine, BorderLayout.NORTH);
        footerInfo.add(sigText, BorderLayout.SOUTH);

        paper.add(header, BorderLayout.NORTH);
        paper.add(body, BorderLayout.CENTER);
        paper.add(footerInfo, BorderLayout.SOUTH);
        add(paper, BorderLayout.CENTER);

        // --- BOTTOM ACTION BAR ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(228, 228, 231)));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(FontManager.getPoppinsBold(13f));
        cancelBtn.setBackground(new Color(244, 244, 245));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        JButton printBtn = new JButton(" Print Official Receipt ");
        printBtn.setFont(FontManager.getPoppinsBold(13f));
        printBtn.setBackground(new Color(139, 92, 246));
        printBtn.setForeground(Color.WHITE);
        printBtn.setIcon(FontIcon.of(FontAwesomeSolid.PRINT, 14, Color.WHITE));
        printBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        printBtn.addActionListener(e -> {
            dispose();
            parent.showProgress("Sending document to printer...", true);
            
            // PASS THE NEW FORMATTED NAME TO THE PRINTER SO IT MATCHES THE PREVIEW!
            new ReceiptPrinter(receiptNo, nameToPrint, payeeCategory, type, year, amount, date).printReceipt();
            
            parent.showProgress("", false);
        });

        actionPanel.add(cancelBtn);
        actionPanel.add(printBtn);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private JPanel createDetailRow(String label, String val) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l1 = new JLabel(label);
        l1.setFont(FontManager.getPoppinsBold(13f));
        l1.setForeground(new Color(100, 116, 139));
        JLabel l2 = new JLabel(val);
        l2.setFont(FontManager.getPoppinsRegular(14f));
        p.add(l1, BorderLayout.WEST);
        p.add(l2, BorderLayout.EAST);
        return p;
    }
}