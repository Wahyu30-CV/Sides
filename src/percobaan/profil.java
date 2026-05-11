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
import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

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

public class profil extends javax.swing.JFrame {

    private JPanel panelOverlay;
    private boolean editMode = false;
    
    private String emailPassword = null;
    private String otpPassword = null;
    
    private String generateOTP() {
    java.util.Random rnd = new java.util.Random();
    int number = rnd.nextInt(999999);
    return String.format("%06d", number);
}
    
    
    private long otpCooldownEnd = 30; // waktu kapan boleh kirim ulang lagi
      
    public profil() {
        initComponents();
        
        setIconImage(new ImageIcon(
        getClass().getResource("/icon/logo1.png")).getImage());

        loadProfilUser();
        makeLabelCircular(Pprofil);
        JPedit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        
       // ==== Style Card ====
    Card.setBounds(35, 35, 780, 500);
    Card.setBackground(Color.WHITE);
    Card.setBorder(new RoundedBorder(20));
    Card.setLayout(null);

    // ==== TextField Read Only ====
    setTextFieldReadOnly(Iemail);
    setTextFieldReadOnly(Ipassword);
    setTextFieldReadOnly(Inamapanggilan);
    setTextFieldReadOnly(Ialamat);
    setTextFieldReadOnly(Iusername);
    setTextFieldReadOnly(Inamalengkap);
    setTextFieldReadOnly(Ijabatan);

    // ============================================================
    //                 PANEL OVERLAY BARU (FINAL)
    // ============================================================

    panelOverlay = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(0, 0, 0, 140)); // hitam transparan
            g2.fillOval(0, 0, getWidth(), getHeight());
        }
    };

    panelOverlay.setOpaque(false);
    panelOverlay.setVisible(false);
    panelOverlay.setLayout(null);

    // letakkan DI ATAS foto profil
    panelOverlay.setBounds(
        Pprofil.getX(),
        Pprofil.getY(),
        Pprofil.getWidth(),
        Pprofil.getHeight()
    );

    // ============================================================
    //                 ICON KAMERA DI TENGAH
    // ============================================================
    JLabel camIcon = new JLabel(new ImageIcon(getClass().getResource("/icon2/Profil1.png")));
    camIcon.setHorizontalAlignment(SwingConstants.CENTER);
    camIcon.setVerticalAlignment(SwingConstants.CENTER);
    camIcon.setBounds(0, 0, Pprofil.getWidth(), Pprofil.getHeight());

    panelOverlay.add(camIcon);

    // tambahkan overlay ke card
    Card.add(panelOverlay);
    Card.setComponentZOrder(panelOverlay, 0);

    // ============================================================
    //                MOUSE HOVER BEHAVIOR
    // ============================================================

    // Hover masuk foto → tampil
    Pprofil.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            panelOverlay.setVisible(true);
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) {
            Point p = MouseInfo.getPointerInfo().getLocation();
            SwingUtilities.convertPointFromScreen(p, panelOverlay);

            if (p.x < 0 || p.y < 0 || p.x > panelOverlay.getWidth() || p.y > panelOverlay.getHeight()) {
                panelOverlay.setVisible(false);
            }
        }
    });

    // Hover overlay → tetap tampil
    panelOverlay.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            panelOverlay.setVisible(true);
        }

        
        @Override
    public void mouseExited(java.awt.event.MouseEvent evt) {
        Point p = MouseInfo.getPointerInfo().getLocation();
        SwingUtilities.convertPointFromScreen(p, panelOverlay);
        if (p.x < 0 || p.y < 0 || p.x > panelOverlay.getWidth() || p.y > panelOverlay.getHeight()) {
            panelOverlay.setVisible(false);
        }
    }
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
        // === POPUP MODERN TANPA CLASS BARU ===
    JPopupMenu popup = new JPopupMenu();
    popup.setBorder(BorderFactory.createLineBorder(new Color(200,200,200)));
    popup.setBackground(Color.WHITE);

    // ====== ITEM: GANTI FOTO ======
    JMenuItem editItem = new JMenuItem("Ganti Foto");
    editItem.setFont(new Font("Poppins", Font.PLAIN, 14));
    editItem.addActionListener(e -> chooseFileAndOpenCrop());
    popup.add(editItem);

    // ====== ITEM: HAPUS FOTO ======
    JMenuItem deleteItem = new JMenuItem("Hapus Foto");
    deleteItem.setFont(new Font("Poppins", Font.PLAIN, 14));
    deleteItem.setForeground(Color.RED);
    deleteItem.addActionListener(e -> hapusFotoProfil());
    popup.add(deleteItem);

    // TAMPILKAN POPUP DI POSISI FOTO
    popup.show((Component) evt.getSource(), evt.getX(), evt.getY());
    }
    });
    
    
    
    }
    
    
    
    private void hapusFotoProfil() {
    try {
        Connection conn = Koneksi.koneksiDB();

        // ambil path lama
        String oldPath = null;
        PreparedStatement pst1 = conn.prepareStatement(
            "SELECT foto_path FROM login WHERE id=?"
        );
        pst1.setInt(1, Session.userId);
        ResultSet rs = pst1.executeQuery();
        if (rs.next()) oldPath = rs.getString("foto_path");

        rs.close();
        pst1.close();

        // hapus file di disk
        if (oldPath != null && !oldPath.trim().isEmpty()) {
            File f = new File(oldPath);
            if (f.exists()) f.delete();
        }

        // reset DB ke default
        PreparedStatement pst2 = conn.prepareStatement(
            "UPDATE login SET foto_path=NULL WHERE id=?"
        );
        pst2.setInt(1, Session.userId);
        pst2.executeUpdate();
        pst2.close();

        // refresh UI
        loadProfilUser();

        JOptionPane.showMessageDialog(null,
            "Foto profil berhasil dihapus!",
            "Sukses", JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null,
            "Gagal menghapus foto: " + e.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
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

    javax.mail.Session session = javax.mail.Session.getInstance(props, new javax.mail.Authenticator() {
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

    // PANEL UTAMA MODERN
    JPanel container = new JPanel();
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
    container.setBackground(Color.WHITE);
    container.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    // TITLE
    JLabel title = new JLabel("Verifikasi OTP", SwingConstants.CENTER);
    title.setFont(new Font("Poppins", Font.BOLD, 20));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel subtitle = new JLabel("Masukkan kode OTP yang dikirim ke email Anda");
    subtitle.setFont(new Font("Poppins", Font.PLAIN, 12));
    subtitle.setForeground(new Color(120, 120, 120));
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
    subtitle.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));

    // TEXT FIELD OTP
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
                this,
                container,
                "",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        // === VERIFIKASI ===
        if (option == 0) {
            if (otpField.getText().equals(otpPassword)) {
                return true;
            } else {
                JOptionPane.showMessageDialog(this,
                        "OTP salah!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                otpField.setText("");
            }
        }

        // === KIRIM ULANG OTP ===
        else if (option == 1) {

            long now = System.currentTimeMillis();

            if (now < otpCooldownEnd) {
                long sisa = (otpCooldownEnd - now) / 1000;
                JOptionPane.showMessageDialog(this,
                        "Tunggu " + sisa + " detik sebelum kirim ulang OTP.");
                continue;
            }

            // mulai cooldown 30 detik
            otpCooldownEnd = System.currentTimeMillis() + 30_000;

            otpPassword = generateOTP();
            sendOTP(emailPassword, otpPassword);

            JOptionPane.showMessageDialog(this,
                    "OTP baru telah dikirim!\nAnda dapat mengirim ulang lagi setelah 30 detik.");
        }

        // === BATAL ===
        else {
            return false;
        }
    }
}


    
    public class ModernDialogPanel extends JPanel {
    private int radius = 20;

    public ModernDialogPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Shadow soft modern
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, radius, radius);

        // Panel putih modern
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
    }
}

    private void showModernPasswordDialog() {

    JDialog dialog = new JDialog(this, "Ganti Password", true);
    dialog.setSize(420, 360);
    dialog.setLayout(null);
    dialog.setLocationRelativeTo(this);
    dialog.setUndecorated(true);

    JPanel panel = new ModernDialogPanel();
    panel.setBounds(0, 0, 420, 360);
    panel.setLayout(null);
    panel.setBackground(new Color(250, 250, 250));

    JLabel title = new JLabel("Ganti Password");
    title.setFont(new Font("Poppins", Font.BOLD, 20));
    title.setBounds(30, 20, 300, 30);

    JLabel l1 = new JLabel("Password Lama");
    l1.setBounds(30, 70, 200, 20);

    JLabel l2 = new JLabel("Password Baru");
    l2.setBounds(30, 130, 200, 20);

    JLabel l3 = new JLabel("Konfirmasi Password");
    l3.setBounds(30, 190, 200, 20);

    JPasswordField passLama = new JPasswordField();
    passLama.setBounds(30, 95, 350, 30);

    JPasswordField passBaru = new JPasswordField();
    passBaru.setBounds(30, 155, 350, 30);

    JPasswordField passConfirm = new JPasswordField();
    passConfirm.setBounds(30, 215, 350, 30);

    // === TOMBOL SIMPAN ===
    JButton simpan = new JButton("Simpan");
    simpan.setBounds(30, 275, 160, 40);
    simpan.setBackground(new Color(31, 174, 97));
    simpan.setForeground(Color.WHITE);
    simpan.setFont(new Font("Poppins", Font.BOLD, 15));
    simpan.setFocusPainted(false);
    simpan.setBorder(BorderFactory.createEmptyBorder());
    simpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    // === TOMBOL BATAL ===
    JButton batal = new JButton("Batal");
    batal.setBounds(220, 275, 160, 40);
    batal.setBackground(new Color(220, 220, 220));
    batal.setForeground(Color.BLACK);
    batal.setFont(new Font("Poppins", Font.BOLD, 15));
    batal.setFocusPainted(false);
    batal.setBorder(BorderFactory.createEmptyBorder());
    batal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    // EVENT BATAL
    batal.addActionListener(evt -> dialog.dispose());

    // EVENT SIMPAN
    simpan.addActionListener(evt -> {

        String oldPass = new String(passLama.getPassword());
        String newPass = new String(passBaru.getPassword());
        String confirmPass = new String(passConfirm.getPassword());

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Semua field wajib diisi!");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(dialog, "Password baru tidak cocok!");
            return;
        }

        try {
            Connection conn = Koneksi.koneksiDB();
            String sqlCheck = "SELECT password FROM login WHERE id=?";
            PreparedStatement pstCheck = conn.prepareStatement(sqlCheck);
            pstCheck.setInt(1, Session.userId);

            ResultSet rs = pstCheck.executeQuery();
            if (rs.next()) {

                if (!oldPass.equals(rs.getString("password"))) {
                    JOptionPane.showMessageDialog(dialog, "Password lama salah!");
                    return;
                }

            } else {
                JOptionPane.showMessageDialog(dialog, "User tidak ditemukan!");
                return;
            }

            String sqlUpdate = "UPDATE login SET password=? WHERE id=?";
            PreparedStatement pstUpd = conn.prepareStatement(sqlUpdate);
            pstUpd.setString(1, newPass);
            pstUpd.setInt(2, Session.userId);
            pstUpd.executeUpdate();

            JOptionPane.showMessageDialog(dialog, "Password berhasil diubah!");
            dialog.dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, "Error: " + e.getMessage());
        }
    });

    panel.add(title);
    panel.add(l1);
    panel.add(l2);
    panel.add(l3);
    panel.add(passLama);
    panel.add(passBaru);
    panel.add(passConfirm);
    panel.add(simpan);
    panel.add(batal);

    dialog.add(panel);
    dialog.setVisible(true);
}

    
    private void updatePasswordDiDatabase(String passwordBaru) {
    try {
        Connection conn = Koneksi.koneksiDB();

        String sql = "UPDATE login SET password = ? WHERE username = ?";
        PreparedStatement pst = conn.prepareStatement(sql);

        pst.setString(1, passwordBaru);
        pst.setString(2, Session.username);

        int row = pst.executeUpdate();

        if (row > 0) {
            JOptionPane.showMessageDialog(this, "Password berhasil diganti!");
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengganti password! Username tidak ditemukan.");
        }

        pst.close();
        conn.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
}


    
    private void makeLabelCircular(JLabel label) {
    label.setOpaque(false);
    label.setBorder(null);

    label.setUI(new javax.swing.plaf.basic.BasicLabelUI() {
        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = c.getWidth();
            int h = c.getHeight();

            // bentuk lingkaran
            java.awt.geom.Ellipse2D circle = new java.awt.geom.Ellipse2D.Double(0, 0, w, h);

            // clip jadi bulat
            g2.setClip(circle);

            // gambar icon normal
            Icon ic = label.getIcon();
            if (ic != null) {
                ic.paintIcon(label, g2, 0, 0);
            }

            g2.dispose();
        }
    });
}
    
    private void chooseFileAndOpenCrop() {
    JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("Pilih gambar profil");
    chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image files", ImageIO.getReaderFileSuffixes()));
    int res = chooser.showOpenDialog(this);
    if (res == JFileChooser.APPROVE_OPTION) {
        File file = chooser.getSelectedFile();
        try {
            BufferedImage src = ImageIO.read(file);
            if (src == null) {
                JOptionPane.showMessageDialog(this, "Format gambar tidak didukung.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // buka dialog crop
            CropDialog dlg = new CropDialog(this, src, Session.userId);
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);

            // setelah dialog ditutup dengan sukses, reload profil
            // CropDialog sendiri sudah menyimpan file & DB, jadi cukup reload
            loadProfilUser();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka gambar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
    
    // ============================
    //    CLASS DI DALAM APK9
    // ============================
    private class RoundedBorder implements javax.swing.border.Border {

        private int radius;

        RoundedBorder(int radius) {
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius + 1, radius + 1, radius + 1, radius + 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(new Color(210, 210, 210)); // warna border tipis elegan
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
    }
    
    private void setTextFieldReadOnly(javax.swing.JTextField tf) {
        tf.setEditable(false);
        tf.setFocusable(false);
        tf.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        tf.setBackground(new java.awt.Color(255, 255, 255)); 
        }

    private void setTextFieldReadOnly(javax.swing.JPasswordField pf) {
        pf.setEditable(false);
        pf.setFocusable(false);
        pf.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        pf.setBackground(new java.awt.Color(255, 255, 255)); 
    }
    
    private void loadProfilUser() {
    try {
        Connection conn = Koneksi.koneksiDB();

        String sql = "SELECT * FROM login WHERE id = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setInt(1, Session.userId);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {

            // ==== SET TEXTFIELD ====
            Iemail.setText(rs.getString("email"));
            Iusername.setText(rs.getString("username"));
            Ipassword.setText(rs.getString("password"));
            Inamapanggilan.setText(rs.getString("nama_panggilan"));
            Inamalengkap.setText(rs.getString("nama_lengkap"));
            Ijabatan.setText(rs.getString("jabatan"));

            // ==== ALAMAT BARU ====
            Ialamat.setText(
                rs.getString("desa") + ", " +
                rs.getString("kecamatan") + ", " +
                rs.getString("kabupaten") + ", " +
                rs.getString("provinsi")
            );

            // ==== SET LABEL ATAS ====
            Pnama.setText(rs.getString("nama_panggilan"));
            Pjabatan.setText(rs.getString("jabatan"));

            // ==== FOTO PROFIL ====
            String fotoPath = rs.getString("foto_path");
            ImageIcon icon = null;

            if (fotoPath == null || fotoPath.trim().isEmpty()) {
                icon = new ImageIcon(getClass().getResource("/icon2/fotoprofil.png"));
            } else {
                File f = new File(fotoPath);
                if (f.exists()) {
                    icon = new ImageIcon(f.getAbsolutePath());
                } else {
                    icon = new ImageIcon(getClass().getResource("/icon2/fotoprofil.png"));
                }
            }

            // === AVATAR BESAR (110 px) ===
            int size = 110;
            ImageIcon resized = resizeSmart(icon, size);

            Pprofil.setIcon(resized);
            Pprofil.setHorizontalAlignment(JLabel.CENTER);
            Pprofil.setVerticalAlignment(JLabel.CENTER);

            makeLabelCircular(Pprofil);

            // ==== UPDATE SESSION ====
            Session.email = rs.getString("email");
            Session.username = rs.getString("username");
            Session.namaPanggilan = rs.getString("nama_panggilan");
            Session.namaLengkap = rs.getString("nama_lengkap");
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal memuat profil: " + e.getMessage());
    }
}



    
    private ImageIcon resizeSmart(ImageIcon icon, int size) {

    Image img = icon.getImage();
    int w = img.getWidth(null);
    int h = img.getHeight(null);

    int min = Math.min(w, h); // potong sisi terkecil

    BufferedImage square = new BufferedImage(min, min, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = square.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

    // CROP DI TENGAH
    g2.drawImage(
            img,
            0, 0, min, min,
            (w - min) / 2, (h - min) / 2,
            (w + min) / 2, (h + min) / 2,
            null
    );
    g2.dispose();

    Image finalImg = square.getScaledInstance(size, size, Image.SCALE_SMOOTH);

    return new ImageIcon(finalImg);
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Card = new javax.swing.JPanel();
        Pprofil = new javax.swing.JLabel();
        Pnama = new javax.swing.JLabel();
        Pjabatan = new javax.swing.JLabel();
        Bback = new javax.swing.JLabel();
        Tprofil = new javax.swing.JLabel();
        Beditprofile = new javax.swing.JButton();
        Tjabatan = new javax.swing.JLabel();
        Tnamapanggilan = new javax.swing.JLabel();
        Tpassword = new javax.swing.JLabel();
        Tusername = new javax.swing.JLabel();
        Tnamalengkap = new javax.swing.JLabel();
        Temail = new javax.swing.JLabel();
        Talamat = new javax.swing.JLabel();
        JPedit = new javax.swing.JLabel();
        Iemail = new javax.swing.JTextField();
        Ipassword = new javax.swing.JPasswordField();
        Inamapanggilan = new javax.swing.JTextField();
        Ialamat = new javax.swing.JTextField();
        Iusername = new javax.swing.JTextField();
        Inamalengkap = new javax.swing.JTextField();
        Ijabatan = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(239, 241, 242));
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        Card.setBackground(new java.awt.Color(255, 255, 255));
        Card.setMinimumSize(new java.awt.Dimension(780, 500));
        Card.setPreferredSize(new java.awt.Dimension(780, 500));
        Card.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        Pprofil.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Pprofil.setPreferredSize(new java.awt.Dimension(110, 110));
        Pprofil.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                PprofilMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                PprofilMouseExited(evt);
            }
        });
        Card.add(Pprofil, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 100, 110, -1));

        Pnama.setFont(new java.awt.Font("Poppins", 1, 28)); // NOI18N
        Pnama.setForeground(new java.awt.Color(30, 30, 30));
        Pnama.setText("Wahyu");
        Card.add(Pnama, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 110, -1, -1));

        Pjabatan.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        Pjabatan.setForeground(new java.awt.Color(112, 112, 112));
        Pjabatan.setText("Perangkat Desa");
        Card.add(Pjabatan, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 160, -1, -1));

        Bback.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/Signup2.png"))); // NOI18N
        Bback.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BbackMouseClicked(evt);
            }
        });
        Card.add(Bback, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 29, -1, -1));

        Tprofil.setFont(new java.awt.Font("SansSerif", 1, 28)); // NOI18N
        Tprofil.setForeground(new java.awt.Color(30, 30, 30));
        Tprofil.setText("Profil Akun");
        Card.add(Tprofil, new org.netbeans.lib.awtextra.AbsoluteConstraints(84, 29, -1, -1));

        Beditprofile.setBackground(new java.awt.Color(31, 174, 97));
        Beditprofile.setFont(new java.awt.Font("Poppins", 1, 16)); // NOI18N
        Beditprofile.setForeground(new java.awt.Color(255, 255, 255));
        Beditprofile.setText("Edit Profile");
        Beditprofile.setPreferredSize(new java.awt.Dimension(200, 45));
        Beditprofile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BeditprofileMouseClicked(evt);
            }
        });
        Beditprofile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BeditprofileActionPerformed(evt);
            }
        });
        Card.add(Beditprofile, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 430, -1, -1));

        Tjabatan.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        Tjabatan.setForeground(new java.awt.Color(45, 45, 45));
        Tjabatan.setText("Jabatan");
        Tjabatan.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Tjabatan, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 350, -1, -1));

        Tnamapanggilan.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        Tnamapanggilan.setForeground(new java.awt.Color(45, 45, 45));
        Tnamapanggilan.setText("Nama Penggilan");
        Tnamapanggilan.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Tnamapanggilan, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 360, -1, -1));

        Tpassword.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        Tpassword.setForeground(new java.awt.Color(45, 45, 45));
        Tpassword.setText("Password");
        Tpassword.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Tpassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 290, -1, -1));

        Tusername.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        Tusername.setForeground(new java.awt.Color(45, 45, 45));
        Tusername.setText("Username");
        Tusername.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Tusername, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 220, -1, -1));

        Tnamalengkap.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        Tnamalengkap.setForeground(new java.awt.Color(45, 45, 45));
        Tnamalengkap.setText("Nama Lengkap");
        Tnamalengkap.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Tnamalengkap, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 290, -1, -1));

        Temail.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        Temail.setForeground(new java.awt.Color(45, 45, 45));
        Temail.setText("Email");
        Temail.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Temail, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 230, -1, -1));

        Talamat.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        Talamat.setForeground(new java.awt.Color(45, 45, 45));
        Talamat.setText("Alamat");
        Talamat.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Talamat, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 410, -1, -1));

        JPedit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/Profil2.png"))); // NOI18N
        JPedit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JPeditMouseClicked(evt);
            }
        });
        Card.add(JPedit, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 320, -1, 30));

        Iemail.setFont(new java.awt.Font("Poppins", 0, 15)); // NOI18N
        Iemail.setText("wahyu@desa.com");
        Iemail.setMinimumSize(new java.awt.Dimension(150, 25));
        Iemail.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Iemail, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 260, 181, -1));

        Ipassword.setText("Password");
        Ipassword.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Ipassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 320, 181, -1));

        Inamapanggilan.setFont(new java.awt.Font("Poppins", 0, 15)); // NOI18N
        Inamapanggilan.setText("wahyu");
        Inamapanggilan.setMinimumSize(new java.awt.Dimension(150, 25));
        Inamapanggilan.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Inamapanggilan, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 390, 181, -1));

        Ialamat.setFont(new java.awt.Font("Poppins", 0, 15)); // NOI18N
        Ialamat.setText("Windusari");
        Ialamat.setMinimumSize(new java.awt.Dimension(150, 25));
        Ialamat.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Ialamat, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 440, 340, 30));

        Iusername.setFont(new java.awt.Font("Poppins", 0, 15)); // NOI18N
        Iusername.setText("wahyu");
        Iusername.setMinimumSize(new java.awt.Dimension(150, 25));
        Iusername.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Iusername, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 250, 180, -1));

        Inamalengkap.setFont(new java.awt.Font("Poppins", 0, 15)); // NOI18N
        Inamalengkap.setText("wahyu hafizh");
        Inamalengkap.setMinimumSize(new java.awt.Dimension(150, 25));
        Inamalengkap.setPreferredSize(new java.awt.Dimension(150, 25));
        Card.add(Inamalengkap, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 320, 181, -1));

        Ijabatan.setFont(new java.awt.Font("Poppins", 0, 15)); // NOI18N
        Ijabatan.setText("Perangkat Desa");
        Ijabatan.setMinimumSize(new java.awt.Dimension(150, 25));
        Ijabatan.setPreferredSize(new java.awt.Dimension(150, 25));
        Ijabatan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                IjabatanActionPerformed(evt);
            }
        });
        Card.add(Ijabatan, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 380, 181, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addComponent(Card, javax.swing.GroupLayout.PREFERRED_SIZE, 712, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(74, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(Card, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(43, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void PprofilMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PprofilMouseEntered
        
    }//GEN-LAST:event_PprofilMouseEntered

    private void PprofilMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PprofilMouseExited
        
    }//GEN-LAST:event_PprofilMouseExited

    private void BbackMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BbackMouseClicked
        new isi().setVisible(true); // buka halaman sebelumnya
        this.dispose();              // tutup halaman apk9
    }//GEN-LAST:event_BbackMouseClicked

    private void JPeditMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JPeditMouseClicked
        // ====== DIALOG MODERN ======
    JDialog dialog = new JDialog(this, "Ganti Password", true);
    dialog.setSize(420, 360);
    dialog.setLayout(null);
    dialog.setLocationRelativeTo(this);
    dialog.setUndecorated(true);

    JPanel panel = new JPanel(null);
    panel.setBounds(0, 0, 420, 360);
    panel.setBackground(new Color(250, 250, 250));

    JLabel title = new JLabel("Ganti Password");
    title.setFont(new Font("Poppins", Font.BOLD, 20));
    title.setBounds(30, 20, 300, 30);

    JLabel l1 = new JLabel("Password Lama");
    l1.setBounds(30, 70, 200, 20);
    JPasswordField passLama = new JPasswordField();
    passLama.setBounds(30, 95, 350, 30);

    JLabel l2 = new JLabel("Password Baru");
    l2.setBounds(30, 130, 200, 20);
    JPasswordField passBaru = new JPasswordField();
    passBaru.setBounds(30, 155, 350, 30);

    JLabel l3 = new JLabel("Konfirmasi Password");
    l3.setBounds(30, 190, 200, 20);
    JPasswordField passConfirm = new JPasswordField();
    passConfirm.setBounds(30, 215, 350, 30);


    // ====== TOMBOL SIMPAN ======
    JButton simpan = new JButton("Simpan");
    simpan.setBounds(30, 275, 160, 40);
    simpan.setBackground(new Color(31, 174, 97));
    simpan.setForeground(Color.WHITE);
    simpan.setFont(new Font("Poppins", Font.BOLD, 15));
    simpan.setBorder(BorderFactory.createEmptyBorder());
    simpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    // ====== TOMBOL BATAL ======
    JButton batal = new JButton("Batal");
    batal.setBounds(220, 275, 160, 40);
    batal.setBackground(new Color(220, 220, 220));
    batal.setFont(new Font("Poppins", Font.BOLD, 15));
    batal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    batal.addActionListener(e -> dialog.dispose());

    // ======================================================
    // =========== EVENT SIMPAN (VERSI FINAL FIX) ==========
    // ======================================================
    simpan.addActionListener(evt2 -> {

        String oldPass = new String(passLama.getPassword());
        String newPass = new String(passBaru.getPassword());
        String confirmPass = new String(passConfirm.getPassword());

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Semua field wajib diisi!");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(dialog, "Password baru tidak cocok!");
            return;
        }

        // ===== CEK PASSWORD LAMA + AMBIL EMAIL ======
        try {
            Connection conn = Koneksi.koneksiDB();
            String sqlCheck = "SELECT password, email FROM login WHERE id=?";
            PreparedStatement pstCheck = conn.prepareStatement(sqlCheck);
            pstCheck.setInt(1, Session.userId);

            ResultSet rs = pstCheck.executeQuery();
            if (rs.next()) {
                if (!oldPass.equals(rs.getString("password"))) {
                    JOptionPane.showMessageDialog(dialog, "Password lama salah!");
                    return;
                }
                emailPassword = rs.getString("email");
            } else {
                JOptionPane.showMessageDialog(dialog, "User tidak ditemukan!");
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            return;
        }


        // =====================================================
        // ================== LOADING MODERN ===================
        // =====================================================
        JDialog loading = new JDialog(dialog, true);
        loading.setUndecorated(true);
        loading.setSize(200, 140);
        loading.setLocationRelativeTo(dialog);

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


        // =====================================================
        // =============== PROSES OTP (ASYNC) ==================
        // =====================================================
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                otpPassword = generateOTP();
                sendOTP(emailPassword, otpPassword);

                Thread.sleep(300);
                return null;
            }

            @Override
            protected void done() {
                loading.dispose();

                JOptionPane.showMessageDialog(dialog,
                    "Kode OTP telah dikirim ke:\n" + emailPassword);

                boolean verified = showOTPDialog();
                if (!verified) {
                    JOptionPane.showMessageDialog(dialog, "OTP salah atau dibatalkan.");
                    return;
                }

                try {
                    Connection conn = Koneksi.koneksiDB();
                    String sqlUpdate = "UPDATE login SET password=? WHERE id=?";
                    PreparedStatement pstUpd = conn.prepareStatement(sqlUpdate);
                    pstUpd.setString(1, newPass);
                    pstUpd.setInt(2, Session.userId);
                    pstUpd.executeUpdate();

                    JOptionPane.showMessageDialog(dialog, "Password berhasil diubah!");
                    dialog.dispose();

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + e.getMessage());
                }
            }
        };

        worker.execute();      // JALANKAN PROSES OTP
        loading.setVisible(true);  // TAMPILKAN LOADING
    });

    // ===== TAMBAHKAN KE PANEL =====
    panel.add(title);
    panel.add(l1); panel.add(passLama);
    panel.add(l2); panel.add(passBaru);
    panel.add(l3); panel.add(passConfirm);
    panel.add(simpan);
    panel.add(batal);

    dialog.add(panel);
    dialog.setVisible(true);
    }//GEN-LAST:event_JPeditMouseClicked

    private void BeditprofileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BeditprofileMouseClicked
        if (!editMode) {

        // ================== MASUK MODE EDIT ==================
        editMode = true;
        Beditprofile.setText("Simpan");

        Iemail.setEditable(true);
        Iemail.setEnabled(true);
        Iemail.setFocusable(true);

        Iusername.setEditable(true);
        Iusername.setEnabled(true);
        Iusername.setFocusable(true);

        Inamalengkap.setEditable(true);
        Inamalengkap.setEnabled(true);
        Inamalengkap.setFocusable(true);

        Inamapanggilan.setEditable(true);
        Inamapanggilan.setEnabled(true);
        Inamapanggilan.setFocusable(true);

        Ijabatan.setEditable(true);
        Ijabatan.setEnabled(true);
        Ijabatan.setFocusable(true);

        Ialamat.setEditable(true);
        Ialamat.setEnabled(true);
        Ialamat.setFocusable(true);

        Ipassword.setEditable(false);
        Ipassword.setEnabled(false);
        Ipassword.setFocusable(false);

    } else {

        // ================== SIMPAN DATA ==================
        try {
            Connection conn = Koneksi.koneksiDB();

            // ================== PECAH ALAMAT ==================
            String alamat = Ialamat.getText();
            String[] parts = alamat.split(",");

            String desa      = parts.length > 0 ? parts[0].trim() : "";
            String kecamatan = parts.length > 1 ? parts[1].trim() : "";
            String kabupaten = parts.length > 2 ? parts[2].trim() : "";
            String provinsi  = parts.length > 3 ? parts[3].trim() : "";

            // ================== VERIFIKASI EMAIL ==================
            String emailLama = Session.email;               // email terdaftar
            String emailBaru = Iemail.getText().trim();     // email input user

            if (!emailBaru.equalsIgnoreCase(emailLama)) {

                // KIRIM OTP KE EMAIL LAMA
                String otp = generateOTP();
                sendOTP(emailLama, otp);

                JOptionPane.showMessageDialog(this,
                        "Untuk keamanan akun,\n"
                      + "kode OTP telah dikirim ke email lama Anda:\n\n"
                      + emailLama,
                        "Verifikasi Perubahan Email",
                        JOptionPane.INFORMATION_MESSAGE
                );

                String input = JOptionPane.showInputDialog(this,
                        "Masukkan kode OTP:",
                        "Verifikasi Email",
                        JOptionPane.PLAIN_MESSAGE);

                if (input == null) {
                    JOptionPane.showMessageDialog(this,
                            "Perubahan email dibatalkan.");
                    return;
                }

                if (!input.equals(otp)) {
                    JOptionPane.showMessageDialog(this,
                            "OTP salah! Email tidak jadi diubah.",
                            "Verifikasi Gagal",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // OTP BENAR → update session
                Session.email = emailBaru;
            }

            // ================== UPDATE DATABASE ==================
            String sql = "UPDATE login SET "
                    + "nama_lengkap=?, "
                    + "jabatan=?, "
                    + "desa=?, "
                    + "kecamatan=?, "
                    + "kabupaten=?, "
                    + "provinsi=?, "
                    + "email=?, "
                    + "nama_panggilan=?, "
                    + "username=? "
                    + "WHERE id=?";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, Inamalengkap.getText());
            pst.setString(2, Ijabatan.getText());
            pst.setString(3, desa);
            pst.setString(4, kecamatan);
            pst.setString(5, kabupaten);
            pst.setString(6, provinsi);
            pst.setString(7, Session.email); // email final
            pst.setString(8, Inamapanggilan.getText());
            pst.setString(9, Iusername.getText());
            pst.setInt(10, Session.userId);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Profil berhasil diperbarui!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan profil:\n" + e.getMessage());
            return;
        }

        // ================== KUNCI KEMBALI ==================
        editMode = false;
        Beditprofile.setText("Edit Profile");

        Iemail.setEditable(false);
        Iemail.setEnabled(false);

        Iusername.setEditable(false);
        Iusername.setEnabled(false);

        Inamalengkap.setEditable(false);
        Inamalengkap.setEnabled(false);

        Inamapanggilan.setEditable(false);
        Inamapanggilan.setEnabled(false);

        Ijabatan.setEditable(false);
        Ijabatan.setEnabled(false);

        Ialamat.setEditable(false);
        Ialamat.setEnabled(false);

        Ipassword.setEditable(false);
        Ipassword.setEnabled(false);
    }
    }//GEN-LAST:event_BeditprofileMouseClicked

    private void IjabatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_IjabatanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_IjabatanActionPerformed

    private void BeditprofileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BeditprofileActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BeditprofileActionPerformed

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
        new profil().setVisible(true);
    });
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Bback;
    private javax.swing.JButton Beditprofile;
    private javax.swing.JPanel Card;
    private javax.swing.JTextField Ialamat;
    private javax.swing.JTextField Iemail;
    private javax.swing.JTextField Ijabatan;
    private javax.swing.JTextField Inamalengkap;
    private javax.swing.JTextField Inamapanggilan;
    private javax.swing.JPasswordField Ipassword;
    private javax.swing.JTextField Iusername;
    private javax.swing.JLabel JPedit;
    private javax.swing.JLabel Pjabatan;
    private javax.swing.JLabel Pnama;
    private javax.swing.JLabel Pprofil;
    private javax.swing.JLabel Talamat;
    private javax.swing.JLabel Temail;
    private javax.swing.JLabel Tjabatan;
    private javax.swing.JLabel Tnamalengkap;
    private javax.swing.JLabel Tnamapanggilan;
    private javax.swing.JLabel Tpassword;
    private javax.swing.JLabel Tprofil;
    private javax.swing.JLabel Tusername;
    // End of variables declaration//GEN-END:variables
}
