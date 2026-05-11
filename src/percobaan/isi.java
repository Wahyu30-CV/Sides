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
import java.util.TreeSet;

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


public class isi extends javax.swing.JFrame {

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
    
    
    public isi() {
        
        initComponents();
        aktifkanZoomField();
        setIconImage(new ImageIcon(
        getClass().getResource("/icon/logo1.png")).getImage());

        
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
                isi.this.setVisible(false);
            }

            else if (screenW == 1680 && screenH == 1050) {
                isi3 b = new isi3();
                b.setVisible(true);
                SwingUtilities.invokeLater(() -> b.setExtendedState(JFrame.MAXIMIZED_BOTH));
                isi.this.setVisible(false);
            }
        }
    });
    
    
        

    }
    
    
    //----------------------------------------------------------------------------------------------------------
        //----------------------------------------------------------------------------------------------------------
    
    //batas kodingan textfield
    
    // Method ini berfungsi untuk mengaktifkan fitur "zoom edit"
// Jika JTextField di-double click, akan muncul popup untuk mengedit teks dengan ukuran besar
private void enableZoomOnDoubleClick(JTextField field) {

    // Menambahkan mouse listener ke setiap JTextField
    field.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {

            // Mengecek apakah klik adalah double click (2x) dan menggunakan tombol kiri mouse
            if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {

                // Membuat dialog popup untuk edit data
                // WindowAncestor(field) → supaya dialog menempel ke JFrame induk
                // "Edit Data" → judul dialog
                // APPLICATION_MODAL → user tidak bisa klik aplikasi sampai dialog ditutup
                JDialog dialog = new JDialog(
                        SwingUtilities.getWindowAncestor(field),
                        "Edit Data",
                        Dialog.ModalityType.APPLICATION_MODAL
                );

                // Mengatur ukuran dialog popup
                dialog.setSize(450, 190);

                // Memposisikan dialog di tengah field yang diklik
                dialog.setLocationRelativeTo(field);

                // Menghilangkan border dan title bar bawaan OS
                dialog.setUndecorated(true);

                // Panel utama dengan layout BorderLayout dan jarak antar komponen 10px
                JPanel panel = new JPanel(new BorderLayout(10, 10));

                // Memberi warna background putih
                panel.setBackground(Color.WHITE);

                // Memberi border rounded + padding agar terlihat modern
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(200, 200, 200), 1, true), // border abu-abu, sudut melengkung
                        BorderFactory.createEmptyBorder(20, 20, 20, 20) // padding dalam
                ));

                // TextField besar untuk mengedit data
                // Isinya diambil dari JTextField yang di-double click
                JTextField bigField = new JTextField(field.getText());

                // Mengatur font besar agar nyaman dibaca
                bigField.setFont(new Font("Poppins", Font.BOLD, 22));

                // Menyeleksi semua teks agar user bisa langsung mengetik
                bigField.selectAll();

                // Tombol OK untuk menyimpan perubahan
                JButton ok = new JButton("OK");

                // Mengatur tampilan tombol
                ok.setFont(new Font("Poppins", Font.BOLD, 14));
                ok.setBackground(new Color(31, 174, 97)); // hijau
                ok.setForeground(Color.WHITE);
                ok.setFocusPainted(false); // menghilangkan garis fokus

                // Event saat tombol OK diklik
                ok.addActionListener(ev -> {

                    // Memindahkan teks dari bigField ke field asli
                    field.setText(bigField.getText());

                    // Menutup dialog popup
                    dialog.dispose();
                });

                // Menempatkan TextField besar di tengah dialog
                panel.add(bigField, BorderLayout.CENTER);

                // Menempatkan tombol OK di bawah
                panel.add(ok, BorderLayout.SOUTH);

                // Menambahkan panel ke dialog
                dialog.add(panel);

                // Menampilkan dialog popup
                dialog.setVisible(true);
            }
        }
    });
}


// Method ini mengaktifkan fitur zoom edit ke semua JTextField yang ada di form
private void aktifkanZoomField() {

    // Data penduduk utama
    enableZoomOnDoubleClick(Tno);
    enableZoomOnDoubleClick(Tnamalengkap);
    enableZoomOnDoubleClick(Tnik);
    enableZoomOnDoubleClick(Thubungankeluarga);
    enableZoomOnDoubleClick(Tnomerkk);
    enableZoomOnDoubleClick(Ttempatlahir);
    enableZoomOnDoubleClick(Talamat);
    enableZoomOnDoubleClick(Tbantuan);
    enableZoomOnDoubleClick(Tnoakta);
    enableZoomOnDoubleClick(Tstatuskawin);
    enableZoomOnDoubleClick(Tpendidikan);
    enableZoomOnDoubleClick(Tagama);

    // Data pasangan / tambahan
    enableZoomOnDoubleClick(Tnamalengkap1);
    enableZoomOnDoubleClick(Tnik1);
    enableZoomOnDoubleClick(Tnomerkk1);
    enableZoomOnDoubleClick(Tbantuan1);
    enableZoomOnDoubleClick(Tnoakta1);
    enableZoomOnDoubleClick(Talamat1);
    enableZoomOnDoubleClick(Tumur);
    enableZoomOnDoubleClick(Tstatuskawin1);
    enableZoomOnDoubleClick(Tpendidikan1);
    enableZoomOnDoubleClick(Tagama1);
}

//batas kodingan textfield


    
//----------------------------------------------------------------------------------------------------------
//----------------------------------------------------------------------------------------------------------
    
    
    //batas kodingan loading
    
    // Method ini berfungsi untuk membuat dialog loading (tampilan "sedang memuat")
private JDialog tampilLoading() {

    // Membuat JDialog sebagai popup loading
    // this  = parent (JFrame utama)
    // true  = modal → user tidak bisa klik apa pun selama loading muncul
    JDialog loading = new JDialog(this, true);

    // Menghilangkan border dan title bar supaya tampil seperti popup modern
    loading.setUndecorated(true);

    // Mengatur ukuran popup loading
    loading.setSize(200, 140);

    // Menempatkan dialog di tengah window utama
    loading.setLocationRelativeTo(this);

    // Panel utama sebagai wadah semua komponen
    JPanel panel = new JPanel(null); // null layout supaya posisi bisa diatur manual dengan setBounds
    panel.setBackground(Color.WHITE); // warna background putih

    // Label teks "Memuat data..."
    JLabel lbl = new JLabel("Memuat data...", SwingConstants.CENTER); 
    lbl.setFont(new Font("Poppins", Font.PLAIN, 15)); // mengatur font dan ukuran
    lbl.setBounds(0, 80, 200, 30); // posisi dan ukuran teks di dalam dialog

    // Panel spinner (lingkaran berputar)
    JPanel spinner = new JPanel() {

        // Variabel sudut putaran animasi
        float angle = 0;

        // Blok inisialisasi → Timer akan berjalan otomatis saat panel dibuat
        {
            // Timer dijalankan tiap 12 ms untuk mengubah sudut
            new Timer(12, e -> {
                angle += 8;  // menambah sudut agar terlihat berputar
                repaint();  // memanggil ulang paintComponent untuk menggambar ulang
            }).start();
        }

        // Method ini dipanggil setiap kali spinner digambar ulang
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Mengubah Graphics biasa menjadi Graphics2D agar bisa gambar dengan kualitas tinggi
            Graphics2D g2 = (Graphics2D) g;

            // Mengaktifkan anti-aliasing supaya garis halus
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Mengatur ketebalan garis spinner
            g2.setStroke(new BasicStroke(4f));

            // Warna hijau spinner
            g2.setColor(new Color(31, 174, 97));

            // Menggambar busur lingkaran (arc) yang berputar
            // angle = posisi awal busur
            // 260   = panjang busur (tidak penuh supaya terlihat seperti loading)
            g2.drawArc(10, 10, 50, 50, (int) angle, 260);
        }
    };

    // Spinner transparan supaya background panel terlihat
    spinner.setOpaque(false);

    // Posisi spinner di tengah dialog
    spinner.setBounds(70, 20, 60, 60);

    // Menambahkan spinner dan teks ke panel utama
    panel.add(spinner);
    panel.add(lbl);

    // Menambahkan panel ke dialog loading
    loading.add(panel);

    // Mengembalikan objek dialog loading agar bisa ditampilkan atau ditutup dari luar
    return loading;
}

    
    //batas kodingan loading
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    //Batas Kodingan Profil
    
    // Method ini berfungsi untuk membuat JLabel menjadi berbentuk lingkaran
// Biasanya dipakai untuk foto profil agar tampil bulat
private void makeLabelCircular(JLabel label) {

    // Membuat background JLabel transparan
    label.setOpaque(false);

    // Menghapus border bawaan JLabel
    label.setBorder(null);

    // Mengganti UI JLabel dengan UI custom agar bisa digambar ulang berbentuk lingkaran
    label.setUI(new javax.swing.plaf.basic.BasicLabelUI() {

        @Override
        public void paint(Graphics g, JComponent c) {

            // Membuat objek Graphics2D agar bisa menggunakan fitur gambar lanjutan
            Graphics2D g2 = (Graphics2D) g.create();

            // Mengaktifkan anti-aliasing supaya pinggiran lingkaran halus
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Mengambil lebar dan tinggi JLabel
            int w = c.getWidth();
            int h = c.getHeight();

            // Membuat bentuk lingkaran sesuai ukuran JLabel
            java.awt.geom.Ellipse2D circle = new java.awt.geom.Ellipse2D.Double(0, 0, w, h);

            // Membatasi area gambar hanya di dalam lingkaran
            g2.setClip(circle);

            // Mengambil icon (foto profil)
            Icon ic = label.getIcon();

            // Jika icon ada, gambar icon ke dalam area lingkaran
            if (ic != null) {
                ic.paintIcon(label, g2, 0, 0);
            }

            // Membersihkan resource Graphics
            g2.dispose();
        }
    });
}

    
    // Method ini berfungsi untuk:
