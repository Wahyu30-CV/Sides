/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package percobaan;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class CaptchaGenerator {
    private static final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public static String generateText(int length) {
        Random r = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(r.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static BufferedImage generateImage(String text) {
        int width = 150, height = 60;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // Noise garis
        Random r = new Random();
        for (int i = 0; i < 8; i++) {
            g.setColor(new Color(r.nextInt(255), r.nextInt(255), r.nextInt(255)));
            g.drawLine(r.nextInt(width), r.nextInt(height),
                       r.nextInt(width), r.nextInt(height));
        }

        // Teks warna-warni
        g.setFont(new Font("Arial", Font.BOLD, 32));
        for (int i = 0; i < text.length(); i++) {
            g.setColor(new Color(r.nextInt(180), r.nextInt(180), r.nextInt(180)));
            int rotation = r.nextInt(20) - 10;
            g.rotate(Math.toRadians(rotation), 20 + i * 25, 40);
            g.drawString(String.valueOf(text.charAt(i)), 20 + i * 25, 40);
            g.rotate(Math.toRadians(-rotation), 20 + i * 25, 40);
        }

        g.dispose();
        return img;
    }
}
