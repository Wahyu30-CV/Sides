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
import javax.swing.JDialog;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.table.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.ColorUIResource;
import javax.swing.SwingUtilities;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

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
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.LinkedList;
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
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.title.TextTitle;
import org.jfree.chart.labels.StandardPieToolTipGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;

import com.formdev.flatlaf.FlatLightLaf;
import com.toedter.calendar.JDateChooser;


public class isi11 extends javax.swing.JFrame {

    private javax.swing.JPanel activePanel;
    private JDateChooser dateChooser;
    private ChartPanel chartPanel;
    private JPanel panelChartContainer;
    private boolean historyLoaded = false;
    DefaultTableModel modelCaridata;
    ArrayList<Object[]> backupData = new ArrayList<>();
    boolean isLoading = false;
    
    private static final String[] BULAN = {
    "Jan","Feb","Mar","Apr","Mei","Jun",
    "Jul","Agu","Sep","Okt","Nov","Des"
};
    
    
    public isi11() {
        
        initComponents();
        aktifkanZoomField();

        
        loadFotoProfilHeader();
    makeLabelCircular(Bprofil);
    // load data awal
    tampil_data1();
    id_autoincrement();
    
    loadHistory("semua");

    // SET VISIBILITAS PANEL DULU
    Pdashboard.setVisible(true);
    Pinputdata.setVisible(false);
    Pcaridata.setVisible(false);

    activePanel = dashboard;
    
    Phistory.setVisible(false);   // panel history jangan aktif dulu
    Pdashboard.setVisible(true);  // dashboard aktif dulu

    // scrollbar
    customizeScrollBar(Stable);
    customizeScrollBar(Stable1);
    customizeScrollBar(Stable2);
    customizeScrollBar(Shistory);

    // chart container
    barchartpertumbuhan.setLayout(new BorderLayout());
    panelChartContainer = new JPanel(new BorderLayout());
    panelChartContainer.setOpaque(false);
    barchartpertumbuhan.add(panelChartContainer, BorderLayout.CENTER);

    setupSwitchButtons();

    // cursor
    Bsimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
    Bedit.setCursor(new Cursor(Cursor.HAND_CURSOR));
    Bhapus.setCursor(new Cursor(Cursor.HAND_CURSOR));
    Bbatal.setCursor(new Cursor(Cursor.HAND_CURSOR));

    Tgender1.setSelectedIndex(-1);
    Trt1.setSelectedIndex(-1);
    Trw1.setSelectedIndex(-1);
    
    // Semua grafik + history dipanggil setelah layout stabil
    SwingUtilities.invokeLater(() -> {
        tampilGrafikTahunan();
        tampilkanChartUmur(piechartumur);
        tampilkanGrafikAgama();
        tampilkanGrafikPendidikan();
    });
    // ============================

    // DATE CHOOSER
    dateChooser = new JDateChooser();
    dateChooser.setDateFormatString("dd-MM-yyyy");

    Ttanggallahir.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            int option = JOptionPane.showOptionDialog(null, dateChooser, "Pilih Tanggal",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, null, null);

            if (option == JOptionPane.OK_OPTION) {
                Date selectedDate = dateChooser.getDate();
                if (selectedDate != null) {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                    Ttanggallahir.setText(sdf.format(selectedDate));
                }
            }
        }
    });
    
    // === TAMPILKAN LOADING ===
    JDialog loading = tampilLoading();
    SwingWorker<Void,Void> worker = new SwingWorker<Void,Void>() {
        @Override
        protected Void doInBackground() throws Exception {
            // semua load data berjalan normal
            return null;
        }
        @Override
        protected void done() {
            loading.dispose();
        }
    };
    worker.execute();
    loading.setVisible(true);


    // MAXIMIZE LISTENER
    Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
    int screenW = screen.width;
    int screenH = screen.height;

    this.addWindowStateListener(e -> {
        int newState = e.getNewState();

        if ((newState & JFrame.MAXIMIZED_BOTH) != 0) {

            if (screenW == 1920 && screenH == 1080) {
                isi2 a = new isi2();
                a.setVisible(true);
                SwingUtilities.invokeLater(() -> a.setExtendedState(JFrame.MAXIMIZED_BOTH));
                isi11.this.setVisible(false);
            }

            else if (screenW == 1680 && screenH == 1050) {
                isi3 b = new isi3();
                b.setVisible(true);
                SwingUtilities.invokeLater(() -> b.setExtendedState(JFrame.MAXIMIZED_BOTH));
                isi11.this.setVisible(false);
            }
        }
    });
    
    
        

    }
    
    
    
    
    //----------------------------------------------------------------------------------------------------------
        //----------------------------------------------------------------------------------------------------------
    
    
    private void enableZoomOnDoubleClick(JTextField field) {

        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {

                    JDialog dialog = new JDialog(
                            SwingUtilities.getWindowAncestor(field),
                            "Edit Data",
                            Dialog.ModalityType.APPLICATION_MODAL
                    );

                    dialog.setSize(450, 190);
                    dialog.setLocationRelativeTo(field);
                    dialog.setUndecorated(true);

                    JPanel panel = new JPanel(new BorderLayout(10, 10));
                    panel.setBackground(Color.WHITE);
                    panel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(200, 200, 200), 1, true),
                            BorderFactory.createEmptyBorder(20, 20, 20, 20)
                    ));

                    JTextField bigField = new JTextField(field.getText());
                    bigField.setFont(new Font("Poppins", Font.BOLD, 22));
                    bigField.selectAll();

                    JButton ok = new JButton("OK");
                    ok.setFont(new Font("Poppins", Font.BOLD, 14));
                    ok.setBackground(new Color(31, 174, 97));
                    ok.setForeground(Color.WHITE);
                    ok.setFocusPainted(false);

                    ok.addActionListener(ev -> {
                        field.setText(bigField.getText());
                        dialog.dispose();
                    });

                    panel.add(bigField, BorderLayout.CENTER);
                    panel.add(ok, BorderLayout.SOUTH);

                    dialog.add(panel);
                    dialog.setVisible(true);
                }
            }
        });
    }

    private void aktifkanZoomField() {

        enableZoomOnDoubleClick(Tno);
        enableZoomOnDoubleClick(Tnamalengkap);
        enableZoomOnDoubleClick(Tnik);
        enableZoomOnDoubleClick(Thubungankeluarga);
        enableZoomOnDoubleClick(Tnomerkk);
        enableZoomOnDoubleClick(Ttempatlahir);
        enableZoomOnDoubleClick(Talamat);
        enableZoomOnDoubleClick(Tbantuan);
        enableZoomOnDoubleClick(Tnoakta);
        enableZoomOnDoubleClick(Ttanggallahir);
        enableZoomOnDoubleClick(Tstatuskawin);
        enableZoomOnDoubleClick(Tpendidikan);
        enableZoomOnDoubleClick(Tagama);
    }

    
    
     //----------------------------------------------------------------------------------------------------------
        //----------------------------------------------------------------------------------------------------------
    
    
    private void kirimEmailAkunAktif(String emailTujuan, String namaUser) {

    final String SMTP_USERNAME = "9cd321001@smtp-brevo.com";
    final String SMTP_PASSWORD = "QWba3K1cOUf5Zy02";
    final String FROM_EMAIL   = "harumputri879@gmail.com";

    Properties props = new Properties();
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    props.put("mail.smtp.host", "smtp-relay.brevo.com");
    props.put("mail.smtp.port", "587");

    javax.mail.Session session = javax.mail.Session.getInstance(
        props,
        new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                    SMTP_USERNAME, SMTP_PASSWORD
                );
            }
        }
    );

    try {
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(FROM_EMAIL, "Admin Sistem"));
        message.setRecipients(
            Message.RecipientType.TO,
            InternetAddress.parse(emailTujuan)
        );

        message.setSubject("Akun Anda Telah Disetujui");

        message.setText(
            "Halo " + namaUser + ",\n\n" +
            "Kami informasikan bahwa akun Anda telah DISETUJUI.\n\n" +
            "Sekarang Anda sudah dapat login dan menggunakan aplikasi kami.\n\n" +
            "Terima kasih telah mendaftar.\n\n" +
            "Salam,\n" +
            "Tim Admin Sistem"
        );

        Transport.send(message);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null,
            "Email gagal dikirim:\n" + e.getMessage());
    }
}
    
    
    
       //----------------------------------------------------------------------------------------------------------
        //----------------------------------------------------------------------------------------------------------
    
    
    
    
    private JDialog tampilLoading() {
    JDialog loading = new JDialog(this, true);
    loading.setUndecorated(true);
    loading.setSize(200, 140);
    loading.setLocationRelativeTo(this);

    JPanel panel = new JPanel(null);
    panel.setBackground(Color.WHITE);

    JLabel lbl = new JLabel("Memuat data...", SwingConstants.CENTER);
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

    panel.add(spinner);
    panel.add(lbl);
    loading.add(panel);

    return loading;
}
    
    
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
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

            java.awt.geom.Ellipse2D circle = new java.awt.geom.Ellipse2D.Double(0, 0, w, h);

            g2.setClip(circle);

            Icon ic = label.getIcon();
            if (ic != null) {
                ic.paintIcon(label, g2, 0, 0);
            }

            g2.dispose();
        }
    });
}
    
    private ImageIcon resizeSmart(ImageIcon icon, int size) {

    Image img = icon.getImage();
    int w = img.getWidth(null);
    int h = img.getHeight(null);

    // Ambil sisi terkecil untuk membuat crop square
    int min = Math.min(w, h);

    BufferedImage square = new BufferedImage(min, min, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = square.createGraphics();
    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

    // Crop bagian tengah gambar agar benar-benar square
    g2.drawImage(
            img,
            0, 0, min, min,
            (w - min) / 2, (h - min) / 2,
            (w + min) / 2, (h + min) / 2,
            null
    );
    g2.dispose();

    // Resize ke ukuran final (37x37)
    Image scaled = square.getScaledInstance(size, size, Image.SCALE_SMOOTH);
    return new ImageIcon(scaled);
}
    
    private void loadFotoProfilHeader() {
    try {
        Connection conn = Koneksi.koneksiDB();

        String sql = "SELECT foto_path FROM login WHERE id = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setInt(1, Session.userId);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {

            String fotoPath = rs.getString("foto_path");

            ImageIcon icon;

            if (fotoPath == null || fotoPath.trim().isEmpty()) {
                // fallback default (resource)
                icon = new ImageIcon(getClass().getResource("/icon2/fotoprofil.png"));
            } else {
                // ambil foto DARI FILE SYSTEM, bukan resources
                File file = new File(fotoPath);

                if (file.exists()) {
                    icon = new ImageIcon(file.getAbsolutePath());
                } else {
                    // jika file tidak ditemukan, pakai default saja
                    icon = new ImageIcon(getClass().getResource("/icon2/fotoprofil.png"));
                }
            }

            // UKURAN HEADER (diameter lingkaran)
            int size = 37;

            // === PENTING: pemanggilan sesuai fungsi resizeSmart(icon, size)
            ImageIcon resized = resizeSmart(icon, size);

            // PASANG
            Bprofil.setIcon(resized);
            Bprofil.setHorizontalAlignment(JLabel.CENTER);
            Bprofil.setVerticalAlignment(JLabel.CENTER);

            // JADIKAN BULAT (pastikan makeLabelCircular sudah ada)
            makeLabelCircular(Bprofil);
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        System.out.println("Gagal memuat foto profil header: " + e.getMessage());
        e.printStackTrace();
    }
}
    
    
    
    
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
    
   //batas kodingan tombol bantuan
    
    private JLabel makeHelpLink(String text, String filePath) {
    JLabel link = new JLabel("<html><u>" + text + "</u></html>");
    link.setForeground(Color.BLUE);
    link.setCursor(new Cursor(Cursor.HAND_CURSOR));
    link.setFont(new Font("SansSerif", Font.PLAIN, 14));

    link.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            try {
                File pdf = new File(filePath);
                if (pdf.exists()) {
                    Desktop.getDesktop().open(pdf);
                } else {
                    JOptionPane.showMessageDialog(null,
                        "File tidak ditemukan:\n" + pdf.getAbsolutePath());
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Gagal membuka file bantuan:\n" + e.getMessage());
            }
        }
    });

    return link;
}

    
    //batas kodingan tombol bantuan
    

    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
    //Batas untuk panel History
    
    private void loadHistory(String filterType) {
    JPanel panelContainer = new JPanel();
    panelContainer.setLayout(new BoxLayout(panelContainer, BoxLayout.Y_AXIS));
    Shistory.setViewportView(panelContainer);

    Map<String, List<String[]>> grouped = new LinkedHashMap<>();

    try {
        Connection conn = Koneksi.koneksiDB();
        String sql = "SELECT h.jam, h.jenis_edit, h.nik, l.nama_panggilan AS nama_editor, h.data_edit " +
                     "FROM history h LEFT JOIN login l ON h.user = l.id " +
                     "ORDER BY h.jam DESC";
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            String jamFull = rs.getString("jam");
            if (jamFull == null) continue;

            String tanggal = jamFull.length() >= 10 ? jamFull.substring(0, 10) : jamFull;
            String waktu   = jamFull.length() >= 19 ? jamFull.substring(11, 19) :
                             (jamFull.length() > 11 ? jamFull.substring(11) : jamFull);

            String aksi   = rs.getString("jenis_edit");
            String nik    = rs.getString("nik");
            String nama   = rs.getString("nama_editor");
            if (nama == null) nama = "Unknown";
            String detail = rs.getString("data_edit");

            // FILTER
            if (filterType.equals("tanggal")) {
                if (!tanggal.equals(LocalDate.now().toString())) continue;
            } else if (filterType.equals("bulan")) {
                if (!tanggal.startsWith(LocalDate.now().toString().substring(0, 7))) continue;
            } else if (filterType.equals("tahun")) {
                if (!tanggal.startsWith(LocalDate.now().getYear() + "")) continue;
            }

            grouped.computeIfAbsent(tanggal, k -> new ArrayList<>())
                   .add(new String[]{waktu, aksi, nik, nama, detail});
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        e.printStackTrace();
    }

    // URUTKAN TANGGAL TERBARU → TERATAS
    List<String> sortedKeys = new ArrayList<>(grouped.keySet());
    Collections.sort(sortedKeys, Collections.reverseOrder());

    for (String tgl : sortedKeys) {

        JPanel panelDay = new JPanel();
        panelDay.setLayout(new BoxLayout(panelDay, BoxLayout.Y_AXIS));
        panelDay.setBackground(new java.awt.Color(250, 250, 250));
        panelDay.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new java.awt.Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTanggal = new JLabel("Tanggal: " + tgl);
        lblTanggal.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        lblTanggal.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDay.add(lblTanggal);
        panelDay.add(Box.createVerticalStrut(8));

        for (String[] row : grouped.get(tgl)) {

            String waktu = row[0];
            String aksi = row[1];
            String nik = row[2];
            String nama = row[3];
            String detail = row[4];

            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(new java.awt.Color(255, 255, 255));
            card.setBorder(BorderFactory.createCompoundBorder(
                    new javax.swing.border.LineBorder(new java.awt.Color(200, 200, 200), 1, true),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lbl = new JLabel(
                waktu + " | " + aksi + " | " + nik + " | " + nama + " | " + detail
            );
            lbl.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));

            card.add(lbl, BorderLayout.CENTER);
            panelDay.add(card);
            panelDay.add(Box.createVerticalStrut(6));
        }

        panelContainer.add(panelDay);
        panelContainer.add(Box.createVerticalStrut(12));
    }
}
    
    
    public void catatHistoryDB(String jenisEdit, String nik, String dataEdit) {
    try {
        Connection conn = Koneksi.koneksiDB();

        // JAM lengkap (tanggal + waktu)
        String jam = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date());

        String sql = "INSERT INTO history (nik, user, jam, jenis_edit, data_edit) "
                   + "VALUES (?,?,?,?,?)";

        PreparedStatement pst = conn.prepareStatement(sql);

        pst.setString(1, nik);
        pst.setInt(2, Session.userId);
        pst.setString(3, jam);
        pst.setString(4, jenisEdit);
        pst.setString(5, dataEdit);

        pst.executeUpdate();
        pst.close();

    } catch (Exception e) {
        System.out.println("Gagal mencatat history DB: " + e.getMessage());
    }
}

    public String cekPerubahan(String[] lama, String[] baru) {
    String[] label = {
        "No","NIK","Nomor KK","Hub Keluarga","Nama","Alamat",
        "RT","RW","Bantuan","Tempat Lahir","Tgl Lahir","Gender",
        "Status Kawin","Pendidikan","Agama","Nomor Akta","Umur"
    };

    String hasil = "";

    int limit = Math.min(lama.length, Math.min(baru.length, label.length));

    for (int i = 0; i < limit; i++) {
        if (!lama[i].equals(baru[i])) {
            hasil += label[i] + ": '" + lama[i] + "' → '" + baru[i] + "', ";
        }
    }

    if (hasil.endsWith(", ")) hasil = hasil.substring(0, hasil.length() - 2);
    if (hasil.equals("")) hasil = "-";

    return hasil;
}
    //Batas untuk panel History
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    //Batas untuk kodingan grafik
    
    // =====================================
