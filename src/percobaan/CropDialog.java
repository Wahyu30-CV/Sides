/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package percobaan;

import javax.swing.*;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.ColorUIResource;

import java.sql.*;
import java.sql.Connection;
import java.sql.SQLException;

import java.io.BufferedReader;
import java.io.BufferedWriter; 
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream; 
import java.io.IOException;


import java.text.Format;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.text.AttributedString;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.TreeMap;

import java.awt.*;
import java.awt.Desktop;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.HeadlessException;
import java.awt.BasicStroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.awt.Rectangle;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import com.formdev.flatlaf.FlatLightLaf;
import com.toedter.calendar.JDateChooser;

import javax.imageio.ImageIO;
import java.time.LocalDate;

import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.general.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;


public class CropDialog extends JDialog{
    private final BufferedImage srcImage;
    private final int userId;
    private final int circleDiameter = 110; // lingkaran crop (sama seperti final)
    private CropPanel cropPanel;

    CropDialog(Frame owner, BufferedImage src, int userId) {
        super(owner, "Edit Foto Profil", true);
        this.srcImage = src;
        this.userId = userId;
        initUI();
}
    
private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(420, 480);
        setLayout(new BorderLayout());

        cropPanel = new CropPanel(srcImage, circleDiameter);
        add(cropPanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Batal");
        JButton btnSave = new JButton("Simpan");
        bottom.add(btnCancel);
        bottom.add(btnSave);
        add(bottom, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> {
            try {
                saveCroppedResult();
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void saveCroppedResult() throws Exception {
        // crop from original source according to cropPanel state
        Rectangle srcRect = cropPanel.getSourceCropRectangle(); // in src-image coordinates
        BufferedImage cropped = srcImage.getSubimage(srcRect.x, srcRect.y, srcRect.width, srcRect.height);

        // scale to 110x110
        BufferedImage outImg = new BufferedImage(110, 110, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = outImg.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(cropped, 0, 0, 110, 110, null);
        g2.dispose();

        // save file to profiles/ directory
        File dir = new File("profiles");
        if (!dir.exists()) dir.mkdirs();
        File outFile = new File(dir, "profile_" + userId + ".png");
        ImageIO.write(outImg, "PNG", outFile);

        // update database: simpan path absolute
        String absolutePath = outFile.getAbsolutePath();
        try (Connection conn = Koneksi.koneksiDB()) {
            String sql = "UPDATE login SET foto_path = ? WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, absolutePath);
            pst.setInt(2, userId);
            pst.executeUpdate();
            pst.close();
        }

        // done
    }

    // Panel yang menggambar gambar dan overlay crop. Menangani drag dan mapping koordinat.
    private class CropPanel extends JPanel {
        private final BufferedImage src;
        private double scale;      // skala saat gambar digambar di panel
        private double imgX, imgY; // posisi gambar (panel coords) dari pojok kiri src digambar
        private int pressX, pressY;
        private double startImgX, startImgY;
        private final int circleD;
        private final int panelSize = 360; // area tampilan untuk drag

        CropPanel(BufferedImage src, int circleD) {
            this.src = src;
            this.circleD = circleD;
            setPreferredSize(new Dimension(panelSize, panelSize));
            setBackground(Color.DARK_GRAY);

            // hitung initial scale agar gambar minimal memenuhi circle
            int sw = src.getWidth();
            int sh = src.getHeight();

            double minScaleForCircle = (double) circleD / Math.min(sw, sh);
            scale = Math.max(1.0, minScaleForCircle); // jangan kecilkan di awal jika besar, supaya user bisa zoom out with dragging if needed

            // center image
            double dispW = sw * scale;
            double dispH = sh * scale;
            imgX = (panelSize - dispW) / 2.0;
            imgY = (panelSize - dispH) / 2.0;

            // mouse drag
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    pressX = e.getX();
                    pressY = e.getY();
                    startImgX = imgX;
                    startImgY = imgY;
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    int dx = e.getX() - pressX;
                    int dy = e.getY() - pressY;
                    imgX = startImgX + dx;
                    imgY = startImgY + dy;
                    repaint();
                }
            };
            addMouseListener(ma);
            addMouseMotionListener(ma);

            // wheel zoom (optional): zoom in/out preserving mouse point
            addMouseWheelListener(e -> {
                double delta = -e.getPreciseWheelRotation();
                double oldScale = scale;
                double factor = 1 + delta * 0.1;
                scale = Math.max(0.1, scale * factor);

                // adjust imgX/imgY so mouse point stays stable
                double mx = e.getX();
                double my = e.getY();

                double relX = (mx - imgX) / oldScale;
                double relY = (my - imgY) / oldScale;

                imgX = mx - relX * scale;
                imgY = my - relY * scale;
                repaint();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // gambar image
            int drawW = (int) Math.round(src.getWidth() * scale);
            int drawH = (int) Math.round(src.getHeight() * scale);
            g2.drawImage(src, (int) Math.round(imgX), (int) Math.round(imgY), drawW, drawH, null);

            // overlay gelap di luar lingkaran
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            // circle position: kita taruh persis di center panel
            int cdiam = circleD;
            int cx0 = cx - cdiam / 2;
            int cy0 = cy - cdiam / 2;

            // darken outside
            g2.setColor(new Color(0, 0, 0, 140));
            // buat clipping inverse: isi whole panel, lalu clear circle
            Area outside = new Area(new Rectangle(0, 0, getWidth(), getHeight()));
            Ellipse2D circle = new Ellipse2D.Double(cx0, cy0, cdiam, cdiam);
            outside.subtract(new Area(circle));
            g2.fill(outside);

            // draw circle border
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.WHITE);
            g2.draw(circle);

            g2.dispose();
        }

        /**
         * Menghitung rectangle di koordinat src image yang akan dicrop.
         * Hasilnya harus dalam koordinat piksel sumber (integers).
         */
        Rectangle getSourceCropRectangle() {
            // center circle in panel coords
            int panelCx = getWidth() / 2;
            int panelCy = getHeight() / 2;
            int cdiam = circleD;

            // circle top-left in panel coords
            int circleLeft = panelCx - cdiam / 2;
            int circleTop = panelCy - cdiam / 2;

            // convert to source image coords:
            // point in src = (panelCoord - imgX) / scale
            double srcLeftF = (circleLeft - imgX) / scale;
            double srcTopF = (circleTop - imgY) / scale;
            double srcWf = cdiam / scale;
            double srcHf = cdiam / scale;

            int sx = (int) Math.round(srcLeftF);
            int sy = (int) Math.round(srcTopF);
            int sw = (int) Math.round(srcWf);
            int sh = (int) Math.round(srcHf);

            // clamp to source bounds
            sx = Math.max(0, sx);
            sy = Math.max(0, sy);
            if (sx + sw > src.getWidth()) sw = src.getWidth() - sx;
            if (sy + sh > src.getHeight()) sh = src.getHeight() - sy;

            // Ensure minimum 1x1
            sw = Math.max(1, sw);
            sh = Math.max(1, sh);

            return new Rectangle(sx, sy, sw, sh);
        }
    }
}