// 1. Memotong gambar menjadi bentuk kotak (square) dari tengah
// 2. Mengubah ukurannya menjadi ukuran tertentu
// Digunakan agar foto profil tidak gepeng dan tetap proporsional
private ImageIcon resizeSmart(ImageIcon icon, int size) {

    // Mengambil gambar asli dari ImageIcon
    Image img = icon.getImage();

    // Mengambil lebar dan tinggi gambar
    int w = img.getWidth(null);
    int h = img.getHeight(null);

    // Mengambil sisi terkecil agar gambar bisa dijadikan kotak sempurna
    int min = Math.min(w, h);

    // Membuat BufferedImage baru berbentuk kotak (square)
    BufferedImage square = new BufferedImage(min, min, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = square.createGraphics();

    // Mengaktifkan interpolasi agar hasil crop lebih halus
    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

    // Memotong gambar dari bagian tengah agar tidak terpotong aneh
    g2.drawImage(
            img,
            0, 0, min, min,                     // ukuran tujuan
            (w - min) / 2, (h - min) / 2,        // titik awal crop
            (w + min) / 2, (h + min) / 2,        // titik akhir crop
            null
    );

    // Membersihkan resource Graphics
    g2.dispose();

    // Mengubah ukuran hasil crop menjadi ukuran final (misalnya 37x37)
    Image scaled = square.getScaledInstance(size, size, Image.SCALE_SMOOTH);

    // Mengembalikan gambar yang sudah rapi sebagai ImageIcon
    return new ImageIcon(scaled);
}

    
    // Method ini berfungsi untuk memuat dan menampilkan foto profil user
// di bagian header aplikasi (SIDES)
private void loadFotoProfilHeader() {

    try {
        // Membuka koneksi ke database
        Connection conn = Koneksi.koneksiDB();

        // Query untuk mengambil path foto berdasarkan id user login
        String sql = "SELECT foto_path FROM login WHERE id = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setInt(1, Session.userId);

        // Menjalankan query
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {

            // Mengambil path foto dari database
            String fotoPath = rs.getString("foto_path");

            ImageIcon icon;

            // Jika path kosong atau null, pakai gambar default dari resources
            if (fotoPath == null || fotoPath.trim().isEmpty()) {
                icon = new ImageIcon(getClass().getResource("/icon2/fotoprofil.png"));
            } else {

                // Jika ada path, ambil foto dari file system
                File file = new File(fotoPath);

                if (file.exists()) {
                    icon = new ImageIcon(file.getAbsolutePath());
                } else {
                    // Jika file tidak ditemukan, pakai gambar default
                    icon = new ImageIcon(getClass().getResource("/icon2/fotoprofil.png"));
                }
            }

            // Ukuran foto profil di header (diameter lingkaran)
            int size = 37;

            // Mengubah ukuran dan memotong gambar agar rapi
            ImageIcon resized = resizeSmart(icon, size);

            // Memasang icon ke label profil
            Bprofil.setIcon(resized);
            Bprofil.setHorizontalAlignment(JLabel.CENTER);
            Bprofil.setVerticalAlignment(JLabel.CENTER);

            // Mengubah label menjadi berbentuk lingkaran
            makeLabelCircular(Bprofil);
        }

        // Menutup resource database
        rs.close();
        pst.close();

    } catch (Exception e) {
        System.out.println("Gagal memuat foto profil header: " + e.getMessage());
        e.printStackTrace();
    }
}

//Batas kode Profil
    
    
    
    
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
    
   //batas kodingan tombol bantuan
    
    // Method ini berfungsi untuk membuat JLabel yang bertindak seperti link (hyperlink)
// Jika diklik, label ini akan membuka file bantuan (misalnya PDF panduan)
private JLabel makeHelpLink(String text, String filePath) {

    // Membuat teks label dengan format HTML agar bisa diberi garis bawah (underline)
    JLabel link = new JLabel("<html><u>" + text + "</u></html>");

    // Memberi warna biru seperti link di browser
    link.setForeground(Color.BLUE);

    // Mengubah kursor menjadi tangan saat diarahkan ke label
    link.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // Mengatur font teks
    link.setFont(new Font("SansSerif", Font.PLAIN, 14));

    // Menambahkan mouse listener agar label bisa diklik
    link.addMouseListener(new java.awt.event.MouseAdapter() {

        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            try {

                // Membuat objek File dari path yang dikirim
                File pdf = new File(filePath);

                // Jika file bantuan benar-benar ada
                if (pdf.exists()) {

                    // Membuka file menggunakan aplikasi default OS (misalnya PDF Viewer)
                    Desktop.getDesktop().open(pdf);

                } else {
                    // Jika file tidak ditemukan, tampilkan pesan error
                    JOptionPane.showMessageDialog(null,
                        "File tidak ditemukan:\n" + pdf.getAbsolutePath());
                }

            } catch (Exception e) {
                // Jika gagal membuka file (misalnya OS tidak mendukung Desktop API)
                JOptionPane.showMessageDialog(null,
                    "Gagal membuka file bantuan:\n" + e.getMessage());
            }
        }
    });

    // Mengembalikan label link agar bisa ditambahkan ke panel
    return link;
}

    
    //batas kodingan tombol bantuan
    

    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
    //Batas untuk panel History
 
    // Method ini berfungsi untuk memuat dan menampilkan history aktivitas user
// Data history bisa difilter berdasarkan hari, bulan, atau tahun
private void loadHistory(String filterType) {

    // Panel utama yang akan menampung semua data history
    JPanel panelContainer = new JPanel();

    // Layout vertikal agar history ditampilkan ke bawah
    panelContainer.setLayout(new BoxLayout(panelContainer, BoxLayout.Y_AXIS));

    // Memasang panelContainer ke dalam JScrollPane Shistory
    Shistory.setViewportView(panelContainer);

    // Map untuk mengelompokkan history berdasarkan tanggal
    // Key   = tanggal (yyyy-MM-dd)
    // Value = daftar aktivitas di tanggal tersebut
    Map<String, List<String[]>> grouped = new LinkedHashMap<>();

    try {
        // Membuka koneksi ke database
        Connection conn = Koneksi.koneksiDB();

        // Query mengambil data history beserta nama user yang melakukan edit
        String sql =
            "SELECT h.jam, h.jenis_edit, h.nik, l.nama_panggilan AS nama_editor, h.data_edit " +
            "FROM history h LEFT JOIN login l ON h.user = l.id " +
            "ORDER BY h.jam DESC";

        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        // Membaca semua data history dari database
        while (rs.next()) {

            // Mengambil timestamp lengkap (tanggal + jam)
            String jamFull = rs.getString("jam");
            if (jamFull == null) continue;

            // Mengambil bagian tanggal (yyyy-MM-dd)
            String tanggal = jamFull.length() >= 10
                    ? jamFull.substring(0, 10)
                    : jamFull;

            // Mengambil bagian jam (HH:mm:ss)
            String waktu = jamFull.length() >= 19
                    ? jamFull.substring(11, 19)
                    : (jamFull.length() > 11 ? jamFull.substring(11) : jamFull);

            // Mengambil data lain dari database
            String aksi   = rs.getString("jenis_edit");      // jenis aksi (tambah, edit, hapus, dll)
            String nik    = rs.getString("nik");             // NIK yang diubah
            String nama   = rs.getString("nama_editor");    // nama user yang melakukan perubahan
            if (nama == null) nama = "Unknown";
            String detail = rs.getString("data_edit");      // detail perubahan

            // ================= FILTER WAKTU =================
            if (filterType.equals("tanggal")) {
                // Tampilkan hanya data hari ini
                if (!tanggal.equals(LocalDate.now().toString())) continue;

            } else if (filterType.equals("bulan")) {
                // Tampilkan hanya data bulan ini
                if (!tanggal.startsWith(LocalDate.now().toString().substring(0, 7))) continue;

            } else if (filterType.equals("tahun")) {
                // Tampilkan hanya data tahun ini
                if (!tanggal.startsWith(LocalDate.now().getYear() + "")) continue;
            }

            // Mengelompokkan history berdasarkan tanggal
            grouped
                .computeIfAbsent(tanggal, k -> new ArrayList<>())
                .add(new String[]{waktu, aksi, nik, nama, detail});
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        e.printStackTrace();
    }

    // Mengurutkan tanggal dari yang paling baru ke paling lama
    List<String> sortedKeys = new ArrayList<>(grouped.keySet());
    Collections.sort(sortedKeys, Collections.reverseOrder());

    // Menampilkan history ke dalam panel
    for (String tgl : sortedKeys) {

        // Panel untuk satu hari
        JPanel panelDay = new JPanel();
        panelDay.setLayout(new BoxLayout(panelDay, BoxLayout.Y_AXIS));
        panelDay.setBackground(new java.awt.Color(250, 250, 250));
        panelDay.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(200, 200, 200), 1, true
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Label judul tanggal
        JLabel lblTanggal = new JLabel("Tanggal: " + tgl);
        lblTanggal.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        lblTanggal.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelDay.add(lblTanggal);
        panelDay.add(Box.createVerticalStrut(8));

        // Menampilkan semua aktivitas pada tanggal tersebut
        for (String[] row : grouped.get(tgl)) {

            String waktu  = row[0];
            String aksi   = row[1];
            String nik    = row[2];
            String nama   = row[3];
            String detail = row[4];

            // Card untuk satu aktivitas
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(new java.awt.Color(255, 255, 255));
            card.setBorder(BorderFactory.createCompoundBorder(
                    new javax.swing.border.LineBorder(
                            new java.awt.Color(200, 200, 200), 1, true
                    ),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Format teks history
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



    
    // Method ini berfungsi untuk menyimpan aktivitas user ke tabel history di database
public void catatHistoryDB(String jenisEdit, String nik, String dataEdit) {

    try {
        // Membuka koneksi database
        Connection conn = Koneksi.koneksiDB();

        // Membuat timestamp lengkap (tanggal + jam)
        String jam = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date());

        // Query insert ke tabel history
        String sql = "INSERT INTO history (nik, user, jam, jenis_edit, data_edit) "
                   + "VALUES (?,?,?,?,?)";

        PreparedStatement pst = conn.prepareStatement(sql);

        // Mengisi parameter query
        pst.setString(1, nik);                // NIK yang diubah
        pst.setInt(2, Session.userId);        // ID user yang login
        pst.setString(3, jam);                // waktu perubahan
        pst.setString(4, jenisEdit);          // jenis aksi (edit, tambah, hapus)
        pst.setString(5, dataEdit);           // detail perubahan

        // Menyimpan ke database
        pst.executeUpdate();
        pst.close();

    } catch (Exception e) {
        System.out.println("Gagal mencatat history DB: " + e.getMessage());
    }
}


    // Method ini berfungsi untuk membandingkan data lama dan data baru
// dan menghasilkan teks yang menjelaskan perubahan apa saja yang terjadi
public String cekPerubahan(String[] lama, String[] baru) {

    // Label kolom data sesuai urutan array
    String[] label = {
        "No","NIK","Nomor KK","Hub Keluarga","Nama","Alamat",
        "RT","RW","Bantuan","Tempat Lahir","Tgl Lahir","Gender",
        "Status Kawin","Pendidikan","Agama","Nomor Akta","Umur"
    };

    String hasil = "";

    // Menghindari error jika panjang array berbeda
    int limit = Math.min(lama.length, Math.min(baru.length, label.length));

    // Membandingkan setiap field
    for (int i = 0; i < limit; i++) {

        // Jika data lama dan baru berbeda
        if (!lama[i].equals(baru[i])) {

            // Catat perubahan: NamaKolom: 'lama' → 'baru'
            hasil += label[i] + ": '" + lama[i] + "' → '" + baru[i] + "', ";
        }
    }

    // Menghapus koma terakhir
    if (hasil.endsWith(", ")) hasil = hasil.substring(0, hasil.length() - 2);

    // Jika tidak ada perubahan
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

    int tkSd = 0;       // menampung jumlah penduduk dengan pendidikan TK–SD
    int smpSma = 0;    // menampung jumlah penduduk dengan pendidikan SMP–SMA
    int kuliah = 0;    // menampung jumlah penduduk dengan pendidikan kuliah
    int lainnya = 0;  // menampung jumlah penduduk dengan pendidikan di luar kategori utama

    String sql = "SELECT pendidikan FROM datarakyat"; // query untuk mengambil data pendidikan dari database

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query SQL
         ResultSet rs = pst.executeQuery()) { // menjalankan query dan mengambil hasilnya

        while (rs.next()) { // membaca data satu per satu dari hasil query

            String p = rs.getString("pendidikan"); // mengambil nilai kolom pendidikan
            if (p == null) p = ""; // jika null, diubah menjadi string kosong agar tidak error
            p = p.trim().toLowerCase(); // menghapus spasi dan menjadikan huruf kecil untuk memudahkan pengecekan

            if (p.contains("tk") || p.contains("paud") ||  // jika pendidikan termasuk TK, PAUD
                p.contains("sd") || p.contains("mi")) {    // atau SD, MI

                tkSd++; // tambahkan ke kategori TK–SD

            } else if (p.contains("smp") || p.contains("mts") || // jika pendidikan termasuk SMP atau MTS
                       p.contains("sma") || p.contains("smk") || // atau SMA, SMK
                       p.contains("ma")) {                      // atau MA

                smpSma++; // tambahkan ke kategori SMP–SMA

            } else if (p.contains("kuliah") || p.contains("d1") || p.contains("d2") || // jika kuliah atau diploma
                       p.contains("d3") || p.contains("d4") ||
                       p.contains("s1") || p.contains("s2") || p.contains("s3") ||     // atau sarjana S1–S3
                       p.contains("sarjana") || p.contains("mahasiswa")) {

                kuliah++; // tambahkan ke kategori kuliah

            } else {
                lainnya++; // jika tidak cocok semua kategori, masuk ke lainnya
            }
        }

    } catch (Exception e) {
        e.printStackTrace(); // menampilkan error jika terjadi masalah saat akses database
    }

    DefaultPieDataset dataset = new DefaultPieDataset(); // membuat dataset untuk grafik pie
    dataset.setValue("TK - SD", tkSd); // memasukkan jumlah kategori TK–SD ke grafik
    dataset.setValue("SMP - SMA", smpSma); // memasukkan jumlah kategori SMP–SMA ke grafik
    dataset.setValue("Kuliah", kuliah); // memasukkan jumlah kategori kuliah ke grafik
    if (lainnya > 0) dataset.setValue("Lainnya", lainnya); // memasukkan kategori lainnya jika nilainya lebih dari 0

    JFreeChart chart = ChartFactory.createPieChart(
            "Pendidikan", // judul grafik
            dataset,     // data yang akan ditampilkan
            true,        // menampilkan legenda
            true,        // mengaktifkan tooltip saat mouse diarahkan
            false        // tidak menggunakan URL link
    );

    PiePlot plot = (PiePlot) chart.getPlot(); // mengambil objek plot dari chart
    plot.setBackgroundPaint(Color.WHITE); // mengatur latar belakang grafik menjadi putih
    plot.setOutlineVisible(false); // menghilangkan garis tepi grafik
    plot.setShadowPaint(null); // menghilangkan bayangan grafik

    plot.setToolTipGenerator( // mengatur teks tooltip yang muncul saat mouse diarahkan ke bagian pie
            new org.jfree.chart.labels.StandardPieToolTipGenerator(
                    "{0} = {1} orang" // format tooltip: nama kategori dan jumlah orang
            )
    );

    plot.setSectionPaint("TK - SD", new Color(255, 51, 51)); // memberi warna merah untuk kategori TK–SD
    plot.setSectionPaint("SMP - SMA", new Color(51, 102, 204)); // memberi warna biru untuk kategori SMP–SMA
    plot.setSectionPaint("Kuliah", new Color(255, 153, 0)); // memberi warna oranye untuk kategori kuliah
    plot.setSectionPaint("Lainnya", new Color(150, 150, 150)); // memberi warna abu-abu untuk kategori lainnya

    plot.setSimpleLabels(true); // mengaktifkan label sederhana di dalam pie

    plot.setLabelGenerator(new org.jfree.chart.labels.PieSectionLabelGenerator() { // membuat generator label kustom

        private final org.jfree.chart.labels.StandardPieSectionLabelGenerator std =
                new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{2}"); // format label persentase

        @Override
        public String generateSectionLabel(PieDataset dataset, Comparable key) {
            Number value = dataset.getValue(key); // mengambil nilai dari setiap bagian pie
            if (value == null || value.doubleValue() == 0) return null; // jika nilainya 0, label tidak ditampilkan
            return std.generateSectionLabel(dataset, key); // jika tidak nol, tampilkan label
        }

        @Override
        public java.text.AttributedString generateAttributedSectionLabel(PieDataset dataset, Comparable key) {
            return null; // tidak menggunakan label bertipe AttributedString
        }
    });

    plot.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12)); // mengatur font label pie
    plot.setLabelBackgroundPaint(null); // menghilangkan background label
    plot.setLabelOutlinePaint(null); // menghilangkan garis tepi label
    plot.setLabelShadowPaint(null); // menghilangkan bayangan label

    chart.setTitle(new org.jfree.chart.title.TextTitle(
            "Pendidikan", // judul chart
            new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14) // font judul
    ));

    ChartPanel chartPanel = new ChartPanel(chart); // membuat panel Swing untuk menampilkan grafik
    chartPanel.setOpaque(false); // membuat panel transparan
    chartPanel.setDisplayToolTips(true); // mengaktifkan tooltip pada panel

    piechartpendidikan.removeAll(); // menghapus isi panel lama
    piechartpendidikan.setLayout(new BorderLayout()); // mengatur layout panel
    piechartpendidikan.add(chartPanel, BorderLayout.CENTER); // memasukkan grafik ke panel
    piechartpendidikan.revalidate(); // menyegarkan layout
    piechartpendidikan.repaint(); // menggambar ulang panel
}




    //grafik agama
    public void tampilkanGrafikAgama() {
    Map<String, Integer> jumlahAgama = new LinkedHashMap<>(); // menyimpan jumlah penduduk per agama

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement("SELECT agama FROM datarakyat"); // query mengambil kolom agama
         ResultSet rs = pst.executeQuery()) { // menjalankan query dan mendapatkan hasil

        while (rs.next()) { // membaca setiap baris data
            String agama = rs.getString("agama"); // mengambil nilai agama
            if (agama == null) agama = ""; // mencegah null
            agama = agama.trim().toLowerCase(); // merapikan dan menyamakan format teks

            if (!agama.isEmpty()) { // hanya memproses jika agama tidak kosong
                jumlahAgama.put(agama, jumlahAgama.getOrDefault(agama, 0) + 1); // menambah jumlah tiap agama
            }
        }

    } catch (Exception e) {
        e.printStackTrace(); // menampilkan error jika gagal mengambil data
    }

    DefaultCategoryDataset dataset = new DefaultCategoryDataset(); // dataset untuk bar chart
    for (Map.Entry<String, Integer> entry : jumlahAgama.entrySet()) { // loop setiap agama dan jumlahnya
        String label = entry.getKey().substring(0, 1).toUpperCase() + entry.getKey().substring(1); // membuat label dengan huruf awal kapital
        dataset.addValue(entry.getValue(), "Penduduk", label); // memasukkan data ke dataset
    }

    JFreeChart chart = ChartFactory.createBarChart(
        "Jumlah Penduduk Berdasarkan Agama", // judul grafik
        "", // label sumbu X dikosongkan
        "", // label sumbu Y dikosongkan
        dataset, // data grafik
        PlotOrientation.HORIZONTAL, // orientasi grafik horizontal
        false, true, false // legenda mati, tooltip aktif, URL mati
    );

    CategoryPlot plot = chart.getCategoryPlot(); // mengambil objek plot dari chart
    plot.setBackgroundPaint(Color.WHITE); // mengatur background grafik menjadi putih
    plot.setOutlineVisible(false); // menghilangkan garis tepi
    plot.setRangeGridlinePaint(new Color(230, 230, 230)); // memberi warna garis grid
    plot.setDomainGridlinesVisible(false); // menyembunyikan garis grid domain

    BarRenderer renderer = (BarRenderer) plot.getRenderer(); // mengambil renderer batang
    Color hijauPastel = new Color(50, 213, 167); // mendefinisikan warna hijau pastel

    renderer.setSeriesPaint(0, hijauPastel); // memberi warna batang grafik
    renderer.setBarPainter(new StandardBarPainter()); // mengatur gaya batang tanpa efek glossy
    renderer.setShadowVisible(false); // menghilangkan bayangan batang
    renderer.setItemMargin(0.15); // jarak antar batang
    renderer.setMaximumBarWidth(0.3); // membatasi lebar maksimal batang
    renderer.setDrawBarOutline(false); // menghilangkan outline batang

    chart.setTitle(new TextTitle(
        "Jumlah Penduduk Berdasarkan Agama", // judul grafik
        new Font("SansSerif", Font.BOLD, 13) // font judul
    ));

    plot.getRangeAxis().setVisible(false); // menyembunyikan sumbu nilai
    plot.getDomainAxis().setAxisLineVisible(false); // menyembunyikan garis sumbu kategori

    ChartPanel chartPanel = new ChartPanel(chart); // panel Swing untuk menampilkan grafik
    chartPanel.setPreferredSize(new Dimension(barchartagama.getWidth(), barchartagama.getHeight())); // menyesuaikan ukuran panel
    chartPanel.setBackground(Color.WHITE); // background panel putih
    chartPanel.setMouseWheelEnabled(false); // menonaktifkan zoom mouse wheel

    barchartagama.removeAll(); // menghapus isi panel lama
    barchartagama.setLayout(new BorderLayout()); // mengatur layout panel
    barchartagama.add(chartPanel, BorderLayout.CENTER); // menambahkan grafik ke panel
    barchartagama.revalidate(); // menyegarkan layout
    barchartagama.repaint(); // menggambar ulang panel
}
    
    //grafik umur