//        GRAFIK PENDIDIKAN
// =====================================
public void tampilkanGrafikPendidikan() {

    int tkSd = 0;
    int smpSma = 0;
    int kuliah = 0;
    int lainnya = 0;

    String sql = "SELECT pendidikan FROM datarakyat";

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            String p = rs.getString("pendidikan");
            if (p == null) p = "";
            p = p.trim().toLowerCase();

            if (p.contains("tk") || p.contains("paud") ||
                p.contains("sd") || p.contains("mi")) {

                tkSd++;

            } else if (p.contains("smp") || p.contains("mts") ||
                       p.contains("sma") || p.contains("smk") ||
                       p.contains("ma")) {

                smpSma++;

            } else if (p.contains("kuliah") || p.contains("d1") || p.contains("d2") ||
                       p.contains("d3") || p.contains("d4") ||
                       p.contains("s1") || p.contains("s2") || p.contains("s3") ||
                       p.contains("sarjana") || p.contains("mahasiswa")) {

                kuliah++;

            } else {
                lainnya++;
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    // ============================
    //        DATASET PIE
    // ============================
    DefaultPieDataset dataset = new DefaultPieDataset();
    dataset.setValue("TK - SD", tkSd);
    dataset.setValue("SMP - SMA", smpSma);
    dataset.setValue("Kuliah", kuliah);
    if (lainnya > 0) dataset.setValue("Lainnya", lainnya);

    // ============================
    //         BIKIN CHART
    // ============================
    JFreeChart chart = ChartFactory.createPieChart(
            "Pendidikan",
            dataset,
            true,
            true,   // TOOLTIP ENABLED
            false
    );

    PiePlot plot = (PiePlot) chart.getPlot();
    plot.setBackgroundPaint(Color.WHITE);
    plot.setOutlineVisible(false);
    plot.setShadowPaint(null);

    // ============================
    //         TOOLTIP
    // ============================
    plot.setToolTipGenerator(
            new org.jfree.chart.labels.StandardPieToolTipGenerator(
                    "{0} = {1} orang"
            )
    );

    // ============================
    //           WARNA
    // ============================
    plot.setSectionPaint("TK - SD", new Color(255, 51, 51));
    plot.setSectionPaint("SMP - SMA", new Color(51, 102, 204));
    plot.setSectionPaint("Kuliah", new Color(255, 153, 0));
    plot.setSectionPaint("Lainnya", new Color(150, 150, 150));

    plot.setSimpleLabels(true);

    // ============================
    //      HILANGKAN LABEL 0
    // ============================
    plot.setLabelGenerator(new org.jfree.chart.labels.PieSectionLabelGenerator() {

        private final org.jfree.chart.labels.StandardPieSectionLabelGenerator std =
                new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{2}");

        @Override
        public String generateSectionLabel(PieDataset dataset, Comparable key) {
            Number value = dataset.getValue(key);
            if (value == null || value.doubleValue() == 0) return null;
            return std.generateSectionLabel(dataset, key);
        }

        @Override
        public java.text.AttributedString generateAttributedSectionLabel(PieDataset dataset, Comparable key) {
            return null;
        }
    });

    plot.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
    plot.setLabelBackgroundPaint(null);
    plot.setLabelOutlinePaint(null);
    plot.setLabelShadowPaint(null);

    // ============================
    //            TITLE
    // ============================
    chart.setTitle(new org.jfree.chart.title.TextTitle(
            "Pendidikan",
            new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14)
    ));

    // ============================
    //        TAMPILKAN
    // ============================
    ChartPanel chartPanel = new ChartPanel(chart);
    chartPanel.setOpaque(false);
    chartPanel.setDisplayToolTips(true);

    piechartpendidikan.removeAll();
    piechartpendidikan.setLayout(new BorderLayout());
    piechartpendidikan.add(chartPanel, BorderLayout.CENTER);
    piechartpendidikan.revalidate();
    piechartpendidikan.repaint();
}



    //grafik agama
    public void tampilkanGrafikAgama() {
    Map<String, Integer> jumlahAgama = new LinkedHashMap<>();

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement("SELECT agama FROM datarakyat");
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {
            String agama = rs.getString("agama");
            if (agama == null) agama = "";
            agama = agama.trim().toLowerCase();

            if (!agama.isEmpty()) {
                jumlahAgama.put(agama, jumlahAgama.getOrDefault(agama, 0) + 1);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    // Dataset
    DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    for (Map.Entry<String, Integer> entry : jumlahAgama.entrySet()) {
        String label = entry.getKey().substring(0, 1).toUpperCase() + entry.getKey().substring(1);
        dataset.addValue(entry.getValue(), "Penduduk", label);
    }

    // Bar chart horizontal
    JFreeChart chart = ChartFactory.createBarChart(
        "Jumlah Penduduk Berdasarkan Agama",
        "",
        "",
        dataset,
        PlotOrientation.HORIZONTAL,
        false, true, false
    );

    CategoryPlot plot = chart.getCategoryPlot();
    plot.setBackgroundPaint(Color.WHITE);
    plot.setOutlineVisible(false);
    plot.setRangeGridlinePaint(new Color(230, 230, 230));
    plot.setDomainGridlinesVisible(false);

    // Renderer styling
    BarRenderer renderer = (BarRenderer) plot.getRenderer();
    Color hijauPastel = new Color(50, 213, 167);

    renderer.setSeriesPaint(0, hijauPastel);
    renderer.setBarPainter(new StandardBarPainter()); // sudah fix import
    renderer.setShadowVisible(false);
    renderer.setItemMargin(0.15);
    renderer.setMaximumBarWidth(0.3);
    renderer.setDrawBarOutline(false);

    // Title
    chart.setTitle(new TextTitle(
        "Jumlah Penduduk Berdasarkan Agama",
        new Font("SansSerif", Font.BOLD, 13)
    ));

    plot.getRangeAxis().setVisible(false);
    plot.getDomainAxis().setAxisLineVisible(false);

    // Panel
    ChartPanel chartPanel = new ChartPanel(chart);
    chartPanel.setPreferredSize(new Dimension(barchartagama.getWidth(), barchartagama.getHeight()));
    chartPanel.setBackground(Color.WHITE);
    chartPanel.setMouseWheelEnabled(false);

    barchartagama.removeAll();
    barchartagama.setLayout(new BorderLayout());
    barchartagama.add(chartPanel, BorderLayout.CENTER);
    barchartagama.revalidate();
    barchartagama.repaint();
}
    
    //grafik umur
public void tampilkanChartUmur(javax.swing.JPanel piechartumur) {
    try {
        // === Hitung umur per kategori ===
        int count0_17 = 0;
        int count18_25 = 0;
        int count26_35 = 0;
        int count36_50 = 0;
        int count51Plus = 0;

        // === AMBIL DATA DARI DATABASE ===
        Connection conn = Koneksi.koneksiDB();
        String sql = "SELECT tanggal_lahir FROM datarakyat";
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            String tglLahir = rs.getString("tanggal_lahir");

            if (tglLahir == null || tglLahir.trim().isEmpty()) {
                continue;
            }

            int umur = calculateAge(tglLahir);

            if (umur <= 17) count0_17++;
            else if (umur <= 25) count18_25++;
            else if (umur <= 35) count26_35++;
            else if (umur <= 50) count36_50++;
            else count51Plus++;
        }

        rs.close();
        pst.close();

        // === Dataset ===
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("0 - 17", count0_17);
        dataset.setValue("18 - 25", count18_25);
        dataset.setValue("26 - 35", count26_35);
        dataset.setValue("36 - 50", count36_50);
        dataset.setValue("51+", count51Plus);

        // === Chart === (TOOLTIP HARUS TRUE!!)
        JFreeChart chart = ChartFactory.createPieChart(
                "Umur",
                dataset,
                true,  // legend
                true,  // TOOLTIP ENABLED
                false
        );

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setSimpleLabels(true);

        // === TOOLTIP GENERATOR (WAJIB BIAR MUNCUL ANGKA) ===
        plot.setToolTipGenerator(new StandardPieToolTipGenerator(
                "{0} = {1} orang"
        ));

        // Hilangkan label 0%
        plot.setLabelGenerator(new org.jfree.chart.labels.PieSectionLabelGenerator() {
            private final org.jfree.chart.labels.StandardPieSectionLabelGenerator standard =
                    new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{2}");

            @Override
            public String generateSectionLabel(PieDataset dataset, Comparable key) {
                Number value = dataset.getValue(key);
                if (value == null || value.doubleValue() == 0) return null;
                return standard.generateSectionLabel(dataset, key);
            }

            @Override
            public AttributedString generateAttributedSectionLabel(PieDataset dataset, Comparable key) {
                return null;
            }
        });

        plot.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        plot.setLabelBackgroundPaint(null);
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);

        // === Warna modern ===
        plot.setSectionPaint("0 - 17", new Color(255, 99, 132));
        plot.setSectionPaint("18 - 25", new Color(54, 162, 235));
        plot.setSectionPaint("26 - 35", new Color(255, 206, 86));
        plot.setSectionPaint("36 - 50", new Color(75, 192, 192));
        plot.setSectionPaint("51+", new Color(153, 102, 255));

        chart.setTitle(new org.jfree.chart.title.TextTitle(
                "Umur",
                new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14)
        ));

        // === Tampilkan di panel ===
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setOpaque(false);
        chartPanel.setDisplayToolTips(true); // tambahan penting

        piechartumur.removeAll();
        piechartumur.setLayout(new BorderLayout());
        piechartumur.add(chartPanel, BorderLayout.CENTER);
        piechartumur.revalidate();
        piechartumur.repaint();

    } catch (Exception e) {
        e.printStackTrace();
    }
}



    
    //grafik pertumbuhan penduduk pertahun
    private void setupSwitchButtons() {
        JPanel panelSwitch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSwitch.setBackground(new java.awt.Color(255, 255, 255));

        JButton btnTahun = new JButton("Tahunan");
        JButton btnBulan = new JButton("Bulanan");
        JButton btnHari = new JButton("Harian");

        panelSwitch.add(btnTahun);
        panelSwitch.add(btnBulan);
        panelSwitch.add(btnHari);

        barchartpertumbuhan.add(panelSwitch, BorderLayout.NORTH);

        btnTahun.addActionListener(e -> tampilGrafikTahunan());
        btnBulan.addActionListener(e -> tampilGrafikBulanan());
        btnHari.addActionListener(e -> tampilGrafikHarian()); 
    }
    
    // === Mode Tahunan ===
    
    static class EventInfo {
    LocalDateTime waktu;
    EventInfo(LocalDateTime w) { waktu = w; }
}

    
    public void tampilGrafikTahunan() {
    Map<String, Integer> masuk = computeMasukTahunan();
    Map<String, Integer> keluar = computeKeluarTahunan();
    tampilkanGrafik2Series("Pertumbuhan Penduduk per Tahun", "Tahun", masuk, keluar);
}

public void tampilGrafikBulanan() {
    Map<String, Integer> masuk = computeMasukBulanan();
    Map<String, Integer> keluar = computeKeluarBulanan();
    tampilkanGrafik2Series("Pertumbuhan Penduduk per Bulan", "Bulan", masuk, keluar);
}

public void tampilGrafikHarian() {
    Map<String, Integer> masuk = computeMasukHarian();
    Map<String, Integer> keluar = computeKeluarHarian();
    tampilkanGrafik2Series("Pertumbuhan Penduduk Harian", "Hari", masuk, keluar);
}


    private void tampilkanGrafik2Series(String judul, String labelX, 
                                    Map<String, Integer> masuk,
                                    Map<String, Integer> keluar) {

    DefaultCategoryDataset dataset = new DefaultCategoryDataset();

    for (String key : masuk.keySet()) {
        dataset.addValue(masuk.get(key), "Masuk", key);
        dataset.addValue(keluar.getOrDefault(key, 0), "Keluar", key);
    }

    // Chart
    JFreeChart chart = ChartFactory.createBarChart(
            judul, labelX, "Jumlah Penduduk", dataset
    );

    chart.setBackgroundPaint(Color.WHITE);
    chart.getPlot().setBackgroundPaint(Color.WHITE);

    // ===== FONT =====
    Font fontTitle = new Font("Segoe UI", Font.BOLD, 18);
    Font fontAxis = new Font("Segoe UI", Font.PLAIN, 13);

    chart.getTitle().setFont(fontTitle);
    chart.getLegend().setItemFont(fontAxis);

    CategoryPlot plot = chart.getCategoryPlot();
    plot.setBackgroundPaint(Color.WHITE);

    // Gridlines tipis warna abu soft
    plot.setRangeGridlinePaint(new Color(210, 210, 210));
    plot.setRangeGridlineStroke(new BasicStroke(1f));

    // Hilangkan border di area plot
    plot.setOutlineVisible(false);

    // ===== AXIS =====
    plot.getDomainAxis().setLabelFont(fontAxis);
    plot.getDomainAxis().setTickLabelFont(fontAxis);
    plot.getRangeAxis().setLabelFont(fontAxis);
    plot.getRangeAxis().setTickLabelFont(fontAxis);

    // Label X horizontal (bersih)
    plot.getDomainAxis().setCategoryLabelPositions(
            CategoryLabelPositions.STANDARD
    );

    // ===== BAR RENDERER =====
    BarRenderer renderer = (BarRenderer) plot.getRenderer();

    // Warna seperti grafik kanan, tapi 2 warna
    renderer.setSeriesPaint(0, new Color(72, 201, 176));  // hijau soft
    renderer.setSeriesPaint(1, new Color(236, 112, 99));  // merah soft

    // Flat bar (tanpa glossy)
    renderer.setBarPainter(new StandardBarPainter());
    renderer.setShadowVisible(false);

    // Hilangin outline bar
    renderer.setDrawBarOutline(false);

    // Lebar bar rapi
    renderer.setMaximumBarWidth(0.15);

    // Spasi antar bar dalam 1 kategori
    renderer.setItemMargin(0.1);

    // ===== TAMPILKAN CHART =====
    try {
        if (chartPanel != null) {
            panelChartContainer.remove(chartPanel);
        }

        chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);

        panelChartContainer.removeAll();
        panelChartContainer.add(chartPanel, BorderLayout.CENTER);
        panelChartContainer.revalidate();
        panelChartContainer.repaint();

    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
    
    
    
    private Map<String,Integer> computeMasukTahunan() {

    LinkedHashMap<String,Integer> hijau = new LinkedHashMap<>();
    Map<String, LocalDateTime> lastTambah = new HashMap<>();

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC";

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            Timestamp ts = rs.getTimestamp("jam");
            if (ts == null) continue;
            LocalDateTime dt = ts.toLocalDateTime();
            String tahun = String.valueOf(dt.getYear());
            hijau.putIfAbsent(tahun, 0);

            String nik = rs.getString("nik");
            String jenis = rs.getString("jenis_edit").toLowerCase();

            // TAMBAH
            if (jenis.contains("tambah")) {

                hijau.put(tahun, hijau.get(tahun) + 1);
                lastTambah.put(nik, dt);
            }

            // HAPUS
            else if (jenis.contains("hapus")) {

                if (lastTambah.containsKey(nik)) {

                    LocalDateTime masuk = lastTambah.get(nik);
                    String tahunMasuk = String.valueOf(masuk.getYear());
                    hijau.put(tahunMasuk, hijau.get(tahunMasuk) - 1);

                    lastTambah.remove(nik);
                }
            }
        }

    } catch (Exception e) { e.printStackTrace(); }

    return hijau;
}





private Map<String,Integer> computeKeluarTahunan() {

    LinkedHashMap<String,Integer> merah = new LinkedHashMap<>();

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC";

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            Timestamp ts = rs.getTimestamp("jam");
            if (ts == null) continue;
            LocalDateTime dt = ts.toLocalDateTime();

            String tahun = String.valueOf(dt.getYear());
            merah.putIfAbsent(tahun, 0);

            String jenis = rs.getString("jenis_edit").toLowerCase();

            if (jenis.contains("hapus")) {
                merah.put(tahun, merah.get(tahun) + 1);
            }

            else if (jenis.contains("tambah")) {
                if (merah.get(tahun) > 0)
                    merah.put(tahun, merah.get(tahun) - 1);
            }
        }

    } catch (Exception e) { e.printStackTrace(); }

    return merah;
}








    private Map<String,Integer> computeMasukBulanan() {

    int yNow = LocalDate.now().getYear();

    LinkedHashMap<String,Integer> hijau = new LinkedHashMap<>();
    for (String b : BULAN) hijau.put(b, 0);

    Map<String, LocalDateTime> lastTambah = new HashMap<>();

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC";

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            Timestamp ts = rs.getTimestamp("jam");
            if (ts == null) continue;
            LocalDateTime dt = ts.toLocalDateTime();
            if (dt.getYear() != yNow) continue;

            String bulan = BULAN[dt.getMonthValue()-1];
            String nik = rs.getString("nik");
            String jenis = rs.getString("jenis_edit").toLowerCase();

            // TAMBAH
            if (jenis.contains("tambah")) {

                hijau.put(bulan, hijau.get(bulan) + 1);
                lastTambah.put(nik, dt);
            }

            // HAPUS
            else if (jenis.contains("hapus")) {

                if (lastTambah.containsKey(nik)) {

                    LocalDateTime masuk = lastTambah.get(nik);
                    String bulanMasuk = BULAN[masuk.getMonthValue()-1];
                    hijau.put(bulanMasuk, hijau.get(bulanMasuk) - 1);

                    lastTambah.remove(nik);
                }
            }
        }

    } catch (Exception e) { e.printStackTrace(); }

    return hijau;
}



private Map<String,Integer> computeKeluarBulanan() {

    int yNow = LocalDate.now().getYear();

    LinkedHashMap<String,Integer> merah = new LinkedHashMap<>();
    for (String b : BULAN) merah.put(b, 0);

    String sql = "SELECT jam, jenis_edit FROM history ORDER BY jam ASC";

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            LocalDateTime dt = rs.getTimestamp("jam").toLocalDateTime();
            if (dt.getYear() != yNow) continue;

            String bulan = BULAN[dt.getMonthValue()-1];
            String jenis = rs.getString("jenis_edit").toLowerCase();

            if (jenis.contains("hapus")) {
                merah.put(bulan, merah.get(bulan) + 1);
            }

            else if (jenis.contains("tambah") && merah.get(bulan) > 0) {
                merah.put(bulan, merah.get(bulan) - 1);
            }
        }

    } catch (Exception e) { e.printStackTrace(); }

    return merah;
}







    private Map<String,Integer> computeMasukHarian() {

    LocalDate now = LocalDate.now();
    int Y = now.getYear();
    int M = now.getMonthValue();

    LinkedHashMap<String,Integer> hijau = new LinkedHashMap<>();
    int max = YearMonth.of(Y,M).lengthOfMonth();
    for (int i=1; i<=max; i++) hijau.put(String.valueOf(i), 0);

    Map<String, LocalDateTime> lastTambah = new HashMap<>();

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC";

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            Timestamp ts = rs.getTimestamp("jam");
            if (ts == null) continue;

            LocalDateTime dt = ts.toLocalDateTime();
            if (dt.getYear()!=Y || dt.getMonthValue()!=M) continue;

            String hari = String.valueOf(dt.getDayOfMonth());
            String nik = rs.getString("nik");
            String jenis = rs.getString("jenis_edit").toLowerCase();

            // TAMBAH
            if (jenis.contains("tambah")) {
                hijau.put(hari, hijau.get(hari) + 1);
                lastTambah.put(nik, dt);
            }

            // HAPUS
            else if (jenis.contains("hapus")) {

                if (lastTambah.containsKey(nik)) {

                    LocalDateTime masuk = lastTambah.get(nik);
                    String hariMasuk = String.valueOf(masuk.getDayOfMonth());
                    hijau.put(hariMasuk, hijau.get(hariMasuk) - 1);

                    lastTambah.remove(nik);
                }
            }
        }

    } catch (Exception e) { e.printStackTrace(); }

    return hijau;
}



private Map<String,Integer> computeKeluarHarian() {

    LocalDate now = LocalDate.now();
    int Y = now.getYear();
    int M = now.getMonthValue();

    LinkedHashMap<String,Integer> merah = new LinkedHashMap<>();
    int max = YearMonth.of(Y,M).lengthOfMonth();
    for (int i=1; i<=max; i++) merah.put(String.valueOf(i), 0);

    String sql = "SELECT jam, jenis_edit FROM history ORDER BY jam ASC";

    try (Connection conn = Koneksi.koneksiDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            LocalDateTime dt = rs.getTimestamp("jam").toLocalDateTime();
            if (dt.getYear()!=Y || dt.getMonthValue()!=M) continue;

            String hari = String.valueOf(dt.getDayOfMonth());
            String jenis = rs.getString("jenis_edit").toLowerCase();

            if (jenis.contains("hapus")) {
                merah.put(hari, merah.get(hari) + 1);
            }

            else if (jenis.contains("tambah") && merah.get(hari) > 0) {
                merah.put(hari, merah.get(hari) - 1);
            }
        }

    } catch (Exception e) { e.printStackTrace(); }

    return merah;
}







