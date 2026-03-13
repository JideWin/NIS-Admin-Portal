package com.mycompany.adminapp;

import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.print.*;
import java.io.File;
import java.net.URL;

public class ReceiptPrinter implements Printable {
    private String receiptNo, payee, payeeCategory, type, year, amount, date;

    public ReceiptPrinter(String receiptNo, String payee, String payeeCategory, String type, String year, String amount, String date) {
        this.receiptNo = receiptNo;
        this.payee = payee;
        this.payeeCategory = payeeCategory; 
        this.type = type;
        this.year = year;
        this.amount = amount;
        this.date = date;
    }

    public void printReceipt() {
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
        
        // --- BULLETPROOF LOGO LOADER ---
        Image logoImg = null;
        try {
            URL imgURL = getClass().getResource("/images/logo.png");
            if (imgURL == null) imgURL = getClass().getResource("/Image/logo.png");
            if (imgURL == null) imgURL = getClass().getResource("/logo.png");
            
            if (imgURL != null) {
                logoImg = new ImageIcon(imgURL).getImage();
            } else {
                File[] possiblePaths = {
                    new File("src/main/resources/images/logo.png"),
                    new File("src/main/resources/Image/logo.png"),
                    new File("resources/images/logo.png")
                };
                for (File f : possiblePaths) {
                    if (f.exists()) { 
                        logoImg = new ImageIcon(f.getAbsolutePath()).getImage(); 
                        break; 
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Could not load logo for printer: " + e.getMessage());
        }

        // --- CALCULATE PERFECT HORIZONTAL CENTER ---
        // Our receipt margins go from 50 to 500, making the width 450. 
        // 50 (left margin) + 225 (half of 450) = 275.
        int centerX = 275; 

        // --- 1. DRAW THE FADED WATERMARK BACKGROUND ---
        if (logoImg != null) {
            // Set transparency to 10% (0.10f) so the larger watermark doesn't drown out the text
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f));
            
            // INCREASED SIZE to 350x350 and CENTERED mathematically
            int wmSize = 350;
            int wmX = centerX - (wmSize / 2);
            int wmY = 160; 
            
            g2.drawImage(logoImg, wmX, wmY, wmSize, wmSize, null); 
            
            // Reset transparency back to 100% so the text prints black!
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        int y = 40;

        // --- 2. DRAW HEADER (CENTERED LOGO & TEXT) ---
        if (logoImg != null) {
            // Draw a crisp 60x60 logo perfectly centered at the top
            int logoSize = 60;
            int logoX = centerX - (logoSize / 2);
            g2.drawImage(logoImg, logoX, y, logoSize, logoSize, null);
            y += logoSize + 20; // Push text below the logo
        } else {
            y += 40; // Fallback if no logo
        }
        
        // Dynamically calculate the width of the title to center it perfectly
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        String title = "NIS OGUN OFFICIAL RECEIPT";
        int titleWidth = fm.stringWidth(title);
        int titleX = centerX - (titleWidth / 2);
        
        g2.drawString(title, titleX, y);
        
        y += 20;
        g2.drawLine(50, y, 500, y);
        
        // --- 3. DRAW RECEIPT DETAILS OVER THE WATERMARK ---
        y += 40;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString("Receipt No: #" + receiptNo, 50, y);
        g2.drawString("Date: " + date, 350, y);
        
        y += 35;
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("Received From:", 50, y);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString(payee, 180, y);

        y += 35;
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("Payee Category:", 50, y);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString(payeeCategory, 180, y); 
        
        y += 35;
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("Payment Type:", 50, y);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString(type + " (" + year + ")", 180, y);
        
        y += 35;
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("Amount Paid:", 50, y);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        try {
            g2.drawString("NGN " + String.format("%,.2f", Double.parseDouble(amount)), 180, y);
        } catch (Exception e) {
            g2.drawString("NGN " + amount, 180, y);
        }

        y += 40;
        g2.drawLine(50, y, 500, y);

        // --- 4. SIGNATURE ---
        y += 60;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawLine(330, y, 500, y);
        y += 15;
        g2.drawString("Financial Secretary", 360, y);

        return PAGE_EXISTS;
    }
}