public void tampilkanChartUmur(javax.swing.JPanel piechartumur) {
    try {
        int count0_17 = 0;    // menyimpan jumlah penduduk usia 0–17 tahun
        int count18_25 = 0;  // menyimpan jumlah penduduk usia 18–25 tahun
        int count26_35 = 0;  // menyimpan jumlah penduduk usia 26–35 tahun
        int count36_50 = 0;  // menyimpan jumlah penduduk usia 36–50 tahun
        int count51Plus = 0; // menyimpan jumlah penduduk usia 51 tahun ke atas

        Connection conn = Koneksi.koneksiDB(); // membuka koneksi ke database
        String sql = "SELECT tanggal_lahir FROM datarakyat"; // query untuk mengambil tanggal lahir
        PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
        ResultSet rs = pst.executeQuery(); // menjalankan query dan mengambil hasil

        while (rs.next()) { // membaca setiap baris hasil query
            String tglLahir = rs.getString("tanggal_lahir"); // mengambil tanggal lahir

            if (tglLahir == null || tglLahir.trim().isEmpty()) { // jika tanggal lahir kosong
                continue; // lewati data ini
            }

            int umur = calculateAge(tglLahir); // menghitung umur berdasarkan tanggal lahir

            if (umur <= 17) count0_17++;       // masuk kategori usia 0–17
            else if (umur <= 25) count18_25++; // masuk kategori usia 18–25
            else if (umur <= 35) count26_35++; // masuk kategori usia 26–35
            else if (umur <= 50) count36_50++; // masuk kategori usia 36–50
            else count51Plus++;               // masuk kategori usia 51+
        }

        rs.close();  // menutup ResultSet
        pst.close(); // menutup PreparedStatement

        DefaultPieDataset dataset = new DefaultPieDataset(); // membuat dataset untuk grafik pie
        dataset.setValue("0 - 17", count0_17);     // memasukkan jumlah usia 0–17 ke dataset
        dataset.setValue("18 - 25", count18_25);   // memasukkan jumlah usia 18–25 ke dataset
        dataset.setValue("26 - 35", count26_35);   // memasukkan jumlah usia 26–35 ke dataset
        dataset.setValue("36 - 50", count36_50);   // memasukkan jumlah usia 36–50 ke dataset
        dataset.setValue("51+", count51Plus);     // memasukkan jumlah usia 51+ ke dataset

        JFreeChart chart = ChartFactory.createPieChart(
                "Umur",   // judul grafik
                dataset, // dataset yang dipakai
                true,    // menampilkan legenda
                true,    // mengaktifkan tooltip
                false    // tidak menggunakan URL
        );

        PiePlot plot = (PiePlot) chart.getPlot(); // mengambil objek plot dari chart
        plot.setBackgroundPaint(Color.WHITE); // mengatur background grafik menjadi putih
        plot.setOutlineVisible(false); // menghilangkan garis tepi
        plot.setShadowPaint(null); // menghilangkan bayangan
        plot.setSimpleLabels(true); // menggunakan label sederhana

        plot.setToolTipGenerator(new StandardPieToolTipGenerator(
                "{0} = {1} orang" // format tooltip: nama kategori dan jumlah orang
        ));

        plot.setLabelGenerator(new org.jfree.chart.labels.PieSectionLabelGenerator() { // generator label kustom
            private final org.jfree.chart.labels.StandardPieSectionLabelGenerator standard =
                    new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{2}"); // format label persentase

            @Override
            public String generateSectionLabel(PieDataset dataset, Comparable key) {
                Number value = dataset.getValue(key); // mengambil nilai dari setiap potongan pie
                if (value == null || value.doubleValue() == 0) return null; // jika nilainya 0, label disembunyikan
                return standard.generateSectionLabel(dataset, key); // jika tidak 0, tampilkan label
            }

            @Override
            public AttributedString generateAttributedSectionLabel(PieDataset dataset, Comparable key) {
                return null; // tidak memakai label bertipe AttributedString
            }
        });

        plot.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12)); // mengatur font label
        plot.setLabelBackgroundPaint(null); // menghilangkan background label
        plot.setLabelOutlinePaint(null); // menghilangkan outline label
        plot.setLabelShadowPaint(null); // menghilangkan bayangan label

        plot.setSectionPaint("0 - 17", new Color(255, 99, 132));   // warna untuk usia 0–17
        plot.setSectionPaint("18 - 25", new Color(54, 162, 235)); // warna untuk usia 18–25
        plot.setSectionPaint("26 - 35", new Color(255, 206, 86)); // warna untuk usia 26–35
        plot.setSectionPaint("36 - 50", new Color(75, 192, 192)); // warna untuk usia 36–50
        plot.setSectionPaint("51+", new Color(153, 102, 255));   // warna untuk usia 51+

        chart.setTitle(new org.jfree.chart.title.TextTitle(
                "Umur", // judul chart
                new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14) // font judul
        ));

        ChartPanel chartPanel = new ChartPanel(chart); // panel Swing untuk menampilkan grafik
        chartPanel.setOpaque(false); // membuat panel transparan
        chartPanel.setDisplayToolTips(true); // memastikan tooltip aktif

        piechartumur.removeAll(); // menghapus isi panel lama
        piechartumur.setLayout(new BorderLayout()); // mengatur layout panel
        piechartumur.add(chartPanel, BorderLayout.CENTER); // menambahkan grafik ke panel
        piechartumur.revalidate(); // menyegarkan layout
        piechartumur.repaint(); // menggambar ulang panel

    } catch (Exception e) {
        e.printStackTrace(); // menampilkan error jika terjadi kesalahan
    }
}



    
    //grafik pertumbuhan penduduk pertahun
    private void setupSwitchButtons() {
        JPanel panelSwitch = new JPanel(new FlowLayout(FlowLayout.LEFT)); // panel untuk menampung tombol switch
        panelSwitch.setBackground(new java.awt.Color(255, 255, 255)); // memberi background putih pada panel

        JButton btnTahun = new JButton("Tahunan"); // tombol untuk mode grafik tahunan
        JButton btnBulan = new JButton("Bulanan"); // tombol untuk mode grafik bulanan
        JButton btnHari = new JButton("Harian"); // tombol untuk mode grafik harian

        panelSwitch.add(btnTahun); // menambahkan tombol tahunan ke panel
        panelSwitch.add(btnBulan); // menambahkan tombol bulanan ke panel
        panelSwitch.add(btnHari); // menambahkan tombol harian ke panel

        barchartpertumbuhan.add(panelSwitch, BorderLayout.NORTH); // menempatkan panel tombol di bagian atas grafik

        btnTahun.addActionListener(e -> tampilGrafikTahunan()); // saat diklik, tampilkan grafik tahunan
        btnBulan.addActionListener(e -> tampilGrafikBulanan()); // saat diklik, tampilkan grafik bulanan
        btnHari.addActionListener(e -> tampilGrafikHarian()); // saat diklik, tampilkan grafik harian
    }
    
    static class EventInfo {
    LocalDateTime waktu; // menyimpan waktu kejadian (masuk atau keluar penduduk)
    EventInfo(LocalDateTime w) { waktu = w; } // constructor untuk mengisi waktu kejadian
}

    
    public void tampilGrafikTahunan() {
    Map<String, Integer> masuk = computeMasukTahunan(); // menghitung jumlah penduduk masuk per tahun
    Map<String, Integer> keluar = computeKeluarTahunan(); // menghitung jumlah penduduk keluar per tahun
    tampilkanGrafik2Series("Pertumbuhan Penduduk per Tahun", "Tahun", masuk, keluar); // menampilkan grafik 2 seri (masuk & keluar)
}