//Batas untuk kodingan grafik
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    //Batas Untuk kodingan pengimputan.
    
    // Metode untuk menghitung umur dari tanggal lahir
        private int calculateAge(String dateOfBirth) {
    if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) return 0;

    java.util.Date parsedDate = null;
    java.text.SimpleDateFormat[] possibleFormats = {
        new java.text.SimpleDateFormat("dd-MM-yyyy"),
        new java.text.SimpleDateFormat("yyyy-MM-dd")
    };

    // Coba parse dengan 2 format
    for (java.text.SimpleDateFormat format : possibleFormats) {
        try {
            format.setLenient(false);
            parsedDate = format.parse(dateOfBirth);
            break;
        } catch (Exception e) {
            // lanjut format berikutnya
        }
    }

    // Kalau tetap gagal parse
    if (parsedDate == null) return 0;

    java.util.Calendar birth = java.util.Calendar.getInstance();
    birth.setTime(parsedDate);
    java.util.Calendar today = java.util.Calendar.getInstance();

    int age = today.get(java.util.Calendar.YEAR) - birth.get(java.util.Calendar.YEAR);
    if (today.get(java.util.Calendar.DAY_OF_YEAR) < birth.get(java.util.Calendar.DAY_OF_YEAR)) {
        age--;
    }

    return age;
}
    
    public void id_autoincrement() {
    try {
        Connection conn = Koneksi.koneksiDB();
        String sql = "SELECT MAX(no) AS max_no FROM datarakyat";
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        int nextId = 1; // default jika tabel kosong

        if (rs.next()) {
            nextId = rs.getInt("max_no") + 1;
        }

        Tno.setText(String.valueOf(nextId));
        Tno.setEditable(false);

        rs.close();
        pst.close();

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void setUpTextFieldNavigation() {
    // ActionListener untuk berpindah ke JTextField berikutnya
    ActionListener moveFocusListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            JTextField currentField = (JTextField) e.getSource();
            if (currentField.equals(Tno)) {
                Tnamalengkap.requestFocus();
            } else if (currentField.equals(Tnamalengkap)) {
                Tnik.requestFocus();
            } else if (currentField.equals(Tnik)) {
                Thubungankeluarga.requestFocus();
            } else if (currentField.equals(Thubungankeluarga)) {
                Tnomerkk.requestFocus();
            } else if (currentField.equals(Tnomerkk)) {
                Ttempatlahir.requestFocus();
            } else if (currentField.equals(Ttempatlahir)) {
                Talamat.requestFocus();
            } else if (currentField.equals(Talamat)) {
                Tbantuan.requestFocus();
            } else if (currentField.equals(Tbantuan)) {
                Tnoakta.requestFocus();
            } else if (currentField.equals(Tnoakta)) {
                Ttanggallahir.requestFocus();
                
                // Membuka kalender saat fokus sampai di tgl_lahir
                int option = JOptionPane.showOptionDialog(null, dateChooser, "Pilih Tanggal", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, null, null);

                if (option == JOptionPane.OK_OPTION) {
                    // Mengisi JTextField dengan tanggal yang dipilih
                    Date selectedDate = dateChooser.getDate();
                    if (selectedDate != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                        Ttanggallahir.setText(sdf.format(selectedDate));
                    }
                }
                
            } else if (currentField.equals(Ttanggallahir)) {
                Tstatuskawin.requestFocus();
            } else if (currentField.equals(Tstatuskawin)) {
                Tpendidikan.requestFocus();
            } else if (currentField.equals(Tpendidikan)) {
                Tagama.requestFocus();
            } else if (currentField.equals(Tagama)) {
                Tagama.requestFocus(); // Set to the last field or loop back
            }
        }
    };

    // Tambahkan ActionListener ke setiap JTextField
    Tno.addActionListener(moveFocusListener);
    Tnamalengkap.addActionListener(moveFocusListener);
    Tnik.addActionListener(moveFocusListener);
    Thubungankeluarga.addActionListener(moveFocusListener);
    Tnomerkk.addActionListener(moveFocusListener);
    Ttempatlahir.addActionListener(moveFocusListener);
    Talamat.addActionListener(moveFocusListener);
    Tbantuan.addActionListener(moveFocusListener);
    Tnoakta.addActionListener(moveFocusListener);
    Ttanggallahir.addActionListener(moveFocusListener);
    Tstatuskawin.addActionListener(moveFocusListener);
    Tpendidikan.addActionListener(moveFocusListener);
    Tagama.addActionListener(moveFocusListener);
}
    //Batas Untuk kodingan pengimputan.
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
    //Batas kodingan table
    private void updateBackupDataFromTable() {

    // Ambil model dari tabel Tpenduduk2, tabel yang berisi checkbox
    DefaultTableModel model = (DefaultTableModel) Tpenduduk2.getModel();

    for (int i = 0; i < model.getRowCount(); i++) {

        // Kolom INDEX_ASLI selalu kolom paling belakang
        int indexAsli = (int) model.getValueAt(i, model.getColumnCount() - 1);
        boolean checked = (boolean) model.getValueAt(i, 0);

        // Update checkbox di backupData
        backupData.get(indexAsli)[0] = checked;
    }
}

    private void setupCheckboxTabel() {
    DefaultTableModel model = (DefaultTableModel) Tpenduduk2.getModel();

    // Pastikan kolom pertama adalah checkbox
    Tpenduduk2.getColumnModel().getColumn(0).setCellEditor(Tpenduduk2.getDefaultEditor(Boolean.class));
    Tpenduduk2.getColumnModel().getColumn(0).setCellRenderer(Tpenduduk2.getDefaultRenderer(Boolean.class));

    // Listener: jika kotak dicentang / dilepas → sort ulang
    model.addTableModelListener(e -> {
        if (e.getColumn() == 0) { // kolom checkbox
            sortUlangBerdasarkanCheckbox();
        }
    });
}
    
    private void sortUlangBerdasarkanCheckbox() {
    DefaultTableModel model = (DefaultTableModel) Tpenduduk2.getModel();
    java.util.List<Object[]> checked = new java.util.ArrayList<>();
    java.util.List<Object[]> unchecked = new java.util.ArrayList<>();

    for (int i = 0; i < model.getRowCount(); i++) {
        Object[] row = new Object[model.getColumnCount()];
        for (int j = 0; j < model.getColumnCount(); j++) {
            row[j] = model.getValueAt(i, j);
        }

        if (Boolean.TRUE.equals(model.getValueAt(i, 0))) {
            checked.add(row);
        } else {
            unchecked.add(row);
        }
    }

    model.setRowCount(0);
    for (Object[] r : checked) model.addRow(r);
    for (Object[] r : unchecked) model.addRow(r);
}


    
    
    
    private void styleTable(JTable table) {
    table.setBackground(java.awt.Color.WHITE);
    table.setForeground(java.awt.Color.DARK_GRAY);
    table.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
    table.setRowHeight(28);
    table.setGridColor(new java.awt.Color(230, 230, 230));

    table.setSelectionBackground(new java.awt.Color(230, 245, 255));
    table.setSelectionForeground(java.awt.Color.BLACK);

    table.setShowGrid(true);
    table.setShowHorizontalLines(true);
    table.setShowVerticalLines(false);

    // Header Style
    JTableHeader header = table.getTableHeader();
    header.setBackground(new java.awt.Color(255, 255, 255));
    header.setForeground(new java.awt.Color(0, 0, 0));
    header.setFont(new java.awt.Font("Segoe UI Semibold", java.awt.Font.BOLD, 13));
    header.setOpaque(true);
    ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

    // === CENTER TEXT IN CELLS, KECUALI KOLOM 0 (CHECKBOX) ===
    DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
    centerRenderer.setHorizontalAlignment(JLabel.CENTER);

    // Mulai dari kolom 1 agar kolom checkbox tidak berubah jadi tulisan
    for (int i = 1; i < table.getColumnCount(); i++) {
        table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
    }

    // ============================

    table.setFillsViewportHeight(true);
    table.setIntercellSpacing(new java.awt.Dimension(1, 1));
    table.setBorder(BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));

    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    autoResizeTableColumns(table);
}
    
    private void customizeScrollBar(JScrollPane scroll) {
    // Vertical Scrollbar
    scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            g.setColor(new java.awt.Color(180, 180, 180));
            g.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                            thumbBounds.width - 4, thumbBounds.height - 4, 10, 10);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(new java.awt.Color(245, 245, 245));
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(10, 10); // ukuran vertical scrollbar
        }
    });

    // Horizontal Scrollbar
    scroll.getHorizontalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new java.awt.Color(200, 200, 200));
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                             thumbBounds.width - 4, thumbBounds.height - 4, 10, 10);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(new java.awt.Color(245, 245, 245));
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(10, 10); // ukuran horizontal scrollbar
        }
    });
}
    
    private void autoResizeTableColumns(JTable table) {
        final TableColumnModel columnModel = table.getColumnModel();
        final int extraPadding = 50; // tambahin jarak antar kolom di sini

        for (int column = 0; column < table.getColumnCount(); column++) {
            int width = 75; // lebar minimum
            for (int row = 0; row < table.getRowCount(); row++) {
                TableCellRenderer renderer = table.getCellRenderer(row, column);
                Component comp = table.prepareRenderer(renderer, row, column);
                width = Math.max(comp.getPreferredSize().width + extraPadding, width);
            }

            // juga cek lebar header
            TableCellRenderer headerRenderer = table.getTableHeader().getDefaultRenderer();
            Component headerComp = headerRenderer.getTableCellRendererComponent(
                    table, table.getColumnName(column), false, false, -1, column);
            width = Math.max(width, headerComp.getPreferredSize().width + extraPadding);

            columnModel.getColumn(column).setPreferredWidth(width);
        }
    }
    
    public void tampil_data1() {

    isLoading = true;

    DefaultTableModel tabel = new DefaultTableModel();

    // Kolom tabel sama persis
    tabel.addColumn("NO");
    tabel.addColumn("NIK");
    tabel.addColumn("NOMER KK");
    tabel.addColumn("HUBUNGAN KELUARGA");
    tabel.addColumn("NAMA LENGKAP");
    tabel.addColumn("ALAMAT");
    tabel.addColumn("RT");
    tabel.addColumn("RW");
    tabel.addColumn("BANTUAN YANG DITERIMA");
    tabel.addColumn("TEMPAT LAHIR");
    tabel.addColumn("TANGGAL LAHIR");
    tabel.addColumn("GENDER");
    tabel.addColumn("STATUS KAWIN");
    tabel.addColumn("PENDIDIKAN");
    tabel.addColumn("AGAMA");
    tabel.addColumn("NOMER AKTA LAHIR");
    tabel.addColumn("UMUR");

    try {

        Connection conn = Koneksi.koneksiDB();
        String sql = "SELECT * FROM datarakyat ORDER BY no ASC";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        // MASUKKAN KE MODEL tabel (SAMA seperti file.txt)
        while (rs.next()) {
            tabel.addRow(new Object[]{
                    rs.getString("no"),
                    rs.getString("nik"),
                    rs.getString("nomer_kk"),
                    rs.getString("hubungan_keluarga"),
                    rs.getString("nama_lengkap"),
                    rs.getString("alamat"),
                    rs.getString("rt"),
                    rs.getString("rw"),
                    rs.getString("bantuan"),
                    rs.getString("tempat_lahir"),
                    rs.getString("tanggal_lahir"),
                    rs.getString("gender"),
                    rs.getString("status_kawin"),
                    rs.getString("pendidikan"),
                    rs.getString("agama"),
                    rs.getString("nomer_aktalahir"),
                    rs.getString("umur")
            });
        }

        rs.close();
        ps.close();
        // conn tidak ditutup (biar koneksi singleton kamu tetap hidup)

        // SET MODEL NORMAL
        Tpenduduk.setModel(tabel);
        Tpenduduk1.setModel(tabel);

        // ================
        // MODEL CHECKBOX
        // ================
        modelCaridata = new DefaultTableModel() {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };

        modelCaridata.addColumn("✔");

        for (int i = 0; i < tabel.getColumnCount(); i++) {
            modelCaridata.addColumn(tabel.getColumnName(i));
        }

        modelCaridata.addColumn("INDEX_ASLI");

        for (int r = 0; r < tabel.getRowCount(); r++) {
            Object[] row = new Object[tabel.getColumnCount() + 2];

            row[0] = false;
            for (int c = 0; c < tabel.getColumnCount(); c++) {
                row[c + 1] = tabel.getValueAt(r, c);
            }
            row[row.length - 1] = r;

            modelCaridata.addRow(row);
        }

        backupData.clear();
        for (int r = 0; r < modelCaridata.getRowCount(); r++) {
            Object[] row = new Object[modelCaridata.getColumnCount()];
            for (int c = 0; c < modelCaridata.getColumnCount(); c++) {
                row[c] = modelCaridata.getValueAt(r, c);
            }
            backupData.add(row);
        }

        Tpenduduk2.setModel(modelCaridata);

        int hidden = modelCaridata.getColumnCount() - 1;
        Tpenduduk2.getColumnModel().getColumn(hidden).setMinWidth(0);
        Tpenduduk2.getColumnModel().getColumn(hidden).setMaxWidth(0);
        Tpenduduk2.getColumnModel().getColumn(hidden).setWidth(0);

        modelCaridata.addTableModelListener(e -> {
            if (isLoading) return;
            if (e.getColumn() != 0) return;

            int row = e.getFirstRow();
            boolean checked = (boolean) modelCaridata.getValueAt(row, 0);

            Object[] selectedRow = new Object[modelCaridata.getColumnCount()];
            for (int i = 0; i < selectedRow.length; i++) {
                selectedRow[i] = modelCaridata.getValueAt(row, i);
            }

            int originalIndex = (int) selectedRow[selectedRow.length - 1];

            modelCaridata.removeRow(row);

            if (checked) {
                modelCaridata.insertRow(0, selectedRow);
            } else {
                if (originalIndex > modelCaridata.getRowCount()) {
                    originalIndex = modelCaridata.getRowCount();
                }
                modelCaridata.insertRow(originalIndex, selectedRow);
            }

            backupData.get(originalIndex)[0] = checked;
        });

        styleTable(Tpenduduk);
        styleTable(Tpenduduk1);
        styleTable(Tpenduduk2);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error tampil data: " + e.getMessage());
    }

    TXjumlahdata.setText("Jumlah Data = " + Tpenduduk1.getRowCount());
    TXjumlahdata1.setText("Jumlah Data = " + Tpenduduk2.getRowCount());

    isLoading = false;
}





    //Batas kodingan table
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    public void changecolor(javax.swing.JPanel hover, java.awt.Color rand) {
    hover.setBackground(rand);
}

    private void resetPanels() {
    // Hapus border semua panel
    dashboard.setBorder(null);
    inputdata.setBorder(null);
    caridata.setBorder(null);
    history.setBorder(null);

    // Kembalikan semua icon ke normal
    Idashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Dashboard1.png")));
    Iinputdata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Inputdata1.png")));
    Icaridata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Caridata1.png")));
    Ihistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/History1.png")));
}

    private void rePanels() {
    Pdashboard.setVisible(false);
    Pinputdata.setVisible(false);
    Pcaridata.setVisible(false);
    Phistory.setVisible(false);
}
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    //Batas Membuat radius atau sudut tumpul
    class RoundedPanel extends javax.swing.JPanel {
    // tempat buat atur radius, boder dan warna
    private int cornerRadius = 9;
    private int borderThickness = 1; // ketebalan border
    private java.awt.Color borderColor = new java.awt.Color(204, 204, 204); // warna border

    public RoundedPanel() {
        super();
        setOpaque(false);
    }

    public RoundedPanel(int radius) {
        this.cornerRadius = radius;
        setOpaque(false);
    }

    // Set buat atur warna border
     public void setBorderColor(java.awt.Color color) {
        this.borderColor = color;
        repaint();
    }

    // Set buat atur ketebalan border
    public void setBorderThickness(int thickness) {
        this.borderThickness = thickness;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // (ambil ukuran panel saat ini untuk tahu area yang akan digambar)
        int width = getWidth();
        int height = getHeight();

        // Gambar background persegi tumpul
        graphics.setColor(getBackground());
        graphics.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);

        // Gambar border di atasnya
        if (borderThickness > 0) {
            // (atur ketebalan garis border dan warna)
            graphics.setStroke(new BasicStroke(borderThickness)); 
            graphics.setColor(borderColor);
            // (gambar garis tepi rounded rectangle agar sesuai dengan background)
            graphics.drawRoundRect(
                borderThickness / 2,
                borderThickness / 2,
                width - borderThickness,
                height - borderThickness,
                cornerRadius,
                cornerRadius
            );
        } 
    }
}
    //Batas Membuat radius atau sudut tumpul
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        kiri = new javax.swing.JPanel();
        menu = new javax.swing.JPanel();
        logo = new javax.swing.JPanel();
        jlogosides = new javax.swing.JLabel();
        dashboard = new javax.swing.JPanel();
        Idashboard = new javax.swing.JLabel();
        inputdata = new javax.swing.JPanel();
        Iinputdata = new javax.swing.JLabel();
        caridata = new javax.swing.JPanel();
        Icaridata = new javax.swing.JLabel();
        jdashboard = new javax.swing.JLabel();
        jinputdata = new javax.swing.JLabel();
        jcaridata = new javax.swing.JLabel();
        history = new javax.swing.JPanel();
        Ihistory = new javax.swing.JLabel();
        jhistory = new javax.swing.JLabel();
        kanan = new javax.swing.JPanel();
        header = new javax.swing.JPanel();
        fitur = new javax.swing.JPanel();
        Tpetunjuk = new javax.swing.JLabel();
        pexport = new RoundedPanel();
        bexport = new RoundedPanel();
        lexport = new javax.swing.JLabel();
        pimport = new RoundedPanel();
        bimport = new RoundedPanel();
        limport = new javax.swing.JLabel();
        pbantuan = new RoundedPanel();
        bbantuan = new RoundedPanel();
        lbantuan = new javax.swing.JLabel();
        plaporan = new RoundedPanel();
        blaporan = new RoundedPanel();
        llaporan = new javax.swing.JLabel();
        Bprofil = new javax.swing.JLabel();
        Blogout = new javax.swing.JLabel();
        isi = new javax.swing.JPanel();
        Pdashboard = new javax.swing.JPanel();
        piechartumur = new javax.swing.JPanel();
        barchartpertumbuhan = new javax.swing.JPanel();
        tablependuduk = new javax.swing.JPanel();
        Stable = new javax.swing.JScrollPane();
        Tpenduduk = new javax.swing.JTable();
        barchartagama = new javax.swing.JPanel();
        piechartpendidikan = new javax.swing.JPanel();
        Pinputdata = new javax.swing.JPanel();
        Pisiinput = new javax.swing.JPanel();
        Bsimpan = new javax.swing.JButton();
        TXno = new javax.swing.JLabel();
        TXnamalengkap = new javax.swing.JLabel();
        TXnik = new javax.swing.JLabel();
        TXhubungankeluarga = new javax.swing.JLabel();
        TXnomorkk = new javax.swing.JLabel();
        TXtempatlahir = new javax.swing.JLabel();
        TXalamat = new javax.swing.JLabel();
        TXbantuan = new javax.swing.JLabel();
        Tno = new javax.swing.JTextField();
        Tnamalengkap = new javax.swing.JTextField();
        Tnik = new javax.swing.JTextField();
        Thubungankeluarga = new javax.swing.JTextField();
        Tnomerkk = new javax.swing.JTextField();
        Ttempatlahir = new javax.swing.JTextField();
        Talamat = new javax.swing.JTextField();
        Tbantuan = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        Bedit = new javax.swing.JButton();
        Bhapus = new javax.swing.JButton();
        Bbatal = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        TXjumlahdata = new javax.swing.JLabel();
        Stable1 = new javax.swing.JScrollPane();
        Tpenduduk1 = new javax.swing.JTable();
        TXnoakta = new javax.swing.JLabel();
        Tnoakta = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        TXtanggallahir = new javax.swing.JLabel();
        Ttanggallahir = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        TXstatuskawin = new javax.swing.JLabel();
        Tstatuskawin = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        TXgender = new javax.swing.JLabel();
        Tgender = new javax.swing.JComboBox<>();
        TXagama = new javax.swing.JLabel();
        Tagama = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        TXrt = new javax.swing.JLabel();
        Trt = new javax.swing.JComboBox<>();
        Trw = new javax.swing.JComboBox<>();
        TXrw = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        Jumurotomatis = new javax.swing.JButton();
        Burutkandata = new javax.swing.JButton();
        jLabel33 = new javax.swing.JLabel();
        Tcari = new javax.swing.JTextField();
        btn_cari = new javax.swing.JButton();
        TXgender1 = new javax.swing.JLabel();
        Tpendidikan = new javax.swing.JTextField();
        jLabel25 = new javax.swing.JLabel();
        Pcaridata = new javax.swing.JPanel();
        Pisicari = new javax.swing.JPanel();
        TXnamalengkap1 = new javax.swing.JLabel();
        Tnamalengkap1 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        TXjumlahdata1 = new javax.swing.JLabel();
        Stable2 = new javax.swing.JScrollPane();
        Tpenduduk2 = new javax.swing.JTable();
        Tnik1 = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        TXnik1 = new javax.swing.JLabel();
        TXnomorkk1 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        Tnomerkk1 = new javax.swing.JTextField();
        Tperkiraanumur1 = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        TXperkiraanumur = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        Tperkiraanumur2 = new javax.swing.JTextField();
        Tumur = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        TXumur = new javax.swing.JLabel();
        TXbantuan1 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        Tbantuan1 = new javax.swing.JTextField();
        TXgender2 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        Tgender1 = new javax.swing.JComboBox<>();
        TXstatuskawin1 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        Tstatuskawin1 = new javax.swing.JTextField();
        TXgender3 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        Tpendidikan1 = new javax.swing.JTextField();
        TXagama1 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        Tagama1 = new javax.swing.JTextField();
        TXnoakta1 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        Tnoakta1 = new javax.swing.JTextField();
        TXrt1 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        Trt1 = new javax.swing.JComboBox<>();
        TXrw1 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        Trw1 = new javax.swing.JComboBox<>();
        Bcari = new javax.swing.JButton();
        Breset = new javax.swing.JButton();
        TXalamat1 = new javax.swing.JLabel();
        jLabel54 = new javax.swing.JLabel();
        Talamat1 = new javax.swing.JTextField();
        Bperbesartabel = new javax.swing.JButton();
        Phistory = new javax.swing.JPanel();
        Pisihistory = new javax.swing.JPanel();
        Shistory = new javax.swing.JScrollPane();
        BHtanggal = new javax.swing.JButton();
        BHbulan = new javax.swing.JButton();
        BHtahun = new javax.swing.JButton();
        BHsemua = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        setMinimumSize(new java.awt.Dimension(850, 570));

        kiri.setBackground(new java.awt.Color(239, 241, 242));

        menu.setBackground(new java.awt.Color(255, 255, 255));
        menu.setAlignmentX(10.0F);
        menu.setAlignmentY(10.0F);
        menu.setPreferredSize(new java.awt.Dimension(41, 512));

        logo.setBackground(new java.awt.Color(255, 255, 255));

        jlogosides.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/logosides.png"))); // NOI18N

        javax.swing.GroupLayout logoLayout = new javax.swing.GroupLayout(logo);
        logo.setLayout(logoLayout);
        logoLayout.setHorizontalGroup(
            logoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, logoLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jlogosides))
        );
        logoLayout.setVerticalGroup(
            logoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, logoLayout.createSequentialGroup()
                .addGap(0, 16, Short.MAX_VALUE)
                .addComponent(jlogosides, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        dashboard.setBackground(new java.awt.Color(255, 255, 255));
        dashboard.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        dashboard.setAlignmentX(0.0F);
        dashboard.setAlignmentY(0.0F);
        dashboard.setPreferredSize(new java.awt.Dimension(36, 36));

        Idashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Dashboard2.png"))); // NOI18N
        Idashboard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                IdashboardMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                IdashboardMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                IdashboardMouseExited(evt);
            }
        });

        javax.swing.GroupLayout dashboardLayout = new javax.swing.GroupLayout(dashboard);
        dashboard.setLayout(dashboardLayout);
        dashboardLayout.setHorizontalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addComponent(Idashboard)
                .addGap(0, 2, Short.MAX_VALUE))
        );
        dashboardLayout.setVerticalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addComponent(Idashboard)
                .addGap(0, 2, Short.MAX_VALUE))
        );

        inputdata.setBackground(new java.awt.Color(255, 255, 255));
        inputdata.setAlignmentX(0.0F);
        inputdata.setAlignmentY(0.0F);
        inputdata.setPreferredSize(new java.awt.Dimension(36, 36));

        Iinputdata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Inputdata1.png"))); // NOI18N
        Iinputdata.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                IinputdataMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                IinputdataMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                IinputdataMouseExited(evt);
            }
        });

        javax.swing.GroupLayout inputdataLayout = new javax.swing.GroupLayout(inputdata);
        inputdata.setLayout(inputdataLayout);
        inputdataLayout.setHorizontalGroup(
            inputdataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(inputdataLayout.createSequentialGroup()
                .addComponent(Iinputdata)
                .addGap(0, 6, Short.MAX_VALUE))
        );
        inputdataLayout.setVerticalGroup(
            inputdataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(inputdataLayout.createSequentialGroup()
                .addComponent(Iinputdata)
                .addGap(0, 6, Short.MAX_VALUE))
        );

        caridata.setBackground(new java.awt.Color(255, 255, 255));
        caridata.setAlignmentX(0.0F);
        caridata.setAlignmentY(0.0F);
        caridata.setPreferredSize(new java.awt.Dimension(36, 36));

        Icaridata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Caridata1.png"))); // NOI18N
        Icaridata.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                IcaridataMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                IcaridataMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                IcaridataMouseExited(evt);
            }
        });

        javax.swing.GroupLayout caridataLayout = new javax.swing.GroupLayout(caridata);
        caridata.setLayout(caridataLayout);
        caridataLayout.setHorizontalGroup(
            caridataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(caridataLayout.createSequentialGroup()
                .addComponent(Icaridata)
                .addGap(0, 6, Short.MAX_VALUE))
        );
        caridataLayout.setVerticalGroup(
            caridataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(caridataLayout.createSequentialGroup()
                .addComponent(Icaridata)
                .addGap(0, 6, Short.MAX_VALUE))
        );

        jdashboard.setFont(new java.awt.Font("Segoe UI", 0, 9)); // NOI18N
        jdashboard.setText("  Dashboard");

        jinputdata.setFont(new java.awt.Font("Segoe UI", 0, 9)); // NOI18N
        jinputdata.setText("  Input Data");

        jcaridata.setFont(new java.awt.Font("Segoe UI", 0, 9)); // NOI18N
        jcaridata.setText("   Cari Data");

        history.setBackground(new java.awt.Color(255, 255, 255));
        history.setAlignmentX(0.0F);
        history.setAlignmentY(0.0F);
        history.setPreferredSize(new java.awt.Dimension(36, 36));

        Ihistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/History1.png"))); // NOI18N
        Ihistory.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                IhistoryMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                IhistoryMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                IhistoryMouseExited(evt);
            }
        });

        javax.swing.GroupLayout historyLayout = new javax.swing.GroupLayout(history);
        history.setLayout(historyLayout);
        historyLayout.setHorizontalGroup(
            historyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyLayout.createSequentialGroup()
                .addComponent(Ihistory)
                .addGap(0, 6, Short.MAX_VALUE))
        );
        historyLayout.setVerticalGroup(
            historyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyLayout.createSequentialGroup()
                .addComponent(Ihistory)
                .addGap(0, 6, Short.MAX_VALUE))
        );

        jhistory.setFont(new java.awt.Font("Segoe UI", 0, 9)); // NOI18N
        jhistory.setText("    History");

        javax.swing.GroupLayout menuLayout = new javax.swing.GroupLayout(menu);
        menu.setLayout(menuLayout);
        menuLayout.setHorizontalGroup(
            menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jdashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jinputdata, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jcaridata, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jhistory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(menuLayout.createSequentialGroup()
                .addGroup(menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(logo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(menuLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(inputdata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(caridata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(dashboard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(history, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 1, Short.MAX_VALUE)))
                .addContainerGap())
        );
        menuLayout.setVerticalGroup(
            menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(menuLayout.createSequentialGroup()
                .addComponent(logo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42)
                .addComponent(dashboard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jdashboard)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(inputdata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jinputdata)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(caridata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcaridata)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(history, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jhistory)
                .addContainerGap(226, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout kiriLayout = new javax.swing.GroupLayout(kiri);
        kiri.setLayout(kiriLayout);
        kiriLayout.setHorizontalGroup(
            kiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kiriLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(menu, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );
        kiriLayout.setVerticalGroup(
            kiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(menu, javax.swing.GroupLayout.DEFAULT_SIZE, 570, Short.MAX_VALUE)
        );

        getContentPane().add(kiri, java.awt.BorderLayout.LINE_START);

        kanan.setLayout(new java.awt.BorderLayout());

        header.setBackground(new java.awt.Color(239, 241, 242));

        fitur.setBackground(new java.awt.Color(255, 255, 255));
        fitur.setMinimumSize(new java.awt.Dimension(696, 37));
        fitur.setPreferredSize(new java.awt.Dimension(696, 37));

        Tpetunjuk.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Tpetunjuk.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Tpetunjuk.setText("Dashboard");

        pexport.setBackground(new java.awt.Color(204, 204, 204));
        pexport.setMinimumSize(new java.awt.Dimension(62, 23));
        pexport.setPreferredSize(new java.awt.Dimension(63, 24));

        bexport.setBackground(new java.awt.Color(255, 255, 255));
        bexport.setForeground(new java.awt.Color(204, 204, 204));
        bexport.setMinimumSize(new java.awt.Dimension(59, 19));
        bexport.setPreferredSize(new java.awt.Dimension(59, 19));
        bexport.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                bexportMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                bexportMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                bexportMouseExited(evt);
            }
        });

        lexport.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        lexport.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lexport.setText("Export");

        javax.swing.GroupLayout bexportLayout = new javax.swing.GroupLayout(bexport);
        bexport.setLayout(bexportLayout);
        bexportLayout.setHorizontalGroup(
            bexportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bexportLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lexport, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                .addContainerGap())
        );
        bexportLayout.setVerticalGroup(
            bexportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bexportLayout.createSequentialGroup()
                .addComponent(lexport, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 3, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pexportLayout = new javax.swing.GroupLayout(pexport);
        pexport.setLayout(pexportLayout);
        pexportLayout.setHorizontalGroup(
            pexportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pexportLayout.createSequentialGroup()
                .addComponent(bexport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pexportLayout.setVerticalGroup(
            pexportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pexportLayout.createSequentialGroup()
                .addComponent(bexport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 5, Short.MAX_VALUE))
        );

        pimport.setBackground(new java.awt.Color(204, 204, 204));
        pimport.setMinimumSize(new java.awt.Dimension(62, 23));
        pimport.setPreferredSize(new java.awt.Dimension(63, 24));

        bimport.setBackground(new java.awt.Color(255, 255, 255));
        bimport.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        bimport.setForeground(new java.awt.Color(204, 204, 204));
        bimport.setMinimumSize(new java.awt.Dimension(59, 19));
        bimport.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                bimportMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                bimportMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                bimportMouseExited(evt);
            }
        });

        limport.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        limport.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        limport.setText("Import");

        javax.swing.GroupLayout bimportLayout = new javax.swing.GroupLayout(bimport);
        bimport.setLayout(bimportLayout);
        bimportLayout.setHorizontalGroup(
            bimportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bimportLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(limport, javax.swing.GroupLayout.DEFAULT_SIZE, 45, Short.MAX_VALUE)
                .addContainerGap())
        );
        bimportLayout.setVerticalGroup(
            bimportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bimportLayout.createSequentialGroup()
                .addComponent(limport)
                .addGap(0, 1, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pimportLayout = new javax.swing.GroupLayout(pimport);
        pimport.setLayout(pimportLayout);
        pimportLayout.setHorizontalGroup(
            pimportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pimportLayout.createSequentialGroup()
                .addComponent(bimport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pimportLayout.setVerticalGroup(
            pimportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pimportLayout.createSequentialGroup()
                .addComponent(bimport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 5, Short.MAX_VALUE))
        );

        pbantuan.setBackground(new java.awt.Color(204, 204, 204));
        pbantuan.setMinimumSize(new java.awt.Dimension(62, 23));
        pbantuan.setPreferredSize(new java.awt.Dimension(63, 24));

        bbantuan.setBackground(new java.awt.Color(255, 255, 255));
        bbantuan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        bbantuan.setForeground(new java.awt.Color(204, 204, 204));
        bbantuan.setMinimumSize(new java.awt.Dimension(59, 19));
        bbantuan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                bbantuanMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                bbantuanMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                bbantuanMouseExited(evt);
            }
        });

        lbantuan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        lbantuan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbantuan.setText("Bantuan");

        javax.swing.GroupLayout bbantuanLayout = new javax.swing.GroupLayout(bbantuan);
        bbantuan.setLayout(bbantuanLayout);
        bbantuanLayout.setHorizontalGroup(
            bbantuanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bbantuanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbantuan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        bbantuanLayout.setVerticalGroup(
            bbantuanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bbantuanLayout.createSequentialGroup()
                .addComponent(lbantuan)
                .addGap(0, 1, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pbantuanLayout = new javax.swing.GroupLayout(pbantuan);
        pbantuan.setLayout(pbantuanLayout);
        pbantuanLayout.setHorizontalGroup(
            pbantuanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pbantuanLayout.createSequentialGroup()
                .addComponent(bbantuan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pbantuanLayout.setVerticalGroup(
            pbantuanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pbantuanLayout.createSequentialGroup()
                .addComponent(bbantuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 5, Short.MAX_VALUE))
        );

        plaporan.setBackground(new java.awt.Color(204, 204, 204));
        plaporan.setMinimumSize(new java.awt.Dimension(62, 23));
        plaporan.setPreferredSize(new java.awt.Dimension(63, 24));
        plaporan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                plaporanMouseClicked(evt);
            }
        });

        blaporan.setBackground(new java.awt.Color(255, 255, 255));
        blaporan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        blaporan.setForeground(new java.awt.Color(204, 204, 204));
        blaporan.setMinimumSize(new java.awt.Dimension(59, 19));
        blaporan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                blaporanMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                blaporanMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                blaporanMouseExited(evt);
            }
        });

        llaporan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        llaporan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        llaporan.setText("Laporan");

        javax.swing.GroupLayout blaporanLayout = new javax.swing.GroupLayout(blaporan);
        blaporan.setLayout(blaporanLayout);
        blaporanLayout.setHorizontalGroup(
            blaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(blaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(llaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        blaporanLayout.setVerticalGroup(
            blaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(blaporanLayout.createSequentialGroup()
                .addComponent(llaporan)
                .addGap(0, 1, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout plaporanLayout = new javax.swing.GroupLayout(plaporan);
        plaporan.setLayout(plaporanLayout);
        plaporanLayout.setHorizontalGroup(
            plaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(plaporanLayout.createSequentialGroup()
                .addComponent(blaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        plaporanLayout.setVerticalGroup(
            plaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(plaporanLayout.createSequentialGroup()
                .addComponent(blaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 5, Short.MAX_VALUE))
        );

        Bprofil.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Bprofil.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon2/fotoprofil_(1)-transformed (1).png"))); // NOI18N
        Bprofil.setMaximumSize(new java.awt.Dimension(37, 37));
        Bprofil.setMinimumSize(new java.awt.Dimension(37, 37));
        Bprofil.setPreferredSize(new java.awt.Dimension(37, 37));
        Bprofil.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BprofilMouseClicked(evt);
            }
        });

        Blogout.setFont(new java.awt.Font("Poppins", 0, 12)); // NOI18N
        Blogout.setForeground(new java.awt.Color(255, 51, 51));
        Blogout.setText("LogOut");
        Blogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BlogoutMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout fiturLayout = new javax.swing.GroupLayout(fitur);
        fitur.setLayout(fiturLayout);
        fiturLayout.setHorizontalGroup(
            fiturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fiturLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Tpetunjuk)
                .addGap(56, 56, 56)
                .addComponent(pexport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pimport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pbantuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(plaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 206, Short.MAX_VALUE)
                .addComponent(Bprofil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Blogout)
                .addGap(19, 19, 19))
        );
        fiturLayout.setVerticalGroup(
            fiturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, fiturLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(fiturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Tpetunjuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(fiturLayout.createSequentialGroup()
                        .addGroup(fiturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(plaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pbantuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pimport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pexport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addComponent(Blogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(Bprofil, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout headerLayout = new javax.swing.GroupLayout(header);
        header.setLayout(headerLayout);
        headerLayout.setHorizontalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(fitur, javax.swing.GroupLayout.DEFAULT_SIZE, 746, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
        headerLayout.setVerticalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, headerLayout.createSequentialGroup()
                .addContainerGap(16, Short.MAX_VALUE)
                .addComponent(fitur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        kanan.add(header, java.awt.BorderLayout.PAGE_START);

        isi.setBackground(new java.awt.Color(239, 241, 242));

        Pdashboard.setBackground(new java.awt.Color(239, 241, 242));

        piechartumur.setBackground(new java.awt.Color(255, 255, 255));
        piechartumur.setPreferredSize(new java.awt.Dimension(149, 147));

        javax.swing.GroupLayout piechartumurLayout = new javax.swing.GroupLayout(piechartumur);
        piechartumur.setLayout(piechartumurLayout);
        piechartumurLayout.setHorizontalGroup(
            piechartumurLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 237, Short.MAX_VALUE)
        );
        piechartumurLayout.setVerticalGroup(
            piechartumurLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        barchartpertumbuhan.setBackground(new java.awt.Color(255, 255, 255));
        barchartpertumbuhan.setPreferredSize(new java.awt.Dimension(525, 147));

        javax.swing.GroupLayout barchartpertumbuhanLayout = new javax.swing.GroupLayout(barchartpertumbuhan);
        barchartpertumbuhan.setLayout(barchartpertumbuhanLayout);
        barchartpertumbuhanLayout.setHorizontalGroup(
            barchartpertumbuhanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 503, Short.MAX_VALUE)
        );
        barchartpertumbuhanLayout.setVerticalGroup(
            barchartpertumbuhanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 176, Short.MAX_VALUE)
        );

        tablependuduk.setBackground(new java.awt.Color(255, 255, 255));
        tablependuduk.setPreferredSize(new java.awt.Dimension(533, 0));

        Tpenduduk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        Stable.setViewportView(Tpenduduk);

        javax.swing.GroupLayout tablependudukLayout = new javax.swing.GroupLayout(tablependuduk);
        tablependuduk.setLayout(tablependudukLayout);
        tablependudukLayout.setHorizontalGroup(
            tablependudukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Stable, javax.swing.GroupLayout.DEFAULT_SIZE, 533, Short.MAX_VALUE)
        );
        tablependudukLayout.setVerticalGroup(
            tablependudukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Stable, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );

        barchartagama.setBackground(new java.awt.Color(255, 255, 255));
        barchartagama.setPreferredSize(new java.awt.Dimension(157, 140));

        javax.swing.GroupLayout barchartagamaLayout = new javax.swing.GroupLayout(barchartagama);
        barchartagama.setLayout(barchartagamaLayout);
        barchartagamaLayout.setHorizontalGroup(
            barchartagamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        barchartagamaLayout.setVerticalGroup(
            barchartagamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 156, Short.MAX_VALUE)
        );

        piechartpendidikan.setBackground(new java.awt.Color(255, 255, 255));
        piechartpendidikan.setPreferredSize(new java.awt.Dimension(157, 140));

        javax.swing.GroupLayout piechartpendidikanLayout = new javax.swing.GroupLayout(piechartpendidikan);
        piechartpendidikan.setLayout(piechartpendidikanLayout);
        piechartpendidikanLayout.setHorizontalGroup(
            piechartpendidikanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        piechartpendidikanLayout.setVerticalGroup(
            piechartpendidikanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 157, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout PdashboardLayout = new javax.swing.GroupLayout(Pdashboard);
        Pdashboard.setLayout(PdashboardLayout);
        PdashboardLayout.setHorizontalGroup(
            PdashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PdashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(PdashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PdashboardLayout.createSequentialGroup()
                        .addComponent(tablependuduk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(PdashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(barchartagama, javax.swing.GroupLayout.DEFAULT_SIZE, 201, Short.MAX_VALUE)
                            .addComponent(piechartpendidikan, javax.swing.GroupLayout.DEFAULT_SIZE, 201, Short.MAX_VALUE)))
                    .addGroup(PdashboardLayout.createSequentialGroup()
                        .addComponent(piechartumur, javax.swing.GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(barchartpertumbuhan, javax.swing.GroupLayout.PREFERRED_SIZE, 503, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(24, 24, 24))
        );
        PdashboardLayout.setVerticalGroup(
            PdashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PdashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(PdashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(barchartpertumbuhan, javax.swing.GroupLayout.DEFAULT_SIZE, 176, Short.MAX_VALUE)
                    .addComponent(piechartumur, javax.swing.GroupLayout.DEFAULT_SIZE, 176, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(PdashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tablependuduk, javax.swing.GroupLayout.DEFAULT_SIZE, 325, Short.MAX_VALUE)
                    .addGroup(PdashboardLayout.createSequentialGroup()
                        .addComponent(barchartagama, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(piechartpendidikan, javax.swing.GroupLayout.DEFAULT_SIZE, 157, Short.MAX_VALUE)))
                .addContainerGap())
        );

        Pinputdata.setBackground(new java.awt.Color(239, 241, 242));

        Pisiinput.setBackground(new java.awt.Color(255, 255, 255));

        Bsimpan.setBackground(new java.awt.Color(0, 153, 51));
        Bsimpan.setFont(new java.awt.Font("Poppins SemiBold", 0, 13)); // NOI18N
        Bsimpan.setForeground(new java.awt.Color(255, 255, 255));
        Bsimpan.setText("Simpan");
        Bsimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BsimpanActionPerformed(evt);
            }
        });

        TXno.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXno.setText("No");

        TXnamalengkap.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnamalengkap.setText("Nama Lengkap");

        TXnik.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnik.setText("Nik");

        TXhubungankeluarga.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXhubungankeluarga.setText("Hubungan Keluarga");

        TXnomorkk.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnomorkk.setText("Nomor KK");

        TXtempatlahir.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXtempatlahir.setText("Tempat Lahir");

        TXalamat.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXalamat.setText("Alamat");

        TXbantuan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXbantuan.setText("Bantuan");

        Tno.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnamalengkap.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnik.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Thubungankeluarga.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Thubungankeluarga.setPreferredSize(new java.awt.Dimension(64, 21));

        Tnomerkk.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Ttempatlahir.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Talamat.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tbantuan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel2.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel2.setText(":");

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel3.setText(":");

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel5.setText(":");

        jLabel6.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel6.setText(":");

        jLabel7.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel7.setText(":");

        jLabel8.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel8.setText(":");

        jLabel9.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel9.setText(":");

        jLabel17.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel17.setText(":");

        Bedit.setBackground(new java.awt.Color(255, 193, 7));
        Bedit.setFont(new java.awt.Font("Poppins SemiBold", 0, 13)); // NOI18N
        Bedit.setForeground(new java.awt.Color(255, 255, 255));
        Bedit.setText("Edit");
        Bedit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BeditActionPerformed(evt);
            }
        });

        Bhapus.setBackground(new java.awt.Color(220, 53, 69));
        Bhapus.setFont(new java.awt.Font("Poppins SemiBold", 0, 13)); // NOI18N
        Bhapus.setForeground(new java.awt.Color(255, 255, 255));
        Bhapus.setText("Hapus");
        Bhapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BhapusActionPerformed(evt);
            }
        });

        Bbatal.setBackground(new java.awt.Color(220, 53, 69));
        Bbatal.setFont(new java.awt.Font("Poppins SemiBold", 0, 13)); // NOI18N
        Bbatal.setForeground(new java.awt.Color(255, 255, 255));
        Bbatal.setText("Batal");
        Bbatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BbatalActionPerformed(evt);
            }
        });

        jLabel4.setBackground(new java.awt.Color(102, 102, 102));
        jLabel4.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 102, 102));
        jLabel4.setText("------------------------------------------------------------------------------------------------------------------");

        TXjumlahdata.setFont(new java.awt.Font("Poppins", 0, 8)); // NOI18N
        TXjumlahdata.setText("Jumlah Data =");

        Tpenduduk1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        Stable1.setViewportView(Tpenduduk1);

        TXnoakta.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnoakta.setText("No Akta Kelahiran");

        Tnoakta.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel20.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel20.setText(":");

        TXtanggallahir.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXtanggallahir.setText("Tanggal Lahir");

        Ttanggallahir.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel22.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel22.setText(":");

        TXstatuskawin.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXstatuskawin.setText("Status Kawin");

        Tstatuskawin.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel24.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel24.setText(":");

        TXgender.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender.setText("Gender");

        Tgender.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Tgender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "LK", "PR" }));

        TXagama.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXagama.setText("Agama");

        Tagama.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel27.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel27.setText(":");

        jLabel28.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel28.setText(":");

        TXrt.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrt.setText("RT");

        Trt.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "001", "002", "003", "004", "005", "006", "007", "008", "009", "010" }));
        Trt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TrtActionPerformed(evt);
            }
        });

        Trw.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "001", "002", "003", "004", "005", "006", "007", "008", "009", "010" }));

        TXrw.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrw.setText("RW");

        jLabel31.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel31.setText(":");

        jLabel32.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel32.setText(":");

        Jumurotomatis.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Jumurotomatis.setText("Set Umur Otomatis");
        Jumurotomatis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JumurotomatisActionPerformed(evt);
            }
        });

        Burutkandata.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Burutkandata.setText("Urutkan data");
        Burutkandata.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BurutkandataActionPerformed(evt);
            }
        });

        jLabel33.setText("Cari");

        btn_cari.setText("Cari");
        btn_cari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_cariActionPerformed(evt);
            }
        });

        TXgender1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender1.setText("Pendidikan");

        Tpendidikan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel25.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel25.setText(":");

        javax.swing.GroupLayout PisiinputLayout = new javax.swing.GroupLayout(Pisiinput);
        Pisiinput.setLayout(PisiinputLayout);
        PisiinputLayout.setHorizontalGroup(
            PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PisiinputLayout.createSequentialGroup()
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PisiinputLayout.createSequentialGroup()
                        .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(PisiinputLayout.createSequentialGroup()
                                .addGap(38, 38, 38)
                                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(PisiinputLayout.createSequentialGroup()
                                        .addComponent(TXno)
                                        .addGap(162, 162, 162)
                                        .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addGroup(PisiinputLayout.createSequentialGroup()
                                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(Tnik, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(PisiinputLayout.createSequentialGroup()
                                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(Thubungankeluarga, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(PisiinputLayout.createSequentialGroup()
                                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(Tnomerkk, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(PisiinputLayout.createSequentialGroup()
                                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(Ttempatlahir, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(PisiinputLayout.createSequentialGroup()
                                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(Talamat, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(PisiinputLayout.createSequentialGroup()
                                                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(Tbantuan, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, PisiinputLayout.createSequentialGroup()
                                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(Tno, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(Tnamalengkap, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                                    .addComponent(TXnamalengkap)
                                    .addComponent(TXnik)
                                    .addComponent(TXhubungankeluarga)
                                    .addComponent(TXnomorkk)
                                    .addComponent(TXtempatlahir)
                                    .addComponent(TXbantuan)
                                    .addComponent(TXalamat))
                                .addGap(61, 61, 61)
                                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(PisiinputLayout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(Jumurotomatis, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Burutkandata))
                                    .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addGroup(PisiinputLayout.createSequentialGroup()
                                            .addComponent(TXgender1)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(Tpendidikan, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, PisiinputLayout.createSequentialGroup()
                                            .addComponent(TXstatuskawin)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(Tstatuskawin, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(PisiinputLayout.createSequentialGroup()
                                            .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(TXagama)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(TXgender)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addComponent(Tgender, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(Tagama, javax.swing.GroupLayout.DEFAULT_SIZE, 75, Short.MAX_VALUE)))
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, PisiinputLayout.createSequentialGroup()
                                            .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(Tcari, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(TXrt)
                                                    .addGap(18, 18, 18)
                                                    .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(TXrw)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(Trw, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PisiinputLayout.createSequentialGroup()
                                                            .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                            .addGap(68, 68, 68))))
                                                .addComponent(btn_cari)))
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, PisiinputLayout.createSequentialGroup()
                                            .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                .addComponent(Trt, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addComponent(TXnoakta)
                                                    .addComponent(TXtanggallahir)))
                                            .addGap(66, 66, 66)
                                            .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(Tnoakta, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(PisiinputLayout.createSequentialGroup()
                                                    .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(Ttanggallahir, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))))))
                            .addGroup(PisiinputLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 687, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(PisiinputLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(TXjumlahdata, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(PisiinputLayout.createSequentialGroup()
                                .addGap(32, 32, 32)
                                .addComponent(Bsimpan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(Bedit)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(Bhapus)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(Bbatal)))
                        .addGap(0, 37, Short.MAX_VALUE))
                    .addComponent(Stable1))
                .addContainerGap())
        );
        PisiinputLayout.setVerticalGroup(
            PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PisiinputLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXno)
                    .addComponent(Tno, javax.swing.GroupLayout.PREFERRED_SIZE, 20, Short.MAX_VALUE)
                    .addComponent(jLabel2)
                    .addComponent(TXnoakta)
                    .addComponent(Tnoakta, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jLabel20))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXnamalengkap)
                    .addComponent(Tnamalengkap)
                    .addComponent(jLabel3)
                    .addComponent(TXtanggallahir)
                    .addComponent(Ttanggallahir)
                    .addComponent(jLabel22))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXnik)
                    .addComponent(Tnik, javax.swing.GroupLayout.PREFERRED_SIZE, 21, Short.MAX_VALUE)
                    .addComponent(jLabel5)
                    .addComponent(TXstatuskawin)
                    .addComponent(Tstatuskawin, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                    .addComponent(jLabel24))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXhubungankeluarga)
                    .addComponent(Thubungankeluarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(TXgender)
                    .addComponent(Tgender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel28))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(Tpendidikan, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE)
                        .addComponent(jLabel25))
                    .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(TXnomorkk)
                        .addComponent(Tnomerkk)
                        .addComponent(jLabel7)
                        .addComponent(TXgender1)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(TXagama)
                        .addComponent(Tagama, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE)
                        .addComponent(jLabel27))
                    .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(TXtempatlahir)
                        .addComponent(Ttempatlahir)
                        .addComponent(jLabel8)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXalamat)
                    .addComponent(Talamat, javax.swing.GroupLayout.PREFERRED_SIZE, 21, Short.MAX_VALUE)
                    .addComponent(jLabel9)
                    .addComponent(TXrt)
                    .addComponent(Trt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Trw, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TXrw)
                    .addComponent(jLabel31)
                    .addComponent(jLabel32))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXbantuan)
                    .addComponent(Tbantuan)
                    .addComponent(jLabel17)
                    .addComponent(jLabel33)
                    .addComponent(Tcari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_cari))
                .addGap(24, 24, 24)
                .addGroup(PisiinputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Bsimpan)
                    .addComponent(Bedit)
                    .addComponent(Bhapus)
                    .addComponent(Bbatal)
                    .addComponent(Jumurotomatis)
                    .addComponent(Burutkandata))
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TXjumlahdata)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Stable1, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout PinputdataLayout = new javax.swing.GroupLayout(Pinputdata);
        Pinputdata.setLayout(PinputdataLayout);
        PinputdataLayout.setHorizontalGroup(
            PinputdataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PinputdataLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Pisiinput, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(34, 34, 34))
        );
        PinputdataLayout.setVerticalGroup(
            PinputdataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PinputdataLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Pisiinput, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        Pcaridata.setBackground(new java.awt.Color(239, 241, 242));

        Pisicari.setBackground(new java.awt.Color(255, 255, 255));

        TXnamalengkap1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnamalengkap1.setText("Nama Lengkap");

        Tnamalengkap1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel11.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel11.setText(":");

        jLabel19.setBackground(new java.awt.Color(102, 102, 102));
        jLabel19.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(102, 102, 102));
        jLabel19.setText("------------------------------------------------------------------------------------------------------------------");

        TXjumlahdata1.setFont(new java.awt.Font("Poppins", 0, 8)); // NOI18N
        TXjumlahdata1.setText("Jumlah Data =");

        Tpenduduk2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        Stable2.setViewportView(Tpenduduk2);

        Tnik1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel10.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel10.setText(":");

        TXnik1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnik1.setText("Nik");

        TXnomorkk1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnomorkk1.setText("Nomor KK");

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel12.setText(":");

        Tnomerkk1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tperkiraanumur1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel13.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel13.setText(":");

        TXperkiraanumur.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXperkiraanumur.setText("Perkiraan Umur");

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel1.setText("~");

        Tperkiraanumur2.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tumur.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel14.setText(":");

        TXumur.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXumur.setText("Umur");

        TXbantuan1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXbantuan1.setText("Bantuan");

        jLabel18.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel18.setText(":");

        Tbantuan1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        TXgender2.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender2.setText("Gender");

        jLabel29.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel29.setText(":");

        Tgender1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Tgender1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "LK", "PR" }));

        TXstatuskawin1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXstatuskawin1.setText("Status Kawin");

        jLabel26.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel26.setText(":");

        Tstatuskawin1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        TXgender3.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender3.setText("Pendidikan");

        jLabel30.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel30.setText(":");

        Tpendidikan1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        TXagama1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXagama1.setText("Agama");

        jLabel34.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel34.setText(":");

        Tagama1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        TXnoakta1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnoakta1.setText("No Akta Kelahiran");

        jLabel21.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel21.setText(":");

        Tnoakta1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        TXrt1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrt1.setText("RT");

        jLabel35.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel35.setText(":");

        Trt1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "001", "002", "003", "004", "005", "006", "007", "008", "009", "010" }));
        Trt1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Trt1ActionPerformed(evt);
            }
        });

        TXrw1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrw1.setText("RW");

        jLabel36.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel36.setText(":");

        Trw1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "001", "002", "003", "004", "005", "006", "007", "008", "009", "010" }));

        Bcari.setBackground(new java.awt.Color(0, 153, 51));
        Bcari.setFont(new java.awt.Font("Poppins SemiBold", 0, 14)); // NOI18N
        Bcari.setForeground(new java.awt.Color(255, 255, 255));
        Bcari.setText("Cari");
        Bcari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BcariActionPerformed(evt);
            }
        });

        Breset.setBackground(new java.awt.Color(220, 53, 69));
        Breset.setFont(new java.awt.Font("Poppins SemiBold", 0, 14)); // NOI18N
        Breset.setForeground(new java.awt.Color(255, 255, 255));
        Breset.setText("Reset");
        Breset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BresetActionPerformed(evt);
            }
        });

        TXalamat1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXalamat1.setText("Alamat");

        jLabel54.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel54.setText(":");

        Talamat1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Bperbesartabel.setBackground(new java.awt.Color(255, 193, 7));
        Bperbesartabel.setFont(new java.awt.Font("Poppins SemiBold", 0, 14)); // NOI18N
        Bperbesartabel.setForeground(new java.awt.Color(255, 255, 255));
        Bperbesartabel.setText("Perbesar");
        Bperbesartabel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BperbesartabelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout PisicariLayout = new javax.swing.GroupLayout(Pisicari);
        Pisicari.setLayout(PisicariLayout);
        PisicariLayout.setHorizontalGroup(
            PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PisicariLayout.createSequentialGroup()
                .addComponent(Stable2)
                .addContainerGap())
            .addGroup(PisicariLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PisicariLayout.createSequentialGroup()
                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(PisicariLayout.createSequentialGroup()
                                .addComponent(TXnik1)
                                .addGap(251, 251, 251))
                            .addGroup(PisicariLayout.createSequentialGroup()
                                .addComponent(TXnamalengkap1)
                                .addGap(69, 69, 69)
                                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Tnik1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Tnamalengkap1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Tperkiraanumur1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Tperkiraanumur2, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Tnomerkk1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Tbantuan1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(PisicariLayout.createSequentialGroup()
                                .addComponent(TXrt1)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(Trt1, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(35, 35, 35)
                                .addComponent(TXrw1)
                                .addGap(18, 18, 18)
                                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(Trw1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel36, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(68, 68, 68))))
                            .addGroup(PisicariLayout.createSequentialGroup()
                                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(PisicariLayout.createSequentialGroup()
                                            .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(TXgender2)
                                                .addComponent(TXumur))
                                            .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(PisicariLayout.createSequentialGroup()
                                                    .addGap(83, 83, 83)
                                                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PisicariLayout.createSequentialGroup()
                                                    .addGap(15, 15, 15)
                                                    .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                        .addGroup(PisicariLayout.createSequentialGroup()
                                            .addComponent(TXstatuskawin1)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(TXgender3)
                                            .addComponent(TXagama1))
                                        .addGap(62, 62, 62)
                                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jLabel30, javax.swing.GroupLayout.DEFAULT_SIZE, 8, Short.MAX_VALUE)
                                            .addComponent(jLabel34, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(Tumur, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
                                    .addComponent(Tgender1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(Tstatuskawin1)
                                    .addComponent(Tpendidikan1)
                                    .addComponent(Tagama1))))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(PisicariLayout.createSequentialGroup()
                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(TXnomorkk1)
                            .addComponent(TXperkiraanumur)
                            .addComponent(TXbantuan1)
                            .addGroup(PisicariLayout.createSequentialGroup()
                                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(TXnoakta1)
                                    .addComponent(TXalamat1))
                                .addGap(54, 54, 54)
                                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel54, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Talamat1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(PisicariLayout.createSequentialGroup()
                                        .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Tnoakta1, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PisicariLayout.createSequentialGroup()
                        .addComponent(Bcari, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(Breset, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(Bperbesartabel, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(137, 137, 137))))
            .addGroup(PisicariLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 687, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TXjumlahdata1, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(46, Short.MAX_VALUE))
        );
        PisicariLayout.setVerticalGroup(
            PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PisicariLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXnamalengkap1)
                    .addComponent(jLabel11)
                    .addComponent(Tnamalengkap1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TXumur)
                    .addComponent(Tumur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14))
                .addGap(18, 18, 18)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXnik1)
                    .addComponent(Tnik1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10)
                    .addComponent(TXgender2)
                    .addComponent(jLabel29)
                    .addComponent(Tgender1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXnomorkk1)
                    .addComponent(Tnomerkk1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(TXstatuskawin1)
                    .addComponent(jLabel26)
                    .addComponent(Tstatuskawin1))
                .addGap(18, 18, 18)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(TXperkiraanumur)
                        .addComponent(jLabel13))
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Tperkiraanumur1)
                    .addComponent(Tperkiraanumur2)
                    .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(Tpendidikan1)
                        .addComponent(jLabel30))
                    .addComponent(TXgender3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PisicariLayout.createSequentialGroup()
                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(TXbantuan1)
                            .addComponent(Tbantuan1)
                            .addComponent(jLabel18))
                        .addGap(18, 18, 18)
                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(TXnoakta1)
                            .addComponent(Tnoakta1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel21)))
                    .addGroup(PisicariLayout.createSequentialGroup()
                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(TXagama1)
                            .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel34)
                                .addComponent(Tagama1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(TXrt1)
                            .addComponent(Trt1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Trw1, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(TXrw1)
                            .addComponent(jLabel36)
                            .addComponent(jLabel35))
                        .addGap(5, 5, 5)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TXalamat1)
                    .addComponent(Talamat1, javax.swing.GroupLayout.PREFERRED_SIZE, 21, Short.MAX_VALUE)
                    .addComponent(jLabel54))
                .addGap(14, 14, 14)
                .addGroup(PisicariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Breset, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Bcari, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Bperbesartabel, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel19)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TXjumlahdata1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Stable2, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout PcaridataLayout = new javax.swing.GroupLayout(Pcaridata);
        Pcaridata.setLayout(PcaridataLayout);
        PcaridataLayout.setHorizontalGroup(
            PcaridataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PcaridataLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Pisicari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(31, 31, 31))
        );
        PcaridataLayout.setVerticalGroup(
            PcaridataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PcaridataLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Pisicari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        Phistory.setBackground(new java.awt.Color(239, 241, 242));

        Pisihistory.setBackground(new java.awt.Color(255, 255, 255));

        Shistory.setBackground(new java.awt.Color(255, 255, 255));
        Shistory.setForeground(new java.awt.Color(255, 255, 255));

        BHtanggal.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        BHtanggal.setText("Tanggal");
        BHtanggal.setFocusable(false);
        BHtanggal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BHtanggalActionPerformed(evt);
            }
        });

        BHbulan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        BHbulan.setText("Bulan");
        BHbulan.setFocusable(false);
        BHbulan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BHbulanActionPerformed(evt);
            }
        });

        BHtahun.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        BHtahun.setText("Tahun");
        BHtahun.setFocusable(false);
        BHtahun.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BHtahunActionPerformed(evt);
            }
        });

        BHsemua.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        BHsemua.setText("Semua");
        BHsemua.setFocusable(false);
        BHsemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BHsemuaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout PisihistoryLayout = new javax.swing.GroupLayout(Pisihistory);
        Pisihistory.setLayout(PisihistoryLayout);
        PisihistoryLayout.setHorizontalGroup(
            PisihistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PisihistoryLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Shistory, javax.swing.GroupLayout.DEFAULT_SIZE, 727, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(PisihistoryLayout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(BHtanggal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(BHbulan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(BHtahun)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(BHsemua)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        PisihistoryLayout.setVerticalGroup(
            PisihistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PisihistoryLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(PisihistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BHtanggal)
                    .addComponent(BHbulan)
                    .addComponent(BHtahun)
                    .addComponent(BHsemua))
                .addGap(29, 29, 29)
                .addComponent(Shistory, javax.swing.GroupLayout.DEFAULT_SIZE, 425, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout PhistoryLayout = new javax.swing.GroupLayout(Phistory);
        Phistory.setLayout(PhistoryLayout);
        PhistoryLayout.setHorizontalGroup(
            PhistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PhistoryLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Pisihistory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(31, 31, 31))
        );
        PhistoryLayout.setVerticalGroup(
            PhistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PhistoryLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Pisihistory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout isiLayout = new javax.swing.GroupLayout(isi);
        isi.setLayout(isiLayout);
        isiLayout.setHorizontalGroup(
            isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Pinputdata, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(Pcaridata, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(Pdashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(Phistory, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        isiLayout.setVerticalGroup(
            isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Pinputdata, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(Pcaridata, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(Pdashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(isiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(Phistory, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        kanan.add(isi, java.awt.BorderLayout.CENTER);

        getContentPane().add(kanan, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void IdashboardMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IdashboardMouseClicked
        resetPanels();
        activePanel = dashboard;
        rePanels();
        Pdashboard.setVisible(true); // tampilkan panel dashboard

    // ubah icon dan border
    Idashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Dashboard2.png")));
    dashboard.setBorder(javax.swing.BorderFactory.createBevelBorder(
            javax.swing.border.BevelBorder.RAISED,
            java.awt.Color.WHITE,
            java.awt.Color.GRAY));
    
    Tpetunjuk.setText("Dashboard");
    }//GEN-LAST:event_IdashboardMouseClicked

    private void IdashboardMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IdashboardMouseEntered
        Idashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Dashboard2.png")));
    }//GEN-LAST:event_IdashboardMouseEntered

    private void IdashboardMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IdashboardMouseExited
          if (activePanel != dashboard) {
        Idashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Dashboard1.png")));
    }
    }//GEN-LAST:event_IdashboardMouseExited

    private void IinputdataMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IinputdataMouseClicked
        resetPanels();
        activePanel = inputdata;
        rePanels();
        Pinputdata.setVisible(true); // tampilkan panel input data

    // ubah icon dan border
    Iinputdata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Inputdata2.png")));
    inputdata.setBorder(javax.swing.BorderFactory.createBevelBorder(
            javax.swing.border.BevelBorder.RAISED,
            java.awt.Color.WHITE,
            java.awt.Color.GRAY));
    
    // ubah teks label Tpetunjuk
    Tpetunjuk.setText("Input Data");
    }//GEN-LAST:event_IinputdataMouseClicked

    private void IinputdataMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IinputdataMouseEntered
        Iinputdata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Inputdata2.png")));
    }//GEN-LAST:event_IinputdataMouseEntered

    private void IinputdataMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IinputdataMouseExited
        if (activePanel != inputdata) {
        Iinputdata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Inputdata1.png")));
        }
    }//GEN-LAST:event_IinputdataMouseExited

    private void IcaridataMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IcaridataMouseClicked
        resetPanels();
        activePanel = caridata;
        rePanels();
        Pcaridata.setVisible(true); // tampilkan panel input data
        
    // ubah icon dan border
    Icaridata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Caridata2.png")));
    caridata.setBorder(javax.swing.BorderFactory.createBevelBorder(
            javax.swing.border.BevelBorder.RAISED,
            java.awt.Color.WHITE,
            java.awt.Color.GRAY));
    
    Tpetunjuk.setText("Cari Data");
    }//GEN-LAST:event_IcaridataMouseClicked

    private void IcaridataMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IcaridataMouseEntered
        Icaridata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Caridata2.png")));
    }//GEN-LAST:event_IcaridataMouseEntered

    private void IcaridataMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IcaridataMouseExited
        if (activePanel != caridata) {
        Icaridata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Caridata1.png")));
        }
    }//GEN-LAST:event_IcaridataMouseExited

    private void bexportMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bexportMouseEntered
        changecolor(pexport, new java.awt.Color(38, 210, 150));
    }//GEN-LAST:event_bexportMouseEntered

    private void bexportMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bexportMouseExited
        if (activePanel != pexport) {
            changecolor(pexport, new java.awt.Color(204, 204, 204));
    }
    }//GEN-LAST:event_bexportMouseExited

    private void bbantuanMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bbantuanMouseEntered
        changecolor(pbantuan, new java.awt.Color(38, 210, 150));
    }//GEN-LAST:event_bbantuanMouseEntered

    private void bbantuanMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bbantuanMouseExited
        if (activePanel != pbantuan) {
            changecolor(pbantuan, new java.awt.Color(204, 204, 204));
    }
    }//GEN-LAST:event_bbantuanMouseExited

    private void bimportMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bimportMouseEntered
        changecolor(pimport, new java.awt.Color(38, 210, 150));
    }//GEN-LAST:event_bimportMouseEntered

    private void bimportMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bimportMouseExited
        if (activePanel != pimport) {
            changecolor(pimport, new java.awt.Color(204, 204, 204));
    }
    }//GEN-LAST:event_bimportMouseExited

    private void TrtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TrtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TrtActionPerformed

    private void JumurotomatisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JumurotomatisActionPerformed
        try {
        Connection conn = Koneksi.koneksiDB();

        // SQL untuk update umur otomatis menggunakan MySQL
        String sql = 
            "UPDATE datarakyat " +
            "SET umur = TIMESTAMPDIFF(YEAR, tanggal_lahir, CURDATE())";

        PreparedStatement pst = conn.prepareStatement(sql);
        pst.executeUpdate();

        JOptionPane.showMessageDialog(null, 
            "Umur berhasil diperbarui untuk semua data.",
            "Sukses", 
            JOptionPane.INFORMATION_MESSAGE);

        // Refresh tampilan
        tampil_data1();
        tampilkanChartUmur(piechartumur);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, 
            "Terjadi kesalahan saat memperbarui umur: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_JumurotomatisActionPerformed

    private void BurutkandataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BurutkandataActionPerformed
        JDialog loading = new JDialog(this, true);
    loading.setUndecorated(true);
    loading.setSize(200, 140);
    loading.setLocationRelativeTo(this);

    JPanel loadPanel = new JPanel(null);
    loadPanel.setBackground(Color.WHITE);

    JLabel lbl = new JLabel("Mengurutkan data...", SwingConstants.CENTER);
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

    // ======================================
    // ====== PROSES URUTKAN (ASYNC) ========
    // ======================================
    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

        boolean sukses = false;
        String pesanError = "";

        @Override
        protected Void doInBackground() throws Exception {

            try {
                Connection conn = Koneksi.koneksiDB();

                // 1. AMBIL DATA TERURUT
                String sql = "SELECT * FROM datarakyat ORDER BY alamat ASC, rt ASC, rw ASC, nama_lengkap ASC";
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery();

                ArrayList<String[]> dataList = new ArrayList<>();

                while (rs.next()) {
                    String[] d = new String[17];
                    d[0] = rs.getString("no");
                    d[1] = rs.getString("nik");
                    d[2] = rs.getString("nomer_kk");
                    d[3] = rs.getString("hubungan_keluarga");
                    d[4] = rs.getString("nama_lengkap");
                    d[5] = rs.getString("alamat");
                    d[6] = rs.getString("rt");
                    d[7] = rs.getString("rw");
                    d[8] = rs.getString("bantuan");
                    d[9] = rs.getString("tempat_lahir");
                    d[10] = rs.getString("tanggal_lahir");
                    d[11] = rs.getString("gender");
                    d[12] = rs.getString("status_kawin");
                    d[13] = rs.getString("pendidikan");
                    d[14] = rs.getString("agama");
                    d[15] = rs.getString("nomer_aktalahir");
                    d[16] = rs.getString("umur");
                    dataList.add(d);
                }

                rs.close();
                pst.close();

                // 2. RENUMBER NO
                for (int i = 0; i < dataList.size(); i++) {
                    dataList.get(i)[0] = String.valueOf(i + 1);
                }

                // 3. HAPUS SEMUA DATA
                String sqlDelete = "DELETE FROM datarakyat";
                PreparedStatement pdel = conn.prepareStatement(sqlDelete);
                pdel.executeUpdate();
                pdel.close();

                // 4. INSERT ULANG BERDASARKAN URUTAN
                String insert = "INSERT INTO datarakyat "
                    + "(no, nik, nomer_kk, hubungan_keluarga, nama_lengkap, alamat, rt, rw, bantuan, tempat_lahir, tanggal_lahir, gender, status_kawin, pendidikan, agama, nomer_aktalahir, umur) "
                    + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

                PreparedStatement pins = conn.prepareStatement(insert);

                for (String[] d : dataList) {
                    for (int i = 0; i < 17; i++) {
                        pins.setString(i + 1, d[i]);
                    }
                    pins.executeUpdate();
                }

                pins.close();
                sukses = true;

            } catch (Exception e) {
                pesanError = e.getMessage();
            }

            return null;
        }

        @Override
        protected void done() {
            loading.dispose();

            if (!sukses) {
                JOptionPane.showMessageDialog(null,
                    "Gagal mengurutkan: " + pesanError,
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // REFRESH UI
            tampil_data1();
            id_autoincrement();

            JOptionPane.showMessageDialog(null,
                "Data berhasil diurutkan!",
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE);
        }
    };

    worker.execute();
    loading.setVisible(true);
    }//GEN-LAST:event_BurutkandataActionPerformed

    private void btn_cariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cariActionPerformed
        try {
        Connection conn = Koneksi.koneksiDB();

        // Ambil teks pencarian
        String searchText = Tcari.getText().trim();

        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Masukkan kata pencarian terlebih dahulu!");
            return;
        }

        // Query pencarian
        String sql = "SELECT * FROM datarakyat WHERE "
                   + "no = ? OR nik = ? OR nomer_kk = ? OR nama_lengkap = ?";

        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, searchText);
        pst.setString(2, searchText);
        pst.setString(3, searchText);
        pst.setString(4, searchText);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {

            // =============================
            // SET TEXT FIELD
            // =============================
            Tno.setText(rs.getString("no"));
            Tnik.setText(rs.getString("nik"));
            Tnomerkk.setText(rs.getString("nomer_kk"));
            Thubungankeluarga.setText(rs.getString("hubungan_keluarga"));
            Tnamalengkap.setText(rs.getString("nama_lengkap"));
            Talamat.setText(rs.getString("alamat"));
            Tbantuan.setText(rs.getString("bantuan"));
            Ttempatlahir.setText(rs.getString("tempat_lahir"));

            // =============================
            // KONVERSI TANGGAL
            // DB = yyyy-MM-dd → FE = dd-MM-yyyy
            // =============================
            String tglDB = rs.getString("tanggal_lahir");

            try {
                java.util.Date parsed = 
                    new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tglDB);

                String tglDisplay = 
                    new java.text.SimpleDateFormat("dd-MM-yyyy").format(parsed);

                Ttanggallahir.setText(tglDisplay);

            } catch (Exception ex) {
                // fallback kalau data aneh
                Ttanggallahir.setText(tglDB);
            }

            // =============================
            // SET COMBO BOX
            // =============================
            Trt.setSelectedItem(rs.getString("rt"));
            Trw.setSelectedItem(rs.getString("rw"));
            Tgender.setSelectedItem(rs.getString("gender"));

            Tstatuskawin.setText(rs.getString("status_kawin"));
            Tpendidikan.setText(rs.getString("pendidikan"));
            Tagama.setText(rs.getString("agama"));
            Tnoakta.setText(rs.getString("nomer_aktalahir"));

            JOptionPane.showMessageDialog(null, 
                "Data ditemukan! Anda dapat mengedit atau menghapus data ini.");

        } else {
            JOptionPane.showMessageDialog(null, "Data tidak ditemukan!");
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, 
            "Terjadi kesalahan saat mencari data: " + e.getMessage());
        e.printStackTrace();
    }

    Tcari.requestFocus();
    }//GEN-LAST:event_btn_cariActionPerformed

    private void BsimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BsimpanActionPerformed
        try {

        // ====================== VALIDASI ======================
        if (Tnamalengkap.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Nama lengkap tidak boleh kosong.",
                "Validasi Gagal",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ====================== AMBIL DATA ======================
        String no = Tno.getText();
        String nik = Tnik.getText();
        String kk = Tnomerkk.getText();
        String hubungan = Thubungankeluarga.getText();
        String nama = Tnamalengkap.getText();
        String alamat = Talamat.getText();
        String rt = Trt.getSelectedItem().toString();
        String rw = Trw.getSelectedItem().toString();
        String bantuan = Tbantuan.getText();
        String tempatLahir = Ttempatlahir.getText();
        String tglInput = Ttanggallahir.getText();
        String gender = Tgender.getSelectedItem().toString();
        String status = Tstatuskawin.getText();
        String pendidikan = Tpendidikan.getText();
        String agama = Tagama.getText();
        String noAkta = Tnoakta.getText();

        // ====================== KONVERSI TANGGAL ======================
        java.sql.Date sqlDate = null;
        java.util.Date parsed = null;

        try {
            parsed = new SimpleDateFormat("dd-MM-yyyy").parse(tglInput);
        } catch (Exception e1) {
            try {
                parsed = new SimpleDateFormat("yyyy-MM-dd").parse(tglInput);
            } catch (Exception e2) {
                JOptionPane.showMessageDialog(this, 
                    "Format tanggal harus dd-MM-yyyy atau yyyy-MM-dd",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        sqlDate = new java.sql.Date(parsed.getTime());

        // FE konsisten
        String tglDisplay = new SimpleDateFormat("dd-MM-yyyy").format(parsed);
        Ttanggallahir.setText(tglDisplay);

        // ====================== HITUNG UMUR ======================
        long umur = (new java.util.Date().getTime() - parsed.getTime())
                    / (1000L * 60 * 60 * 24 * 365);

        // ====================== SIMPAN DB ======================
        Connection conn = Koneksi.koneksiDB();

        String sql = "INSERT INTO datarakyat "
                + "(no, nik, nomer_kk, hubungan_keluarga, nama_lengkap, alamat, rt, rw, bantuan, tempat_lahir, tanggal_lahir, gender, status_kawin, pendidikan, agama, nomer_aktalahir, umur) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        PreparedStatement pst = conn.prepareStatement(sql);

        pst.setString(1, no);
        pst.setString(2, nik);
        pst.setString(3, kk);
        pst.setString(4, hubungan);
        pst.setString(5, nama);
        pst.setString(6, alamat);
        pst.setString(7, rt);
        pst.setString(8, rw);
        pst.setString(9, bantuan);
        pst.setString(10, tempatLahir);
        pst.setDate(11, sqlDate);
        pst.setString(12, gender);
        pst.setString(13, status);
        pst.setString(14, pendidikan);
        pst.setString(15, agama);
        pst.setString(16, noAkta);
        pst.setLong(17, umur);

        pst.executeUpdate();

        // ====================== HISTORY ======================
        catatHistoryDB("Tambah Data", nik, "Menambah data penduduk: " + nama);

        JOptionPane.showMessageDialog(this,
            "Data berhasil disimpan.",
            "Sukses",
            JOptionPane.INFORMATION_MESSAGE);

        // Refresh tabel & no otomatis
        tampil_data1();
        id_autoincrement();
        loadHistory("tanggal");
        tampilGrafikTahunan();
        tampilkanChartUmur(piechartumur);
        tampilkanGrafikAgama();
        tampilkanGrafikPendidikan();

        // ======================================================
        //        RESET SEMUA TEXTFIELD SETELAH SIMPAN
        // ======================================================
        Tnik.setText("");
        Tnomerkk.setText("");
        Thubungankeluarga.setText("");
        Tnamalengkap.setText("");
        Talamat.setText("");
        Tbantuan.setText("");
        Ttempatlahir.setText("");
        Ttanggallahir.setText("");
        Tstatuskawin.setText("");
        Tpendidikan.setText("");
        Tagama.setText("");
        Tnoakta.setText("");

        // dropdown reset
        Trt.setSelectedIndex(0);
        Trw.setSelectedIndex(0);
        Tgender.setSelectedIndex(0);

        // fokus ke field pertama
        Tnik.requestFocus();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Gagal menyimpan: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_BsimpanActionPerformed

    private void BeditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BeditActionPerformed
        // VALIDASI FIELD WAJIB
    if (Tno.getText().trim().isEmpty() ||
        Tnamalengkap.getText().trim().isEmpty() ||
        Ttanggallahir.getText().trim().isEmpty()) {

        JOptionPane.showMessageDialog(null,
            "Field No, Nama dan Tanggal Lahir tidak boleh kosong!",
            "Error",
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    Connection conn = null;
    PreparedStatement pstOld = null;
    ResultSet rsOld = null;
    PreparedStatement pst = null;

    try {
        conn = Koneksi.koneksiDB();

        // ==============================
        // 1) AMBIL DATA LAMA
        // ==============================
        String sqlOld = "SELECT * FROM datarakyat WHERE no=?";
        pstOld = conn.prepareStatement(sqlOld);
        pstOld.setString(1, Tno.getText());
        rsOld = pstOld.executeQuery();

        if (!rsOld.next()) {
            JOptionPane.showMessageDialog(null, "Data tidak ditemukan di database!");
            return;
        }

        String[] dataLama = {
            rsOld.getString("no"),
            rsOld.getString("nik"),
            rsOld.getString("nomer_kk"),
            rsOld.getString("hubungan_keluarga"),
            rsOld.getString("nama_lengkap"),
            rsOld.getString("alamat"),
            rsOld.getString("rt"),
            rsOld.getString("rw"),
            rsOld.getString("bantuan"),
            rsOld.getString("tempat_lahir"),
            rsOld.getString("tanggal_lahir"),
            rsOld.getString("gender"),
            rsOld.getString("status_kawin"),
            rsOld.getString("pendidikan"),
            rsOld.getString("agama"),
            rsOld.getString("nomer_aktalahir"),
            rsOld.getString("umur")
        };

        // ==============================
        // 2) PARSE TANGGAL INPUT USER
        // ==============================
        String inputTanggal = Ttanggallahir.getText().trim();
        java.util.Date parsedDate = null;

        try {
            parsedDate = new SimpleDateFormat("dd-MM-yyyy").parse(inputTanggal);
        } catch (Exception e1) {
            try {
                parsedDate = new SimpleDateFormat("yyyy-MM-dd").parse(inputTanggal);
            } catch (Exception e2) {
                JOptionPane.showMessageDialog(null,
                    "Format tanggal tidak dikenali.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        java.sql.Date sqlDate = new java.sql.Date(parsedDate.getTime());

        // ==============================
        // 3) HITUNG UMUR OTOMATIS
        // ==============================
        java.time.LocalDate birthDate = java.time.Instant.ofEpochMilli(parsedDate.getTime())
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        int umurBaru = java.time.Period.between(birthDate, java.time.LocalDate.now()).getYears();

        // ==============================
        // 4) BENTUK DATA BARU
        // ==============================
        String tglBaruFormatted = new SimpleDateFormat("yyyy-MM-dd").format(parsedDate);

        String[] dataBaru = {
            Tno.getText(),
            Tnik.getText(),
            Tnomerkk.getText(),
            Thubungankeluarga.getText(),
            Tnamalengkap.getText(),
            Talamat.getText(),
            Trt.getSelectedItem().toString(),
            Trw.getSelectedItem().toString(),
            Tbantuan.getText(),
            Ttempatlahir.getText(),
            tglBaruFormatted,
            Tgender.getSelectedItem().toString(),
            Tstatuskawin.getText(),
            Tpendidikan.getText(),
            Tagama.getText(),
            Tnoakta.getText(),
            String.valueOf(umurBaru)
        };

        // ==============================
        // 5) CEK PERUBAHAN (PENTING!!)
        // ==============================
        String perubahanCek = cekPerubahan(dataLama, dataBaru);
        if (perubahanCek.equals("-")) {
            JOptionPane.showMessageDialog(null,
                "Silakan edit data terlebih dahulu sebelum menyimpan!",
                "Tidak Ada Perubahan",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ==============================
        // 6) UPDATE DATABASE
        // ==============================
        String sqlUpdate =
            "UPDATE datarakyat SET nik=?, nomer_kk=?, hubungan_keluarga=?, nama_lengkap=?, " +
            "alamat=?, rt=?, rw=?, bantuan=?, tempat_lahir=?, tanggal_lahir=?, gender=?, " +
            "status_kawin=?, pendidikan=?, agama=?, nomer_aktalahir=?, umur=? WHERE no=?";

        pst = conn.prepareStatement(sqlUpdate);

        pst.setString(1, Tnik.getText());
        pst.setString(2, Tnomerkk.getText());
        pst.setString(3, Thubungankeluarga.getText());
        pst.setString(4, Tnamalengkap.getText());
        pst.setString(5, Talamat.getText());
        pst.setString(6, Trt.getSelectedItem().toString());
        pst.setString(7, Trw.getSelectedItem().toString());
        pst.setString(8, Tbantuan.getText());
        pst.setString(9, Ttempatlahir.getText());
        pst.setDate(10, sqlDate);
        pst.setString(11, Tgender.getSelectedItem().toString());
        pst.setString(12, Tstatuskawin.getText());
        pst.setString(13, Tpendidikan.getText());
        pst.setString(14, Tagama.getText());
        pst.setString(15, Tnoakta.getText());
        pst.setInt(16, umurBaru);
        pst.setString(17, Tno.getText());

        pst.executeUpdate();

        JOptionPane.showMessageDialog(null, "Data berhasil diperbarui.");

        // ==============================
        // 7) CATAT HISTORY
        // ==============================
        catatHistoryDB("Edit Data", Tnik.getText(), perubahanCek);

        // ==============================
        // 8) REFRESH UI
        // ==============================
        tampil_data1();
        id_autoincrement();
        loadHistory("tanggal");
        tampilkanChartUmur(piechartumur);
        tampilkanGrafikAgama();
        tampilkanGrafikPendidikan();

        // ==============================
        // 9) RESET TEXTFIELD
        // ==============================
        Tnik.setText("");
        Tnomerkk.setText("");
        Thubungankeluarga.setText("");
        Tnamalengkap.setText("");
        Talamat.setText("");
        Tbantuan.setText("");
        Ttempatlahir.setText("");
        Ttanggallahir.setText("");
        Tstatuskawin.setText("");
        Tpendidikan.setText("");
        Tagama.setText("");
        Tnoakta.setText("");

        Trt.setSelectedIndex(0);
        Trw.setSelectedIndex(0);
        Tgender.setSelectedIndex(0);

        Tnik.requestFocus();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null,
            "Terjadi kesalahan saat mengedit data: " + e.getMessage());
        e.printStackTrace();
    } finally {
        try { if (rsOld != null) rsOld.close(); } catch (Exception ex) {}
        try { if (pstOld != null) pstOld.close(); } catch (Exception ex) {}
        try { if (pst != null) pst.close(); } catch (Exception ex) {}
        try { if (conn != null) conn.close(); } catch (Exception ex) {}
    }
    }//GEN-LAST:event_BeditActionPerformed

    private void BhapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BhapusActionPerformed
        // VALIDASI FIELD
    if (Tno.getText().trim().isEmpty() || 
        Tnamalengkap.getText().trim().isEmpty() || 
        Ttanggallahir.getText().trim().isEmpty()) {

        JOptionPane.showMessageDialog(null, 
            "Field No, Nama dan Tanggal Lahir tidak boleh kosong!", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    // ================================
    // KONFIRMASI HAPUS
    // ================================
    int konfirmasi = JOptionPane.showConfirmDialog(
        null,
        "Yakin ingin menghapus data ini?",
        "Konfirmasi Hapus",
        JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi != JOptionPane.YES_OPTION) return;


    // ================================
    // LOADING MODERN
    // ================================
    JDialog loading = new JDialog(this, true);
    loading.setUndecorated(true);
    loading.setSize(200, 140);
    loading.setLocationRelativeTo(this);

    JPanel panel = new JPanel(null);
    panel.setBackground(Color.WHITE);

    JLabel lbl = new JLabel("Menghapus...", SwingConstants.CENTER);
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

    panel.add(spinner);
    panel.add(lbl);
    loading.add(panel);

    // ================================
    // PROSES HAPUS (ASYNC)
    // ================================
    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

        String nikLama = "";
        String namaLama = "";
        boolean sukses = false;
        String pesanError = "";

        @Override
        protected Void doInBackground() throws Exception {

            try {
                Connection conn = Koneksi.koneksiDB();

                // Ambil data lama
                String sqlOld = "SELECT * FROM datarakyat WHERE no=?";
                PreparedStatement pstOld = conn.prepareStatement(sqlOld);
                pstOld.setString(1, Tno.getText());
                ResultSet rs = pstOld.executeQuery();

                if (!rs.next()) {
                    pesanError = "Data tidak ditemukan di database!";
                    return null;
                }

                nikLama  = rs.getString("nik");
                namaLama = rs.getString("nama_lengkap");

                // Hapus
                String sqlDelete = "DELETE FROM datarakyat WHERE no=?";
                PreparedStatement pst = conn.prepareStatement(sqlDelete);
                pst.setString(1, Tno.getText());
                pst.executeUpdate();

                // Catat history
                catatHistoryDB(
                    "Hapus Data",
                    nikLama,
                    "Menghapus data penduduk: " + namaLama
                );

                sukses = true;

            } catch (Exception e) {
                pesanError = e.getMessage();
            }

            return null;
        }

        @Override
        protected void done() {

            loading.dispose();

            if (!sukses) {
                JOptionPane.showMessageDialog(null,
                    "Gagal menghapus data: " + pesanError,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(null,
                "Data berhasil dihapus!",
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE);

            // Refresh UI
            tampil_data1();
            loadHistory("tanggal");
            tampilGrafikTahunan();
            tampilkanChartUmur(piechartumur);
            tampilkanGrafikAgama();
            tampilkanGrafikPendidikan();
            BurutkandataActionPerformed(null);
        }
    };

    worker.execute();
    loading.setVisible(true);

    }//GEN-LAST:event_BhapusActionPerformed

    private void BbatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BbatalActionPerformed
        // TODO add your handling code here:
        Tnik.setText("");
        Tnomerkk.setText("");
        Thubungankeluarga.setText("");
        Tnamalengkap.setText("");
        Talamat.setText("");
        Trt.setSelectedItem("001");
        Trw.setSelectedItem("001");
        Tbantuan.setText("");
        Ttempatlahir.setText("");
        Ttanggallahir.setText("");
        Tstatuskawin.setText("");
        Tgender.setSelectedItem("LK");
        Tpendidikan.setText("");
        Tagama.setText("");
        Tnoakta.setText("");
        
        id_autoincrement();
    }//GEN-LAST:event_BbatalActionPerformed

    private void Trt1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Trt1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_Trt1ActionPerformed

    private void BcariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BcariActionPerformed
    updateBackupDataFromTable();   // <-- INI YANG BELUM ADA MAKANYA CENTANG TIDAK TERSIMPAN

    String cariNama = Tnamalengkap1.getText().trim().toLowerCase();
    String cariNIK = Tnik1.getText().trim().toLowerCase();
    String umurDari = Tperkiraanumur1.getText().trim();
    String umurSampai = Tperkiraanumur2.getText().trim();
    String cariAlamat = Talamat1.getText().trim().toLowerCase();
    String cariKK = Tnomerkk1.getText().trim().toLowerCase();
    String cariBantuan = Tbantuan1.getText().trim().toLowerCase();
    String cariAgama = Tagama1.getText().trim().toLowerCase();
    String cariStatus = Tstatuskawin1.getText().trim().toLowerCase();

    String cariGender = (Tgender1.getSelectedItem() == null) ? "" :
            Tgender1.getSelectedItem().toString().toLowerCase();

    String cariRT = (Trt1.getSelectedItem() == null) ? "" :
            Trt1.getSelectedItem().toString().toLowerCase();

    String cariRW = (Trw1.getSelectedItem() == null) ? "" :
            Trw1.getSelectedItem().toString().toLowerCase();


    isLoading = true;
    modelCaridata.setRowCount(0);   // Kosongkan tabel

    // ======================================================
    // 1. Masukkan dulu yang dicentang → selalu di atas
    // ======================================================
    for (Object[] row : backupData) {
        boolean checked = (boolean) row[0];
        if (checked) modelCaridata.addRow(row);
    }

    // ======================================================
    // 2. Filter yang tidak dicentang
    // ======================================================
    for (Object[] row : backupData) {

        boolean checked = (boolean) row[0];
        if (checked) continue;

        String no = row[1].toString().toLowerCase();
        String nik = row[2].toString().toLowerCase();
        String kk = row[3].toString().toLowerCase();
        String hubungan = row[4].toString().toLowerCase();
        String nama = row[5].toString().toLowerCase();
        String alamat = row[6].toString().toLowerCase();
        String rt = row[7].toString().toLowerCase();
        String rw = row[8].toString().toLowerCase();
        String bantuan = row[9].toString().toLowerCase();
        String tempatLahir = row[10].toString().toLowerCase();
        String tglLahir = row[11].toString().toLowerCase();
        String gender = row[12].toString().toLowerCase();
        String status = row[13].toString().toLowerCase();
        String pendidikan = row[14].toString().toLowerCase();
        String agama = row[15].toString().toLowerCase();
        String akta = row[16].toString().toLowerCase();
        String umur = row[17].toString().toLowerCase();

        boolean cocok = true;

        if (!cariNama.isEmpty() && !nama.contains(cariNama)) cocok = false;
        if (!cariNIK.isEmpty() && !nik.contains(cariNIK)) cocok = false;
        if (!cariAlamat.isEmpty() && !alamat.contains(cariAlamat)) cocok = false;
        if (!cariKK.isEmpty() && !kk.contains(cariKK)) cocok = false;
        if (!cariBantuan.isEmpty() && !bantuan.contains(cariBantuan)) cocok = false;
        if (!cariAgama.isEmpty() && !agama.contains(cariAgama)) cocok = false;
        if (!cariStatus.isEmpty() && !status.contains(cariStatus)) cocok = false;

        if (!cariGender.isEmpty() && !gender.equals(cariGender)) cocok = false;
        if (!cariRT.isEmpty() && !rt.equals(cariRT)) cocok = false;
        if (!cariRW.isEmpty() && !rw.equals(cariRW)) cocok = false;

        if (!umurDari.isEmpty()) {
            try { if (Integer.parseInt(umur) < Integer.parseInt(umurDari)) cocok = false; } catch (Exception ignore) {}
        }
        if (!umurSampai.isEmpty()) {
            try { if (Integer.parseInt(umur) > Integer.parseInt(umurSampai)) cocok = false; } catch (Exception ignore) {}
        }

        if (cocok) modelCaridata.addRow(row);
    }

    isLoading = false;
    TXjumlahdata1.setText("Jumlah Data = " + Tpenduduk2.getRowCount());

    }//GEN-LAST:event_BcariActionPerformed

    private void BresetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BresetActionPerformed
       // kosongkan field pencarian
    Tnamalengkap1.setText("");
    Tnik1.setText("");
    Tperkiraanumur1.setText("");
    Tperkiraanumur2.setText("");
    Tumur.setText("");
    Talamat1.setText("");
    Tagama1.setText("");
    Tnomerkk1.setText("");
    Tbantuan1.setText("");
    Tstatuskawin1.setText("");
    Tnoakta1.setText("");
    Tpendidikan1.setText("");

    Tgender1.setSelectedIndex(-1);
    Trt1.setSelectedIndex(-1);
    Trw1.setSelectedIndex(-1);

    // ======================================================
    // RESET TABEL → tapi checkbox tetap tersimpan
    // dan posisi row yang dicentang tetap paling atas
    // ======================================================

    modelCaridata.setRowCount(0);   // kosongkan tabel

    // 1. Masukkan dulu data yang dicentang → paling atas
    for (Object[] row : backupData) {
        boolean checked = (boolean) row[0];
        if (checked) {
            modelCaridata.addRow(row);
        }
    }

    // 2. Masukkan data yang tidak dicentang → di bawah
    for (Object[] row : backupData) {
        boolean checked = (boolean) row[0];
        if (!checked) {
            modelCaridata.addRow(row);
        }
    }
    }//GEN-LAST:event_BresetActionPerformed

    private void bexportMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bexportMouseClicked
        JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Pilih lokasi untuk menyimpan file");
    
    // Menambahkan filter untuk memilih format file
    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel File (.xlsx)", "xlsx"));
    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text File (.txt)", "txt"));
    
    int result = fileChooser.showSaveDialog(this);

    if (result == JFileChooser.APPROVE_OPTION) {
        String filePath = fileChooser.getSelectedFile().getAbsolutePath();
        String selectedExtension = fileChooser.getFileFilter().getDescription().contains("Excel") ? ".xlsx" : ".txt";
        filePath += selectedExtension;

        if (selectedExtension.equals(".txt")) {
            // Ekspor ke file teks
            try (FileWriter fileWriter = new FileWriter(filePath)) {
                TableModel model = Tpenduduk.getModel();  // Ambil data dari JTable

                // Menulis data baris dari JTable ke file teks
                for (int rowIndex = 0; rowIndex < model.getRowCount(); rowIndex++) {
                    for (int colIndex = 0; colIndex < model.getColumnCount(); colIndex++) {
                        Object value = model.getValueAt(rowIndex, colIndex);
                        if (value != null) {
                            fileWriter.write(value.toString() + "|");  // Menggunakan '|' sebagai delimiter
                        } else {
                            fileWriter.write("|");
                        }
                    }
                    fileWriter.write("\n");
                }

                fileWriter.flush();
                JOptionPane.showMessageDialog(null, "Data berhasil diekspor ke file teks!");
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Terjadi kesalahan saat mengekspor data.");
            }
        } else if (selectedExtension.equals(".xlsx")) {
            // Ekspor ke file Excel
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                // Membuat workbook dan sheet baru untuk Excel
                XSSFWorkbook workbook = new XSSFWorkbook();
                XSSFSheet sheet = workbook.createSheet("Data JTable");

                TableModel model = Tpenduduk.getModel();

                // Menulis header kolom ke file Excel
                XSSFRow headerRow = sheet.createRow(0);
                for (int colIndex = 0; colIndex < model.getColumnCount(); colIndex++) {
                    XSSFCell cell = headerRow.createCell(colIndex);
                    cell.setCellValue(model.getColumnName(colIndex));
                }

                // Menulis data baris dari JTable ke file Excel
                for (int rowIndex = 0; rowIndex < model.getRowCount(); rowIndex++) {
                    XSSFRow row = sheet.createRow(rowIndex + 1); // Baris dimulai dari 1 (header di 0)
                    for (int colIndex = 0; colIndex < model.getColumnCount(); colIndex++) {
                        Object value = model.getValueAt(rowIndex, colIndex);
                        XSSFCell cell = row.createCell(colIndex);
                        if (value != null) {
                            cell.setCellValue(value.toString());
                        }
                    }
                }

                workbook.write(fileOut);
                workbook.close();
                JOptionPane.showMessageDialog(null, "Data berhasil diekspor ke file Excel!");
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Terjadi kesalahan saat mengekspor data ke Excel.");
            }
        }
    }
    }//GEN-LAST:event_bexportMouseClicked

    private void bimportMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bimportMouseClicked
        BufferedReader br = null;
    FileWriter fileWriter = null;
    FileInputStream excelFile = null;
    Workbook workbook = null;
    Set<String> existingData = new HashSet<>(); // Menyimpan kombinasi NIK|Nama yang sudah ada

    try {
        // Menggunakan JFileChooser untuk memilih file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Pilih file untuk diimpor");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("Excel Files", "xlsx"));

        int userSelection = fileChooser.showOpenDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            String filePath = selectedFile.getAbsolutePath();

            // Path file data utama
            String dataFilePath = "datarakyat.txt"; // Atur sesuai lokasi file data

            // Membaca file data dan menghapus duplikat berdasarkan NIK|Nama
            File dataFile = new File(dataFilePath);
            Map<String, String> uniqueData = new LinkedHashMap<>(); // Menyimpan data unik dengan NIK|Nama sebagai kunci

            if (dataFile.exists()) {
                br = new BufferedReader(new FileReader(dataFilePath));
                String line;
                while ((line = br.readLine()) != null) {
                    String[] columns = line.split("\\|");
                    if (columns.length > 2) { // Pastikan NIK dan Nama ada
                        String nik = columns[1]; // Kolom ke-2 adalah NIK
                        String nama = columns[2]; // Kolom ke-3 adalah Nama
                        String key = nik + "|" + nama;
                        uniqueData.put(key, line); // Simpan data tanpa duplikat
                    }
                }
                br.close();

                // Tulis ulang file dengan data unik
                fileWriter = new FileWriter(dataFilePath);
                for (String lineData : uniqueData.values()) {
                    fileWriter.write(lineData + "\n");
                }
                fileWriter.close();
            }

            // Memastikan tidak ada duplikat dalam set
            existingData.addAll(uniqueData.keySet());

            // Mengecek ekstensi file yang dipilih
            if (filePath.endsWith(".txt")) {
                // Membaca file teks
                br = new BufferedReader(new FileReader(filePath));
                fileWriter = new FileWriter(dataFilePath, true); // true untuk append

                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split("\\|");
                    if (data.length > 2) {
                        String nik = data[1]; // Kolom ke-2 adalah NIK
                        String nama = data[2]; // Kolom ke-3 adalah Nama
                        String key = nik + "|" + nama;

                        // Periksa duplikat
                        if (!existingData.contains(key)) {
                            existingData.add(key);
                            fileWriter.write(line + "\n");
                        }
                    }
                }
            } else if (filePath.endsWith(".xlsx")) {
                // Membaca file Excel
                excelFile = new FileInputStream(new File(filePath));
                workbook = new XSSFWorkbook(excelFile);
                Sheet sheet = workbook.getSheetAt(0);
                fileWriter = new FileWriter(dataFilePath, true); // true untuk append

                for (Row row : sheet) {
                    StringBuilder lineBuilder = new StringBuilder();
                    String nik = "", nama = "";
                    for (int i = 0; i < row.getLastCellNum(); i++) { // Mulai dari kolom pertama
                        Cell cell = row.getCell(i);
                        String cellValue = cell != null ? cell.toString() : "";

                        if (i == 1) nik = cellValue; // Kolom ke-2 adalah NIK
                        if (i == 2) nama = cellValue; // Kolom ke-3 adalah Nama
                        lineBuilder.append(cellValue).append("|");
                    }
                    String key = nik + "|" + nama;

                    // Periksa duplikasi
                    if (!existingData.contains(key)) {
                        existingData.add(key);
                        fileWriter.write(lineBuilder.toString() + "\n");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "File yang dipilih bukan file teks atau Excel.");
                return;
            }

            fileWriter.flush();
            JOptionPane.showMessageDialog(null, "Data berhasil diimpor ke file datarakyat.txt!");

            // Panggil metode tampil_data1() untuk menampilkan data di tabel
            tampil_data1();
        } else {
            System.out.println("Operasi dibatalkan oleh pengguna.");
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Terjadi kesalahan saat mengimpor data.");
    } finally {
        try {
            if (br != null) br.close();
            if (fileWriter != null) fileWriter.close();
            if (excelFile != null) excelFile.close();
            if (workbook != null) workbook.close();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    }//GEN-LAST:event_bimportMouseClicked

    private void IhistoryMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IhistoryMouseClicked
        resetPanels();
    activePanel = history;
    rePanels();

    Phistory.setVisible(true);

    // =============== FIX DI SINI ===============
    if (!historyLoaded) {
        try {
            loadHistory("semua");
        } catch (Exception e) {
            System.out.println("History gagal load di awal: " + e.getMessage());
        }
        historyLoaded = true;
    }
    // ===========================================

    // ubah icon dan border
    Ihistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/History2.png")));
    history.setBorder(javax.swing.BorderFactory.createBevelBorder(
            javax.swing.border.BevelBorder.RAISED,
            java.awt.Color.WHITE,
            java.awt.Color.GRAY));
    
    Tpetunjuk.setText("History");
    }//GEN-LAST:event_IhistoryMouseClicked

    private void IhistoryMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IhistoryMouseEntered
        Ihistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/History2.png")));
    }//GEN-LAST:event_IhistoryMouseEntered

    private void IhistoryMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IhistoryMouseExited
        if (activePanel != history) {
        Ihistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/history1.png")));
    }
    }//GEN-LAST:event_IhistoryMouseExited

    private void BHtanggalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BHtanggalActionPerformed
        loadHistory("tanggal");
    }//GEN-LAST:event_BHtanggalActionPerformed

    private void BHbulanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BHbulanActionPerformed
        loadHistory("bulan");
    }//GEN-LAST:event_BHbulanActionPerformed

    private void BHtahunActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BHtahunActionPerformed
        loadHistory("tahun");
    }//GEN-LAST:event_BHtahunActionPerformed

    private void BHsemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BHsemuaActionPerformed
        loadHistory("semua");
    }//GEN-LAST:event_BHsemuaActionPerformed

    private void bbantuanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bbantuanMouseClicked

    JDialog popup = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Bantuan", true);
    popup.setSize(350, 260);
    popup.setLocationRelativeTo(null);
    popup.setResizable(false);

    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
    panel.setBackground(Color.WHITE);

    JLabel title = new JLabel("Panduan Penggunaan");
    title.setFont(new Font("SansSerif", Font.BOLD, 16));
    title.setAlignmentX(Component.LEFT_ALIGNMENT);

    panel.add(title);
    panel.add(Box.createVerticalStrut(15));

    panel.add(makeHelpLink("Cara Kerja"
            + " Dashboard", "src/bantuan/dashboard.pdf"));
    panel.add(Box.createVerticalStrut(10));

    panel.add(makeHelpLink("Cara Kerja Input Data", "src/bantuan/inputdata.pdf"));
    panel.add(Box.createVerticalStrut(10));

    panel.add(makeHelpLink("Cara Kerja Cari Data", "src/bantuan/caridata.pdf"));
    panel.add(Box.createVerticalStrut(10));

    panel.add(makeHelpLink("Cara Kerja Fitur Header", "src/bantuan/fiturheader.pdf"));

    popup.add(panel);
    popup.setVisible(true);
    
    
    }//GEN-LAST:event_bbantuanMouseClicked

    private void BperbesartabelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BperbesartabelActionPerformed
          // Popup kecil, tidak lebih besar dari aplikasi utama
    JDialog popup = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Tabel Penduduk", true);
    popup.setSize(700, 420); // <<< ukuran popup kecil
    popup.setResizable(false); // biar tetap rapi
    popup.setLocationRelativeTo(this);
    popup.setLayout(new BorderLayout());

    // Clone model tabel
    TableModel model = Tpenduduk2.getModel();
    JTable tabelBesar = new JTable(model);

    // Apply style yang sama
    styleTable(tabelBesar);

    // Scrollpane custom seperti Stable2
    JScrollPane scroll = new JScrollPane(tabelBesar);
    customizeScrollBar(scroll);
    scroll.setBorder(BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));

    // Tambahkan ke popup
    popup.add(scroll, BorderLayout.CENTER);

    // Show popup
    popup.setVisible(true);
    }//GEN-LAST:event_BperbesartabelActionPerformed

    private void BprofilMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BprofilMouseClicked
        new profil().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_BprofilMouseClicked

    private void BlogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BlogoutMouseClicked
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );

    if (confirm == JOptionPane.YES_OPTION) {

        // ======== HAPUS SESSION / AKUN TERTAUT ========
        Session.userId = 0;
        Session.email = null;
        Session.username = null;
        Session.namaPanggilan = null;
        Session.namaLengkap = null;

        // ======== KEMBALI KE LOGIN ========
        new login().setVisible(true);  // apk3 = halaman login
        this.dispose();               // tutup halaman sekarang

        JOptionPane.showMessageDialog(null, "Anda telah logout.");
    }
    }//GEN-LAST:event_BlogoutMouseClicked

    private void plaporanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_plaporanMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_plaporanMouseClicked

    private void blaporanMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_blaporanMouseExited
        if (activePanel != plaporan) {
            changecolor(plaporan, new java.awt.Color(204, 204, 204));
        }
    }//GEN-LAST:event_blaporanMouseExited

    private void blaporanMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_blaporanMouseEntered
        changecolor(plaporan, new java.awt.Color(38, 210, 150));
    }//GEN-LAST:event_blaporanMouseEntered

    private void blaporanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_blaporanMouseClicked
        JDialog dialog = new JDialog((Frame) null, "Persetujuan Akun Pending", true);
    dialog.setSize(480, 500);
    dialog.setLocationRelativeTo(null);

    JPanel main = new JPanel();
    main.setBackground(new Color(245, 245, 245));
    main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
    main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    try {
        Connection con = Koneksi.koneksiDB();
        PreparedStatement pst = con.prepareStatement(
            "SELECT id, nama_lengkap, email FROM login WHERE status='pending'"
        );
        ResultSet rs = pst.executeQuery();

        boolean empty = true;

        while (rs.next()) {
            empty = false;

            int id = rs.getInt("id");
            String nama = rs.getString("nama_lengkap");
            String email = rs.getString("email");

            JPanel card = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                    super.paintComponent(g);
                }
            };

            card.setOpaque(false);
            card.setPreferredSize(new Dimension(420, 80));
            card.setMaximumSize(new Dimension(420, 80));
            card.setLayout(new GridBagLayout());
            card.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

            GridBagConstraints gc = new GridBagConstraints();
            gc.insets = new Insets(5, 5, 5, 5);
            gc.anchor = GridBagConstraints.WEST;

            JLabel nameLabel = new JLabel(nama);
            nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

            gc.gridx = 0;
            gc.gridy = 0;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            card.add(nameLabel, gc);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnPanel.setOpaque(false);

            JButton approve = new JButton("V");
            approve.setPreferredSize(new Dimension(38, 38));
            approve.setFont(new Font("Arial", Font.BOLD, 16));
            approve.setForeground(Color.WHITE);
            approve.setBackground(new Color(56, 142, 60));
            approve.setFocusPainted(false);
            approve.setBorder(BorderFactory.createEmptyBorder());

            approve.addActionListener(e -> {
                try {
                    Connection c2 = Koneksi.koneksiDB();

                    PreparedStatement up = c2.prepareStatement(
                        "UPDATE login SET status='active' WHERE id=?"
                    );
                    up.setInt(1, id);
                    up.executeUpdate();

                    // KIRIM EMAIL NOTIFIKASI
                    kirimEmailAkunAktif(email, nama);

                    JOptionPane.showMessageDialog(null,
                        "Akun disetujui & email terkirim!");
                    dialog.dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null,
                        "Gagal menyetujui akun:\n" + ex.getMessage());
                }
            });

            JButton reject = new JButton("X");
            reject.setPreferredSize(new Dimension(38, 38));
            reject.setFont(new Font("Arial", Font.BOLD, 16));
            reject.setForeground(Color.WHITE);
            reject.setBackground(new Color(211, 47, 47));
            reject.setFocusPainted(false);
            reject.setBorder(BorderFactory.createEmptyBorder());

            reject.addActionListener(e -> {
                try {
                    Connection c3 = Koneksi.koneksiDB();
                    PreparedStatement p3 = c3.prepareStatement(
                        "DELETE FROM login WHERE id=?"
                    );
                    p3.setInt(1, id);
                    p3.executeUpdate();

                    JOptionPane.showMessageDialog(null,
                        "Akun ditolak & dihapus!");
                    dialog.dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            });

            btnPanel.add(approve);
            btnPanel.add(reject);

            gc.gridx = 1;
            gc.gridy = 0;
            gc.anchor = GridBagConstraints.EAST;
            card.add(btnPanel, gc);

            main.add(card);
            main.add(Box.createVerticalStrut(12));
        }

        if (empty) {
            JLabel kosong = new JLabel("Tidak ada akun pending.");
            kosong.setFont(new Font("SansSerif", Font.PLAIN, 16));
            kosong.setAlignmentX(Component.CENTER_ALIGNMENT);
            main.add(kosong);
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
    }

    dialog.add(new JScrollPane(main));
    dialog.setVisible(true);
    }//GEN-LAST:event_blaporanMouseClicked

    
    public static void main(String args[]) {
        // Aktifkan FlatLaf
    // Aktifkan FlatLaf
    try {
        UIManager.setLookAndFeel(new FlatLightLaf());
    } catch (Exception ex) {
        ex.printStackTrace();
    }

    // Launch GUI
    java.awt.EventQueue.invokeLater(() -> {
        new isi11().setVisible(true);
    });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BHbulan;
    private javax.swing.JButton BHsemua;
    private javax.swing.JButton BHtahun;
    private javax.swing.JButton BHtanggal;
    private javax.swing.JButton Bbatal;
    private javax.swing.JButton Bcari;
    private javax.swing.JButton Bedit;
    private javax.swing.JButton Bhapus;
    private javax.swing.JLabel Blogout;
    private javax.swing.JButton Bperbesartabel;
    private javax.swing.JLabel Bprofil;
    private javax.swing.JButton Breset;
    private javax.swing.JButton Bsimpan;
    private javax.swing.JButton Burutkandata;
    private javax.swing.JLabel Icaridata;
    private javax.swing.JLabel Idashboard;
    private javax.swing.JLabel Ihistory;
    private javax.swing.JLabel Iinputdata;
    private javax.swing.JButton Jumurotomatis;
    private javax.swing.JPanel Pcaridata;
    private javax.swing.JPanel Pdashboard;
    private javax.swing.JPanel Phistory;
    private javax.swing.JPanel Pinputdata;
    private javax.swing.JPanel Pisicari;
    private javax.swing.JPanel Pisihistory;
    private javax.swing.JPanel Pisiinput;
    private javax.swing.JScrollPane Shistory;
    private javax.swing.JScrollPane Stable;
    private javax.swing.JScrollPane Stable1;
    private javax.swing.JScrollPane Stable2;
    private javax.swing.JLabel TXagama;
    private javax.swing.JLabel TXagama1;
    private javax.swing.JLabel TXalamat;
    private javax.swing.JLabel TXalamat1;
    private javax.swing.JLabel TXbantuan;
    private javax.swing.JLabel TXbantuan1;
    private javax.swing.JLabel TXgender;
    private javax.swing.JLabel TXgender1;
    private javax.swing.JLabel TXgender2;
    private javax.swing.JLabel TXgender3;
    private javax.swing.JLabel TXhubungankeluarga;
    private javax.swing.JLabel TXjumlahdata;
    private javax.swing.JLabel TXjumlahdata1;
    private javax.swing.JLabel TXnamalengkap;
    private javax.swing.JLabel TXnamalengkap1;
    private javax.swing.JLabel TXnik;
    private javax.swing.JLabel TXnik1;
    private javax.swing.JLabel TXno;
    private javax.swing.JLabel TXnoakta;
    private javax.swing.JLabel TXnoakta1;
    private javax.swing.JLabel TXnomorkk;
    private javax.swing.JLabel TXnomorkk1;
    private javax.swing.JLabel TXperkiraanumur;
    private javax.swing.JLabel TXrt;
    private javax.swing.JLabel TXrt1;
    private javax.swing.JLabel TXrw;
    private javax.swing.JLabel TXrw1;
    private javax.swing.JLabel TXstatuskawin;
    private javax.swing.JLabel TXstatuskawin1;
    private javax.swing.JLabel TXtanggallahir;
    private javax.swing.JLabel TXtempatlahir;
    private javax.swing.JLabel TXumur;
    private javax.swing.JTextField Tagama;
    private javax.swing.JTextField Tagama1;
    private javax.swing.JTextField Talamat;
    private javax.swing.JTextField Talamat1;
    private javax.swing.JTextField Tbantuan;
    private javax.swing.JTextField Tbantuan1;
    private javax.swing.JTextField Tcari;
    private javax.swing.JComboBox<String> Tgender;
    private javax.swing.JComboBox<String> Tgender1;
    private javax.swing.JTextField Thubungankeluarga;
    private javax.swing.JTextField Tnamalengkap;
    private javax.swing.JTextField Tnamalengkap1;
    private javax.swing.JTextField Tnik;
    private javax.swing.JTextField Tnik1;
    private javax.swing.JTextField Tno;
    private javax.swing.JTextField Tnoakta;
    private javax.swing.JTextField Tnoakta1;
    private javax.swing.JTextField Tnomerkk;
    private javax.swing.JTextField Tnomerkk1;
    private javax.swing.JTextField Tpendidikan;
    private javax.swing.JTextField Tpendidikan1;
    private javax.swing.JTable Tpenduduk;
    private javax.swing.JTable Tpenduduk1;
    private javax.swing.JTable Tpenduduk2;
    private javax.swing.JTextField Tperkiraanumur1;
    private javax.swing.JTextField Tperkiraanumur2;
    private javax.swing.JLabel Tpetunjuk;
    private javax.swing.JComboBox<String> Trt;
    private javax.swing.JComboBox<String> Trt1;
    private javax.swing.JComboBox<String> Trw;
    private javax.swing.JComboBox<String> Trw1;
    private javax.swing.JTextField Tstatuskawin;
    private javax.swing.JTextField Tstatuskawin1;
    private javax.swing.JTextField Ttanggallahir;
    private javax.swing.JTextField Ttempatlahir;
    private javax.swing.JTextField Tumur;
    private javax.swing.JPanel barchartagama;
    private javax.swing.JPanel barchartpertumbuhan;
    private javax.swing.JPanel bbantuan;
    private javax.swing.JPanel bexport;
    private javax.swing.JPanel bimport;
    private javax.swing.JPanel blaporan;
    private javax.swing.JButton btn_cari;
    private javax.swing.JPanel caridata;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel fitur;
    private javax.swing.JPanel header;
    private javax.swing.JPanel history;
    private javax.swing.JPanel inputdata;
    private javax.swing.JPanel isi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jcaridata;
    private javax.swing.JLabel jdashboard;
    private javax.swing.JLabel jhistory;
    private javax.swing.JLabel jinputdata;
    private javax.swing.JLabel jlogosides;
    private javax.swing.JPanel kanan;
    private javax.swing.JPanel kiri;
    private javax.swing.JLabel lbantuan;
    private javax.swing.JLabel lexport;
    private javax.swing.JLabel limport;
    private javax.swing.JLabel llaporan;
    private javax.swing.JPanel logo;
    private javax.swing.JPanel menu;
    private javax.swing.JPanel pbantuan;
    private javax.swing.JPanel pexport;
    private javax.swing.JPanel piechartpendidikan;
    private javax.swing.JPanel piechartumur;
    private javax.swing.JPanel pimport;
    private javax.swing.JPanel plaporan;
    private javax.swing.JPanel tablependuduk;
    // End of variables declaration//GEN-END:variables
}
