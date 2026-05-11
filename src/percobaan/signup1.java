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
import java.util.Random;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import java.awt.*;
import java.awt.Desktop;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.HeadlessException;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.Image;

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

public class signup1 extends javax.swing.JFrame {

    
    public static String tempEmail;
    public static String tempUsername;
    public static String tempPassword;
    private String generatedOTP = "";
    
    private String currentOTP = null;
    private String currentEmail = null;

    private String generateOTP() {
        java.util.Random rnd = new java.util.Random();
        int number = rnd.nextInt(999999);
        return String.format("%06d", number);
    }
    
    private long otpCooldownEnd = 30;


    
    public signup1() {
        initComponents();
        setIconImage(new ImageIcon(
        getClass().getResource("/icon/logo1.png")).getImage());
        
        Jnext.setCursor(new Cursor(Cursor.HAND_CURSOR));
        Jback.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        password1.setEchoChar((char) 0);
        password2.setEchoChar((char) 0);

        // ========== USERNAME PLACEHOLDER ==========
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
        
        // ========== EMAIL PLACEHOLDER ==========
        email.setText("Username");
        email.setForeground(new java.awt.Color(150,150,150));

        email.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (email.getForeground().getRed() == 150) {
                    email.setText("");
                    email.setForeground(new java.awt.Color(0,0,0));
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (email.getText().equals("")) {
                    email.setText("Email");
                    email.setForeground(new java.awt.Color(150,150,150));
                }
            }
        });
        
        email.addFocusListener(new java.awt.event.FocusAdapter() {
        @Override
        public void focusLost(java.awt.event.FocusEvent evt) {

            // Jangan validasi jika masih placeholder
            if (email.getForeground().getRed() == 150) {
                return;
            }

            String teksEmail = email.getText().trim();

            // Jika kosong, tidak perlu validasi
            if (teksEmail.equals("")) {
                return;
            }

            // Validasi mengandung '@'
            if (!teksEmail.contains("@")) {

                Tpemberitahuan.setForeground(new java.awt.Color(255, 0, 0)); // MERAH
                Tpemberitahuan.setText("Format email tidak valid (harus mengandung '@').");

            } else {
                Tpemberitahuan.setText("");
            }
        }
    });


        // ========== PASSWORD1 PLACEHOLDER ==========
        password1.setText("Password");
        password1.setForeground(new java.awt.Color(150,150,150));
        password1.setEchoChar((char)0);

        password1.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (password1.getForeground().getRed() == 150) {
                    password1.setText("");
                    password1.setForeground(new java.awt.Color(0,0,0));
                    password1.setEchoChar('•');
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (String.valueOf(password1.getPassword()).equals("")) {
                    password1.setText("Password");
                    password1.setForeground(new java.awt.Color(150,150,150));
                    password1.setEchoChar((char)0);
                }
            }
        });

        // ========== PASSWORD2 PLACEHOLDER (YANG KAMU MINTA) ==========
        password2.setText("Konfirmasi Password");
        password2.setForeground(new java.awt.Color(150,150,150));
        password2.setEchoChar((char)0);

        password2.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (password2.getForeground().getRed() == 150) {
                    password2.setText("");
                    password2.setForeground(new java.awt.Color(0,0,0));
                    password2.setEchoChar('•');
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (String.valueOf(password2.getPassword()).equals("")) {
                    password2.setText("Confirm Password");
                    password2.setForeground(new java.awt.Color(150,150,150));
                    password2.setEchoChar((char)0);
                }
            }
        });

        // ========== SHOW/HIDE PASSWORD1 ==========
        showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/hide.png"))); 
        final boolean[] isVisible = {false};

        showPass.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {

                // Jika masih placeholder, jangan di-show
                if (password1.getForeground().getRed() == 150) {
                    return;
                }

                if (isVisible[0]) {
                    password1.setEchoChar('•');
                    showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/hide.png")));
                    isVisible[0] = false;
                } else {
                    password1.setEchoChar((char)0);
                    showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/show.png")));
                    isVisible[0] = true;
                }
            }
        });
    }
    
    
    
    
    
    public boolean showCaptchaDialog() {

    String captchaText = CaptchaGenerator.generateText(5);
    BufferedImage captchaImage = CaptchaGenerator.generateImage(captchaText);

    JPanel panel = new JPanel(new BorderLayout(10, 10));

    JLabel imgLabel = new JLabel(new ImageIcon(captchaImage));
    JTextField input = new JTextField();

    JPanel bawah = new JPanel(new BorderLayout());
    bawah.add(new JLabel("Ketik teks di atas:"), BorderLayout.NORTH);
    bawah.add(input, BorderLayout.CENTER);

    panel.add(imgLabel, BorderLayout.CENTER);
    panel.add(bawah, BorderLayout.SOUTH);

    int opt = JOptionPane.showConfirmDialog(null, panel, 
            "Verifikasi Apakah Anda Robot?",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (opt != JOptionPane.OK_OPTION) return false;

    return input.getText().trim().equalsIgnoreCase(captchaText);
}
    
    private void sendOTP(String recipient, String otp) {

    final String SMTP_USERNAME = "9cd321001@smtp-brevo.com";

    // ⚠ GANTI DENGAN API KEY BARU KAMU (JANGAN SHARE KE SIAPA PUN)
    final String SMTP_PASSWORD = "QWba3K1cOUf5Zy02";

    // ⚠ HARUS EMAIL YANG KAMU VERIFIKASI DI MENU "SENDERS"
    final String FROM_EMAIL = "harumputri879@gmail.com";

    Properties props = new Properties();
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    props.put("mail.smtp.host", "smtp-relay.brevo.com");
    props.put("mail.smtp.port", "587");

    Session session = Session.getInstance(props, new javax.mail.Authenticator() {
        @Override
        protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(SMTP_USERNAME, SMTP_PASSWORD);
        }
    });

    try {
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(FROM_EMAIL));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
        message.setSubject("Kode OTP SIDES");
        message.setText("Kode OTP Anda adalah: " + otp + "\n\nAbaikan jika Anda tidak meminta kode ini.");

        Transport.send(message);
        System.out.println("OTP terkirim ke " + recipient);

    } catch (MessagingException e) {
        JOptionPane.showMessageDialog(null, "Gagal mengirim OTP: " + e.getMessage());
    }
}



    private boolean showOTPDialog() {

    JPanel container = new JPanel();
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
    container.setBackground(new Color(255, 255, 255));
    container.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    // TITLE
    JLabel title = new JLabel("Verifikasi OTP", SwingConstants.CENTER);
    title.setFont(new Font("Poppins", Font.BOLD, 20));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel subtitle = new JLabel("Masukkan kode OTP yang dikirim ke email Anda");
    subtitle.setFont(new Font("Poppins", Font.PLAIN, 12));
    subtitle.setForeground(new Color(120, 120, 120));
    subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

    JTextField otpField = new JTextField(6);
    otpField.setFont(new Font("Poppins", Font.BOLD, 24));
    otpField.setHorizontalAlignment(JTextField.CENTER);
    otpField.setMaximumSize(new Dimension(200, 45));
    otpField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,200,200), 2, true),
            BorderFactory.createEmptyBorder(10,10,10,10)
    ));

    container.add(title);
    container.add(subtitle);
    container.add(otpField);
    container.add(Box.createVerticalStrut(15));

    Object[] options = {
        "Verifikasi",
        "Kirim Ulang OTP",
        "Batal"
    };

    while (true) {

        int option = JOptionPane.showOptionDialog(
                null,
                container,
                "",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        // ========== TOMBOL VERIFIKASI ==========
        if (option == 0) {
            if (otpField.getText().equals(currentOTP)) {
                return true;
            } else {
                JOptionPane.showMessageDialog(null,
                        "OTP salah!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                otpField.setText("");
            }
        }

        // ========== KIRIM ULANG ==========
        else if (option == 1) {

            long now = System.currentTimeMillis();

            if (now < otpCooldownEnd) {
                long sisa = (otpCooldownEnd - now) / 1000;
                JOptionPane.showMessageDialog(null,
                    "Tunggu " + sisa + " detik sebelum kirim ulang OTP.");
                continue;
            }

            otpCooldownEnd = System.currentTimeMillis() + 30_000;

            currentOTP = generateOTP();
            sendOTP(currentEmail, currentOTP);

            JOptionPane.showMessageDialog(null,
                    "OTP baru telah dikirim!");
        }

        // ========== BATAL ==========
        else {
            return false;
        }
    }
}



    
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        showPass = new javax.swing.JLabel();
        showPass1 = new javax.swing.JLabel();
        Jback = new javax.swing.JLabel();
        username = new javax.swing.JTextField();
        email = new javax.swing.JTextField();
        password1 = new javax.swing.JPasswordField();
        password2 = new javax.swing.JPasswordField();
        Tpemberitahuan = new javax.swing.JLabel();
        Jnext = new javax.swing.JLabel();
        Tsignup = new javax.swing.JLabel();
        background = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        showPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/hide.png"))); // NOI18N
        getContentPane().add(showPass, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 310, -1, -1));

        showPass1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/hide.png"))); // NOI18N
        getContentPane().add(showPass1, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 370, -1, -1));

        Jback.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Jback.setText("<----- Back Login");
        Jback.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JbackMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                JbackMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                JbackMouseExited(evt);
            }
        });
        getContentPane().add(Jback, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 500, -1, -1));

        username.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        username.setText("Username");
        getContentPane().add(username, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 240, 280, 40));

        email.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        email.setText("Email");
        email.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailActionPerformed(evt);
            }
        });
        getContentPane().add(email, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 180, 280, 40));

        password1.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        password1.setText("Password");
        getContentPane().add(password1, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 300, 280, 40));

        password2.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        password2.setText("Konfirmasi Password");
        getContentPane().add(password2, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 360, 280, 40));
        getContentPane().add(Tpemberitahuan, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 420, 280, 30));

        Jnext.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        Jnext.setText("Next ------>");
        Jnext.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JnextMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                JnextMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                JnextMouseExited(evt);
            }
        });
        getContentPane().add(Jnext, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 460, -1, -1));

        Tsignup.setFont(new java.awt.Font("Poppins", 1, 36)); // NOI18N
        Tsignup.setForeground(new java.awt.Color(37, 79, 58));
        Tsignup.setText("Sign Up");
        getContentPane().add(Tsignup, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 70, -1, -1));

        background.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/Signup.png"))); // NOI18N
        getContentPane().add(background, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void JnextMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JnextMouseClicked
       String pass1 = String.valueOf(password1.getPassword());
    String pass2 = String.valueOf(password2.getPassword());
    Tpemberitahuan.setText("");

    // ================= VALIDASI PASSWORD =================
    if (pass1.isEmpty() || pass2.isEmpty()) {
        Tpemberitahuan.setText("Password dan konfirmasi password wajib diisi.");
        Tpemberitahuan.setForeground(Color.RED);
        return;
    }

    if (!pass1.equals(pass2)) {
        Tpemberitahuan.setText("Password dan konfirmasi password tidak sama.");
        Tpemberitahuan.setForeground(Color.RED);
        return;
    }

    String emailInput = email.getText().trim();

    if (emailInput.isEmpty()) {
        Tpemberitahuan.setText("Email wajib diisi.");
        Tpemberitahuan.setForeground(Color.RED);
        return;
    }

    // ================= CEK EMAIL SUDAH TERDAFTAR =================
    try {
        Connection c = Koneksi.koneksiDB();
        PreparedStatement ps = c.prepareStatement(
            "SELECT id FROM login WHERE email=?");
        ps.setString(1, emailInput);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Tpemberitahuan.setText("Email sudah terdaftar. Gunakan email lain.");
            Tpemberitahuan.setForeground(Color.RED);
            return;
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(null,
            "Error cek email:\n" + ex.getMessage());
        return;
    }

    // ================= SET OTP =================
    currentEmail = emailInput;
    currentOTP = generateOTP();

    // =====================================================
    // ================== LOADING SPINNER ==================
    // =====================================================
    JDialog loading = new JDialog(this, true);
    loading.setUndecorated(true);
    loading.setSize(200, 140);
    loading.setLocationRelativeTo(this);

    JPanel loadPanel = new JPanel(null);
    loadPanel.setBackground(Color.WHITE);

    JLabel lbl = new JLabel("Mengirim OTP...", SwingConstants.CENTER);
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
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

    // =====================================================
    // =============== KIRIM OTP (ASYNC) ===================
    // =====================================================
    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

        @Override
        protected Void doInBackground() throws Exception {
            sendOTP(currentEmail, currentOTP);
            Thread.sleep(300);
            return null;
        }

        @Override
        protected void done() {
            loading.dispose();

            JOptionPane.showMessageDialog(
                null,
                "Kode OTP telah dikirim ke email Anda.\nSilakan masukkan OTP.",
                "OTP Dikirim",
                JOptionPane.INFORMATION_MESSAGE
            );

            boolean verified = showOTPDialog();
            if (!verified) return;

            JOptionPane.showMessageDialog(null,
                "Verifikasi OTP Berhasil!");

            // ================= CAPTCHA =================
            boolean captchaOK = showCaptchaDialog();
            if (!captchaOK) {
                JOptionPane.showMessageDialog(
                    null,
                    "Captcha salah! Silakan coba lagi.",
                    "Verifikasi Gagal",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            JOptionPane.showMessageDialog(null,
                "Verifikasi Captcha Berhasil!");

            // ================= SIMPAN SEMENTARA =================
            tempEmail = emailInput;
            tempUsername = username.getText();
            tempPassword = pass1;

            signup2 halamanBerikutnya = new signup2();
            halamanBerikutnya.setVisible(true);
            dispose();
        }
    };

    worker.execute();
    loading.setVisible(true);
    }//GEN-LAST:event_JnextMouseClicked

    private void emailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_emailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_emailActionPerformed

    private void JnextMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JnextMouseEntered
        Jnext.setForeground(new java.awt.Color(52, 197, 155)); // hijau muda
    }//GEN-LAST:event_JnextMouseEntered

    private void JnextMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JnextMouseExited
        Jnext.setForeground(new java.awt.Color(0, 0, 0)); // kembali hitam
    }//GEN-LAST:event_JnextMouseExited

    private void JbackMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JbackMouseClicked
        login halamanBaru = new login();  // buka halaman apk3
        halamanBaru.setVisible(true);   // tampilkan apk3
        this.dispose();                 // tutup halaman saat ini
    }//GEN-LAST:event_JbackMouseClicked

    private void JbackMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JbackMouseEntered
        Jback.setForeground(new java.awt.Color(52, 197, 155)); // hijau muda
    }//GEN-LAST:event_JbackMouseEntered

    private void JbackMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JbackMouseExited
       Jback.setForeground(new java.awt.Color(0, 0, 0)); // kembali hitam
    }//GEN-LAST:event_JbackMouseExited

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

    // Aktifkan FlatLaf
    try {
        UIManager.setLookAndFeel(new FlatLightLaf());
    } catch (Exception ex) {
        ex.printStackTrace();
    }

    java.awt.EventQueue.invokeLater(() -> {
        new signup1().setVisible(true);
    });
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Jback;
    private javax.swing.JLabel Jnext;
    private javax.swing.JLabel Tpemberitahuan;
    private javax.swing.JLabel Tsignup;
    private javax.swing.JLabel background;
    private javax.swing.JTextField email;
    private javax.swing.JPasswordField password1;
    private javax.swing.JPasswordField password2;
    private javax.swing.JLabel showPass;
    private javax.swing.JLabel showPass1;
    private javax.swing.JTextField username;
    // End of variables declaration//GEN-END:variables
}
