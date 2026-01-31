package com.myteam.memory.util;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility for loading and scaling icons/sounds.
 */
public class ResourceLoader {
    private final Map<String, ImageIcon> iconCache = new HashMap<>();

    /**
     * Resolves an icon path for a theme and index.
     */
    public String resolveIconPath(final String theme, final int index) {
        return "icons/" + theme + "/card_" + index + ".png";
    }

    /**
     * Returns the back-of-card icon.
     */
    public ImageIcon getCardBack(final int targetSize) {
        return loadIcon("icons/back.png", targetSize);
    }

    /**
     * Loads an icon scaled to the given size, generating a placeholder if missing.
     */
    public ImageIcon loadIcon(final String path, final int targetSize) {
        String key = path + "@" + targetSize;
        if (iconCache.containsKey(key)) {
            return iconCache.get(key);
        }
        Image image = loadOrGenerate(path, targetSize);
        Image scaled = image.getScaledInstance(targetSize, targetSize, Image.SCALE_SMOOTH);
        ImageIcon icon = new ImageIcon(scaled);
        iconCache.put(key, icon);
        return icon;
    }

    private Image loadOrGenerate(final String path, final int targetSize) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                return img;
            }
        } catch (IOException e) {
            // fall through to generate
        }
        // Generate simple placeholder (blank colored square)
        // Extract theme and card index from path for better color generation
        BufferedImage img = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Generate distinct colors based on theme and card index
        Color cardColor = generateCardColor(path);
        g2.setColor(cardColor);
        g2.fillRect(0, 0, targetSize, targetSize);
        // No text - just blank colored square
        g2.dispose();
        return img;
    }
    
    /**
     * Generates a distinct color for a card based on its path.
     * Theme2 uses a different color palette than theme1.
     */
    private Color generateCardColor(final String path) {
        // Extract theme name (e.g., "theme1" or "theme2")
        boolean isTheme2 = path.contains("/theme2/");
        
        // Extract card index from path (e.g., "card_5.png" -> 5)
        int cardIndex = 0;
        try {
            int cardStart = path.indexOf("card_");
            if (cardStart >= 0) {
                int numStart = cardStart + 5;
                int numEnd = path.indexOf(".png", numStart);
                if (numEnd > numStart) {
                    cardIndex = Integer.parseInt(path.substring(numStart, numEnd));
                }
            }
        } catch (NumberFormatException e) {
            // Use hash code fallback
            cardIndex = Math.abs(path.hashCode()) % 100;
        }
        
        // Generate color based on theme and index
        if (isTheme2) {
            // Theme2: Warmer colors (reds, oranges, yellows, pinks) - hue range 0.0 to 0.2
            float hue = (cardIndex * 0.05f) % 0.2f; // 0.0 to 0.2 (red to yellow)
            float saturation = 0.75f + (cardIndex % 3) * 0.08f; // 0.75-0.99
            float brightness = 0.65f + (cardIndex % 4) * 0.08f; // 0.65-0.89
            return Color.getHSBColor(hue, Math.min(1.0f, saturation), Math.min(1.0f, brightness));
        } else {
            // Theme1: Cooler colors (blues, greens, purples, cyans) - hue range 0.4 to 0.7
            float hue = 0.4f + ((cardIndex * 0.05f) % 0.3f); // 0.4 to 0.7 (cyan to green)
            float saturation = 0.75f + (cardIndex % 3) * 0.08f; // 0.75-0.99
            float brightness = 0.65f + (cardIndex % 4) * 0.08f; // 0.65-0.89
            return Color.getHSBColor(hue, Math.min(1.0f, saturation), Math.min(1.0f, brightness));
        }
    }
}