public void tampilGrafikBulanan() {
    Map<String, Integer> masuk = computeMasukBulanan(); // menghitung jumlah penduduk masuk per bulan
    Map<String, Integer> keluar = computeKeluarBulanan(); // menghitung jumlah penduduk keluar per bulan
    tampilkanGrafik2Series("Pertumbuhan Penduduk per Bulan", "Bulan", masuk, keluar); // menampilkan grafik 2 seri (masuk & keluar)
}

public void tampilGrafikHarian() {
    Map<String, Integer> masuk = computeMasukHarian(); // menghitung jumlah penduduk masuk per hari
    Map<String, Integer> keluar = computeKeluarHarian(); // menghitung jumlah penduduk keluar per hari
    tampilkanGrafik2Series("Pertumbuhan Penduduk Harian", "Hari", masuk, keluar); // menampilkan grafik 2 seri (masuk & keluar)
}



    private void tampilkanGrafik2Series(String judul, String labelX, 
                                    Map<String, Integer> masuk,
                                    Map<String, Integer> keluar) {

    DefaultCategoryDataset dataset = new DefaultCategoryDataset(); // dataset untuk bar chart 2 seri (masuk & keluar)

    for (String key : masuk.keySet()) { // loop semua kategori (tahun / bulan / hari)
        dataset.addValue(masuk.get(key), "Masuk", key); // menambahkan jumlah penduduk masuk
        dataset.addValue(keluar.getOrDefault(key, 0), "Keluar", key); // menambahkan jumlah penduduk keluar, default 0 jika tidak ada
    }

    JFreeChart chart = ChartFactory.createBarChart(
            judul, labelX, "Jumlah Penduduk", dataset // membuat bar chart dengan judul, label X, dan label Y
    );

    chart.setBackgroundPaint(Color.WHITE); // memberi background putih pada chart
    chart.getPlot().setBackgroundPaint(Color.WHITE); // memberi background putih pada area plot

    Font fontTitle = new Font("Segoe UI", Font.BOLD, 18); // font untuk judul grafik
    Font fontAxis = new Font("Segoe UI", Font.PLAIN, 13); // font untuk sumbu dan legenda

    chart.getTitle().setFont(fontTitle); // menerapkan font ke judul
    chart.getLegend().setItemFont(fontAxis); // menerapkan font ke legenda

    CategoryPlot plot = chart.getCategoryPlot(); // mengambil objek plot dari chart
    plot.setBackgroundPaint(Color.WHITE); // mengatur background plot menjadi putih

    plot.setRangeGridlinePaint(new Color(210, 210, 210)); // memberi warna garis grid Y abu-abu lembut
    plot.setRangeGridlineStroke(new BasicStroke(1f)); // mengatur ketebalan garis grid

    plot.setOutlineVisible(false); // menghilangkan border di area plot

    plot.getDomainAxis().setLabelFont(fontAxis); // font label sumbu X
    plot.getDomainAxis().setTickLabelFont(fontAxis); // font angka/tulisan sumbu X
    plot.getRangeAxis().setLabelFont(fontAxis); // font label sumbu Y
    plot.getRangeAxis().setTickLabelFont(fontAxis); // font angka sumbu Y

    plot.getDomainAxis().setCategoryLabelPositions(
            CategoryLabelPositions.STANDARD // mengatur posisi label kategori agar horizontal
    );

    BarRenderer renderer = (BarRenderer) plot.getRenderer(); // mengambil renderer batang

    renderer.setSeriesPaint(0, new Color(72, 201, 176));  // memberi warna hijau soft untuk seri "Masuk"
    renderer.setSeriesPaint(1, new Color(236, 112, 99));  // memberi warna merah soft untuk seri "Keluar"

    renderer.setBarPainter(new StandardBarPainter()); // membuat batang tampil flat tanpa efek glossy
    renderer.setShadowVisible(false); // menghilangkan bayangan batang

    renderer.setDrawBarOutline(false); // menghilangkan garis tepi batang

    renderer.setMaximumBarWidth(0.15); // mengatur lebar maksimal batang agar rapi

    renderer.setItemMargin(0.1); // mengatur jarak antar batang dalam satu kategori

    try {
        if (chartPanel != null) { // jika sebelumnya sudah ada chart
            panelChartContainer.remove(chartPanel); // hapus chart lama
        }

        chartPanel = new ChartPanel(chart); // membuat panel baru untuk chart
        chartPanel.setBackground(Color.WHITE); // memberi background putih

        panelChartContainer.removeAll(); // membersihkan container chart
        panelChartContainer.add(chartPanel, BorderLayout.CENTER); // menambahkan chart ke panel
        panelChartContainer.revalidate(); // menyegarkan layout
        panelChartContainer.repaint(); // menggambar ulang panel

    } catch (Exception ex) {
        ex.printStackTrace(); // menampilkan error jika terjadi masalah saat menampilkan chart
    }
}

    
    
    
    private Map<String,Integer> computeMasukTahunan() {

    LinkedHashMap<String,Integer> hijau = new LinkedHashMap<>(); // menyimpan total penduduk masuk per tahun
    Map<String, LocalDateTime> lastTambah = new HashMap<>(); // menyimpan waktu terakhir NIK ditambahkan

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC"; // ambil seluruh histori perubahan data

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
         ResultSet rs = pst.executeQuery()) { // mengeksekusi query dan mendapatkan hasil

        while (rs.next()) { // loop setiap baris histori

            Timestamp ts = rs.getTimestamp("jam"); // mengambil waktu kejadian
            if (ts == null) continue; // jika waktu kosong, lewati data ini
            LocalDateTime dt = ts.toLocalDateTime(); // konversi ke LocalDateTime
            String tahun = String.valueOf(dt.getYear()); // ambil tahun dari waktu
            hijau.putIfAbsent(tahun, 0); // memastikan tahun sudah ada di map

            String nik = rs.getString("nik"); // mengambil NIK penduduk
            String jenis = rs.getString("jenis_edit").toLowerCase(); // mengambil jenis aksi (tambah / hapus)

            if (jenis.contains("tambah")) { // jika data penduduk ditambahkan

                hijau.put(tahun, hijau.get(tahun) + 1); // menambah jumlah penduduk masuk pada tahun itu
                lastTambah.put(nik, dt); // mencatat kapan NIK tersebut terakhir ditambahkan
            }

            else if (jenis.contains("hapus")) { // jika data penduduk dihapus

                if (lastTambah.containsKey(nik)) { // jika NIK pernah ditambahkan sebelumnya

                    LocalDateTime masuk = lastTambah.get(nik); // ambil waktu dia masuk
                    String tahunMasuk = String.valueOf(masuk.getYear()); // ambil tahun masuknya
                    hijau.put(tahunMasuk, hijau.get(tahunMasuk) - 1); // kurangi jumlah masuk pada tahun itu

                    lastTambah.remove(nik); // hapus catatan NIK karena sudah keluar
                }
            }
        }

    } catch (Exception e) { 
        e.printStackTrace(); // menampilkan error jika terjadi kesalahan
    }

    return hijau; // mengembalikan data penduduk masuk per tahun
}



private Map<String,Integer> computeKeluarTahunan() {

    LinkedHashMap<String,Integer> merah = new LinkedHashMap<>(); // menyimpan total penduduk keluar per tahun

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC"; // mengambil histori perubahan data

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
         ResultSet rs = pst.executeQuery()) { // mengeksekusi query

        while (rs.next()) { // loop setiap histori

            Timestamp ts = rs.getTimestamp("jam"); // mengambil waktu kejadian
            if (ts == null) continue; // jika null, lewati
            LocalDateTime dt = ts.toLocalDateTime(); // konversi ke LocalDateTime

            String tahun = String.valueOf(dt.getYear()); // ambil tahun kejadian
            merah.putIfAbsent(tahun, 0); // pastikan tahun sudah ada di map

            String jenis = rs.getString("jenis_edit").toLowerCase(); // mengambil jenis perubahan

            if (jenis.contains("hapus")) { // jika penduduk dihapus
                merah.put(tahun, merah.get(tahun) + 1); // tambah jumlah keluar pada tahun itu
            }

            else if (jenis.contains("tambah")) { // jika ada data ditambahkan kembali
                if (merah.get(tahun) > 0) // jika sebelumnya ada data keluar
                    merah.put(tahun, merah.get(tahun) - 1); // kurangi jumlah keluar karena dibatalkan
            }
        }

    } catch (Exception e) { 
        e.printStackTrace(); // menampilkan error jika ada masalah
    }

    return merah; // mengembalikan data penduduk keluar per tahun
}






