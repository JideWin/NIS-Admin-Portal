package com.mycompany.adminapp;

import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.print.*;
import java.io.File;
import java.util.List;

public class StatementPrinter implements Printable {
    private String name, category;
    private List<String[]> payments;

    public StatementPrinter(String name, String category, List<String[]> payments) {
        this.name = name;
        this.category = category;
        this.payments = payments;
    }

    public void print() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        if (job.printDialog()) {
            try { job.print(); } catch (PrinterException e) { e.printStackTrace(); }
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int page) {
        if (page > 0) return NO_SUCH_PAGE;

        Graphics2D g2 = (Graphics2D) g;
        g2.translate(pf.getImageableX(), pf.getImageableY());
        
        int y = 50;

        // --- SUPER LOGO LOADER FOR PRINTER ---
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
                java.net.URL imgURL = getClass().getResource("/Image/logo.png");
                if (imgURL == null) imgURL = getClass().getResource("/recourse/Image/logo.png");
                if (imgURL != null) logoImg = new ImageIcon(imgURL).getImage();
            }
        } catch (Exception e) {}

        // Draw Logo
        if (logoImg != null) {
            g2.drawImage(logoImg, 50, y - 25, 50, 50, null); // 50x50 logo size
        }
        
        // Print Header
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.drawString("NIS OGUN FINANCIAL STATEMENT", 115, y + 5);
        
        y += 40;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString("Generated For: " + name, 50, y);
        g2.drawString("Category: " + category, 400, y);
        
        y += 20;
        g2.drawLine(50, y, 550, y);
        y += 20;

        // 3-Column Headers (Beautifully spaced)
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString("Description", 50, y);
        g2.drawString("Year", 350, y);
        g2.drawString("Amount (NGN)", 450, y); 
        
        y += 10;
        g2.drawLine(50, y, 550, y);
        y += 20;

        g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
        double grandTotal = 0;
        for (String[] p : payments) {
            g2.drawString(p[0], 50, y);   // Description
            g2.drawString(p[1], 350, y);  // Year
            g2.drawString("NGN " + p[2], 450, y); // Amount
            
            try {
                grandTotal += Double.parseDouble(p[2].replace(",", ""));
            } catch(Exception e) {}
            
            y += 20;
        }

        y += 10;
        g2.drawLine(50, y, 550, y);
        y += 25;
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("GRAND TOTAL PAID: NGN " + String.format("%,.2f", grandTotal), 50, y);

        // --- SIGNATURE LINE ---
        y += 70; 
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawLine(350, y, 530, y);
        y += 15;
        g2.drawString("Financial Secretary Signature", 355, y);

        return PAGE_EXISTS;
    }
}