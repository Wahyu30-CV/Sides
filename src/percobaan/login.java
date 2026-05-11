/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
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
import javax.mail.*;
import javax.mail.internet.*;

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
import java.util.Properties;

import java.awt.*;
import java.awt.Desktop;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.HeadlessException;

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

public class login extends javax.swing.JFrame {

    
    
    public login() {
        initComponents();
        setIconImage(new ImageIcon(
        getClass().getResource("/icon/logo1.png")).getImage());
        password.setEchoChar((char) 0);
        // ========== USERNAME PLACEHOLDER ==========
        Jsignup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        username.setText("Username");
        username.setForeground(new java.awt.Color(150,150,150));

        username.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (username.getForeground().getRed() == 150) {
                    username.setText("");
                    username.setForeground(new java.awt.Color(0,0,0));
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (username.getText().equals("")) {
                    username.setText("Username");
                    username.setForeground(new java.awt.Color(150,150,150));
                }
            }
        });

        // ========== PASSWORD PLACEHOLDER ==========
        password.setText("Password");
        password.setForeground(new java.awt.Color(150,150,150));
        password.setEchoChar((char)0);

        password.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (password.getForeground().getRed() == 150) {
                    password.setText("");
                    password.setForeground(new java.awt.Color(0,0,0));
                    password.setEchoChar('•');
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (String.valueOf(password.getPassword()).equals("")) {
                    password.setText("Password");
                    password.setForeground(new java.awt.Color(150,150,150));
                    password.setEchoChar((char)0);
                }
            }
        });

        // ========== SHOW/HIDE PASSWORD ==========
        showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/hide.png"))); 
        final boolean[] isVisible = {false};

        showPass.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {

                // Jika masih placeholder, jangan di-show
                if (password.getForeground().getRed() == 150) {
                    return;
                }

                if (isVisible[0]) {
                    password.setEchoChar('•');
                    showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/hide.png")));
                    isVisible[0] = false;
                } else {
                    password.setEchoChar((char)0);
                    showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/show.png")));
                    isVisible[0] = true;
                }
            }
        });
    }
    
    public void kirimEmailDisetujui(String emailTujuan, String namaUser) throws Exception {

    final String EMAIL_PENGIRIM = "admin@gmail.com";
    final String PASSWORD_APP  = "PASSWORD_APP_GMAIL";

    Properties prop = new Properties();
    prop.put("mail.smtp.auth", "true");
    prop.put("mail.smtp.starttls.enable", "true");
    prop.put("mail.smtp.host", "smtp.gmail.com");
    prop.put("mail.smtp.port", "587");

    javax.mail.Session mailSession =
        javax.mail.Session.getInstance(prop, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_PENGIRIM, PASSWORD_APP);
            }
        });

    Message message = new MimeMessage(mailSession);
    message.setFrom(new InternetAddress(EMAIL_PENGIRIM, "Admin Sistem"));
    message.setRecipients(Message.RecipientType.TO,
            InternetAddress.parse(emailTujuan));
    message.setSubject("Akun Anda Telah Disetujui");

    String isiEmail =
        "Halo " + namaUser + ",\n\n"
      + "Akun Anda telah DISSETUJUI oleh admin.\n"
      + "Silakan login ke aplikasi menggunakan akun Anda.\n\n"
      + "Terima kasih.\n"
      + "Admin Sistem";

    message.setText(isiEmail);

    Transport.send(message);
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        iconorang = new javax.swing.JLabel();
        username = new javax.swing.JTextField();
        Blogin = new javax.swing.JButton();
        showPass = new javax.swing.JLabel();
        password = new javax.swing.JPasswordField();
        Tdaftarakun = new javax.swing.JLabel();
        Jsignup = new javax.swing.JLabel();
        logosides = new javax.swing.JLabel();
        background = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, null, null, null, new java.awt.Color(38, 210, 150)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        iconorang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/Login.png"))); // NOI18N
        jPanel1.add(iconorang, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 20, 120, -1));

        username.setText("Username");
        username.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                usernameActionPerformed(evt);
            }
        });
        jPanel1.add(username, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 132, 162, 31));

        Blogin.setBackground(new java.awt.Color(38, 210, 150));
        Blogin.setFont(new java.awt.Font("Poppins", 0, 12)); // NOI18N
        Blogin.setForeground(new java.awt.Color(255, 255, 255));
        Blogin.setText("Login");
        Blogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BloginActionPerformed(evt);
            }
        });
        jPanel1.add(Blogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(69, 236, 90, -1));

        showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/hide.png"))); // NOI18N
        jPanel1.add(showPass, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 180, -1, -1));

        password.setText("Password");
        jPanel1.add(password, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 175, 162, 32));

        Tdaftarakun.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Tdaftarakun.setText("Daftar Akun");
        jPanel1.add(Tdaftarakun, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 280, -1, -1));

        Jsignup.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Jsignup.setForeground(new java.awt.Color(38, 210, 150));
        Jsignup.setText("SignUp");
        Jsignup.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JsignupMouseClicked(evt);
            }
        });
        jPanel1.add(Jsignup, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 280, -1, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 130, 230, 310));

        logosides.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/Login2.png"))); // NOI18N
        getContentPane().add(logosides, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 120, -1, -1));

        background.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/Login3.png"))); // NOI18N
        getContentPane().add(background, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void usernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_usernameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_usernameActionPerformed

    private void JsignupMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JsignupMouseClicked
        // Buka JFrame apk41
        signup1 halamanBaru = new signup1();
        halamanBaru.setVisible(true);

        // Tutup JFrame sekarang (opsional)
        this.dispose();
    }//GEN-LAST:event_JsignupMouseClicked

    private void BloginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BloginActionPerformed
        String userInput = username.getText().trim();
    String passInput = String.valueOf(password.getPassword()).trim();

    // ================= VALIDASI =================
    if (userInput.isEmpty() || passInput.isEmpty()
            || userInput.equals("Username")
            || passInput.equals("Password")) {

        JOptionPane.showMessageDialog(this,
                "Silakan masukkan username/email dan password.",
                "Login Gagal",
                JOptionPane.ERROR_MESSAGE);
        return;
    }

    // ================= LOADING =================
    JDialog loading = new JDialog(this, true);
    loading.setUndecorated(true);
    loading.setSize(200, 140);
    loading.setLocationRelativeTo(this);

    JPanel loadPanel = new JPanel(null);
    loadPanel.setBackground(Color.WHITE);

    JLabel lbl = new JLabel("Memproses login...", SwingConstants.CENTER);
    lbl.setFont(new Font("Poppins", Font.PLAIN, 15));
    lbl.setBounds(0, 80, 200, 30);

    JPanel spinner = new JPanel() {
        float angle = 0;
        {
            new Timer(12, e -> { angle += 8; repaint(); }).start();
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(4f));
            g2.setColor(new Color(31, 174, 97));
            g2.drawArc(10, 10, 50, 50, (int) angle, 260);
        }
    };
    spinner.setOpaque(false);
    spinner.setBounds(70, 20, 60, 60);

    loadPanel.add(spinner);
    loadPanel.add(lbl);
    loading.add(loadPanel);

    // ================= PROSES LOGIN =================
    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

        boolean loginSukses = false;
        String pesan = "";
        ResultSet rs;

        @Override
        protected Void doInBackground() {

            try {
                Connection conn = Koneksi.koneksiDB();

                String sql = "SELECT * FROM login "
                           + "WHERE (username=? OR email=?) AND password=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, userInput);
                pst.setString(2, userInput);
                pst.setString(3, passInput);

                rs = pst.executeQuery();

                if (!rs.next()) {
                    pesan = "Username/email atau password salah.";
                    return null;
                }

                String status = rs.getString("status");

                if (status.equalsIgnoreCase("pending")) {
                    pesan = "Akun Anda belum disetujui admin.";
                    return null;
                }

                if (status.equalsIgnoreCase("disabled")) {
                    pesan = "Akun Anda dinonaktifkan.";
                    return null;
                }

                if (!status.equalsIgnoreCase("active")) {
                    pesan = "Status akun tidak valid.";
                    return null;
                }

                loginSukses = true;

            } catch (Exception e) {
                pesan = "Error: " + e.getMessage();
            }

            return null;
        }

        @Override
        protected void done() {

            loading.dispose();

            if (!loginSukses) {
                JOptionPane.showMessageDialog(null,
                        pesan,
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // ================= SESSION =================
                Session.userId = rs.getInt("id");
                Session.username = rs.getString("username");
                Session.email = rs.getString("email");
                Session.namaLengkap = rs.getString("nama_lengkap");
                Session.namaPanggilan = rs.getString("nama_panggilan");
                Session.role = rs.getString("role");

                JOptionPane.showMessageDialog(null,
                        "Selamat datang, " + Session.namaPanggilan + "!");

                // ================= REDIRECT =================
                if ("admin".equalsIgnoreCase(Session.role)) {
                    new isi11().setVisible(true); // ADMIN
                } else {
                    new isi().setVisible(true);  // USER
                }

                dispose();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Error session: " + e.getMessage());
            }
        }
    };

    worker.execute();
    loading.setVisible(true);
    }//GEN-LAST:event_BloginActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

    try {
        UIManager.setLookAndFeel(new FlatLightLaf());
    } catch (Exception ex) {
        ex.printStackTrace();
    }

    java.awt.EventQueue.invokeLater(() -> {
        new login().setVisible(true);
    });
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Blogin;
    private javax.swing.JLabel Jsignup;
    private javax.swing.JLabel Tdaftarakun;
    private javax.swing.JLabel background;
    private javax.swing.JLabel iconorang;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel logosides;
    private javax.swing.JPasswordField password;
    private javax.swing.JLabel showPass;
    private javax.swing.JTextField username;
    // End of variables declaration//GEN-END:variables
}
