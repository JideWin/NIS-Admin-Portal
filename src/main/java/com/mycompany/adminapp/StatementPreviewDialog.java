package com.mycompany.adminapp;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.print.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class StatementPreviewDialog extends JDialog {

    private String memberName;
    private String category;
    private List<String[]> data;
    private double totalAmount = 0.0;
    private PrintableDocument printableDocument;

    public StatementPreviewDialog(JFrame parent, String memberName, String category, List<String[]> data) {
        super(parent, "Financial Statement Preview", true);
        this.memberName = memberName;
        this.category = category;
        this.data = data;

        // Calculate total
        for (String[] row : data) {
            try {
                totalAmount += Double.parseDouble(row[2].replace(",", ""));
            } catch (NumberFormatException e) {
                // Ignore parsing errors for empty/invalid strings
            }
        }

        setSize(900, 800);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(244, 244, 245));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new LineBorder(new Color(228, 228, 231), 1, false));

        JButton printBtn = createActionButton("Print Statement", FontAwesomeSolid.PRINT, new Color(59, 130, 246), Color.WHITE);
        printBtn.addActionListener(e -> printDocument());

        JButton closeBtn = createActionButton("Close", FontAwesomeSolid.TIMES, new Color(244, 244, 245), new Color(24, 24, 27));
        closeBtn.addActionListener(e -> dispose());

        toolbar.add(closeBtn);
        toolbar.add(printBtn);

        // Document Preview Area
        printableDocument = new PrintableDocument();
        JPanel documentWrapper = new JPanel(new GridBagLayout()); // Centers the document
        documentWrapper.setBackground(new Color(244, 244, 245));
        documentWrapper.setBorder(new EmptyBorder(30, 0, 30, 0));
        documentWrapper.add(printableDocument);

        JScrollPane scrollPane = new JScrollPane(documentWrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void printDocument() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(printableDocument);
        boolean doPrint = job.printDialog();
        if (doPrint) {
            try {
                job.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "Printing failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton createActionButton(String text, FontAwesomeSolid icon, Color bg, Color fg) {
        JButton b = new JButton(" " + text + " ");
        b.setFont(FontManager.getPoppinsBold(13f));
        b.setIcon(FontIcon.of(icon, 13, fg));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(Math.max(140, b.getPreferredSize().width + 20), 40));
        return b;
    }
    
    
// ==========================================
    // THE PRINTABLE DOCUMENT CANVAS (Inner Class)
    // ==========================================
    private class PrintableDocument extends JPanel implements Printable {
        
        private Image logoImage;
        private final int ROWS_PAGE_1 = 15;
        private final int ROWS_PAGE_N = 25;

        public PrintableDocument() {
            // UI Preview Height: Dynamic so long lists don't get cut off in the window
            int dynamicHeight = Math.max(842, 350 + (data.size() * 25) + 150);
            setPreferredSize(new Dimension(595, dynamicHeight));
            setBackground(Color.WHITE);
            setBorder(new LineBorder(new Color(212, 212, 216), 1));

            // Safely load the logo from the classpath
            try {
                java.io.InputStream imageStream = getClass().getResourceAsStream("/logo.png");
                if (imageStream != null) {
                    logoImage = ImageIO.read(imageStream);
                }
            } catch (Exception e) {
                System.err.println("Error loading logo: " + e.getMessage());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // UI Preview: Draw everything continuously on one long panel
            drawPageContent((Graphics2D) g, getWidth(), getHeight(), 0, data.size() - 1, true, true);
        }

        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
            // Calculate total pages needed
            int totalPages = 1;
            if (data.size() > ROWS_PAGE_1) {
                totalPages += Math.ceil((data.size() - ROWS_PAGE_1) / (double) ROWS_PAGE_N);
            }

            if (pageIndex >= totalPages) {
                return NO_SUCH_PAGE; 
            }

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            
            // Standardize print scale to A4 (595x842 points)
            double scaleX = pageFormat.getImageableWidth() / 595.0;
            double scaleY = pageFormat.getImageableHeight() / 842.0;
            g2d.scale(Math.min(scaleX, scaleY), Math.min(scaleX, scaleY));

            boolean isFirstPage = (pageIndex == 0);
            boolean isLastPage = (pageIndex == totalPages - 1);
            
            int startRow, endRow;
            
            if (isFirstPage) {
                startRow = 0;
                endRow = Math.min(ROWS_PAGE_1 - 1, data.size() - 1);
            } else {
                startRow = ROWS_PAGE_1 + ((pageIndex - 1) * ROWS_PAGE_N);
                endRow = Math.min(startRow + ROWS_PAGE_N - 1, data.size() - 1);
            }

            // Print the specific slice of data for this page
            drawPageContent(g2d, 595, 842, startRow, endRow, isFirstPage, isLastPage);
            
            return PAGE_EXISTS;
        }

        private void drawPageContent(Graphics2D g2d, int width, int height, int startRow, int endRow, boolean includeHeader, boolean includeFooter) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int marginX = 50;
            int currentY = 50;

            // 1. Draw Watermark
            if (logoImage != null) {
                Composite originalComposite = g2d.getComposite();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f)); // 8% opacity
                
                int wmWidth = 350;
                int wmHeight = (logoImage.getHeight(null) * wmWidth) / logoImage.getWidth(null);
                g2d.drawImage(logoImage, (width - wmWidth) / 2, (height - wmHeight) / 2, wmWidth, wmHeight, null);
                g2d.setComposite(originalComposite); 
            }

            // 2. Main Header (Only on Page 1)
            if (includeHeader) {
                if (logoImage != null) {
                    int logoW = 60;
                    int logoH = (logoImage.getHeight(null) * logoW) / logoImage.getWidth(null);
                    g2d.drawImage(logoImage, marginX, currentY, logoW, logoH, null);
                    
                    g2d.setFont(FontManager.getPoppinsBold(22f));
                    g2d.setColor(new Color(9, 9, 11));
                    g2d.drawString("NIS OGUN FINANCIAL STATEMENT", marginX + logoW + 15, currentY + 35);
                    currentY += Math.max(logoH, 40) + 30;
                } else {
                    g2d.setFont(FontManager.getPoppinsBold(24f));
                    g2d.setColor(new Color(9, 9, 11));
                    g2d.drawString("NIS OGUN FINANCIAL STATEMENT", marginX, currentY + 20);
                    currentY += 60;
                }

                // Meta Data
                g2d.setFont(FontManager.getPoppinsRegular(12f));
                g2d.setColor(new Color(63, 63, 70));
                g2d.drawString("Generated For:", marginX, currentY);
                g2d.setFont(FontManager.getPoppinsBold(12f));
                g2d.setColor(new Color(9, 9, 11));
                g2d.drawString(memberName, marginX + 100, currentY);

                g2d.setFont(FontManager.getPoppinsRegular(12f));
                g2d.setColor(new Color(63, 63, 70));
                g2d.drawString("Category:", width - 200, currentY);
                g2d.setFont(FontManager.getPoppinsBold(12f));
                g2d.setColor(new Color(9, 9, 11));
                g2d.drawString(category, width - 135, currentY);

                currentY += 20;

                String dateStr = new SimpleDateFormat("dd MMM, yyyy").format(new Date());
                g2d.setFont(FontManager.getPoppinsRegular(12f));
                g2d.setColor(new Color(63, 63, 70));
                g2d.drawString("Date Issued:", width - 200, currentY);
                g2d.setFont(FontManager.getPoppinsBold(12f));
                g2d.setColor(new Color(9, 9, 11));
                g2d.drawString(dateStr, width - 120, currentY);

                currentY += 30;
            } else {
                // Mini header for pages 2+
                g2d.setFont(FontManager.getPoppinsRegular(10f));
                g2d.setColor(new Color(161, 161, 170));
                g2d.drawString("Statement Continued - " + memberName, marginX, currentY);
                currentY += 30;
            }

            // 3. Table Header (Repeated on every page)
            g2d.setColor(new Color(9, 9, 11));
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawLine(marginX, currentY, width - marginX, currentY);
            currentY += 25;

            g2d.setFont(FontManager.getPoppinsBold(12f));
            g2d.drawString("Description", marginX + 10, currentY);
            g2d.drawString("Year", marginX + 300, currentY);
            g2d.drawString("Amount (NGN)", width - marginX - 120, currentY);

            currentY += 15;
            g2d.drawLine(marginX, currentY, width - marginX, currentY);
            currentY += 25;

            // 4. Table Rows (Only drawing the ones assigned to this page)
            g2d.setFont(FontManager.getPoppinsRegular(11f));
            g2d.setStroke(new BasicStroke(1f));
            
            for (int i = startRow; i <= endRow; i++) {
                if (i >= data.size()) break;
                
                String[] row = data.get(i);
                
                if (i % 2 != 0) {
                    g2d.setColor(new Color(250, 250, 250));
                    g2d.fillRect(marginX, currentY - 18, (width - (marginX * 2)), 25);
                }

                g2d.setColor(new Color(39, 39, 42)); 
                g2d.drawString(row[0].toUpperCase(), marginX + 10, currentY);
                g2d.drawString(row[1], marginX + 300, currentY);
                g2d.drawString("NGN " + String.format("%,.2f", Double.parseDouble(row[2].replace(",", ""))), width - marginX - 120, currentY);

                currentY += 25;
            }

            // 5. Footer (Totals and Signatures - Only on the last page)
            if (includeFooter) {
                currentY += 10;
                g2d.setColor(new Color(228, 228, 231)); 
                g2d.drawLine(marginX, currentY, width - marginX, currentY);
                
                currentY += 30;
                g2d.setFont(FontManager.getPoppinsBold(14f));
                g2d.setColor(new Color(9, 9, 11));
                g2d.drawString("TOTAL CONTRIBUTION:", marginX + 150, currentY);
                
                g2d.setColor(new Color(16, 185, 129)); 
                g2d.drawString("NGN " + String.format("%,.2f", totalAmount), width - marginX - 120, currentY);

                currentY += 80; // Securely pushed below the totals
                
                g2d.setColor(new Color(212, 212, 216));
                g2d.drawLine(marginX, currentY, marginX + 150, currentY);
                g2d.drawLine(width - marginX - 150, currentY, width - marginX, currentY);

                g2d.setFont(FontManager.getPoppinsRegular(10f));
                g2d.setColor(new Color(113, 113, 122));
                g2d.drawString("Authorized Signature", marginX + 20, currentY + 15);
                g2d.drawString("Financial Secretary", width - marginX - 130, currentY + 15);
            }
        }
    }
}