private Map<String,Integer> computeMasukBulanan() {

    int yNow = LocalDate.now().getYear(); // mengambil tahun sekarang untuk filter data

    LinkedHashMap<String,Integer> hijau = new LinkedHashMap<>(); // menyimpan jumlah penduduk masuk per bulan
    for (String b : BULAN) hijau.put(b, 0); // inisialisasi semua bulan dengan nilai 0

    Map<String, LocalDateTime> lastTambah = new HashMap<>(); // menyimpan waktu terakhir setiap NIK ditambahkan

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC"; // mengambil seluruh histori perubahan data

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
         ResultSet rs = pst.executeQuery()) { // menjalankan query

        while (rs.next()) { // membaca setiap baris histori

            Timestamp ts = rs.getTimestamp("jam"); // mengambil waktu kejadian
            if (ts == null) continue; // jika waktu kosong, lewati
            LocalDateTime dt = ts.toLocalDateTime(); // konversi ke LocalDateTime
            if (dt.getYear() != yNow) continue; // hanya proses data dari tahun sekarang

            String bulan = BULAN[dt.getMonthValue()-1]; // konversi nomor bulan ke nama bulan
            String nik = rs.getString("nik"); // mengambil NIK penduduk
            String jenis = rs.getString("jenis_edit").toLowerCase(); // mengambil jenis aksi (tambah / hapus)

            if (jenis.contains("tambah")) { // jika penduduk ditambahkan

                hijau.put(bulan, hijau.get(bulan) + 1); // menambah jumlah penduduk masuk pada bulan itu
                lastTambah.put(nik, dt); // mencatat kapan NIK tersebut terakhir masuk
            }

            else if (jenis.contains("hapus")) { // jika penduduk dihapus

                if (lastTambah.containsKey(nik)) { // jika NIK pernah ditambahkan sebelumnya

                    LocalDateTime masuk = lastTambah.get(nik); // ambil waktu masuknya
                    String bulanMasuk = BULAN[masuk.getMonthValue()-1]; // ambil bulan masuk
                    hijau.put(bulanMasuk, hijau.get(bulanMasuk) - 1); // kurangi jumlah masuk di bulan itu

                    lastTambah.remove(nik); // hapus catatan NIK karena sudah keluar
                }
            }
        }

    } catch (Exception e) { 
        e.printStackTrace(); // menampilkan error jika terjadi kesalahan
    }

    return hijau; // mengembalikan data penduduk masuk per bulan
}




private Map<String,Integer> computeKeluarBulanan() {

    int yNow = LocalDate.now().getYear(); // mengambil tahun sekarang

    LinkedHashMap<String,Integer> merah = new LinkedHashMap<>(); // menyimpan jumlah penduduk keluar per bulan
    for (String b : BULAN) merah.put(b, 0); // inisialisasi semua bulan dengan nilai 0

    String sql = "SELECT jam, jenis_edit FROM history ORDER BY jam ASC"; // mengambil histori perubahan data

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
         ResultSet rs = pst.executeQuery()) { // menjalankan query

        while (rs.next()) { // membaca setiap histori

            LocalDateTime dt = rs.getTimestamp("jam").toLocalDateTime(); // mengambil waktu kejadian
            if (dt.getYear() != yNow) continue; // hanya memproses data tahun sekarang

            String bulan = BULAN[dt.getMonthValue()-1]; // mengubah nomor bulan menjadi nama bulan
            String jenis = rs.getString("jenis_edit").toLowerCase(); // mengambil jenis perubahan

            if (jenis.contains("hapus")) { // jika penduduk keluar
                merah.put(bulan, merah.get(bulan) + 1); // menambah jumlah keluar bulan tersebut
            }

            else if (jenis.contains("tambah") && merah.get(bulan) > 0) { // jika ada penambahan yang membatalkan keluar
                merah.put(bulan, merah.get(bulan) - 1); // mengurangi jumlah keluar
            }
        }

    } catch (Exception e) { 
        e.printStackTrace(); // menampilkan error jika ada masalah
    }

    return merah; // mengembalikan data penduduk keluar per bulan
}





private Map<String,Integer> computeMasukHarian() {

    LocalDate now = LocalDate.now(); // mengambil tanggal hari ini
    int Y = now.getYear(); // mengambil tahun sekarang
    int M = now.getMonthValue(); // mengambil bulan sekarang

    LinkedHashMap<String,Integer> hijau = new LinkedHashMap<>(); // menyimpan jumlah penduduk masuk per hari
    int max = YearMonth.of(Y,M).lengthOfMonth(); // menghitung jumlah hari dalam bulan ini
    for (int i=1; i<=max; i++) hijau.put(String.valueOf(i), 0); // inisialisasi semua hari dengan nilai 0

    Map<String, LocalDateTime> lastTambah = new HashMap<>(); // menyimpan waktu terakhir NIK ditambahkan

    String sql = "SELECT nik, jam, jenis_edit FROM history ORDER BY jam ASC"; // mengambil seluruh histori perubahan

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
         ResultSet rs = pst.executeQuery()) { // menjalankan query

        while (rs.next()) { // membaca setiap baris histori

            Timestamp ts = rs.getTimestamp("jam"); // mengambil waktu kejadian
            if (ts == null) continue; // jika waktu kosong, lewati

            LocalDateTime dt = ts.toLocalDateTime(); // konversi ke LocalDateTime
            if (dt.getYear()!=Y || dt.getMonthValue()!=M) continue; // hanya proses data bulan ini

            String hari = String.valueOf(dt.getDayOfMonth()); // mengambil nomor hari dalam bulan
            String nik = rs.getString("nik"); // mengambil NIK penduduk
            String jenis = rs.getString("jenis_edit").toLowerCase(); // mengambil jenis perubahan

            if (jenis.contains("tambah")) { // jika penduduk ditambahkan
                hijau.put(hari, hijau.get(hari) + 1); // menambah jumlah masuk pada hari tersebut
                lastTambah.put(nik, dt); // mencatat kapan NIK tersebut masuk
            }

            else if (jenis.contains("hapus")) { // jika penduduk dihapus

                if (lastTambah.containsKey(nik)) { // jika NIK sebelumnya tercatat masuk

                    LocalDateTime masuk = lastTambah.get(nik); // mengambil waktu saat NIK masuk
                    String hariMasuk = String.valueOf(masuk.getDayOfMonth()); // mengambil hari masuk
                    hijau.put(hariMasuk, hijau.get(hariMasuk) - 1); // mengurangi jumlah masuk di hari itu

                    lastTambah.remove(nik); // menghapus catatan karena sudah keluar
                }
            }
        }

    } catch (Exception e) { 
        e.printStackTrace(); // menampilkan error jika terjadi kesalahan
    }

    return hijau; // mengembalikan data penduduk masuk per hari
}




private Map<String,Integer> computeKeluarHarian() {

    LocalDate now = LocalDate.now(); // mengambil tanggal hari ini
    int Y = now.getYear(); // mengambil tahun sekarang
    int M = now.getMonthValue(); // mengambil bulan sekarang

    LinkedHashMap<String,Integer> merah = new LinkedHashMap<>(); // menyimpan jumlah penduduk keluar per hari
    int max = YearMonth.of(Y,M).lengthOfMonth(); // menghitung jumlah hari dalam bulan ini
    for (int i=1; i<=max; i++) merah.put(String.valueOf(i), 0); // inisialisasi semua hari dengan nilai 0

    String sql = "SELECT jam, jenis_edit FROM history ORDER BY jam ASC"; // mengambil histori perubahan

    try (Connection conn = Koneksi.koneksiDB(); // membuka koneksi database
         PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
         ResultSet rs = pst.executeQuery()) { // menjalankan query

        while (rs.next()) { // membaca setiap histori

            LocalDateTime dt = rs.getTimestamp("jam").toLocalDateTime(); // mengambil waktu kejadian
            if (dt.getYear()!=Y || dt.getMonthValue()!=M) continue; // hanya proses data bulan ini

            String hari = String.valueOf(dt.getDayOfMonth()); // mengambil nomor hari dalam bulan
            String jenis = rs.getString("jenis_edit").toLowerCase(); // mengambil jenis perubahan

            if (jenis.contains("hapus")) { // jika penduduk keluar
                merah.put(hari, merah.get(hari) + 1); // menambah jumlah keluar di hari tersebut
            }

            else if (jenis.contains("tambah") && merah.get(hari) > 0) { // jika ada penambahan yang membatalkan keluar
                merah.put(hari, merah.get(hari) - 1); // mengurangi jumlah keluar
            }
        }

    } catch (Exception e) { 
        e.printStackTrace(); // menampilkan error jika terjadi masalah
    }

    return merah; // mengembalikan data penduduk keluar per hari
}








