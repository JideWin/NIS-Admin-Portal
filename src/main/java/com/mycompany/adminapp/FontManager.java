package com.mycompany.adminapp;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;

public class FontManager {

    public static Font getPoppinsRegular(float size) {
        return loadFont("/fonts/Poppins-Regular.ttf", size, Font.PLAIN);
    }

    public static Font getPoppinsBold(float size) {
        return loadFont("/fonts/Poppins-Bold.ttf", size, Font.BOLD);
    }

    private static Font loadFont(String path, float size, int style) {
        try {
            // Load the font file bundled inside the app's resources
            InputStream is = FontManager.class.getResourceAsStream(path);
            if (is != null) {
                Font font = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(style, size);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                return font;
            }
        } catch (Exception e) {
            System.out.println("Could not load custom font. Defaulting to system font.");
        }
        // Fallback if the font file isn't found
        return new Font("SansSerif", style, (int) size);
    }
}