//Batas untuk kodingan grafik
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    //Batas Untuk kodingan pengimputan.
    
    // Metode untuk menghitung umur dari tanggal lahir
    private int calculateAge(String dateOfBirth) { // menerima tanggal lahir dalam bentuk String
        if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) return 0; // jika kosong, umur dianggap 0

        java.util.Date parsedDate = null; // tempat menyimpan tanggal lahir hasil parsing
        java.text.SimpleDateFormat[] possibleFormats = { // daftar format tanggal yang diizinkan
            new java.text.SimpleDateFormat("dd-MM-yyyy"), // format 31-12-2000
            new java.text.SimpleDateFormat("yyyy-MM-dd")  // format 2000-12-31
        };

        // Coba parse dengan 2 format
        for (java.text.SimpleDateFormat format : possibleFormats) { // loop setiap format tanggal
            try {
                format.setLenient(false); // memaksa format valid (tidak boleh 32-13-2020)
                parsedDate = format.parse(dateOfBirth); // mencoba mengubah String ke Date
                break; // jika berhasil, keluar dari loop
            } catch (Exception e) {
                // lanjut format berikutnya jika gagal
            }
        }

        // Kalau tetap gagal parse
        if (parsedDate == null) return 0; // jika semua format gagal, kembalikan umur 0

        java.util.Calendar birth = java.util.Calendar.getInstance(); // objek kalender untuk tanggal lahir
        birth.setTime(parsedDate); // isi kalender dengan tanggal lahir
        java.util.Calendar today = java.util.Calendar.getInstance(); // kalender untuk tanggal hari ini

        int age = today.get(java.util.Calendar.YEAR) - birth.get(java.util.Calendar.YEAR); // hitung selisih tahun
        if (today.get(java.util.Calendar.DAY_OF_YEAR) < birth.get(java.util.Calendar.DAY_OF_YEAR)) { // jika ulang tahun belum lewat tahun ini
            age--; // kurangi umur 1 tahun
        }

        return age; // kembalikan hasil umur
    }

    
    public void id_autoincrement() {
    try {
        Connection conn = Koneksi.koneksiDB(); // membuka koneksi ke database
        String sql = "SELECT MAX(no) AS max_no FROM datarakyat"; // mengambil nilai terbesar kolom no
        PreparedStatement pst = conn.prepareStatement(sql); // menyiapkan query
        ResultSet rs = pst.executeQuery(); // menjalankan query

        int nextId = 1; // nilai default jika tabel masih kosong

        if (rs.next()) { // jika ada data di tabel
            nextId = rs.getInt("max_no") + 1; // nomor berikutnya adalah max + 1
        }

        Tno.setText(String.valueOf(nextId)); // menampilkan nomor ke field Tno
        Tno.setEditable(false); // field tidak bisa diedit manual

        rs.close(); // menutup ResultSet
        pst.close(); // menutup PreparedStatement

    } catch (Exception e) {
        e.printStackTrace(); // menampilkan error jika terjadi masalah
    }
}

    private void setUpTextFieldNavigation() {

    ActionListener moveFocusListener = new ActionListener() { // listener untuk pindah fokus saat Enter ditekan
        @Override
        public void actionPerformed(ActionEvent e) {
            JTextField currentField = (JTextField) e.getSource(); // mengambil field yang sedang aktif

            if (currentField.equals(Tno)) { // jika fokus di Tno
                Tnamalengkap.requestFocus(); // pindah ke nama lengkap
            } else if (currentField.equals(Tnamalengkap)) {
                Tnik.requestFocus(); // pindah ke NIK
            } else if (currentField.equals(Tnik)) {
                Thubungankeluarga.requestFocus(); // pindah ke hubungan keluarga
            } else if (currentField.equals(Thubungankeluarga)) {
                Tnomerkk.requestFocus(); // pindah ke nomor KK
            } else if (currentField.equals(Tnomerkk)) {
                Ttempatlahir.requestFocus(); // pindah ke tempat lahir
            } else if (currentField.equals(Ttempatlahir)) {
                Talamat.requestFocus(); // pindah ke alamat
            } else if (currentField.equals(Talamat)) {
                Tbantuan.requestFocus(); // pindah ke bantuan
            } else if (currentField.equals(Tbantuan)) {
                Tnoakta.requestFocus(); // pindah ke nomor akta
            } else if (currentField.equals(Tnoakta)) {
                Ttanggallahir.requestFocus(); // pindah ke tanggal lahir
                
                int option = JOptionPane.showOptionDialog(null, dateChooser, "Pilih Tanggal", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, null, null); // membuka dialog kalender

                if (option == JOptionPane.OK_OPTION) { // jika user klik OK
                    Date selectedDate = dateChooser.getDate(); // ambil tanggal yang dipilih
                    if (selectedDate != null) { // jika tidak kosong
                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy"); // format tampilan tanggal
                        Ttanggallahir.setText(sdf.format(selectedDate)); // isi field tanggal lahir
                    }
                }
                
            } else if (currentField.equals(Ttanggallahir)) {
                Tstatuskawin.requestFocus(); // pindah ke status kawin
            } else if (currentField.equals(Tstatuskawin)) {
                Tpendidikan.requestFocus(); // pindah ke pendidikan
            } else if (currentField.equals(Tpendidikan)) {
                Tagama.requestFocus(); // pindah ke agama
            } else if (currentField.equals(Tagama)) {
                Tagama.requestFocus(); // tetap di agama (field terakhir)
            }
        }
    };

    Tno.addActionListener(moveFocusListener); // Enter di Tno pindah fokus
    Tnamalengkap.addActionListener(moveFocusListener); // Enter di nama
    Tnik.addActionListener(moveFocusListener); // Enter di NIK
    Thubungankeluarga.addActionListener(moveFocusListener); // Enter di hubungan keluarga
    Tnomerkk.addActionListener(moveFocusListener); // Enter di nomor KK
    Ttempatlahir.addActionListener(moveFocusListener); // Enter di tempat lahir
    Talamat.addActionListener(moveFocusListener); // Enter di alamat
    Tbantuan.addActionListener(moveFocusListener); // Enter di bantuan
    Tnoakta.addActionListener(moveFocusListener); // Enter di nomor akta
    Ttanggallahir.addActionListener(moveFocusListener); // Enter di tanggal lahir
    Tstatuskawin.addActionListener(moveFocusListener); // Enter di status kawin
    Tpendidikan.addActionListener(moveFocusListener); // Enter di pendidikan
    Tagama.addActionListener(moveFocusListener); // Enter di agama
}

    //Batas Untuk kodingan pengimputan.
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    
    //Batas kodingan table
    
    private void updateBackupDataFromTable() {
    DefaultTableModel model = (DefaultTableModel) Tpenduduk2.getModel(); // ambil model tabel
    for (int i = 0; i < model.getRowCount(); i++) { // loop semua baris
        int indexAsli = (int) model.getValueAt(i, model.getColumnCount() - 1); // index asli data
        boolean checked = (boolean) model.getValueAt(i, 0); // status checkbox
        backupData.get(indexAsli)[0] = checked; // simpan ke backupData
    }
}


    private void setupCheckboxTabel() {
        DefaultTableModel model = (DefaultTableModel) Tpenduduk2.getModel(); // ambil model tabel
        Tpenduduk2.getColumnModel().getColumn(0) // kolom checkbox
                  .setCellEditor(Tpenduduk2.getDefaultEditor(Boolean.class)); // bisa diklik
        Tpenduduk2.getColumnModel().getColumn(0) // kolom checkbox
                  .setCellRenderer(Tpenduduk2.getDefaultRenderer(Boolean.class)); // tampil kotak
        model.addTableModelListener(e -> { // listener perubahan
            if (e.getColumn() == 0) { // jika checkbox berubah
                sortUlangBerdasarkanCheckbox(); // urutkan ulang
            }
        });
    }


    
    private void sortUlangBerdasarkanCheckbox() {
        DefaultTableModel model = (DefaultTableModel) Tpenduduk2.getModel(); // ambil model tabel

        java.util.List<Object[]> checked = new java.util.ArrayList<>(); // list baris dicentang
        java.util.List<Object[]> unchecked = new java.util.ArrayList<>(); // list baris tidak dicentang

        for (int i = 0; i < model.getRowCount(); i++) { // loop semua baris

            Object[] row = new Object[model.getColumnCount()]; // array satu baris

            for (int j = 0; j < model.getColumnCount(); j++) { // loop semua kolom
                row[j] = model.getValueAt(i, j); // salin isi sel
            }

            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) { // jika checkbox true
                checked.add(row); // masuk ke checked
            } else {
                unchecked.add(row); // masuk ke unchecked
            }
        }

        model.setRowCount(0); // kosongkan tabel

        for (Object[] r : checked) model.addRow(r); // masukkan yang dicentang
        for (Object[] r : unchecked) model.addRow(r); // lalu yang tidak dicentang
    }



    private void styleTable(JTable table) {

        table.setBackground(java.awt.Color.WHITE); // warna background tabel
        table.setForeground(java.awt.Color.DARK_GRAY); // warna teks tabel
        table.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13)); // font isi tabel
        table.setRowHeight(28); // tinggi baris
        table.setGridColor(new java.awt.Color(230, 230, 230)); // warna grid

        table.setSelectionBackground(new java.awt.Color(230, 245, 255)); // warna saat dipilih
        table.setSelectionForeground(java.awt.Color.BLACK); // teks saat dipilih

        table.setShowGrid(true); // tampilkan grid
        table.setShowHorizontalLines(true); // tampilkan garis horizontal
        table.setShowVerticalLines(false); // sembunyikan garis vertikal

        JTableHeader header = table.getTableHeader(); // ambil header
        header.setBackground(new java.awt.Color(255, 255, 255)); // background header
        header.setForeground(new java.awt.Color(0, 0, 0)); // teks header
        header.setFont(new java.awt.Font("Segoe UI Semibold", java.awt.Font.BOLD, 13)); // font header
        header.setOpaque(true); // aktifkan opaque
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER); // rata tengah header

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer(); // renderer tengah
        centerRenderer.setHorizontalAlignment(JLabel.CENTER); // set ke tengah

        for (int i = 1; i < table.getColumnCount(); i++) { // mulai dari kolom 1
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer); // set rata tengah
        }

        table.setFillsViewportHeight(true); // isi tinggi viewport
        table.setIntercellSpacing(new java.awt.Dimension(1, 1)); // jarak antar sel
        table.setBorder(BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220))); // border tabel
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // matikan auto resize
        autoResizeTableColumns(table); // atur lebar kolom
    }


    
    private void customizeScrollBar(JScrollPane scroll) {

        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() { // set UI scrollbar vertical
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) { // gambar thumb (yang bisa digeser)
                g.setColor(new java.awt.Color(180, 180, 180)); // warna thumb
                g.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, // posisi X dan Y
                                thumbBounds.width - 4, thumbBounds.height - 4, 10, 10); // ukuran dan radius
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) { // gambar background track
                g.setColor(new java.awt.Color(245, 245, 245)); // warna track
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height); // isi track
            }

            @Override
            public Dimension getPreferredSize(JComponent c) { // ukuran scrollbar vertical
                return new Dimension(10, 10); // lebar scrollbar
            }
        });

        scroll.getHorizontalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() { // set UI scrollbar horizontal
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) { // gambar thumb horizontal
                Graphics2D g2 = (Graphics2D) g.create(); // ambil graphics 2D
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // aktifkan anti alias
                g2.setPaint(new java.awt.Color(200, 200, 200)); // warna thumb
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, // posisi X dan Y
                                 thumbBounds.width - 4, thumbBounds.height - 4, 10, 10); // ukuran dan radius
                g2.dispose(); // bersihkan graphics
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) { // gambar track horizontal
                g.setColor(new java.awt.Color(245, 245, 245)); // warna track
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height); // isi track
            }

            @Override
            public Dimension getPreferredSize(JComponent c) { // ukuran scrollbar horizontal
                return new Dimension(10, 10); // tinggi scrollbar
            }
        });
    }



    private void autoResizeTableColumns(JTable table) {

        final TableColumnModel columnModel = table.getColumnModel(); // ambil model kolom
        final int extraPadding = 50; // jarak tambahan tiap kolom

        for (int column = 0; column < table.getColumnCount(); column++) { // loop semua kolom
            int width = 75; // lebar minimum

            for (int row = 0; row < table.getRowCount(); row++) { // loop semua baris
                TableCellRenderer renderer = table.getCellRenderer(row, column); // ambil renderer sel
                Component comp = table.prepareRenderer(renderer, row, column); // siapkan komponen
                width = Math.max(comp.getPreferredSize().width + extraPadding, width); // ambil lebar terbesar
            }

            TableCellRenderer headerRenderer = table.getTableHeader().getDefaultRenderer(); // renderer header
            Component headerComp = headerRenderer.getTableCellRendererComponent( // komponen header
                    table, table.getColumnName(column), false, false, -1, column);
            width = Math.max(width, headerComp.getPreferredSize().width + extraPadding); // bandingkan dengan header

            columnModel.getColumn(column).setPreferredWidth(width); // set lebar kolom
        }
    }

    
   public void tampil_data1() {

    isLoading = true; // tandai bahwa data sedang dimuat

    DefaultTableModel tabel = new DefaultTableModel(); // model utama untuk tabel data

    tabel.addColumn("NO"); // kolom nomor
    tabel.addColumn("NIK"); // kolom NIK
    tabel.addColumn("NOMER KK"); // kolom nomor kartu keluarga
    tabel.addColumn("HUBUNGAN KELUARGA"); // kolom hubungan keluarga
    tabel.addColumn("NAMA LENGKAP"); // kolom nama lengkap
    tabel.addColumn("ALAMAT"); // kolom alamat
    tabel.addColumn("RT"); // kolom RT
    tabel.addColumn("RW"); // kolom RW
    tabel.addColumn("BANTUAN YANG DITERIMA"); // kolom bantuan
    tabel.addColumn("TEMPAT LAHIR"); // kolom tempat lahir
    tabel.addColumn("TANGGAL LAHIR"); // kolom tanggal lahir
    tabel.addColumn("GENDER"); // kolom jenis kelamin
    tabel.addColumn("STATUS KAWIN"); // kolom status pernikahan
    tabel.addColumn("PENDIDIKAN"); // kolom pendidikan
    tabel.addColumn("AGAMA"); // kolom agama
    tabel.addColumn("NOMER AKTA LAHIR"); // kolom nomor akta lahir
    tabel.addColumn("UMUR"); // kolom umur

    try {

        Connection conn = Koneksi.koneksiDB(); // ambil koneksi database
        String sql = "SELECT * FROM datarakyat ORDER BY no ASC"; // query ambil semua data
        PreparedStatement ps = conn.prepareStatement(sql); // siapkan statement
        ResultSet rs = ps.executeQuery(); // jalankan query

        while (rs.next()) { // loop setiap baris hasil query
            tabel.addRow(new Object[]{ // masukkan satu baris ke tabel
                    rs.getString("no"), // ambil nomor
                    rs.getString("nik"), // ambil NIK
                    rs.getString("nomer_kk"), // ambil nomor KK
                    rs.getString("hubungan_keluarga"), // ambil hubungan keluarga
                    rs.getString("nama_lengkap"), // ambil nama lengkap
                    rs.getString("alamat"), // ambil alamat
                    rs.getString("rt"), // ambil RT
                    rs.getString("rw"), // ambil RW
                    rs.getString("bantuan"), // ambil bantuan
                    rs.getString("tempat_lahir"), // ambil tempat lahir
                    rs.getString("tanggal_lahir"), // ambil tanggal lahir
                    rs.getString("gender"), // ambil gender
                    rs.getString("status_kawin"), // ambil status kawin
                    rs.getString("pendidikan"), // ambil pendidikan
                    rs.getString("agama"), // ambil agama
                    rs.getString("nomer_aktalahir"), // ambil nomor akta lahir
                    rs.getString("umur") // ambil umur
            });
        }

        rs.close(); // tutup result set
        ps.close(); // tutup prepared statement

        Tpenduduk.setModel(tabel); // set model ke tabel utama
        Tpenduduk1.setModel(tabel); // set model ke tabel kedua

        modelCaridata = new DefaultTableModel() { // model khusus untuk tabel dengan checkbox
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class; // kolom pertama adalah checkbox
                return String.class; // kolom lain bertipe string
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0; // hanya kolom checkbox yang bisa diubah
            }
        };

        modelCaridata.addColumn("✔"); // kolom checkbox

        for (int i = 0; i < tabel.getColumnCount(); i++) { // loop semua kolom tabel utama
            modelCaridata.addColumn(tabel.getColumnName(i)); // salin nama kolom ke model checkbox
        }

        modelCaridata.addColumn("INDEX_ASLI"); // kolom untuk menyimpan index asli

        for (int r = 0; r < tabel.getRowCount(); r++) { // loop semua baris data
            Object[] row = new Object[tabel.getColumnCount() + 2]; // buat array baris baru

            row[0] = false; // default checkbox tidak dicentang
            for (int c = 0; c < tabel.getColumnCount(); c++) { // salin isi kolom
                row[c + 1] = tabel.getValueAt(r, c); // geser satu kolom karena ada checkbox
            }
            row[row.length - 1] = r; // simpan index asli

            modelCaridata.addRow(row); // masukkan ke model checkbox
        }

        backupData.clear(); // kosongkan backup data lama
        for (int r = 0; r < modelCaridata.getRowCount(); r++) { // loop semua baris checkbox
            Object[] row = new Object[modelCaridata.getColumnCount()]; // buat array backup
            for (int c = 0; c < modelCaridata.getColumnCount(); c++) { // salin semua kolom
                row[c] = modelCaridata.getValueAt(r, c); // isi array
            }
            backupData.add(row); // simpan ke backupData
        }

        Tpenduduk2.setModel(modelCaridata); // set model checkbox ke tabel

        int hidden = modelCaridata.getColumnCount() - 1; // ambil index kolom INDEX_ASLI
        Tpenduduk2.getColumnModel().getColumn(hidden).setMinWidth(0); // sembunyikan kolom
        Tpenduduk2.getColumnModel().getColumn(hidden).setMaxWidth(0); // sembunyikan kolom
        Tpenduduk2.getColumnModel().getColumn(hidden).setWidth(0); // sembunyikan kolom

        modelCaridata.addTableModelListener(e -> { // listener saat data diubah
            if (isLoading) return; // jika masih loading, abaikan
            if (e.getColumn() != 0) return; // hanya respon perubahan checkbox

            int row = e.getFirstRow(); // ambil baris yang berubah
            boolean checked = (boolean) modelCaridata.getValueAt(row, 0); // ambil status checkbox

            Object[] selectedRow = new Object[modelCaridata.getColumnCount()]; // siapkan array baris
            for (int i = 0; i < selectedRow.length; i++) { // salin semua kolom
                selectedRow[i] = modelCaridata.getValueAt(row, i); // ambil nilai
            }

            int originalIndex = (int) selectedRow[selectedRow.length - 1]; // ambil index asli

            modelCaridata.removeRow(row); // hapus baris dari posisi sekarang

            if (checked) { // jika dicentang
                modelCaridata.insertRow(0, selectedRow); // pindahkan ke paling atas
            } else { // jika dilepas
                if (originalIndex > modelCaridata.getRowCount()) { // jika index melebihi batas
                    originalIndex = modelCaridata.getRowCount(); // sesuaikan
                }
                modelCaridata.insertRow(originalIndex, selectedRow); // kembalikan ke posisi semula
            }

            backupData.get(originalIndex)[0] = checked; // update status checkbox di backupData
        });

        styleTable(Tpenduduk); // style tabel utama
        styleTable(Tpenduduk1); // style tabel kedua
        styleTable(Tpenduduk2); // style tabel checkbox

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error tampil data: " + e.getMessage()); // tampilkan error
    }

    TXjumlahdata.setText("Jumlah Data = " + Tpenduduk1.getRowCount()); // tampilkan jumlah data tabel utama
    TXjumlahdata1.setText("Jumlah Data = " + Tpenduduk2.getRowCount()); // tampilkan jumlah data tabel checkbox

    isLoading = false; // tandai loading selesai
}






    //Batas kodingan table
    
    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    
    public void changecolor(javax.swing.JPanel hover, java.awt.Color rand) {
        hover.setBackground(rand); // mengubah warna background panel sesuai warna yang diberikan
    }

        private void resetPanels() {
        dashboard.setBorder(null); // menghapus border panel dashboard
        inputdata.setBorder(null); // menghapus border panel input data
        caridata.setBorder(null); // menghapus border panel cari data
        history.setBorder(null); // menghapus border panel history

        Idashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Dashboard1.png"))); // set icon dashboard ke versi normal
        Iinputdata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Inputdata1.png"))); // set icon input data ke versi normal
        Icaridata.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Caridata1.png"))); // set icon cari data ke versi normal
        Ihistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/History1.png"))); // set icon history ke versi normal
    }

        private void rePanels() {
        Pdashboard.setVisible(false); // sembunyikan panel dashboard
        Pinputdata.setVisible(false); // sembunyikan panel input data
        Pcaridata.setVisible(false); // sembunyikan panel cari data
        Phistory.setVisible(false); // sembunyikan panel history
    }

    
    
    //----------------------------------------------------------------------------------------------------------
    //----------------------------------------------------------------------------------------------------------
    
    
    //Batas Membuat radius atau sudut tumpul
    class RoundedPanel extends javax.swing.JPanel { // class panel custom dengan sudut tumpul
    private int cornerRadius = 9; // menyimpan nilai radius sudut panel
    private int borderThickness = 1; // menyimpan ketebalan garis border
    private java.awt.Color borderColor = new java.awt.Color(204, 204, 204); // menyimpan warna border

    public RoundedPanel() { // konstruktor default
        super(); // memanggil konstruktor JPanel
        setOpaque(false); // membuat panel transparan agar sudut rounded terlihat
    }

    public RoundedPanel(int radius) { // konstruktor dengan parameter radius
        this.cornerRadius = radius; // mengatur radius sudut sesuai input
        setOpaque(false); // membuat panel transparan
    }

     public void setBorderColor(java.awt.Color color) { // method untuk mengatur warna border
        this.borderColor = color; // menyimpan warna border baru
        repaint(); // memaksa panel digambar ulang
    }

    public void setBorderThickness(int thickness) { // method untuk mengatur ketebalan border
        this.borderThickness = thickness; // menyimpan ketebalan baru
        repaint(); // memaksa panel digambar ulang
    }

    @Override
    protected void paintComponent(Graphics g) { // method untuk menggambar ulang panel
        super.paintComponent(g); // memanggil paintComponent bawaan JPanel
        Graphics2D graphics = (Graphics2D) g; // cast Graphics ke Graphics2D
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // menghaluskan garis dan sudut
        
        int width = getWidth(); // mengambil lebar panel saat ini
        int height = getHeight(); // mengambil tinggi panel saat ini

        graphics.setColor(getBackground()); // menggunakan warna background panel
        graphics.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius); // menggambar background dengan sudut tumpul

        if (borderThickness > 0) { // jika border diaktifkan
            graphics.setStroke(new BasicStroke(borderThickness));  // mengatur ketebalan garis border
            graphics.setColor(borderColor); // mengatur warna border
            graphics.drawRoundRect( // menggambar garis tepi rounded rectangle
                borderThickness / 2, // posisi X agar border rata
                borderThickness / 2, // posisi Y agar border rata
                width - borderThickness, // lebar area border
                height - borderThickness, // tinggi area border
                cornerRadius, // radius sudut horizontal
                cornerRadius // radius sudut vertikal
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
        jcaridata1 = new javax.swing.JLabel();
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
        TXno = new javax.swing.JLabel();
        TXnamalengkap = new javax.swing.JLabel();
        TXnik = new javax.swing.JLabel();
        TXhubungankeluarga = new javax.swing.JLabel();
        TXnomorkk = new javax.swing.JLabel();
        TXtempatlahir = new javax.swing.JLabel();
        TXalamat = new javax.swing.JLabel();
        TXbantuan = new javax.swing.JLabel();
        TXnoakta = new javax.swing.JLabel();
        TXtanggallahir = new javax.swing.JLabel();
        TXstatuskawin = new javax.swing.JLabel();
        TXgender = new javax.swing.JLabel();
        TXagama = new javax.swing.JLabel();
        TXrt = new javax.swing.JLabel();
        TXrw = new javax.swing.JLabel();
        Tno = new javax.swing.JTextField();
        Tnamalengkap = new javax.swing.JTextField();
        Tnik = new javax.swing.JTextField();
        Thubungankeluarga = new javax.swing.JTextField();
        Tnomerkk = new javax.swing.JTextField();
        Ttempatlahir = new javax.swing.JTextField();
        Talamat = new javax.swing.JTextField();
        Tbantuan = new javax.swing.JTextField();
        Tnoakta = new javax.swing.JTextField();
        Ttanggallahir = new javax.swing.JTextField();
        Tstatuskawin = new javax.swing.JTextField();
        Tgender = new javax.swing.JComboBox<>();
        Tpendidikan = new javax.swing.JTextField();
        Tagama = new javax.swing.JTextField();
        Trt = new javax.swing.JComboBox<>();
        Trw = new javax.swing.JComboBox<>();
        TXcari = new javax.swing.JLabel();
        Tcari = new javax.swing.JTextField();
        btn_cari = new javax.swing.JButton();
        Bsimpan = new javax.swing.JButton();
        Bedit = new javax.swing.JButton();
        Bhapus = new javax.swing.JButton();
        Bbatal = new javax.swing.JButton();
        Jumurotomatis = new javax.swing.JButton();
        Burutkandata = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        TXjumlahdata = new javax.swing.JLabel();
        Stable1 = new javax.swing.JScrollPane();
        Tpenduduk1 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        TXgender1 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        Pcaridata = new javax.swing.JPanel();
        Pisicari = new javax.swing.JPanel();
        TXnamalengkap1 = new javax.swing.JLabel();
        TXnik1 = new javax.swing.JLabel();
        TXnomorkk1 = new javax.swing.JLabel();
        TXperkiraanumur = new javax.swing.JLabel();
        TXbantuan1 = new javax.swing.JLabel();
        TXnoakta1 = new javax.swing.JLabel();
        TXalamat1 = new javax.swing.JLabel();
        TXumur = new javax.swing.JLabel();
        TXgender2 = new javax.swing.JLabel();
        TXstatuskawin1 = new javax.swing.JLabel();
        TXgender3 = new javax.swing.JLabel();
        TXagama1 = new javax.swing.JLabel();
        TXrt1 = new javax.swing.JLabel();
        TXrw1 = new javax.swing.JLabel();
        Tnamalengkap1 = new javax.swing.JTextField();
        Tnik1 = new javax.swing.JTextField();
        Tnomerkk1 = new javax.swing.JTextField();
        Tperkiraanumur1 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        Tperkiraanumur2 = new javax.swing.JTextField();
        Tbantuan1 = new javax.swing.JTextField();
        Tnoakta1 = new javax.swing.JTextField();
        Talamat1 = new javax.swing.JTextField();
        Tumur = new javax.swing.JTextField();
        Tgender1 = new javax.swing.JComboBox<>();
        Tstatuskawin1 = new javax.swing.JTextField();
        Tpendidikan1 = new javax.swing.JTextField();
        Tagama1 = new javax.swing.JTextField();
        Trt1 = new javax.swing.JComboBox<>();
        Trw1 = new javax.swing.JComboBox<>();
        Bcari = new javax.swing.JButton();
        Breset = new javax.swing.JButton();
        Bperbesartabel = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        TXjumlahdata1 = new javax.swing.JLabel();
        Stable2 = new javax.swing.JScrollPane();
        Tpenduduk2 = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jLabel54 = new javax.swing.JLabel();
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
        setResizable(false);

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
        jdashboard.setText(" Dashboard");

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

        jcaridata1.setFont(new java.awt.Font("Segoe UI", 0, 9)); // NOI18N
        jcaridata1.setText("    History");

        javax.swing.GroupLayout menuLayout = new javax.swing.GroupLayout(menu);
        menu.setLayout(menuLayout);
        menuLayout.setHorizontalGroup(
            menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jdashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(menuLayout.createSequentialGroup()
                .addGroup(menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(logo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(menuLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(inputdata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(caridata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 1, Short.MAX_VALUE)))
                .addContainerGap())
            .addComponent(jinputdata, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jcaridata, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(menuLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(menuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dashboard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(history, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(jcaridata1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(jcaridata1)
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 287, Short.MAX_VALUE)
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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(PdashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(barchartagama, javax.swing.GroupLayout.DEFAULT_SIZE, 207, Short.MAX_VALUE)
                            .addComponent(piechartpendidikan, javax.swing.GroupLayout.DEFAULT_SIZE, 207, Short.MAX_VALUE)))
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
                    .addComponent(tablependuduk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(PdashboardLayout.createSequentialGroup()
                        .addComponent(barchartagama, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(piechartpendidikan, javax.swing.GroupLayout.DEFAULT_SIZE, 157, Short.MAX_VALUE)))
                .addContainerGap())
        );

        Pinputdata.setBackground(new java.awt.Color(239, 241, 242));

        Pisiinput.setBackground(new java.awt.Color(255, 255, 255));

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

        TXnoakta.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnoakta.setText("No Akta Kelahiran");

        TXtanggallahir.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXtanggallahir.setText("Tanggal Lahir");

        TXstatuskawin.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXstatuskawin.setText("Status Kawin");

        TXgender.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender.setText("Gender");

        TXagama.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXagama.setText("Agama");

        TXrt.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrt.setText("RT");

        TXrw.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrw.setText("RW");

        Tno.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnamalengkap.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnik.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Thubungankeluarga.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Thubungankeluarga.setPreferredSize(new java.awt.Dimension(64, 21));

        Tnomerkk.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Ttempatlahir.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Talamat.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tbantuan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnoakta.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Ttanggallahir.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tstatuskawin.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tgender.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Tgender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "LK", "PR" }));

        Tpendidikan.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tagama.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Trt.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "001", "002", "003", "004", "005", "006", "007", "008", "009", "010" }));
        Trt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TrtActionPerformed(evt);
            }
        });

        Trw.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "001", "002", "003", "004", "005", "006", "007", "008", "009", "010" }));

        TXcari.setText("Cari");

        btn_cari.setText("Cari");
        btn_cari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_cariActionPerformed(evt);
            }
        });

        Bsimpan.setBackground(new java.awt.Color(0, 153, 51));
        Bsimpan.setFont(new java.awt.Font("Poppins SemiBold", 0, 13)); // NOI18N
        Bsimpan.setForeground(new java.awt.Color(255, 255, 255));
        Bsimpan.setText("Simpan");
        Bsimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BsimpanActionPerformed(evt);
            }
        });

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

        jLabel20.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel20.setText(":");

        jLabel22.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel22.setText(":");

        jLabel24.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel24.setText(":");

        jLabel27.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel27.setText(":");

        jLabel28.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel28.setText(":");

        jLabel31.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel31.setText(":");

        jLabel32.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel32.setText(":");

        TXgender1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender1.setText("Pendidikan");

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
                                                    .addComponent(TXcari, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(TXcari)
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

        TXnik1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnik1.setText("Nik");

        TXnomorkk1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnomorkk1.setText("Nomor KK");

        TXperkiraanumur.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXperkiraanumur.setText("Perkiraan Umur");

        TXbantuan1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXbantuan1.setText("Bantuan");

        TXnoakta1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXnoakta1.setText("No Akta Kelahiran");

        TXalamat1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXalamat1.setText("Alamat");

        TXumur.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXumur.setText("Umur");

        TXgender2.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender2.setText("Gender");

        TXstatuskawin1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXstatuskawin1.setText("Status Kawin");

        TXgender3.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXgender3.setText("Pendidikan");

        TXagama1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXagama1.setText("Agama");

        TXrt1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrt1.setText("RT");

        TXrw1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        TXrw1.setText("RW");

        Tnamalengkap1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnik1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnomerkk1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tperkiraanumur1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel1.setText("~");

        Tperkiraanumur2.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tbantuan1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tnoakta1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Talamat1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tumur.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tgender1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        Tgender1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "LK", "PR" }));

        Tstatuskawin1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tpendidikan1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Tagama1.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N

        Trt1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "001", "002", "003", "004", "005", "006", "007", "008", "009", "010" }));
        Trt1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Trt1ActionPerformed(evt);
            }
        });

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

        Bperbesartabel.setBackground(new java.awt.Color(255, 193, 7));
        Bperbesartabel.setFont(new java.awt.Font("Poppins SemiBold", 0, 14)); // NOI18N
        Bperbesartabel.setForeground(new java.awt.Color(255, 255, 255));
        Bperbesartabel.setText("Perbesar");
        Bperbesartabel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BperbesartabelActionPerformed(evt);
            }
        });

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

        jLabel11.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel11.setText(":");

        jLabel10.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel10.setText(":");

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel12.setText(":");

        jLabel13.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel13.setText(":");

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel14.setText(":");

        jLabel18.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel18.setText(":");

        jLabel29.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel29.setText(":");

        jLabel26.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel26.setText(":");

        jLabel30.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel30.setText(":");

        jLabel34.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel34.setText(":");

        jLabel21.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel21.setText(":");

        jLabel35.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel35.setText(":");

        jLabel36.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel36.setText(":");

        jLabel54.setFont(new java.awt.Font("Poppins", 0, 10)); // NOI18N
        jLabel54.setText(":");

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
        BHtanggal.setText("Hari");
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
        JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("Import Data Penduduk");
    chooser.addChoosableFileFilter(new FileNameExtensionFilter("Text File (.txt)", "txt"));
    chooser.addChoosableFileFilter(new FileNameExtensionFilter("Excel File (.xlsx)", "xlsx"));

    if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

    File file = chooser.getSelectedFile();

    try {
        Connection conn = Koneksi.koneksiDB();

        // ====== AMBIL NO TERAKHIR ======
        int no = 1;
        Statement st = conn.createStatement();
        ResultSet rsNo = st.executeQuery("SELECT MAX(no) FROM datarakyat");
        if (rsNo.next()) no = rsNo.getInt(1) + 1;
        rsNo.close();

        // ====== SQL INSERT (NO WAJIB DIISI) ======
        String sql = "INSERT INTO datarakyat (" +
                "no, nik, nomer_kk, hubungan_keluarga, nama_lengkap, alamat, rt, rw, bantuan, " +
                "tempat_lahir, tanggal_lahir, gender, status_kawin, pendidikan, agama, nomer_aktalahir, umur" +
                ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        PreparedStatement pst = conn.prepareStatement(sql);

        // ================= TXT =================
        if (file.getName().endsWith(".txt")) {

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] d = line.split("\\|");

                // SKIP HEADER (NO|NIK|...)
                if (d[0].equalsIgnoreCase("NO")) continue;

                pst.setInt(1, no++);
                pst.setString(2, d[1]);  // nik
                pst.setString(3, d[2]);
                pst.setString(4, d[3]);
                pst.setString(5, d[4]);
                pst.setString(6, d[5]);
                pst.setString(7, d[6]);
                pst.setString(8, d[7]);
                pst.setString(9, d[8]);
                pst.setString(10, d[9]);
                pst.setString(11, d[10]);
                pst.setString(12, d[11]);
                pst.setString(13, d[12]);
                pst.setString(14, d[13]);
                pst.setString(15, d[14]);
                pst.setString(16, d[15]);
                pst.setString(17, d[16]);

                pst.executeUpdate();
            }
            br.close();
        }

        // ================= EXCEL =================
        else if (file.getName().endsWith(".xlsx")) {

            FileInputStream fis = new FileInputStream(file);
            XSSFWorkbook wb = new XSSFWorkbook(fis);
            Sheet sheet = wb.getSheetAt(0);

            for (Row row : sheet) {

                if (row.getRowNum() == 0) continue; // SKIP HEADER

                pst.setInt(1, no++);
                pst.setString(2, row.getCell(1).toString());
                pst.setString(3, row.getCell(2).toString());
                pst.setString(4, row.getCell(3).toString());
                pst.setString(5, row.getCell(4).toString());
                pst.setString(6, row.getCell(5).toString());
                pst.setString(7, row.getCell(6).toString());
                pst.setString(8, row.getCell(7).toString());
                pst.setString(9, row.getCell(8).toString());
                pst.setString(10, row.getCell(9).toString());
                pst.setString(11, row.getCell(10).toString());
                pst.setString(12, row.getCell(11).toString());
                pst.setString(13, row.getCell(12).toString());
                pst.setString(14, row.getCell(13).toString());
                pst.setString(15, row.getCell(14).toString());
                pst.setString(16, row.getCell(15).toString());
                pst.setString(17, row.getCell(16).toString());

                pst.executeUpdate();
            }

            wb.close();
            fis.close();
        }

        JOptionPane.showMessageDialog(this, "Import BERHASIL");
        tampil_data1();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Import gagal:\n" + e.getMessage());
        e.printStackTrace();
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
        Ihistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/History1.png")));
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
    panel.add(Box.createVerticalStrut(10));
    
    panel.add(makeHelpLink("Cara Kerja Profil", "src/bantuan/profil.pdf"));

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
        new isi().setVisible(true);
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
    private javax.swing.JLabel TXcari;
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
    private javax.swing.JLabel jcaridata1;
    private javax.swing.JLabel jdashboard;
    private javax.swing.JLabel jinputdata;
    private javax.swing.JLabel jlogosides;
    private javax.swing.JPanel kanan;
    private javax.swing.JPanel kiri;
    private javax.swing.JLabel lbantuan;
    private javax.swing.JLabel lexport;
    private javax.swing.JLabel limport;
    private javax.swing.JPanel logo;
    private javax.swing.JPanel menu;
    private javax.swing.JPanel pbantuan;
    private javax.swing.JPanel pexport;
    private javax.swing.JPanel piechartpendidikan;
    private javax.swing.JPanel piechartumur;
    private javax.swing.JPanel pimport;
    private javax.swing.JPanel tablependuduk;
    // End of variables declaration//GEN-END:variables
}
