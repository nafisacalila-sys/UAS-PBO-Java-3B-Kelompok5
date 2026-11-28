import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.awt.print.Paper;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.awt.print.PrinterException;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.prefs.Preferences;

import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Destination;
import javax.print.attribute.standard.JobName;
import javax.print.attribute.standard.OrientationRequested;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.JPasswordField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.imageio.ImageIO;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

public class FormLaundry extends JFrame {
    private static final Color PRIMARY = new Color(0x0F766E);
    private static final Color NAVY = new Color(0x17324D);
    private static final Color BG = new Color(0xF5F7FA);
    private static final Color STRIPE = new Color(0xF1F6F8);
    private static final Color GARIS = new Color(0xE2E8F0);
    private static final Color MUTED = new Color(0x64748B);
    private static final Color DANGER = new Color(0xC24141);
    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final String PAGE_WELCOME = "beranda";
    private static final String PAGE_ACTIVE = "aktif";
    private static final String PAGE_HISTORY = "riwayat";
    private static final String PAGE_CANCELLED = "dibatalkan";
    private static final String PAGE_TRASH = "sampah";
    private static final String PAGE_CUSTOMERS = "pelanggan";
    private static final String PAGE_REPORT = "ringkasan";
    private static final String PAGE_SEARCH = "pencarian";
    private static final String PAGE_REVENUE = "laporan_omzet";
    private static final String PAGE_LOG = "log_aktivitas";
    private static final String PAGE_ACCOUNTS = "manajemen_akun";
    private static final String[] ITEM_KILOAN = { "Pakaian", "Pakaian + Handuk" };
    private static final String[] ITEM_SATUAN = {
            "Sepatu", "Bedcover", "Selimut", "Karpet", "Tas", "Jas / Blazer", "Wearpack Balap"
    };
    private static final String[] KATEGORI_PAKAIAN = {
            "Kaos", "Kemeja", "Blouse", "Celana panjang", "Celana pendek", "Jeans", "Rok",
            "Jaket", "Sweater", "Blazer", "Selimut", "Sprei", "Sarung bantal", "Bed cover",
            "Karpet"
    };
    private static final String[] FILTER_STATUS = {
            "Semua", "CUCI", "KERING", "SETRIKA", "SIAP DIAMBIL", "DIANTAR"
    };

    private static final class HamburgerIcon implements javax.swing.Icon {
        @Override
        public int getIconWidth() {
            return 24;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(Color.WHITE);
            for (int line = 0; line < 3; line++)
                g.fillRoundRect(x, y + line * 7, getIconWidth(), 3, 3, 3);
            g.dispose();
        }
    }

    private final NumberFormat rupiah = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));
    private final SimpleDateFormat fmtTanggal = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final String[] KOLOM_TABEL = {
            "dbId", "No", "Pelanggan", "Tipe", "Jenis Item", "Rincian",
            "Total", "Status", "Masuk", "Estimasi Selesai", "Tarif", "Tarif Item",
            "BeratData", "JumlahData", "ID Pesanan", "Kategori Pakaian", "Total Item",
            "Metode Ambil", "Alamat Pengiriman", "Metode Bayar", "Status Bayar", "Referensi Bayar",
            "Jumlah Return", "Favorit"
    };

    private final UserSession userSession;
    private final boolean customerMode;
    private final DefaultTableModel model = buatModel();
    private final DefaultTableModel modelRiwayat = buatModel();
    private final DefaultTableModel modelDibatalkan = buatModel();
    private final DefaultTableModel modelPencarian = buatModel();
    private final DefaultTableModel modelSampahPesanan = buatModel();
    private final DefaultTableModel modelAkun = new DefaultTableModel(
            new String[] { "ID", "Username", "Nama Lengkap", "Role", "No. HP", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelLog = new DefaultTableModel(
            new String[] { "Waktu", "Username", "Role", "Aksi", "Keterangan" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelOmzet = new DefaultTableModel(
            new String[] { "Waktu", "No. Pesanan", "Pelanggan", "Metode", "Total" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelPelanggan = new DefaultTableModel(
            new String[] { "ID Pelanggan", "Nama", "No. HP", "Alamat", "Jumlah Pesanan" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelSampahPelanggan = new DefaultTableModel(
            new String[] { "ID Pelanggan", "Nama", "No. HP", "Alamat", "Dihapus" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final TableRowSorter<DefaultTableModel> sorterAktif = new TableRowSorter<>(model);
    private final TableRowSorter<DefaultTableModel> sorterRiwayat = new TableRowSorter<>(modelRiwayat);
    private final TableRowSorter<DefaultTableModel> sorterDibatalkan = new TableRowSorter<>(modelDibatalkan);
    private final TableRowSorter<DefaultTableModel> sorterPencarian = new TableRowSorter<>(modelPencarian);
    private final TableRowSorter<DefaultTableModel> sorterPelanggan = new TableRowSorter<>(modelPelanggan);
    private final DefaultTableModel modelKategori = new DefaultTableModel(
            new String[] { "Kategori Pakaian", "Jumlah" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

    };
    private final DefaultTableModel modelTerbaru = new DefaultTableModel(
            new String[] { "ID Pesanan", "Pelanggan", "Tipe", "Total", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = buatTabel(model);
    private final JTable tabelRiwayat = buatTabel(modelRiwayat);
    private final JTable tabelDibatalkan = buatTabel(modelDibatalkan);
    private final JTable tabelPencarian = buatTabel(modelPencarian);
    private final JTable tabelSampahPesanan = buatTabel(modelSampahPesanan);
    private final JTable tabelAkun = new JTable(modelAkun);
    private final JTable tabelLog = new JTable(modelLog);
    private final JTable tabelOmzet = new JTable(modelOmzet);
    private final JTable tabelPelanggan = new JTable(modelPelanggan);
    private final JTable tabelSampahPelanggan = new JTable(modelSampahPelanggan);
    private final JTable tabelTerbaru = buatTabelTerbaru();
    private final JTable tabelKategori = new JTable(modelKategori);
    private final ArrayList<LayananLaundry> daftarLayanan = new ArrayList<>();

    private final JTextField tfCari = new JTextField(18);
    private final JTextField tfCariNomorPesanan = new JTextField(16);
    private final JTextField tfPelanggan = new JTextField(12);
    private final JComboBox<String> cbMetodeAmbil = new JComboBox<>(
            new String[] { "AMBIL SENDIRI", "DIANTAR" });
    private final JTextField tfAlamatPengiriman = new JTextField(20);
    private final JComboBox<String> cbMetodeBayar = new JComboBox<>(
            new String[] { "TUNAI", "QRIS/TRANSFER" });
    private final JTextField tfReferensiBayar = new JTextField(20);
    private final JComboBox<String> cbTipe = new JComboBox<>(new String[] { "KILOAN", "SATUAN", "CAMPURAN" });
    private final JComboBox<String> cbItem = new JComboBox<>(ITEM_KILOAN);
    private final JTextField tfTarif = new JTextField(8);
    private final JTextField tfTarifItem = new JTextField(8);
    private final JTextField tfBerat = new JTextField(8);
    private final JComboBox<String> cbSatuanBerat = new JComboBox<>(new String[] { "kg", "gram" });
    private final JTextField tfJumlah = new JTextField(8);
    private final JComboBox<String> cbKategori = new JComboBox<>(KATEGORI_PAKAIAN);
    private final JSpinner spJumlahKategori = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
    private final JComboBox<String> cbFilterStatus = new JComboBox<>(FILTER_STATUS);
    private final JLabel lblTotalItemForm = new JLabel("Total item: 0");
    private final JLabel lblTarif = new JLabel("Tarif/kg (Rp)");
    private final JLabel lblTarifItem = new JLabel("Tarif/item (Rp)");
    private final JLabel lblBerat = new JLabel("Berat (kg)");
    private final JLabel lblJumlah = new JLabel("Jumlah item");
    private JPanel fieldTarifItem;
    private JPanel fieldBerat;
    private JPanel fieldJumlah;
    private JPanel formFields;
    private int barisFormFields;
    private JPanel fieldPelanggan;
    private JPanel fieldNomorPesanan;
    private JPanel fieldKategori;
    private JPanel fieldTipe;
    private JPanel fieldItem;
    private JPanel fieldTarif;
    private JPanel fieldMetodeAmbil;
    private JPanel fieldAlamatPengiriman;
    private JPanel fieldMetodeBayar;
    private JPanel fieldReferensiBayar;
    private JPanel sidebar;
    private JPanel contentCards;
    private CardLayout contentLayout;
    private JButton navAktif;
    private JButton navRiwayat;
    private JButton navRingkasan;
    private JButton navDibatalkan;
    private JButton navSampah;
    private JButton navPelanggan;
    private JButton navWelcome;
    private JButton navLacak;
    private JButton navOmzet;
    private JButton navLog;
    private JButton navAkun;
    private JTabbedPane tabStatus;
    private JLabel lblInfoSampah;
    private JLabel lblHitungSampah = new JLabel("0 pesanan, 0 pelanggan");
    private final JLabel lblTotalPakaianAktif = new JLabel("0");
    private final JLabel lblTotalReturn = new JLabel("0");
    private JDialog dialogPesanan;
    private JLabel lblEstimasiTotal;
    private JLabel lblNamaCocok;
    private JLabel lblCariPesanan = new JLabel("0");
    private JLabel lblCariPendapatan = new JLabel("Rp 0");
    private JLabel lblCariAktif = new JLabel("0");
    private JLabel lblCariSelesai = new JLabel("0");
    private JProgressBar progressSelesai;
    private JLabel lblPersenSelesai;
    private JProgressBar progressKiloan;
    private JLabel lblPersenKiloan;
    private JProgressBar progressSatuan;
    private JLabel lblPersenSatuan;
    private JProgressBar progressCampuran;
    private JLabel lblPersenCampuran;
    private JProgressBar progressCuci;
    private JLabel lblPersenCuci;
    private JProgressBar progressKering;
    private JLabel lblPersenKering;
    private JProgressBar progressSetrika;
    private JLabel lblPersenSetrika;
    private JProgressBar progressDiantar;
    private JLabel lblPersenDiantar;
    private final JLabel lblAktifTotal = new JLabel("0");
    private final JLabel lblAktifProses = new JLabel("0");
    private final JLabel lblDiantar = new JLabel("0");
    private final JLabel lblAktifPendapatan = new JLabel("Rp 0");
    private final JLabel lblNomorPesanan = new JLabel("Dibuat otomatis setelah disimpan");
    private final JLabel lblRingkasanTotalItem = new JLabel("0");
    private String jumlahManual = "";
    private boolean memperbaruiJumlahOtomatis;
    private String halamanSaatIni = PAGE_ACTIVE;
    private String kataKunciPelanggan = "";
    private String[] opsiItemAktif = ITEM_KILOAN;

    private final JLabel lblTotalPesanan = new JLabel("0");
    private final JLabel lblPendapatan = new JLabel("Rp 0");
    private final JLabel lblBelum = new JLabel("0");
    private final JLabel lblSelesai = new JLabel("0");
    private final JLabel lblStatProses = new JLabel("0");
    private final JLabel lblStatSiap = new JLabel("0");
    private final JLabel lblStatRiwayat = new JLabel("0");
    private final JLabel lblStatFavorit = new JLabel("0");
    private final JPanel panelTimeline = new JPanel(new GridLayout(1, 5, 8, 0));
    private final JLabel[] lblTimelineAngka = new JLabel[5];
    private final JLabel[] lblTimelineNama = new JLabel[5];
    private final JLabel lblTimelinePesanan = new JLabel(
            "Pilih pesanan untuk melihat tahapan cucian.", SwingConstants.CENTER);
    private final JLabel lblBadgePerhatian = new JLabel("Perhatian: 0");
    private final JLabel lblNamaPengguna = new JLabel();
    private final JLabel lblNotifikasiPelanggan = new JLabel("", SwingConstants.CENTER);
    private JLabel lblSapaanHome;
    private JLabel lblSapaanPelanggan;
    private JPanel panelNotifikasiPelanggan;
    private final JLabel lblOmzetHariIni = new JLabel("Rp 0");
    private final JLabel lblOmzetKeseluruhan = new JLabel("Rp 0");
    private final JLabel lblOmzetTunai = new JLabel("Rp 0");
    private final JLabel lblOmzetTransfer = new JLabel("Rp 0");
    private JButton tombolSuara;
    private boolean suaraAktif = Preferences.userNodeForPackage(FormLaundry.class)
            .getBoolean("suara_notifikasi", true);
    private final Set<Integer> pesananSiapSebelumnya = new HashSet<>();
    private Timer timerNotifikasi;
    private boolean pemeriksaanNotifikasiBerjalan;

    public FormLaundry(UserSession userSession) {
        if (userSession == null
                || (!UserSession.ROLE_ADMIN.equals(userSession.getRole())
                        && !UserSession.ROLE_PELANGGAN.equals(userSession.getRole()))) {
            throw new IllegalArgumentException("Sesi pengguna tidak valid.");
        }
        this.userSession = userSession;
        this.customerMode = UserSession.ROLE_PELANGGAN.equals(userSession.getRole());
        if (customerMode && userSession.getIdPelanggan() == null)
            throw new IllegalArgumentException("Akun pelanggan tidak terhubung ke data pelanggan.");
        rupiah.setMaximumFractionDigits(0);
        setTitle(customerMode ? "Pesanan Laundry - " + userSession.getNamaLengkap()
                : "Cuciin Aja - Dashboard Admin");
        setIconImage(BrandLogoHelper.logoImage());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);
        sidebar = buatSidebar();
        sidebar.setVisible(true);
        add(sidebar, BorderLayout.WEST);

        contentLayout = new CardLayout();
        contentCards = new JPanel(contentLayout);
        contentCards.setBackground(BG);
        contentCards.add(buatWelcomeDashboard(), PAGE_WELCOME);
        contentCards.add(buatTabStatus(), PAGE_ACTIVE);
        contentCards.add(buatHalamanRingkasan(), PAGE_REPORT);
        contentCards.add(buatHalamanPencarian(), PAGE_SEARCH);
        contentCards.add(buatHalamanOmzet(), PAGE_REVENUE);
        contentCards.add(buatHalamanLog(), PAGE_LOG);
        contentCards.add(buatHalamanManajemenAkun(), PAGE_ACCOUNTS);
        add(contentCards, BorderLayout.CENTER);

        tabel.setRowSorter(sorterAktif);
        tabelRiwayat.setRowSorter(sorterRiwayat);
        tabelDibatalkan.setRowSorter(sorterDibatalkan);
        tabelPencarian.setRowSorter(sorterPencarian);
        tabelPelanggan.setRowSorter(sorterPelanggan);
        aturTabelSederhana(tabelAkun);
        aturTabelSederhana(tabelLog);
        aturTabelSederhana(tabelOmzet);
        if (customerMode) {
            pasangPelacakPilihan(tabel, model);
            pasangPelacakPilihan(tabelPencarian, modelPencarian);
        }
        cbFilterStatus.setSelectedItem("Semua");
        cbFilterStatus.addActionListener(e -> terapkanFilterStatus());
        buatDialogPesanan();
        cbTipe.setEditable(false);
        cbItem.setEditable(true);
        cbTipe.addActionListener(e -> {
            perbaruiFormLayanan();
            perbaruiEstimasiTotal();
        });
        cbSatuanBerat.addActionListener(e -> perbaruiEstimasiTotal());
        pasangPemantauEstimasi(tfTarif);
        pasangPemantauEstimasi(tfTarifItem);
        pasangPemantauEstimasi(tfBerat);
        pasangPemantauEstimasi(tfJumlah);
        pasangPemantauValidasi(tfPelanggan);
        tfJumlah.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                simpanJumlahManual();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                simpanJumlahManual();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                simpanJumlahManual();
            }
        });
        cbItem.addActionListener(e -> bersihkanValidasi(cbItem));
        cbMetodeAmbil.addActionListener(e -> perbaruiFormPenyerahan());
        cbMetodeBayar.addActionListener(e -> perbaruiFormPembayaran());
        perbaruiFormLayanan();
        perbaruiFormPenyerahan();
        perbaruiFormPembayaran();
        tampilkanHalaman(PAGE_WELCOME);
        if (!customerMode)
            bersihkanSampahOtomatis();
        muatData();
        if (customerMode)
            mulaiPemantauanNotifikasi();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(12, 20, 12, 22));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.setOpaque(false);
        JButton btnMenu = new JButton();
        btnMenu.setIcon(new HamburgerIcon());
        btnMenu.setPreferredSize(new Dimension(38, 38));
        btnMenu.setFont(FONT_BOLD);
        btnMenu.setForeground(Color.WHITE);
        btnMenu.setBackground(NAVY);
        btnMenu.setBorderPainted(false);
        btnMenu.setFocusPainted(false);
        btnMenu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMenu.setToolTipText("Tampilkan/sembunyikan menu");
        btnMenu.addActionListener(e -> {
            sidebar.setVisible(!sidebar.isVisible());
            revalidate();
        });
        JLabel logo = new JLabel(BrandLogoHelper.logoIconOnDark(150, 44));
        kiri.add(btnMenu);
        kiri.add(logo);
        header.add(kiri, BorderLayout.WEST);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cari.setOpaque(false);
        JLabel lblCari = new JLabel("Cari pelanggan/pesanan");
        lblCari.setVisible(!customerMode);
        lblCari.setForeground(Color.WHITE);
        lblCari.setFont(FONT);
        tfCari.setFont(FONT);
        tfCari.putClientProperty("JTextField.placeholderText", "Nama atau ID pesanan");
        tfCari.setPreferredSize(new Dimension(220, 36));
        tfCari.setVisible(!customerMode);
        JButton btnCari = tombol("Cari", PRIMARY);
        btnCari.setVisible(!customerMode);
        JLabel lblFilter = new JLabel("Status");
        lblFilter.setVisible(!customerMode);
        lblFilter.setForeground(Color.WHITE);
        lblFilter.setFont(FONT);
        cbFilterStatus.setFont(FONT);
        cbFilterStatus.setPreferredSize(new Dimension(120, 36));
        cbFilterStatus.setVisible(!customerMode);
        if (!customerMode) {
            cari.add(lblFilter);
            cari.add(cbFilterStatus);
        }
        btnCari.addActionListener(e -> cariPelanggan());
        tfCari.addActionListener(e -> cariPelanggan());
        if (!customerMode) {
            cari.add(lblCari);
            cari.add(tfCari);
            cari.add(btnCari);
        }
        lblNamaPengguna.setText(userSession.getNamaLengkap());
        lblNamaPengguna.setForeground(Color.WHITE);
        lblNamaPengguna.setFont(FONT_BOLD);
        JButton profil = tombol("Profil Saya", new Color(0x35627E));
        profil.addActionListener(event -> bukaProfilSaya());
        tombolSuara = tombol(labelSuara(), new Color(0x35627E));
        tombolSuara.addActionListener(event -> toggleSuara());
        lblBadgePerhatian.setOpaque(true);
        lblBadgePerhatian.setBackground(new Color(0xFFF0C2));
        lblBadgePerhatian.setForeground(new Color(0x815500));
        lblBadgePerhatian.setBorder(new EmptyBorder(6, 8, 6, 8));
        lblBadgePerhatian.setVisible(!customerMode);
        JButton logout = tombol("Logout", new Color(0xB74242));
        logout.addActionListener(event -> logout());
        cari.add(lblBadgePerhatian);
        cari.add(tombolSuara);
        cari.add(profil);
        cari.add(lblNamaPengguna);
        cari.add(logout);
        header.add(cari, BorderLayout.EAST);
        return header;
    }

    private JPanel buatSidebar() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, GARIS),
                new EmptyBorder(18, 12, 18, 12)));
        panel.setPreferredSize(new Dimension(220, 0));

        JLabel label = new JLabel("MENU UTAMA");
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(0x6B7785));
        label.setBorder(new EmptyBorder(2, 10, 12, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        navWelcome = tombolNavigasi("Beranda", PAGE_WELCOME);
        panel.add(navWelcome);
        panel.add(Box.createVerticalStrut(5));
        navAktif = tombolNavigasi(customerMode ? "Pesanan Saya" : "Pesanan Aktif", PAGE_ACTIVE);
        panel.add(navAktif);
        if (customerMode) {
            panel.add(Box.createVerticalStrut(5));
            navLacak = tombolNavigasi("Lacak Pesanan", PAGE_SEARCH);
            panel.add(navLacak);
        } else {
            panel.add(Box.createVerticalStrut(5));
            navRiwayat = tombolNavigasi("Riwayat Selesai", PAGE_HISTORY);
            navDibatalkan = tombolNavigasi("Riwayat Dibatalkan", PAGE_CANCELLED);
            navSampah = tombolNavigasi("Riwayat Sampah (0)", PAGE_TRASH);
            navPelanggan = tombolNavigasi("Data Pelanggan", PAGE_CUSTOMERS);
            navRingkasan = tombolNavigasi("Ringkasan & Laporan", PAGE_REPORT);
            navOmzet = tombolNavigasi("Laporan Omzet", PAGE_REVENUE);
            navLog = tombolNavigasi("Log Aktivitas", PAGE_LOG);
            navAkun = tombolNavigasi("Manajemen Akun", PAGE_ACCOUNTS);
            panel.add(navRiwayat);
            panel.add(Box.createVerticalStrut(5));
            panel.add(navDibatalkan);
            panel.add(Box.createVerticalStrut(5));
            panel.add(navSampah);
            panel.add(Box.createVerticalStrut(5));
            panel.add(navPelanggan);
            panel.add(Box.createVerticalStrut(5));
            panel.add(navRingkasan);
            panel.add(Box.createVerticalStrut(5));
            panel.add(navOmzet);
            panel.add(Box.createVerticalStrut(5));
            panel.add(navLog);
            panel.add(Box.createVerticalStrut(5));
            panel.add(navAkun);
        }
        panel.add(Box.createVerticalGlue());
        JButton keluar = tombol("Logout", new Color(0xB74242));
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        keluar.addActionListener(event -> logout());
        panel.add(keluar);
        return panel;
    }

    private JButton tombolNavigasi(String teks, String halaman) {
        JButton button = new JButton(teks);
        button.setFont(FONT_BOLD);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(new Color(0x475569));
        button.setBackground(Color.WHITE);
        button.setBorder(new EmptyBorder(12, 10, 12, 8));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> tampilkanHalaman(halaman));
        return button;
    }

    private void tampilkanHalaman(String halaman) {
        if (PAGE_WELCOME.equals(halaman)) {
            halamanSaatIni = PAGE_WELCOME;
            contentLayout.show(contentCards, PAGE_WELCOME);
            aturNavigasi(navWelcome, true);
            aturNavigasi(navAktif, false);
            aturNavigasi(navRiwayat, false);
            aturNavigasi(navDibatalkan, false);
            aturNavigasi(navSampah, false);
            aturNavigasi(navPelanggan, false);
            aturNavigasi(navRingkasan, false);
            aturNavigasi(navLacak, false);
            aturNavigasi(navOmzet, false);
            aturNavigasi(navLog, false);
            aturNavigasi(navAkun, false);
            return;
        }
        if (PAGE_HISTORY.equals(halaman) || PAGE_CANCELLED.equals(halaman)
                || PAGE_TRASH.equals(halaman) || PAGE_CUSTOMERS.equals(halaman)) {
            if (customerMode)
                return;
            contentLayout.show(contentCards, PAGE_ACTIVE);
            int tab = PAGE_HISTORY.equals(halaman) ? 1
                    : PAGE_CANCELLED.equals(halaman) ? 2
                            : PAGE_TRASH.equals(halaman) ? 3 : 4;
            tabStatus.setSelectedIndex(tab);
            return;
        }
        if (PAGE_ACTIVE.equals(halaman) && tabStatus != null) {
            contentLayout.show(contentCards, PAGE_ACTIVE);
            halamanSaatIni = PAGE_ACTIVE;
            tabStatus.setSelectedIndex(0);
            aturNavigasi(navWelcome, false);
            aturNavigasi(navAktif, true);
            aturNavigasi(navRiwayat, false);
            aturNavigasi(navDibatalkan, false);
            aturNavigasi(navSampah, false);
            aturNavigasi(navPelanggan, false);
            aturNavigasi(navRingkasan, false);
            aturNavigasi(navLacak, false);
            aturNavigasi(navOmzet, false);
            aturNavigasi(navLog, false);
            aturNavigasi(navAkun, false);
            return;
        }
        if (PAGE_REVENUE.equals(halaman) || PAGE_LOG.equals(halaman)
                || PAGE_ACCOUNTS.equals(halaman)) {
            if (customerMode)
                return;
            halamanSaatIni = halaman;
            contentLayout.show(contentCards, halaman);
            aturNavigasi(navWelcome, false);
            aturNavigasi(navAktif, false);
            aturNavigasi(navRiwayat, false);
            aturNavigasi(navDibatalkan, false);
            aturNavigasi(navSampah, false);
            aturNavigasi(navPelanggan, false);
            aturNavigasi(navRingkasan, false);
            aturNavigasi(navLacak, false);
            aturNavigasi(navOmzet, PAGE_REVENUE.equals(halaman));
            aturNavigasi(navLog, PAGE_LOG.equals(halaman));
            aturNavigasi(navAkun, PAGE_ACCOUNTS.equals(halaman));
            if (PAGE_REVENUE.equals(halaman))
                muatOmzet();
            else if (PAGE_LOG.equals(halaman))
                muatLog();
            else
                muatAkun();
            return;
        }
        halamanSaatIni = halaman;
        contentLayout.show(contentCards, halaman);
        String halamanMenu = PAGE_SEARCH.equals(halaman) ? PAGE_ACTIVE : halaman;
        aturNavigasi(navWelcome, false);
        aturNavigasi(navAktif, PAGE_ACTIVE.equals(halamanMenu));
        aturNavigasi(navRiwayat, PAGE_HISTORY.equals(halamanMenu));
        aturNavigasi(navDibatalkan, PAGE_CANCELLED.equals(halamanMenu));
        aturNavigasi(navSampah, PAGE_TRASH.equals(halamanMenu));
        aturNavigasi(navPelanggan, PAGE_CUSTOMERS.equals(halamanMenu));
        aturNavigasi(navRingkasan, PAGE_REPORT.equals(halamanMenu));
        aturNavigasi(navLacak, PAGE_SEARCH.equals(halaman));
        aturNavigasi(navOmzet, PAGE_REVENUE.equals(halaman));
        aturNavigasi(navLog, PAGE_LOG.equals(halaman));
        aturNavigasi(navAkun, PAGE_ACCOUNTS.equals(halaman));
    }

    private JPanel buatWelcomeDashboard() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 28, 20, 28));
        JPanel hero = new JPanel(new BorderLayout(18, 0));
        hero.setBackground(new Color(0xE7F5F8));
        hero.setBorder(new EmptyBorder(12, 18, 12, 18));
        hero.add(new JLabel(BrandLogoHelper.logoIcon(220, 64)), BorderLayout.WEST);
        JPanel sapaan = new JPanel();
        sapaan.setOpaque(false);
        sapaan.setLayout(new BoxLayout(sapaan, BoxLayout.Y_AXIS));
        lblSapaanHome = new JLabel("Selamat Datang, " + userSession.getNamaLengkap() + "!");
        lblSapaanHome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblSapaanHome.setForeground(NAVY);
        JLabel pesan = new JLabel(customerMode
                ? "Pesanan laundry Anda tersimpan rapi, siap dipantau kapan saja."
                : "Kelola pesanan, pelanggan, dan operasional laundry dari satu tempat.");
        pesan.setFont(FONT);
        pesan.setForeground(MUTED);
        sapaan.add(lblSapaanHome);
        sapaan.add(Box.createVerticalStrut(8));
        sapaan.add(pesan);
        hero.add(sapaan, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(hero, BorderLayout.NORTH);
        if (customerMode) {
            panelNotifikasiPelanggan = new JPanel(new BorderLayout());
            panelNotifikasiPelanggan.setVisible(false);
            panelNotifikasiPelanggan.setBackground(new Color(0xE2F6E8));
            panelNotifikasiPelanggan.setBorder(new EmptyBorder(9, 14, 9, 14));
            lblNotifikasiPelanggan.setForeground(new Color(0x166534));
            lblNotifikasiPelanggan.setFont(FONT_BOLD);
            panelNotifikasiPelanggan.add(lblNotifikasiPelanggan, BorderLayout.CENTER);
            top.add(panelNotifikasiPelanggan, BorderLayout.SOUTH);
        }
        page.add(top, BorderLayout.NORTH);

        JPanel shortcuts = new JPanel(new GridLayout(1, 3, 16, 0));
        shortcuts.setOpaque(false);
        if (customerMode) {
            shortcuts.add(kartuJalanPintas("Buat Pesanan Baru",
                    "Pilih layanan, kategori, dan cara penyerahan.",
                    () -> bukaFormPesananBaru()));
            shortcuts.add(kartuJalanPintas("Pesanan Saya",
                    "Lihat status dan riwayat cucian Anda.",
                    () -> tampilkanHalaman(PAGE_ACTIVE)));
            shortcuts.add(kartuJalanPintas("Lacak Pesanan",
                    "Masukkan atau pilih nomor pesanan untuk melihat progres.",
                    () -> tampilkanHalaman(PAGE_SEARCH)));
        } else {
            shortcuts.add(kartuJalanPintas("Pesanan Aktif",
                    "Lanjutkan proses dan periksa pesanan berjalan.",
                    () -> tampilkanHalaman(PAGE_ACTIVE)));
            shortcuts.add(kartuJalanPintas("Data Pelanggan",
                    "Kelola daftar pelanggan laundry.",
                    () -> tampilkanHalaman(PAGE_CUSTOMERS)));
            shortcuts.add(kartuJalanPintas("Ringkasan & Laporan",
                    "Lihat ringkasan operasional dan transaksi.",
                    () -> tampilkanHalaman(PAGE_REPORT)));
        }
        page.add(shortcuts, BorderLayout.CENTER);
        JButton logout = tombol("Logout", new Color(0xB74242));
        logout.addActionListener(event -> logout());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(logout);
        page.add(footer, BorderLayout.SOUTH);
        return page;
    }

    private JButton kartuJalanPintas(String judul, String deskripsi, Runnable aksi) {
        JButton button = new JButton("<html><div style='text-align:left'><b>" + judul
                + "</b><br><br><span style='font-weight:normal'>" + deskripsi + "</span></div></html>");
        button.setFont(FONT_BOLD);
        button.setForeground(NAVY);
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GARIS, 1, true), new EmptyBorder(22, 18, 22, 18)));
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> aksi.run());
        return button;
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari akun?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        dispose();
        new LoginForm().setVisible(true);
    }

    private void bukaProfilSaya() {
        JTextField nama = new JTextField(userSession.getNamaLengkap(), 24);
        JTextField noHp = new JTextField(userSession.getNoHp() == null ? "" : userSession.getNoHp(), 24);
        JTextField email = new JTextField(userSession.getEmail() == null ? "" : userSession.getEmail(), 24);
        JTextField alamat = new JTextField(userSession.getAlamat() == null ? "" : userSession.getAlamat(), 24);
        JLabel avatar = new JLabel();
        File[] photoChoice = new File[1];
        try {
            avatar.setIcon(avatarIcon(userSession.getFotoProfil(), userSession.getNamaLengkap(), 96));
        } catch (IOException ex) {
            pesan(ex);
            return;
        }
        avatar.setPreferredSize(new Dimension(100, 100));
        JButton pilihFoto = tombolSekunder("Pilih Foto JPG / PNG");
        pilihFoto.addActionListener(event -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Gambar JPG atau PNG", "jpg", "jpeg", "png"));
            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
                return;
            try {
                ImageIcon preview = avatarIcon(chooser.getSelectedFile().getAbsolutePath(),
                        nama.getText(), 96);
                photoChoice[0] = chooser.getSelectedFile();
                avatar.setIcon(preview);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Foto Tidak Valid", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel form = new JPanel(new GridBagLayout());
        int row = 0;
        row = tambahBarisInput(form, row, "Nama Lengkap", nama);
        row = tambahBarisInput(form, row, "Nomor Telepon (No. HP)", noHp);
        row = tambahBarisInput(form, row, "Email", email);
        row = tambahBarisInput(form, row, "Alamat Rumah Lengkap", alamat);
        JLabel reminder = new JLabel(
                "<html>Lengkapi alamat rumah beserta patokan agar kurir tidak nyasar saat pengantaran.</html>");
        reminder.setForeground(new Color(0x9A5A00));
        row = tambahBarisInput(form, row, "Pengingat Alamat", reminder);
        JPanel fotoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        fotoPanel.add(avatar);
        fotoPanel.add(pilihFoto);
        tambahBarisInput(form, row, "Foto Profil", fotoPanel);

        JDialog dialog = new JDialog(this, "Profil & Pengaturan Akun", true);
        JButton save = tombol("Simpan Profil", PRIMARY);
        save.addActionListener(event -> {
            try {
                String foto = userSession.getFotoProfil();
                if (photoChoice[0] != null)
                    foto = simpanFotoProfil(photoChoice[0]);
                AuthService.updateProfile(userSession, nama.getText(), noHp.getText(),
                        email.getText(), alamat.getText(), foto);
                perbaruiIdentitasUI();
                dialog.dispose();
                muatUlangTampilan();
                muatAkun();
                muatLog();
            } catch (IOException | SQLException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Gagal Menyimpan Profil", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton changePassword = tombolSekunder("Ganti Password");
        changePassword.addActionListener(event -> gantiPassword());
        JButton deactivate = tombolSekunder("Nonaktifkan Akun Sementara");
        deactivate.addActionListener(event -> nonaktifkanAkun(dialog));
        JButton delete = tombol("Hapus Akun Permanen", new Color(0xB74242));
        delete.addActionListener(event -> hapusAkunPermanen(dialog));
        JPanel actions = new JPanel(new GridLayout(2, 2, 8, 6));
        actions.add(changePassword);
        actions.add(deactivate);
        actions.add(delete);
        actions.add(save);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(10, 14, 8, 14));
        content.add(form, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setSize(Math.min(680, Math.max(560, dialog.getWidth())),
                Math.min(640, Math.max(520, dialog.getHeight())));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private ImageIcon avatarIcon(String photoPath, String name, int size) throws IOException {
        BufferedImage source = null;
        if (photoPath != null && !photoPath.trim().isEmpty()) {
            File file = new File(photoPath);
            if (file.isFile()) {
                source = ImageIO.read(file);
                if (source == null)
                    throw new IOException("Foto profil bukan berkas gambar yang didukung.");
            }
        }
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        if (source != null) {
            double scale = Math.max(size / (double) source.getWidth(), size / (double) source.getHeight());
            int width = (int) Math.ceil(source.getWidth() * scale);
            int height = (int) Math.ceil(source.getHeight() * scale);
            graphics.setClip(new java.awt.geom.Ellipse2D.Double(0, 0, size, size));
            graphics.drawImage(source, (size - width) / 2, (size - height) / 2, width, height, null);
        } else {
            graphics.setColor(PRIMARY);
            graphics.fillOval(0, 0, size, size);
            String[] parts = name.trim().split("\\s+");
            String initials = parts.length > 1
                    ? (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                    : name.trim().substring(0, 1).toUpperCase(Locale.ROOT);
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("Segoe UI", Font.BOLD, Math.max(20, size / 3)));
            FontMetrics metrics = graphics.getFontMetrics();
            graphics.drawString(initials.toUpperCase(Locale.ROOT),
                    (size - metrics.stringWidth(initials)) / 2,
                    (size - metrics.getHeight()) / 2 + metrics.getAscent());
        }
        graphics.dispose();
        return new ImageIcon(image);
    }

    private String simpanFotoProfil(File source) throws IOException {
        String lowerName = source.getName().toLowerCase(Locale.ROOT);
        String extension = lowerName.endsWith(".png") ? ".png"
                : lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") ? ".jpg" : null;
        if (extension == null || ImageIO.read(source) == null)
            throw new IOException("Pilih file gambar JPG atau PNG yang valid.");
        File directory = new File("assets\\profiles");
        if (!directory.exists() && !directory.mkdirs())
            throw new IOException("Folder foto profil tidak dapat dibuat.");
        File destination = new File(directory, "profile_" + userSession.getIdUser() + extension);
        Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return "assets\\profiles\\" + destination.getName();
    }

    private void perbaruiIdentitasUI() {
        lblNamaPengguna.setText(userSession.getNamaLengkap());
        if (lblSapaanHome != null)
            lblSapaanHome.setText("Selamat Datang, " + userSession.getNamaLengkap() + "!");
        if (lblSapaanPelanggan != null)
            lblSapaanPelanggan.setText("Selamat datang, " + userSession.getNamaLengkap() + "!");
        setTitle((customerMode ? "Pesanan Laundry - " : "Cuciin Aja - Dashboard Admin")
                + userSession.getNamaLengkap());
    }

    private void gantiPassword() {
        JPasswordField oldPassword = new JPasswordField(20);
        JPasswordField newPassword = new JPasswordField(20);
        JPanel form = new JPanel(new GridBagLayout());
        int row = tambahBarisInput(form, 0, "Password Lama", oldPassword);
        tambahBarisInput(form, row, "Password Baru (minimal 8 karakter)", newPassword);
        if (JOptionPane.showConfirmDialog(this, form, "Ganti Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            return;
        try {
            AuthService.changePassword(userSession, oldPassword.getPassword(), newPassword.getPassword());
            JOptionPane.showMessageDialog(this, "Password berhasil diperbarui.");
            muatLog();
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Gagal Mengganti Password", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void nonaktifkanAkun(JDialog profileDialog) {
        if (JOptionPane.showConfirmDialog(profileDialog,
                "Akun akan dinonaktifkan sementara. Login berikutnya akan mengaktifkannya kembali.",
                "Nonaktifkan Akun", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION)
            return;
        try {
            AuthService.setAccountStatus(userSession, "NONAKTIF");
            profileDialog.dispose();
            muatLog();
            JOptionPane.showMessageDialog(this, "Akun dinonaktifkan. Anda akan keluar sekarang.");
            dispose();
            new LoginForm().setVisible(true);
        } catch (SQLException | IllegalArgumentException ex) {
            pesan(ex);
        }
    }

    private void hapusAkunPermanen(JDialog profileDialog) {
        if (JOptionPane.showConfirmDialog(profileDialog,
                "Akun login akan dihapus permanen. Profil pelanggan dan riwayat pesanan tetap disimpan.\n"
                        + "Lanjutkan?",
                "Hapus Akun Permanen", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION)
            return;
        JPasswordField password = new JPasswordField(20);
        if (JOptionPane.showConfirmDialog(profileDialog, password, "Konfirmasi Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION)
            return;
        try {
            AuthService.deleteAccount(userSession, password.getPassword());
            profileDialog.dispose();
            JOptionPane.showMessageDialog(this, "Akun login dihapus; riwayat pesanan tetap aman.");
            dispose();
            new LoginForm().setVisible(true);
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(profileDialog, ex.getMessage(),
                    "Gagal Menghapus Akun", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleSuara() {
        suaraAktif = !suaraAktif;
        Preferences.userNodeForPackage(FormLaundry.class)
                .putBoolean("suara_notifikasi", suaraAktif);
        tombolSuara.setText(labelSuara());
        if (suaraAktif)
            bunyiKonfirmasi();
    }

    private String labelSuara() {
        return suaraAktif ? "Suara Notifikasi: ON" : "Suara Notifikasi: OFF";
    }

    private void bunyiKonfirmasi() {
        if (suaraAktif)
            Toolkit.getDefaultToolkit().beep();
    }

    private void mulaiPemantauanNotifikasi() {
        timerNotifikasi = new Timer(15_000, event -> periksaNotifikasiPelanggan());
        timerNotifikasi.setInitialDelay(15_000);
        timerNotifikasi.start();
    }

    private void periksaNotifikasiPelanggan() {
        if (pemeriksaanNotifikasiBerjalan)
            return;
        pemeriksaanNotifikasiBerjalan = true;
        new SwingWorker<Set<Integer>, Void>() {
            @Override
            protected Set<Integer> doInBackground() throws SQLException {
                Set<Integer> pesananSiap = new HashSet<>();
                String sql = "SELECT id_pesanan FROM pesanan "
                        + "WHERE id_pelanggan=? AND is_deleted=0 "
                        + "AND status IN ('SIAP DIAMBIL', 'DIANTAR')";
                try (Connection connection = KoneksiDatabase.getConnection();
                        PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, userSession.getIdPelanggan());
                    try (ResultSet result = statement.executeQuery()) {
                        while (result.next())
                            pesananSiap.add(result.getInt("id_pesanan"));
                    }
                }
                return pesananSiap;
            }

            @Override
            protected void done() {
                pemeriksaanNotifikasiBerjalan = false;
                if (!isDisplayable())
                    return;
                try {
                    if (!pesananSiapSebelumnya.equals(get()))
                        muatData();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    timerNotifikasi.stop();
                    pesan(ex);
                } catch (ExecutionException ex) {
                    timerNotifikasi.stop();
                    Throwable cause = ex.getCause();
                    String message = cause == null ? ex.getMessage() : cause.getMessage();
                    JOptionPane.showMessageDialog(FormLaundry.this,
                            "Pemantauan notifikasi dihentikan: " + message,
                            "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void bukaFormPesananBaru() {
        lblNomorPesanan.setText("Dibuat otomatis setelah disimpan");
        if (customerMode) {
            tfPelanggan.setText(userSession.getNamaLengkap());
            tfAlamatPengiriman.setText(userSession.getAlamat());
        }
        dialogPesanan.setVisible(true);
    }

    private JTabbedPane buatTabStatus() {
        tabStatus = new JTabbedPane();
        tabStatus.addTab("Pesanan Aktif", buatHalamanAktif());
        if (!customerMode) {
            tabStatus.addTab("Riwayat Selesai", buatHalamanRiwayat());
            tabStatus.addTab("Riwayat Dibatalkan", buatHalamanDibatalkan());
            tabStatus.addTab("Riwayat Sampah (0)", buatHalamanSampah());
            tabStatus.addTab("Data Pelanggan", buatHalamanPelanggan());
        }
        tabStatus.addChangeListener(event -> {
            int tab = tabStatus.getSelectedIndex();
            halamanSaatIni = customerMode ? PAGE_ACTIVE
                    : tab == 1 ? PAGE_HISTORY
                            : tab == 2 ? PAGE_CANCELLED
                                    : tab == 3 ? PAGE_TRASH
                                            : tab == 4 ? PAGE_CUSTOMERS : PAGE_ACTIVE;
            aturNavigasi(navAktif, tab == 0);
            if (!customerMode)
                aturNavigasi(navRiwayat, tab == 1);
            if (!customerMode) {
                aturNavigasi(navDibatalkan, tab == 2);
                aturNavigasi(navSampah, tab == 3);
                aturNavigasi(navPelanggan, tab == 4);
            }
            if (!customerMode && tab == 3)
                muatSampah();
        });
        return tabStatus;
    }

    private JPanel buatHalamanDibatalkan() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 10, 20));
        page.add(judulHalaman("Riwayat Dibatalkan"), BorderLayout.NORTH);
        page.add(buatPanelTabel(tabelDibatalkan), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton restore = tombol("Pulihkan ke CUCI", PRIMARY);
        restore.addActionListener(event -> pulihkanPembatalan());
        JButton cetak = tombol("Cetak Struk", new Color(0x5865A8));
        cetak.addActionListener(event -> cetakStruk());
        JButton hapus = tombol("Hapus", new Color(0xD64545));
        hapus.addActionListener(event -> hapus());
        actions.add(restore);
        actions.add(cetak);
        actions.add(hapus);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buatHalamanSampah() {
        JPanel page = new JPanel(new BorderLayout(0, 8));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(12, 14, 12, 14));
        lblInfoSampah = new JLabel(
                "Info: Data di sampah otomatis terhapus permanen setelah 30 hari atau jika kapasitas melebihi 20 item.");
        lblInfoSampah.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfoSampah.setForeground(MUTED);
        page.add(lblInfoSampah, BorderLayout.NORTH);
        JTabbedPane items = new JTabbedPane();
        items.addTab("Pesanan", buatPanelKontrolSampah(tabelSampahPesanan, true));
        items.addTab("Pelanggan", buatPanelKontrolSampah(tabelSampahPelanggan, false));
        page.add(items, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);
        JButton refresh = tombolSekunder("Muat Ulang");
        refresh.addActionListener(event -> muatSampah());
        JButton empty = tombol("Kosongkan Sampah", new Color(0xD64545));
        empty.addActionListener(event -> kosongkanSampah());
        actions.add(new JLabel("Item sampah: "));
        actions.add(lblHitungSampah);
        actions.add(refresh);
        actions.add(empty);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buatPanelKontrolSampah(JTable table, boolean pesanan) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(buatPanelTabel(table), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JButton restore = tombol("Pulihkan", PRIMARY);
        restore.addActionListener(event -> pulihkanSampah(table, pesanan));
        JButton permanent = tombol("Hapus Permanen", new Color(0xD64545));
        permanent.addActionListener(event -> hapusPermanen(table, pesanan));
        actions.add(restore);
        actions.add(permanent);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatHalamanPelanggan() {
        JPanel page = new JPanel(new BorderLayout(0, 10));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 12, 20));
        JPanel heading = new JPanel(new BorderLayout(8, 0));
        heading.setOpaque(false);
        heading.add(judulHalaman("Data Pelanggan"), BorderLayout.WEST);
        JTextField cari = new JTextField(18);
        cari.putClientProperty("JTextField.placeholderText", "Nama, nomor HP, atau alamat");
        cari.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String keyword = cari.getText().trim().toLowerCase(Locale.ROOT);
                RowFilter<DefaultTableModel, Integer> rowFilter = keyword.isEmpty() ? null
                        : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(keyword), 1, 2, 3);
                sorterPelanggan.setRowFilter(rowFilter);
            }

            @Override
            public void insertUpdate(DocumentEvent event) { filter(); }
            @Override
            public void removeUpdate(DocumentEvent event) { filter(); }
            @Override
            public void changedUpdate(DocumentEvent event) { filter(); }
        });
        heading.add(cari, BorderLayout.EAST);
        page.add(heading, BorderLayout.NORTH);
        page.add(buatPanelTabel(tabelPelanggan), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JButton delete = tombol("Hapus ke Sampah", new Color(0xD64545));
        delete.addActionListener(event -> hapusPelanggan());
        actions.add(delete);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private void terapkanFilterStatus() {
        String filter = String.valueOf(cbFilterStatus.getSelectedItem());
        RowFilter<DefaultTableModel, Integer> rowFilter = null;
        if (!"Semua".equals(filter)) {
            rowFilter = new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    String status = String.valueOf(entry.getValue(7)).toUpperCase(Locale.ROOT);
                    return filter.equalsIgnoreCase(status);
                }
            };
        }
        sorterAktif.setRowFilter(rowFilter);
    }

    private void perbaruiFormPenyerahan() {
        boolean diantar = "DIANTAR".equals(cbMetodeAmbil.getSelectedItem());
        tfAlamatPengiriman.setEnabled(diantar);
        if (!diantar)
            tfAlamatPengiriman.setText("");
    }

    private void perbaruiFormPembayaran() {
        if (formFields == null)
            return;
        boolean transfer = "QRIS/TRANSFER".equals(cbMetodeBayar.getSelectedItem());
        if (!transfer)
            tfReferensiBayar.setText("");
        perbaruiFormLayanan();
    }

    private void perbaruiRingkasanPencarian() {
        Set<String> pelangganUnik = new HashSet<>();
        int jumlah = 0;
        int aktif = 0;
        int selesai = 0;
        double pendapatan = 0;
        for (int viewRow = 0; viewRow < tabelPencarian.getRowCount(); viewRow++) {
            int row = tabelPencarian.convertRowIndexToModel(viewRow);
            pelangganUnik.add(String.valueOf(modelPencarian.getValueAt(row, 2)));
            jumlah++;
            pendapatan += ((Number) modelPencarian.getValueAt(row, 6)).doubleValue();
            String status = String.valueOf(modelPencarian.getValueAt(row, 7));
            if ("SELESAI".equalsIgnoreCase(status))
                selesai++;
            else if (!"DIBATALKAN".equalsIgnoreCase(status))
                aktif++;
        }
        lblCariPesanan.setText(String.valueOf(jumlah));
        lblCariPendapatan.setText("Rp " + rupiah.format(pendapatan));
        lblCariAktif.setText(String.valueOf(aktif));
        lblCariSelesai.setText(String.valueOf(selesai));
        if (!kataKunciPelanggan.isEmpty())
            lblNamaCocok.setText(pelangganUnik.size() + " pelanggan cocok dengan \""
                    + kataKunciPelanggan + "\"");
    }

    private void aturNavigasi(JButton button, boolean aktif) {
        if (button == null)
            return;
        button.setBackground(aktif ? new Color(0xE7F4F2) : Color.WHITE);
        button.setForeground(aktif ? PRIMARY : new Color(0x4B5966));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, aktif ? 4 : 0, 0, 0,
                        aktif ? PRIMARY : Color.WHITE),
                new EmptyBorder(12, aktif ? 6 : 10, 12, 8)));
    }

    private JPanel buatHalamanAktif() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 14, 20));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(judulHalaman(customerMode ? "Pesanan Saya" : "Pesanan Aktif"), BorderLayout.WEST);
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        if (customerMode) {
            tfCariNomorPesanan.setToolTipText("Cari nomor pesanan Anda");
            tfCariNomorPesanan.setPreferredSize(new Dimension(200, 34));
            JButton btnCariPesanan = tombol("Lacak Pesanan", PRIMARY);
            btnCariPesanan.addActionListener(event -> cariPesananSaya());
            tfCariNomorPesanan.addActionListener(event -> cariPesananSaya());
            headerActions.add(btnCariPesanan);
        }
        JButton btnBuatPesanan = tombol("Buat Pesanan Baru", new Color(0x25845D));
        btnBuatPesanan.addActionListener(e -> bukaFormPesananBaru());
        headerActions.add(btnBuatPesanan);
        header.add(headerActions, BorderLayout.EAST);
        page.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        if (!customerMode) {
            JPanel kartuAktif = new JPanel(new GridLayout(1, 6, 12, 0));
            kartuAktif.setOpaque(false);
            kartuAktif.add(kartu("Total Pesanan Aktif", lblAktifTotal, PRIMARY));
            kartuAktif.add(kartu("Sedang Diproses", lblAktifProses, new Color(0xD9822B)));
            kartuAktif.add(kartu("Status DIANTAR", lblDiantar, new Color(0x5865A8)));
            kartuAktif.add(kartu("Total Pendapatan", lblAktifPendapatan, new Color(0x2E9E6B)));
            kartuAktif.add(kartu("Total Pakaian Aktif", lblTotalPakaianAktif, PRIMARY));
            kartuAktif.add(kartu("Total Return", lblTotalReturn, new Color(0xD64545)));
            isi.add(kartuAktif, BorderLayout.NORTH);
        } else {
            isi.add(buatDashboardPelanggan(), BorderLayout.NORTH);
        }
        isi.add(buatPanelTabel(tabel), BorderLayout.CENTER);
        page.add(isi, BorderLayout.CENTER);
        page.add(customerMode ? buatTombolAksiPelanggan() : buatTombolAksiAktif(), BorderLayout.SOUTH);
        return page;
    }

    private JPanel buatDashboardPelanggan() {
        JPanel summary = new JPanel(new GridLayout(3, 1, 0, 9));
        summary.setOpaque(false);

        JPanel hero = new JPanel(new BorderLayout(12, 0));
        hero.setBackground(new Color(0xDDF3F7));
        hero.setBorder(new EmptyBorder(10, 14, 10, 14));
        hero.add(new JLabel(BrandLogoHelper.logoIcon(150, 48)), BorderLayout.WEST);
        JPanel intro = new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        lblSapaanPelanggan = new JLabel("Selamat datang, " + userSession.getNamaLengkap() + "!");
        lblSapaanPelanggan.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblSapaanPelanggan.setForeground(NAVY);
        JLabel tip = new JLabel("Pantau cucian Anda di sini. Kami kabari saat pesanan siap.");
        tip.setFont(FONT);
        tip.setForeground(MUTED);
        intro.add(lblSapaanPelanggan);
        intro.add(Box.createVerticalStrut(5));
        intro.add(tip);
        hero.add(intro, BorderLayout.CENTER);
        summary.add(hero);

        JPanel stats = new JPanel(new GridLayout(1, 4, 8, 0));
        stats.setOpaque(false);
        stats.add(kartu("Sedang Diproses", lblStatProses, new Color(0xD9822B)));
        stats.add(kartu("Siap Diambil / Diantar", lblStatSiap, new Color(0x2E9E6B)));
        stats.add(kartu("Riwayat Selesai", lblStatRiwayat, new Color(0x5865A8)));
        stats.add(kartu("Layanan Favorit ♥", lblStatFavorit, new Color(0xD64576)));
        summary.add(stats);

        JPanel tracking = new JPanel(new BorderLayout(0, 5));
        tracking.setOpaque(false);
        tracking.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GARIS, 1, true), new EmptyBorder(6, 10, 8, 10)));
        lblTimelinePesanan.setFont(FONT_BOLD);
        lblTimelinePesanan.setForeground(NAVY);
        tracking.add(lblTimelinePesanan, BorderLayout.NORTH);
        panelTimeline.setOpaque(false);
        panelTimeline.removeAll();
        String[] tahapan = { "Cuci", "Kering", "Setrika", "Siap diambil / diantar", "Selesai" };
        for (int i = 0; i < tahapan.length; i++) {
            JPanel step = new JPanel(new BorderLayout(0, 3));
            step.setOpaque(false);
            JLabel number = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER);
            number.setOpaque(true);
            number.setFont(FONT_BOLD);
            number.setPreferredSize(new Dimension(28, 26));
            JLabel name = new JLabel(tahapan[i], SwingConstants.CENTER);
            name.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblTimelineAngka[i] = number;
            lblTimelineNama[i] = name;
            step.add(number, BorderLayout.NORTH);
            step.add(name, BorderLayout.CENTER);
            panelTimeline.add(step);
        }
        tracking.add(panelTimeline, BorderLayout.CENTER);
        summary.add(tracking);
        return summary;
    }

    private void pasangPelacakPilihan(JTable table, DefaultTableModel data) {
        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting())
                return;
            int selected = table.getSelectedRow();
            if (selected < 0)
                return;
            int row = table.convertRowIndexToModel(selected);
            String number = String.valueOf(data.getValueAt(row, 14));
            tfCariNomorPesanan.setText(number);
            perbaruiTimeline(number, String.valueOf(data.getValueAt(row, 7)));
        });
    }

    private void perbaruiTimeline(String nomor, String status) {
        if (lblTimelineAngka[0] == null)
            return;
        int tahapan;
        switch (status.toUpperCase(Locale.ROOT)) {
            case "CUCI":
                tahapan = 0;
                break;
            case "KERING":
                tahapan = 1;
                break;
            case "SETRIKA":
                tahapan = 2;
                break;
            case "SIAP DIAMBIL":
            case "DIANTAR":
                tahapan = 3;
                break;
            case "SELESAI":
                tahapan = 4;
                break;
            default:
                tahapan = -1;
        }
        lblTimelinePesanan.setText("Progres pesanan " + nomor + " - " + status);
        for (int i = 0; i < lblTimelineAngka.length; i++) {
            boolean selesai = tahapan >= i;
            lblTimelineAngka[i].setBackground(selesai ? new Color(0x25845D) : new Color(0xE2E8F0));
            lblTimelineAngka[i].setForeground(selesai ? Color.WHITE : MUTED);
            lblTimelineNama[i].setForeground(selesai ? new Color(0x237A50) : MUTED);
        }
    }

    private JPanel buatHalamanRiwayat() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 10, 20));
        page.add(judulHalaman("Riwayat Selesai"), BorderLayout.NORTH);
        page.add(buatPanelTabel(tabelRiwayat), BorderLayout.CENTER);
        page.add(customerMode ? buatTombolAksiPelanggan() : buatTombolAksiRiwayat(), BorderLayout.SOUTH);
        return page;
    }

    private JPanel buatHalamanRingkasan() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 20, 20));
        page.add(judulHalaman("Ringkasan & Laporan"), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        JPanel kartuRingkasan = new JPanel(new GridLayout(1, 5, 12, 0));
        kartuRingkasan.setOpaque(false);
        kartuRingkasan.add(kartu("Total Semua Pesanan", lblTotalPesanan, PRIMARY));
        kartuRingkasan.add(kartu("Total Pendapatan", lblPendapatan, new Color(0x2E9E6B)));
        kartuRingkasan.add(kartu("Belum Selesai", lblBelum, new Color(0xD9822B)));
        kartuRingkasan.add(kartu("Sudah Selesai", lblSelesai, new Color(0x5865A8)));
        kartuRingkasan.add(kartu("Total Item Tercatat", lblRingkasanTotalItem, new Color(0x2E9E6B)));
        isi.add(kartuRingkasan, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 16, 0));
        bawah.setOpaque(false);
        JPanel transaksi = panelBertajuk("Transaksi Terbaru");
        transaksi.add(buatPanelTabel(tabelTerbaru), BorderLayout.CENTER);
        bawah.add(transaksi);
        JPanel analitik = panelBertajuk("Analitik & Komposisi Layanan");
        analitik.add(buatPanelAnalitik(), BorderLayout.CENTER);
        bawah.add(analitik);
        isi.add(bawah, BorderLayout.CENTER);
        JScrollPane reportScroll = new JScrollPane(isi);
        reportScroll.setBorder(null);
        reportScroll.setOpaque(false);
        reportScroll.getViewport().setOpaque(false);
        reportScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        page.add(reportScroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel buatHalamanPencarian() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 10, 20));

        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        heading.add(judulHalaman(customerMode ? "Pelacakan Pesanan" : "Hasil Pencarian Pelanggan"),
                BorderLayout.NORTH);
        lblNamaCocok = new JLabel(customerMode
                ? "Masukkan nomor pesanan Anda untuk melihat tahap cucian."
                : "Masukkan nama pelanggan pada kotak pencarian di atas");
        lblNamaCocok.setFont(FONT);
        lblNamaCocok.setForeground(new Color(0x6B7785));
        heading.add(lblNamaCocok, BorderLayout.CENTER);
        if (customerMode) {
            JPanel track = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            track.setOpaque(false);
            track.add(new JLabel("Nomor Pesanan"));
            track.add(tfCariNomorPesanan);
            JButton lacak = tombol("Lacak", PRIMARY);
            lacak.addActionListener(event -> cariPesananSaya());
            track.add(lacak);
            heading.add(track, BorderLayout.SOUTH);
        }
        page.add(heading, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        JPanel kartuCari = new JPanel(new GridLayout(1, 4, 12, 0));
        kartuCari.setOpaque(false);
        kartuCari.add(kartu("Pesanan Ditemukan", lblCariPesanan, PRIMARY));
        kartuCari.add(kartu("Total Pendapatan", lblCariPendapatan, new Color(0x2E9E6B)));
        kartuCari.add(kartu("Sedang Diproses", lblCariAktif, new Color(0xD9822B)));
        kartuCari.add(kartu("Sudah Selesai", lblCariSelesai, new Color(0x5865A8)));
        isi.add(kartuCari, BorderLayout.NORTH);
        isi.add(buatPanelTabel(tabelPencarian), BorderLayout.CENTER);
        page.add(isi, BorderLayout.CENTER);
        page.add(customerMode ? buatTombolAksiPelanggan() : buatTombolAksiPencarian(), BorderLayout.SOUTH);
        return page;
    }

    private JPanel buatHalamanOmzet() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 12, 20));
        page.add(judulHalaman("Laporan Omzet"), BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
        stats.setOpaque(false);
        stats.add(kartu("Pendapatan Hari Ini", lblOmzetHariIni, new Color(0x2E9E6B)));
        stats.add(kartu("Pendapatan Keseluruhan", lblOmzetKeseluruhan, PRIMARY));
        stats.add(kartu("Tunai", lblOmzetTunai, new Color(0xD9822B)));
        stats.add(kartu("QRIS / Transfer", lblOmzetTransfer, new Color(0x5865A8)));
        content.add(stats, BorderLayout.NORTH);
        content.add(buatPanelTabel(tabelOmzet), BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);

        JButton refresh = tombolSekunder("Muat Ulang");
        refresh.addActionListener(event -> muatOmzet());
        JButton csv = tombol("Ekspor Laporan CSV", new Color(0x25845D));
        csv.addActionListener(event -> eksporOmzetCsv());
        JButton pdf = tombol("Cetak / Simpan PDF", new Color(0x5865A8));
        pdf.addActionListener(event -> cetakOmzetPdf());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);
        actions.add(refresh);
        actions.add(csv);
        actions.add(pdf);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buatHalamanLog() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 12, 20));
        page.add(judulHalaman("Log Aktivitas"), BorderLayout.NORTH);
        page.add(buatPanelTabel(tabelLog), BorderLayout.CENTER);
        JButton refresh = tombolSekunder("Muat Ulang");
        refresh.addActionListener(event -> muatLog());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(refresh);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buatHalamanManajemenAkun() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 20, 12, 20));
        page.add(judulHalaman("Manajemen Akun"), BorderLayout.NORTH);
        page.add(buatPanelTabel(tabelAkun), BorderLayout.CENTER);
        JButton refresh = tombolSekunder("Muat Ulang");
        refresh.addActionListener(event -> muatAkun());
        JButton activate = tombol("Aktifkan Akun Terpilih", new Color(0x25845D));
        activate.addActionListener(event -> aktifkanAkunTerpilih());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);
        actions.add(refresh);
        actions.add(activate);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private void aturTabelSederhana(JTable table) {
        table.setFont(FONT);
        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable current, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(current, value, selected, false, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setBackground(selected ? new Color(0xD5EFEB)
                        : (row % 2 == 0 ? Color.WHITE : STRIPE));
                return this;
            }
        });
    }

    private Color warnaTenggat(DefaultTableModel data, int row) {
        if (data == modelSampahPesanan)
            return null;
        String status = String.valueOf(data.getValueAt(row, 7));
        if ("SELESAI".equalsIgnoreCase(status) || "DIBATALKAN".equalsIgnoreCase(status))
            return null;
        Object estimasi = data.getValueAt(row, 9);
        if (!(estimasi instanceof java.util.Date))
            return null;
        long remaining = ((java.util.Date) estimasi).getTime() - System.currentTimeMillis();
        if (remaining <= 0)
            return new Color(0xFCE4E8);
        if (remaining <= 3L * 60 * 60 * 1000)
            return new Color(0xFFF4D6);
        return null;
    }

    private void perbaruiBadgePerhatian() {
        int attention = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            double total = ((Number) model.getValueAt(row, 6)).doubleValue();
            if (total <= 0 || warnaTenggat(model, row) != null)
                attention++;
        }
        lblBadgePerhatian.setText("Perhatian: " + attention);
    }

    private void perbaruiNotifikasiPelanggan() {
        if (panelNotifikasiPelanggan == null)
            return;
        int ready = 0;
        Set<Integer> pesananSiapSekarang = new HashSet<>();
        for (int row = 0; row < model.getRowCount(); row++) {
            String status = String.valueOf(model.getValueAt(row, 7));
            if ("SIAP DIAMBIL".equalsIgnoreCase(status) || "DIANTAR".equalsIgnoreCase(status)) {
                ready++;
                pesananSiapSekarang.add(((Number) model.getValueAt(row, 0)).intValue());
            }
        }
        if (ready > 0) {
            lblNotifikasiPelanggan.setText(ready == 1
                    ? "Pesanan Anda siap diambil atau sedang diantar."
                    : ready + " pesanan Anda siap diambil atau sedang diantar.");
            panelNotifikasiPelanggan.setVisible(true);
        } else {
            panelNotifikasiPelanggan.setVisible(false);
        }
        boolean adaPesananBaru = !pesananSiapSebelumnya.containsAll(pesananSiapSekarang);
        pesananSiapSebelumnya.clear();
        pesananSiapSebelumnya.addAll(pesananSiapSekarang);
        if (adaPesananBaru && suaraAktif)
            bunyiKonfirmasi();
        panelNotifikasiPelanggan.revalidate();
        panelNotifikasiPelanggan.repaint();
    }

    private void eksporOmzetCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Ekspor Laporan Omzet");
        chooser.setSelectedFile(new File("Laporan_Omzet_CuciinAja.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV UTF-8", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        File destination = denganEkstensi(chooser.getSelectedFile(), ".csv");
        try (BufferedWriter writer = Files.newBufferedWriter(destination.toPath(),
                StandardCharsets.UTF_8)) {
            writer.write("Waktu,No. Pesanan,Pelanggan,Metode Pembayaran,Total");
            writer.newLine();
            for (int row = 0; row < modelOmzet.getRowCount(); row++) {
                for (int column = 0; column < modelOmzet.getColumnCount(); column++) {
                    if (column > 0)
                        writer.write(',');
                    Object value = modelOmzet.getValueAt(row, column);
                    String field = value instanceof java.util.Date
                            ? fmtTanggal.format((java.util.Date) value)
                            : String.valueOf(value);
                    writer.write("\"" + field.replace("\"", "\"\"") + "\"");
                }
                writer.newLine();
            }
            JOptionPane.showMessageDialog(this,
                    "Laporan CSV berhasil disimpan:\n" + destination.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + ex.getMessage(),
                    "Kesalahan Ekspor", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakOmzetPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan sebagai PDF");
        chooser.setSelectedFile(new File("Laporan_Omzet_CuciinAja.pdf"));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        File destination = denganEkstensi(chooser.getSelectedFile(), ".pdf");
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            String jobName = "Laporan_Omzet_CuciinAja";
            job.setJobName(jobName);
            PageFormat pageFormat = job.defaultPage();
            pageFormat.setOrientation(PageFormat.PORTRAIT);
            Paper paper = pageFormat.getPaper();
            double margin = Math.min(paper.getWidth(), paper.getHeight()) * 0.05;
            paper.setImageableArea(margin, margin,
                    paper.getWidth() - 2 * margin, paper.getHeight() - 2 * margin);
            pageFormat.setPaper(paper);
            job.setPrintable((graphics, format, pageIndex) -> cetakHalamanOmzet(
                    graphics, format, pageIndex), pageFormat);
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new JobName(jobName, Locale.ROOT));
            attributes.add(OrientationRequested.PORTRAIT);
            attributes.add(new Destination(destination.toURI()));
            if (job.printDialog(attributes))
                job.print(attributes);
        } catch (PrinterException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak/menyimpan PDF: " + ex.getMessage(),
                    "Kesalahan Cetak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int cetakHalamanOmzet(java.awt.Graphics graphics, PageFormat format, int pageIndex) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.translate(format.getImageableX(), format.getImageableY());
            double width = format.getImageableWidth();
            int rowsPerPage = Math.max(1, (int) ((format.getImageableHeight() - 150) / 22));
            int first = pageIndex * rowsPerPage;
            if (first >= modelOmzet.getRowCount() && pageIndex > 0)
                return Printable.NO_SUCH_PAGE;
            g.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g.setColor(new Color(0x15344B));
            g.drawImage(BrandLogoHelper.logoImage(), 0, 0, 110, 32, null);
            g.drawString("Laporan Omzet", 0, 58);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g.drawString("Hari ini: " + lblOmzetHariIni.getText()
                    + " | Keseluruhan: " + lblOmzetKeseluruhan.getText(), 0, 78);
            g.drawString("Tunai: " + lblOmzetTunai.getText()
                    + " | QRIS/Transfer: " + lblOmzetTransfer.getText(), 0, 94);
            int y = 122;
            g.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g.drawString("Waktu", 0, y);
            g.drawString("No. Pesanan", 115, y);
            g.drawString("Pelanggan", 240, y);
            g.drawString("Metode", (int) width - 125, y);
            g.drawString("Total", (int) width - 65, y);
            g.drawLine(0, y + 4, (int) width, y + 4);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            int end = Math.min(modelOmzet.getRowCount(), first + rowsPerPage);
            for (int row = first; row < end; row++) {
                y += 22;
                g.drawString(formatTanggal(modelOmzet.getValueAt(row, 0)), 0, y);
                g.drawString(potongTeks(String.valueOf(modelOmzet.getValueAt(row, 1)), 18), 115, y);
                g.drawString(potongTeks(String.valueOf(modelOmzet.getValueAt(row, 2)), 24), 240, y);
                g.drawString(String.valueOf(modelOmzet.getValueAt(row, 3)), (int) width - 125, y);
                Object total = modelOmzet.getValueAt(row, 4);
                g.drawString("Rp " + rupiah.format(((Number) total).doubleValue()),
                        (int) width - 65, y);
            }
            g.setFont(new Font("Segoe UI", Font.PLAIN, 8));
            g.drawString("Halaman " + (pageIndex + 1), (int) width - 60,
                    (int) format.getImageableHeight() - 8);
            return Printable.PAGE_EXISTS;
        } finally {
            g.dispose();
        }
    }

    private String potongTeks(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 1) + "...";
    }

    private void muatAkun() {
        if (customerMode)
            return;
        modelAkun.setRowCount(0);
        String sql = "SELECT id_user, username, nama_lengkap, role, no_hp, status_akun "
                + "FROM users ORDER BY role, username";
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next())
                modelAkun.addRow(new Object[] {
                        result.getInt("id_user"), result.getString("username"),
                        result.getString("nama_lengkap"), result.getString("role"),
                        result.getString("no_hp"), result.getString("status_akun")
                });
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void aktifkanAkunTerpilih() {
        if (!pastikanAdmin())
            return;
        int selected = tabelAkun.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih akun yang akan diaktifkan.");
            return;
        }
        int row = tabelAkun.convertRowIndexToModel(selected);
        try {
            AuthService.activateAccount(userSession,
                    ((Number) modelAkun.getValueAt(row, 0)).intValue());
            muatAkun();
            muatLog();
        } catch (SQLException | IllegalArgumentException ex) {
            pesan(ex);
        }
    }

    private void muatLog() {
        if (customerMode)
            return;
        modelLog.setRowCount(0);
        String sql = "SELECT waktu_log, username, role, aksi, keterangan "
                + "FROM log_aktivitas ORDER BY waktu_log DESC, id_log DESC LIMIT 500";
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next())
                modelLog.addRow(new Object[] {
                        result.getTimestamp("waktu_log"), result.getString("username"),
                        result.getString("role"), result.getString("aksi"),
                        result.getString("keterangan")
                });
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void muatOmzet() {
        if (customerMode)
            return;
        modelOmzet.setRowCount(0);
        String summarySql = "SELECT "
                + "COALESCE(SUM(CASE WHEN DATE(COALESCE(tanggal_bayar,tanggal_masuk))=CURRENT_DATE() "
                + "THEN total_harga ELSE 0 END),0) AS hari_ini, "
                + "COALESCE(SUM(total_harga),0) AS keseluruhan, "
                + "COALESCE(SUM(CASE WHEN metode_bayar='TUNAI' THEN total_harga ELSE 0 END),0) AS tunai, "
                + "COALESCE(SUM(CASE WHEN metode_bayar='QRIS/TRANSFER' THEN total_harga ELSE 0 END),0) "
                + "AS transfer FROM pesanan WHERE status_bayar='LUNAS' AND is_deleted=0";
        String detailsSql = "SELECT COALESCE(p.tanggal_bayar,p.tanggal_masuk) AS waktu_bayar, "
                + "p.nomor_pesanan, pl.nama, p.metode_bayar, p.total_harga "
                + "FROM pesanan p JOIN pelanggan pl ON pl.id_pelanggan=p.id_pelanggan "
                + "WHERE p.status_bayar='LUNAS' AND p.is_deleted=0 "
                + "ORDER BY COALESCE(p.tanggal_bayar,p.tanggal_masuk) DESC,p.id_pesanan DESC";
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement summary = connection.prepareStatement(summarySql);
                ResultSet result = summary.executeQuery()) {
            if (result.next()) {
                lblOmzetHariIni.setText("Rp " + rupiah.format(result.getDouble("hari_ini")));
                lblOmzetKeseluruhan.setText("Rp " + rupiah.format(result.getDouble("keseluruhan")));
                lblOmzetTunai.setText("Rp " + rupiah.format(result.getDouble("tunai")));
                lblOmzetTransfer.setText("Rp " + rupiah.format(result.getDouble("transfer")));
            }
            try (PreparedStatement details = connection.prepareStatement(detailsSql);
                    ResultSet rows = details.executeQuery()) {
                while (rows.next())
                    modelOmzet.addRow(new Object[] {
                            rows.getTimestamp("waktu_bayar"), rows.getString("nomor_pesanan"),
                            rows.getString("nama"), rows.getString("metode_bayar"),
                            rows.getDouble("total_harga")
                    });
            }
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private JPanel buatPanelAnalitik() {
        JPanel panel = new JPanel(new GridLayout(8, 1, 0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        progressSelesai = buatProgressBar(PRIMARY);
        progressKiloan = buatProgressBar(new Color(0x2E9E6B));
        progressSatuan = buatProgressBar(new Color(0xD9822B));
        progressCampuran = buatProgressBar(new Color(0x5865A8));
        progressCuci = buatProgressBar(new Color(0xD9822B));
        progressKering = buatProgressBar(new Color(0x9C6ADE));
        progressSetrika = buatProgressBar(PRIMARY);
        progressDiantar = buatProgressBar(new Color(0x5865A8));
        lblPersenSelesai = new JLabel("0%");
        lblPersenKiloan = new JLabel("0%");
        lblPersenSatuan = new JLabel("0%");
        lblPersenCampuran = new JLabel("0%");
        lblPersenCuci = new JLabel("0%");
        lblPersenKering = new JLabel("0%");
        lblPersenSetrika = new JLabel("0%");
        lblPersenDiantar = new JLabel("0%");
        panel.add(barisProgress("Tingkat penyelesaian", progressSelesai, lblPersenSelesai));
        panel.add(barisProgress("Status CUCI", progressCuci, lblPersenCuci));
        panel.add(barisProgress("Status KERING", progressKering, lblPersenKering));
        panel.add(barisProgress("Status SETRIKA", progressSetrika, lblPersenSetrika));
        panel.add(barisProgress("Status DIANTAR", progressDiantar, lblPersenDiantar));
        panel.add(barisProgress("Layanan KILOAN", progressKiloan, lblPersenKiloan));
        panel.add(barisProgress("Layanan SATUAN", progressSatuan, lblPersenSatuan));
        panel.add(barisProgress("Layanan CAMPURAN", progressCampuran, lblPersenCampuran));
        return panel;
    }

    private JProgressBar buatProgressBar(Color warna) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(false);
        bar.setForeground(warna);
        bar.setBackground(STRIPE);
        bar.setBorderPainted(false);
        return bar;
    }

    private JPanel barisProgress(String judul, JProgressBar bar, JLabel persentase) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        JLabel label = new JLabel(judul);
        label.setFont(FONT);
        persentase.setFont(FONT_BOLD);
        persentase.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(label, BorderLayout.WEST);
        header.add(persentase, BorderLayout.EAST);
        row.add(header, BorderLayout.NORTH);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    private JPanel panelBertajuk(String judul) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GARIS), " " + judul + " ");
        border.setTitleFont(FONT_BOLD);
        border.setTitleColor(PRIMARY);
        panel.setBorder(BorderFactory.createCompoundBorder(border, new EmptyBorder(4, 10, 10, 10)));
        return panel;
    }

    private JLabel judulHalaman(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(new Color(0x253746));
        return label;
    }

    private JPanel buatFormPesanan() {
        JPanel form = new JPanel(new BorderLayout());
        form.setBackground(Color.WHITE);
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GARIS), " Input Pesanan Baru ");
        tb.setTitleFont(FONT_BOLD);
        tb.setTitleColor(PRIMARY);
        form.setBorder(BorderFactory.createCompoundBorder(tb, new EmptyBorder(4, 10, 10, 10)));

        formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        lblNomorPesanan.setFont(FONT_BOLD);
        lblNomorPesanan.setForeground(PRIMARY);
        fieldNomorPesanan = buatField(new JLabel("ID Pesanan"), lblNomorPesanan);
        tambahBarisForm(fieldNomorPesanan, null);
        fieldPelanggan = buatField(new JLabel("Nama Pelanggan"), tfPelanggan);
        tfPelanggan.setEditable(!customerMode);
        if (customerMode)
            tfPelanggan.setText(userSession.getNamaLengkap());
        fieldTipe = buatField(new JLabel("Tipe Layanan"), cbTipe);
        fieldItem = buatField(new JLabel("Jenis Item"), cbItem);
        fieldKategori = buatField(new JLabel("Rincian Kategori Pakaian"), buatPanelKategori());
        fieldTarif = buatField(lblTarif, tfTarif);
        fieldMetodeAmbil = buatField(new JLabel("Metode Penyerahan"), cbMetodeAmbil);
        fieldAlamatPengiriman = buatField(new JLabel("Alamat Pengiriman"), tfAlamatPengiriman);
        fieldMetodeBayar = buatField(new JLabel("Metode Pembayaran"), cbMetodeBayar);
        JPanel referensi = new JPanel(new BorderLayout(0, 3));
        referensi.setOpaque(false);
        referensi.add(tfReferensiBayar, BorderLayout.CENTER);
        JLabel instruksiBayar = new JLabel(
                "Gunakan kanal resmi laundry; simpan bukti untuk verifikasi admin manual.");
        instruksiBayar.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        instruksiBayar.setForeground(MUTED);
        referensi.add(instruksiBayar, BorderLayout.SOUTH);
        fieldReferensiBayar = buatField(new JLabel("Nomor Referensi / Catatan Transfer"), referensi);

        JPanel isiBerat = new JPanel(new BorderLayout(6, 0));
        isiBerat.setOpaque(false);
        isiBerat.add(tfBerat, BorderLayout.CENTER);
        cbSatuanBerat.setFont(FONT);
        cbSatuanBerat.setPreferredSize(new Dimension(76, 28));
        isiBerat.add(cbSatuanBerat, BorderLayout.EAST);
        fieldTarifItem = buatField(lblTarifItem, tfTarifItem);
        fieldBerat = buatField(lblBerat, isiBerat);
        fieldJumlah = buatField(lblJumlah, tfJumlah);
        form.add(formFields, BorderLayout.CENTER);
        return form;
    }

    private JPanel buatPanelKategori() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        controls.setOpaque(false);
        cbKategori.setFont(FONT);
        cbKategori.setPreferredSize(new Dimension(150, 30));
        spJumlahKategori.setFont(FONT);
        spJumlahKategori.setPreferredSize(new Dimension(72, 30));
        JButton btnTambahKategori = tombol("Tambah", PRIMARY);
        btnTambahKategori.addActionListener(e -> tambahKategoriPakaian());
        JButton btnHapusKategori = tombolSekunder("Hapus");
        btnHapusKategori.addActionListener(e -> hapusKategoriPakaian());
        controls.add(cbKategori);
        controls.add(spJumlahKategori);
        controls.add(btnTambahKategori);
        controls.add(btnHapusKategori);

        tabelKategori.setFont(FONT);
        tabelKategori.setRowHeight(26);
        tabelKategori.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKategori.getTableHeader().setReorderingAllowed(false);
        JScrollPane daftarKategori = new JScrollPane(tabelKategori);
        daftarKategori.setPreferredSize(new Dimension(360, 92));
        daftarKategori.setBorder(BorderFactory.createLineBorder(GARIS));

        lblTotalItemForm.setFont(FONT_BOLD);
        lblTotalItemForm.setForeground(PRIMARY);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(daftarKategori, BorderLayout.CENTER);
        panel.add(lblTotalItemForm, BorderLayout.SOUTH);
        return panel;
    }

    private void tambahKategoriPakaian() {
        String kategori = String.valueOf(cbKategori.getSelectedItem());
        int jumlah = ((Number) spJumlahKategori.getValue()).intValue();
        int rowKategori = -1;
        long jumlahBaru = jumlah;
        for (int row = 0; row < modelKategori.getRowCount(); row++) {
            if (kategori.equals(modelKategori.getValueAt(row, 0))) {
                rowKategori = row;
                jumlahBaru += ((Number) modelKategori.getValueAt(row, 1)).intValue();
                break;
            }
        }
        if (jumlahBaru > Integer.MAX_VALUE) {
            JOptionPane.showMessageDialog(this, "Total jumlah kategori terlalu besar");
            return;
        }
        if (modelKategori.getRowCount() == 0)
            jumlahManual = tfJumlah.getText();
        if (rowKategori < 0)
            modelKategori.addRow(new Object[] { kategori, jumlah });
        else
            modelKategori.setValueAt((int) jumlahBaru, rowKategori, 1);
        perbaruiJumlahKategori();
    }

    private void hapusKategoriPakaian() {
        int row = tabelKategori.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori yang ingin dihapus");
            return;
        }
        modelKategori.removeRow(tabelKategori.convertRowIndexToModel(row));
        perbaruiJumlahKategori();
    }

    private void simpanJumlahManual() {
        if (!memperbaruiJumlahOtomatis && modelKategori.getRowCount() == 0) {
            jumlahManual = tfJumlah.getText();
            perbaruiLabelTotalItem();
        }
    }

    private int totalJumlahKategori() {
        long total = 0;
        for (int row = 0; row < modelKategori.getRowCount(); row++)
            total += ((Number) modelKategori.getValueAt(row, 1)).intValue();
        if (total > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Total jumlah kategori terlalu besar");
        return (int) total;
    }

    private void perbaruiJumlahKategori() {
        int total = totalJumlahKategori();
        String tipe = String.valueOf(cbTipe.getSelectedItem()).toUpperCase(Locale.ROOT);
        boolean memakaiJumlahSatuan = "SATUAN".equals(tipe) || "CAMPURAN".equals(tipe);
        if (!memakaiJumlahSatuan) {
            lblTotalItemForm.setText("Total item: " + total);
            return;
        }
        memperbaruiJumlahOtomatis = true;
        try {
            if (total > 0) {
                tfJumlah.setText(String.valueOf(total));
                tfJumlah.setEditable(false);
            } else {
                tfJumlah.setEditable(true);
                tfJumlah.setText(jumlahManual);
            }
        } finally {
            memperbaruiJumlahOtomatis = false;
        }
        perbaruiLabelTotalItem();
        perbaruiEstimasiTotal();
    }

    private void perbaruiLabelTotalItem() {
        int total = totalJumlahKategori();
        if (total == 0) {
            String tipe = String.valueOf(cbTipe.getSelectedItem()).toUpperCase(Locale.ROOT);
            if ("SATUAN".equals(tipe) || "CAMPURAN".equals(tipe)) {
                try {
                    total = Math.max(0, Integer.parseInt(tfJumlah.getText().trim()));
                } catch (NumberFormatException ex) {
                    total = 0;
                }
            }
        }
        lblTotalItemForm.setText("Total item: " + total);
    }

    private void buatDialogPesanan() {
        dialogPesanan = new JDialog(this, "Buat Pesanan Baru", true);
        dialogPesanan.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(18, 20, 16, 20));
        JScrollPane formScroll = new JScrollPane(buatFormPesanan());
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(Color.WHITE);
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        content.add(formScroll, BorderLayout.CENTER);
        dialogPesanan.setContentPane(content);

        lblEstimasiTotal = new JLabel("Estimasi Total: Rp 0");
        lblEstimasiTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblEstimasiTotal.setForeground(PRIMARY);
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(lblEstimasiTotal, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        JButton btnBatal = tombolSekunder("Batal");
        btnBatal.addActionListener(e -> dialogPesanan.setVisible(false));
        JButton btnSimpan = tombol("Simpan Pesanan", new Color(0x2E9E6B));
        btnSimpan.addActionListener(e -> tambah());
        tombol.add(btnBatal);
        tombol.add(btnSimpan);
        footer.add(tombol, BorderLayout.EAST);
        dialogPesanan.add(footer, BorderLayout.SOUTH);
        dialogPesanan.pack();
        int workAreaHeight = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds().height;
        int width = Math.min(560, Math.max(520, dialogPesanan.getWidth()));
        int height = Math.min(Math.min(620, workAreaHeight - 24),
                Math.max(440, dialogPesanan.getHeight()));
        dialogPesanan.setSize(width, height);
        dialogPesanan.setLocationRelativeTo(this);
    }

    private void pasangPemantauEstimasi(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                bersihkanValidasi(field);
                perbaruiEstimasiTotal();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                bersihkanValidasi(field);
                perbaruiEstimasiTotal();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                bersihkanValidasi(field);
                perbaruiEstimasiTotal();
            }
        });
    }

    private void pasangPemantauValidasi(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                bersihkanValidasi(field);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                bersihkanValidasi(field);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                bersihkanValidasi(field);
            }
        });
    }

    private void tandaiTidakValid(JComponent component) {
        component.putClientProperty("JComponent.outline", "error");
    }

    private void bersihkanValidasi(JComponent component) {
        component.putClientProperty("JComponent.outline", null);
    }

    private void perbaruiEstimasiTotal() {
        if (lblEstimasiTotal == null)
            return;
        if (customerMode) {
            lblEstimasiTotal.setText("Total final dihitung admin setelah penimbangan");
            return;
        }
        String tipe = String.valueOf(cbTipe.getSelectedItem()).toUpperCase(Locale.ROOT);
        double tarif = angkaEstimasi(tfTarif.getText());
        double berat = angkaEstimasi(tfBerat.getText());
        if ("gram".equals(cbSatuanBerat.getSelectedItem()))
            berat /= 1000.0;
        double jumlah = angkaEstimasi(tfJumlah.getText());
        double total = 0;
        if ("KILOAN".equals(tipe))
            total = tarif * berat;
        else if ("SATUAN".equals(tipe))
            total = tarif * jumlah;
        else if ("CAMPURAN".equals(tipe))
            total = tarif * berat + angkaEstimasi(tfTarifItem.getText()) * jumlah;
        lblEstimasiTotal.setText("Estimasi Total: Rp " + rupiah.format(total));
    }

    private double angkaEstimasi(String teks) {
        try {
            double nilai = Double.parseDouble(teks.trim().replace(',', '.'));
            return Double.isFinite(nilai) && nilai > 0 ? nilai : 0;
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private JPanel buatTombolAksiAktif() {
        JPanel panel = new JPanel(new GridLayout(0, 5, 8, 6));
        panel.setOpaque(false);
        JButton btnLanjut = tombol("Lanjut Tahap", new Color(0xF2A93B));
        JButton btnCetak = tombol("Cetak Struk", new Color(0x5865A8));
        JButton btnHapus = tombol("Hapus", new Color(0xD64545));
        JButton btnBatalkan = tombol("Batalkan Pesanan", new Color(0xC24141));
        JButton btnReturn = tombol("Catat Return", new Color(0x9C6ADE));
        btnLanjut.addActionListener(e -> lanjutTahap());
        btnCetak.addActionListener(e -> cetakStruk());
        btnHapus.addActionListener(e -> hapus());
        btnBatalkan.addActionListener(e -> batalkanPesanan());
        btnReturn.addActionListener(e -> catatReturn());
        JButton btnTimbang = tombol("Timbang & Hitung", new Color(0xD9822B));
        btnTimbang.addActionListener(e -> timbangDanHitung());
        JButton btnLunas = tombol("Verifikasi Lunas", new Color(0x2E9E6B));
        btnLunas.addActionListener(e -> verifikasiLunas());
        aturTombolLunas(btnLunas, tabel, model);
        panel.add(btnTimbang);
        panel.add(btnLunas);
        panel.add(btnLanjut);
        panel.add(btnBatalkan);
        panel.add(btnReturn);
        panel.add(btnCetak);
        panel.add(btnHapus);
        return panel;
    }

    private JPanel buatTombolAksiPelanggan() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        panel.setOpaque(false);
        JButton btnBayar = tombol("Bayar Sekarang", new Color(0x25845D));
        btnBayar.addActionListener(e -> bayarSekarang());
        JButton btnFavorit = tombol("Tandai Favorit", new Color(0xD64576));
        btnFavorit.addActionListener(e -> tandaiFavorit());
        JButton btnPesanLagi = tombol("Pesan Lagi", new Color(0x25845D));
        btnPesanLagi.addActionListener(e -> pesanLagi());
        JButton btnPesanan = tombol("Bukti Pesanan", new Color(0x5865A8));
        JButton btnPembayaran = tombol("Bukti Pembayaran", new Color(0x2E9E6B));
        JButton btnBuat = tombol("Buat Pesanan Baru", PRIMARY);
        btnBuat.addActionListener(e -> bukaFormPesananBaru());
        btnPesanan.addActionListener(e -> tampilkanBuktiTerpilih(false));
        btnPembayaran.addActionListener(e -> tampilkanBuktiTerpilih(true));
        panel.add(btnBuat);
        panel.add(btnBayar);
        panel.add(btnFavorit);
        panel.add(btnPesanLagi);
        panel.add(btnPesanan);
        panel.add(btnPembayaran);
        return panel;
    }

    private JPanel buatTombolAksiPencarian() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JButton btnKembali = tombolSekunder("Kembali ke Daftar Utama");
        btnKembali.addActionListener(e -> {
            tfCari.setText("");
            tampilkanHalaman(PAGE_ACTIVE);
        });
        JPanel aksi = new JPanel(new GridLayout(0, 5, 8, 6));
        aksi.setOpaque(false);
        JButton btnLanjut = tombol("Lanjut Tahap", new Color(0xF2A93B));
        JButton btnCetak = tombol("Cetak Struk", new Color(0x5865A8));
        JButton btnHapus = tombol("Hapus", new Color(0xD64545));
        btnLanjut.addActionListener(e -> lanjutTahap());
        btnCetak.addActionListener(e -> cetakStruk());
        btnHapus.addActionListener(e -> hapus());
        JButton btnTimbang = tombol("Timbang & Hitung", new Color(0xD9822B));
        btnTimbang.addActionListener(e -> timbangDanHitung());
        JButton btnLunas = tombol("Verifikasi Lunas", new Color(0x2E9E6B));
        btnLunas.addActionListener(e -> verifikasiLunas());
        aturTombolLunas(btnLunas, tabelPencarian, modelPencarian);
        aksi.add(btnTimbang);
        aksi.add(btnLunas);
        aksi.add(btnLanjut);
        aksi.add(btnCetak);
        aksi.add(btnHapus);
        panel.add(btnKembali, BorderLayout.WEST);
        panel.add(aksi, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatTombolAksiRiwayat() {
        JPanel panel = new JPanel(new GridLayout(0, 5, 8, 6));
        panel.setOpaque(false);
        JButton btnCetak = tombol("Cetak Struk", new Color(0x5865A8));
        JButton btnHapus = tombol("Hapus", new Color(0xD64545));
        JButton btnTimbang = tombol("Timbang & Hitung", new Color(0xD9822B));
        JButton btnLunas = tombol("Verifikasi Lunas", new Color(0x2E9E6B));
        btnCetak.addActionListener(e -> cetakStruk());
        btnHapus.addActionListener(e -> hapus());
        btnTimbang.addActionListener(e -> timbangDanHitung());
        btnLunas.addActionListener(e -> verifikasiLunas());
        aturTombolLunas(btnLunas, tabelRiwayat, modelRiwayat);
        panel.add(btnTimbang);
        panel.add(btnLunas);
        panel.add(btnCetak);
        panel.add(btnHapus);
        return panel;
    }

    private void aturTombolLunas(JButton button, JTable table, DefaultTableModel data) {
        button.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting())
                return;
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) {
                button.setEnabled(false);
                return;
            }
            int row = table.convertRowIndexToModel(selectedRow);
            double total = ((Number) data.getValueAt(row, 6)).doubleValue();
            boolean belumLunas = !"LUNAS".equalsIgnoreCase(String.valueOf(data.getValueAt(row, 20)));
            button.setEnabled(total > 0 && belumLunas);
        });
    }

    private DefaultTableModel buatModel() {
        return new DefaultTableModel(KOLOM_TABEL, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                switch (column) {
                    case 0:
                    case 1:
                    case 13:
                    case 16:
                    case 22:
                        return Integer.class;
                    case 6:
                    case 10:
                    case 11:
                    case 12:
                        return Double.class;
                    case 8:
                    case 9:
                        return Timestamp.class;
                    default:
                        return String.class;
                }
            }
        };
    }

    private JScrollPane buatPanelTabel(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(GARIS));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return scroll;
    }

    private JPanel buatField(JLabel label, JComponent isi) {
        JPanel field = new JPanel(new BorderLayout(0, 3));
        field.setOpaque(false);
        label.setFont(FONT);
        isi.setFont(FONT);
        if (isi instanceof JTextField || isi instanceof JComboBox || isi instanceof JSpinner) {
            Dimension preferred = isi.getPreferredSize();
            isi.setPreferredSize(new Dimension(preferred.width, 34));
        }
        field.add(label, BorderLayout.NORTH);
        field.add(isi, BorderLayout.CENTER);
        return field;
    }

    private void tambahBarisForm(JComponent kiri, JComponent kanan) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = barisFormFields++;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTH;
        constraints.insets = new Insets(5, 6, 5, 6);
        constraints.gridx = 0;
        constraints.gridwidth = kanan == null ? 2 : 1;
        constraints.weightx = kanan == null ? 1 : 0.5;
        formFields.add(kiri, constraints);
        if (kanan != null) {
            constraints.gridx = 1;
            constraints.gridwidth = 1;
            formFields.add(kanan, constraints);
        }
    }

    private int tambahBarisInput(JPanel panel, int row, String label, JComponent input) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = row;
        constraints.insets = new Insets(5, 6, 5, 6);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.gridx = 0;
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        if (input instanceof JTextField || input instanceof JComboBox || input instanceof JSpinner) {
            Dimension preferred = input.getPreferredSize();
            input.setPreferredSize(new Dimension(preferred.width, 34));
        }
        panel.add(input, constraints);
        return row + 1;
    }

    private void perbaruiFormLayanan() {
        Object value = cbTipe.getSelectedItem();
        String tipe = value == null ? "" : value.toString().trim().toUpperCase(Locale.ROOT);
        boolean kiloan = "KILOAN".equals(tipe);
        boolean satuan = "SATUAN".equals(tipe);
        boolean campuran = "CAMPURAN".equals(tipe);

        String itemSaatIni = cbItem.getEditor().getItem() == null
                ? ""
                : cbItem.getEditor().getItem().toString().trim();
        String[] opsiBaru = kiloan ? ITEM_KILOAN : ITEM_SATUAN;
        if (!Arrays.equals(opsiItemAktif, opsiBaru)) {
            cbItem.removeAllItems();
            for (String item : opsiBaru)
                cbItem.addItem(item);

            if (itemSaatIni.isEmpty()) {
                cbItem.setSelectedIndex(0);
            } else if (Arrays.asList(opsiBaru).contains(itemSaatIni)) {
                cbItem.setSelectedItem(itemSaatIni);
            } else {
                cbItem.setSelectedIndex(0);
                cbItem.getEditor().setItem(itemSaatIni);
            }
            opsiItemAktif = opsiBaru;
        }

        lblTarif.setText(satuan ? "Tarif item (Rp)"
                : (campuran ? "Tarif Kiloan/kg (Rp)" : "Tarif/kg (Rp)"));
        lblTarifItem.setText("Tarif Satuan/item (Rp)");
        lblBerat.setText(campuran ? "Berat Kiloan" : "Berat");
        lblJumlah.setText(campuran ? "Jumlah Item Satuan" : "Jumlah item");
        formFields.removeAll();
        barisFormFields = 0;
        tambahBarisForm(fieldNomorPesanan, customerMode ? null : fieldPelanggan);
        tambahBarisForm(fieldTipe, fieldItem);
        tambahBarisForm(fieldKategori, null);
        if (!customerMode) {
            tambahBarisForm(fieldTarif, (kiloan || campuran) ? fieldBerat : null);
            if (satuan || campuran)
                tambahBarisForm(fieldJumlah, campuran ? fieldTarifItem : null);
        }
        tambahBarisForm(fieldMetodeAmbil, fieldAlamatPengiriman);
        if ("QRIS/TRANSFER".equals(cbMetodeBayar.getSelectedItem()))
            tambahBarisForm(fieldMetodeBayar, fieldReferensiBayar);
        else
            tambahBarisForm(fieldMetodeBayar, null);
        formFields.revalidate();
        formFields.repaint();
        perbaruiJumlahKategori();
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(FONT_BOLD);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setMargin(new Insets(7, 12, 7, 12));
        b.setMinimumSize(new Dimension(88, 38));
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton tombolSekunder(String teks) {
        JButton button = tombol(teks, Color.WHITE);
        button.setForeground(NAVY);
        button.setBorderPainted(true);
        button.setBorder(new LineBorder(GARIS, 1, true));
        return button;
    }

    private JPanel kartu(String judul, JLabel nilai, Color warna) {
        JPanel k = new JPanel(new BorderLayout());
        k.setBackground(Color.WHITE);
        k.setPreferredSize(new Dimension(150, 88));
        k.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, warna),
                        new EmptyBorder(12, 16, 12, 16))));
        JLabel t = new JLabel(judul);
        t.setFont(FONT);
        t.setForeground(new Color(0x6B7785));
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nilai.setForeground(warna);
        k.add(t, BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    private JTable buatTabel(DefaultTableModel tableModel) {
        JTable table = new JTable(tableModel) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (tableModel.getRowCount() != 0)
                    return;
                String title = "Belum ada pesanan";
                String detail = tableModel == modelRiwayat
                        ? "Pesanan yang selesai akan tampil di sini."
                        : (tableModel == modelPencarian
                                ? "Coba kata kunci lain atau periksa kembali nama pelanggan."
                                : "Buat pesanan baru untuk mulai mengelola transaksi.");
                graphics.setColor(new Color(0x334155));
                graphics.setFont(FONT_BOLD);
                FontMetrics titleMetrics = graphics.getFontMetrics();
                graphics.drawString(title, (getWidth() - titleMetrics.stringWidth(title)) / 2,
                        getHeight() / 2 - 8);
                graphics.setColor(MUTED);
                graphics.setFont(FONT);
                FontMetrics detailMetrics = graphics.getFontMetrics();
                graphics.drawString(detail, (getWidth() - detailMetrics.stringWidth(detail)) / 2,
                        getHeight() / 2 + 18);
            }
        };
        table.setFont(FONT);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(0xD5EFEB));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBackground(PRIMARY);
        header.setOpaque(true);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
                setHorizontalAlignment(CENTER);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setBackground(PRIMARY);
                setForeground(Color.WHITE);
                setFont(FONT_BOLD);
                return this;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                Object tampil = v;
                int modelColumn = t.convertColumnIndexToModel(c);
                if (modelColumn == 6 && v instanceof Number) {
                    tampil = "Rp " + rupiah.format(((Number) v).doubleValue());
                } else if (v instanceof java.util.Date) {
                    tampil = fmtTanggal.format((java.util.Date) v);
                }
                super.getTableCellRendererComponent(t, tampil, sel, false, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(modelColumn == 6 ? RIGHT
                        : (modelColumn == 2 || modelColumn == 4 || modelColumn == 5
                                || modelColumn == 15 ? LEFT : CENTER));
                if (!sel) {
                    Color deadlineColor = warnaTenggat(tableModel, t.convertRowIndexToModel(r));
                    setBackground(deadlineColor != null ? deadlineColor
                            : (r % 2 == 0 ? Color.WHITE : STRIPE));
                    setForeground(Color.BLACK);
                    setFont(FONT);
                    if (modelColumn == 7 && v != null) {
                        setFont(FONT_BOLD);
                        switch (v.toString().toUpperCase(Locale.ROOT)) {
                            case "CUCI":
                                setForeground(new Color(0xD9822B));
                                break;
                            case "KERING":
                                setForeground(new Color(0x9C6ADE));
                                break;
                            case "SETRIKA":
                                setForeground(PRIMARY);
                                break;
                            case "DIANTAR":
                                setForeground(new Color(0x5865A8));
                                break;
                            case "SELESAI":
                                setForeground(new Color(0x2E9E6B));
                                break;
                            default:
                                break;
                        }
                    }
                    if (modelColumn == 23 && "♥".equals(v)) {
                        setForeground(new Color(0xD64576));
                        setFont(FONT_BOLD);
                    }
                }
                return this;
            }
        });

        for (int i = table.getColumnCount() - 1; i >= 0; i--) {
            int modelColumn = table.getColumnModel().getColumn(i).getModelIndex();
            if (modelColumn == 0 || modelColumn == 10 || modelColumn == 11
                    || modelColumn == 12 || modelColumn == 13
                    || modelColumn == 17 || modelColumn == 18 || modelColumn == 19
                    || modelColumn == 20 || modelColumn == 21) {
                table.removeColumn(table.getColumnModel().getColumn(i));
            }
        }
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            if (table.getColumnModel().getColumn(i).getModelIndex() == 14) {
                table.moveColumn(i, 1);
                break;
            }
        }
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            if (table.getColumnModel().getColumn(i).getModelIndex() == 7) {
                table.getColumnModel().getColumn(i).setCellRenderer(new StatusBadgeRenderer());
                break;
            }
        }
        int[] lebarKolom = { 48, 165, 155, 100, 130, 135, 125, 94, 145, 145, 200, 80, 115, 55 };
        for (int i = 0; i < lebarKolom.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
            table.getColumnModel().getColumn(i).setMinWidth(i == 0 ? 42 : 78);
        }
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        return table;
    }

    private JTable buatTabelTerbaru() {
        JTable table = new JTable(modelTerbaru) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (modelTerbaru.getRowCount() != 0)
                    return;
                String message = "Belum ada transaksi terbaru";
                graphics.setColor(MUTED);
                graphics.setFont(FONT);
                FontMetrics metrics = graphics.getFontMetrics();
                graphics.drawString(message,
                        (getWidth() - metrics.stringWidth(message)) / 2, getHeight() / 2);
            }
        };
        table.setFont(FONT);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                Object tampil = value;
                int modelColumn = t.convertColumnIndexToModel(column);
                if (modelColumn == 3 && value instanceof Number)
                    tampil = "Rp " + rupiah.format(((Number) value).doubleValue());
                super.getTableCellRendererComponent(t, tampil, selected, false, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setBackground(selected ? new Color(0xB9DCEB)
                        : (row % 2 == 0 ? Color.WHITE : STRIPE));
                setForeground(new Color(0x253746));
                setHorizontalAlignment(modelColumn == 3 ? RIGHT
                        : (modelColumn == 1 ? LEFT : CENTER));
                return this;
            }
        });
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_BOLD);
        header.setOpaque(true);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());
        return table;
    }

    private class StatusBadgeRenderer extends DefaultTableCellRenderer {
        StatusBadgeRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            Color[] warna = warnaStatus(String.valueOf(value));
            setForeground(warna[0]);
            setBackground(warna[1]);
            setFont(FONT_BOLD);
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(warna[2], 1, true), new EmptyBorder(3, 8, 3, 8)));
            return this;
        }
    }

    private Color[] warnaStatus(String status) {
        switch (status.toUpperCase(Locale.ROOT)) {
            case "CUCI":
                return new Color[] { new Color(0xA65F00), new Color(0xFFF0D6), new Color(0xE8C994) };
            case "KERING":
                return new Color[] { new Color(0x7954B3), new Color(0xF1EAFE), new Color(0xD5C5F2) };
            case "SETRIKA":
                return new Color[] { PRIMARY, STRIPE, new Color(0xB9DCEB) };
            case "DIANTAR":
                return new Color[] { new Color(0x5865A8), new Color(0xEBEDFA), new Color(0xC9CEEE) };
            case "SIAP DIAMBIL":
                return new Color[] { new Color(0x237A50), new Color(0xE7F5EC), new Color(0xB9E2C8) };
            case "SELESAI":
                return new Color[] { new Color(0x237A50), new Color(0xE7F5EC), new Color(0xB9E2C8) };
            case "DIBATALKAN":
                return new Color[] { DANGER, new Color(0xFCE8E8), new Color(0xE7B8B8) };
            default:
                return new Color[] { Color.DARK_GRAY, new Color(0xF0F0F0), GARIS };
        }
    }

    private void muatData() {
        model.setRowCount(0);
        modelRiwayat.setRowCount(0);
        modelDibatalkan.setRowCount(0);
        modelTerbaru.setRowCount(0);
        daftarLayanan.clear();
        if (customerMode) {
            lblTimelinePesanan.setText("Pilih pesanan untuk melihat tahapan cucian.");
            for (int i = 0; i < lblTimelineAngka.length; i++) {
                if (lblTimelineAngka[i] != null) {
                    lblTimelineAngka[i].setBackground(new Color(0xE2E8F0));
                    lblTimelineAngka[i].setForeground(MUTED);
                    lblTimelineNama[i].setForeground(MUTED);
                }
            }
        }
        int nomorAktif = 1;
        int nomorRiwayat = 1;
        int nomorDibatalkan = 1;
        int jumlahSelesai = 0;
        int kiloan = 0;
        int satuan = 0;
        int campuran = 0;

        String sql;
        try (Connection c = KoneksiDatabase.getConnection()) {
            if (!hasNomorPesananColumn(c))
                throw new SQLException("Kolom nomor_pesanan belum tersedia. Jalankan database_migration.sql.");
            if (!hasPaymentAndDeliveryColumns(c) || !hasRecycleColumns(c))
                throw new SQLException("Kolom tahap 4 belum tersedia. Jalankan database_migration.sql.");
            if (!hasFavoriteColumn(c))
                throw new SQLException("Kolom is_favorit belum tersedia. Jalankan database_migration.sql.");
            boolean adaTarifItem = hasTarifItemColumn(c);
            sql = "SELECT p.id_pesanan, p.nomor_pesanan, pl.nama, p.tipe_layanan, p.jenis_item, p.berat, "
                    + "p.jumlah, p.tarif, " + (adaTarifItem ? "p.tarif_item" : "NULL")
                    + " AS tarif_item, p.status, p.tanggal_masuk, p.estimasi_selesai, "
                    + "p.total_harga, p.metode_ambil, p.alamat_pengiriman, p.metode_bayar, "
                    + "p.status_bayar, p.referensi_bayar, p.jumlah_return, p.is_favorit, "
                    + "dp.detail_kategori, COALESCE(dp.total_kategori, p.jumlah, 0) AS total_item "
                    + "FROM pesanan p JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan "
                    + "LEFT JOIN (SELECT id_pesanan, "
                    + "GROUP_CONCAT(CONCAT(kategori, ': ', jumlah) ORDER BY kategori SEPARATOR ', ') "
                    + "AS detail_kategori, SUM(jumlah) AS total_kategori "
                    + "FROM detail_pakaian GROUP BY id_pesanan) dp ON dp.id_pesanan = p.id_pesanan "
                    + "WHERE p.is_deleted = 0 "
                    + (customerMode ? "AND p.id_pelanggan = ? " : "")
                    + "ORDER BY p.id_pesanan DESC";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                if (customerMode)
                    ps.setInt(1, userSession.getIdPelanggan());
                try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LayananLaundry layanan = layananDariBaris(rs);
                    daftarLayanan.add(layanan);
                    String status = rs.getString("status");
                    String tipe = rs.getString("tipe_layanan").trim().toUpperCase(Locale.ROOT);
                    Object[] row = barisTabel(rs, 0, layanan);
                    if ("SELESAI".equalsIgnoreCase(status))
                        jumlahSelesai++;
                    if ("KILOAN".equals(tipe))
                        kiloan++;
                    else if ("SATUAN".equals(tipe))
                        satuan++;
                    else if ("CAMPURAN".equals(tipe))
                        campuran++;
                    if ("SELESAI".equalsIgnoreCase(status) && !customerMode) {
                        row[1] = nomorRiwayat++;
                        modelRiwayat.addRow(row);
                    } else if ("DIBATALKAN".equalsIgnoreCase(status) && !customerMode) {
                        row[1] = nomorDibatalkan++;
                        modelDibatalkan.addRow(row);
                    } else {
                        row[1] = nomorAktif++;
                        model.addRow(row);
                    }
                    if (!customerMode && modelTerbaru.getRowCount() < 5) {
                        modelTerbaru.addRow(new Object[] {
                                rs.getString("nomor_pesanan"), rs.getString("nama"),
                                tipe, rs.getDouble("total_harga"), status
                        });
                    }
                }
                }
            }
            if (!customerMode) {
                muatPelangganAktif(c);
                perbaruiJumlahSampah(c);
            }
        } catch (SQLException | IllegalArgumentException ex) {
            pesan(ex);
        }
        muatRingkasan(jumlahSelesai, kiloan, satuan, campuran);
        if (customerMode)
            perbaruiNotifikasiPelanggan();
        else
            perbaruiBadgePerhatian();
    }

    private void muatUlangTampilan() {
        muatData();
        if (!customerMode && PAGE_TRASH.equals(halamanSaatIni))
            muatSampah();
        if (PAGE_SEARCH.equals(halamanSaatIni) && !kataKunciPelanggan.isEmpty())
            cariPelanggan(kataKunciPelanggan);
    }

    private void muatPelangganAktif(Connection connection) throws SQLException {
        modelPelanggan.setRowCount(0);
        String sql = "SELECT pl.id_pelanggan, pl.nama, pl.no_hp, pl.alamat, "
                + "COUNT(CASE WHEN p.is_deleted=0 THEN p.id_pesanan END) AS jumlah_pesanan "
                + "FROM pelanggan pl LEFT JOIN pesanan p ON p.id_pelanggan=pl.id_pelanggan "
                + "WHERE pl.is_deleted=0 GROUP BY pl.id_pelanggan, pl.nama, pl.no_hp, pl.alamat "
                + "ORDER BY pl.nama";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next())
                modelPelanggan.addRow(new Object[] {
                        result.getInt("id_pelanggan"), result.getString("nama"),
                        result.getString("no_hp"), result.getString("alamat"),
                        result.getInt("jumlah_pesanan")
                });
        }
    }

    private void muatSampah() {
        if (customerMode)
            return;
        try {
            bersihkanSampahOtomatis();
            try (Connection connection = KoneksiDatabase.getConnection()) {
                modelSampahPesanan.setRowCount(0);
                modelSampahPelanggan.setRowCount(0);
                muatPesananSampah(connection);
                muatPelangganSampah(connection);
                perbaruiJumlahSampah(connection);
            }
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void muatPesananSampah(Connection connection) throws SQLException {
        String sql = sqlPesananUntukDaftar() + " WHERE p.is_deleted=1 ORDER BY p.deleted_at DESC";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            int rowNumber = 1;
            while (result.next())
                modelSampahPesanan.addRow(barisTabel(result, rowNumber++, layananDariBaris(result)));
        }
    }

    private String sqlPesananUntukDaftar() {
        return "SELECT p.id_pesanan, p.nomor_pesanan, pl.nama, p.tipe_layanan, p.jenis_item, p.berat, "
                + "p.jumlah, p.tarif, p.tarif_item, p.status, p.tanggal_masuk, p.estimasi_selesai, "
                + "p.total_harga, p.metode_ambil, p.alamat_pengiriman, p.metode_bayar, "
                + "p.status_bayar, p.referensi_bayar, p.jumlah_return, p.is_favorit, p.deleted_at, "
                + "dp.detail_kategori, COALESCE(dp.total_kategori, p.jumlah, 0) AS total_item "
                + "FROM pesanan p JOIN pelanggan pl ON p.id_pelanggan=pl.id_pelanggan "
                + "LEFT JOIN (SELECT id_pesanan, "
                + "GROUP_CONCAT(CONCAT(kategori, ': ', jumlah) ORDER BY kategori SEPARATOR ', ') AS detail_kategori, "
                + "SUM(jumlah) AS total_kategori FROM detail_pakaian GROUP BY id_pesanan) dp "
                + "ON dp.id_pesanan=p.id_pesanan";
    }

    private void muatPelangganSampah(Connection connection) throws SQLException {
        String sql = "SELECT id_pelanggan, nama, no_hp, alamat, deleted_at "
                + "FROM pelanggan WHERE is_deleted=1 ORDER BY deleted_at DESC";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next())
                modelSampahPelanggan.addRow(new Object[] {
                        result.getInt("id_pelanggan"), result.getString("nama"),
                        result.getString("no_hp"), result.getString("alamat"),
                        result.getTimestamp("deleted_at")
                });
        }
    }

    private void perbaruiJumlahSampah(Connection connection) throws SQLException {
        long pesanan = hitungSampah(connection, "pesanan");
        long pelanggan = hitungSampah(connection, "pelanggan");
        lblHitungSampah.setText(pesanan + " pesanan, " + pelanggan + " pelanggan");
        String title = "Riwayat Sampah (" + (pesanan + pelanggan) + ")";
        if (navSampah != null)
            navSampah.setText(title);
        if (tabStatus != null && !customerMode && tabStatus.getTabCount() > 3)
            tabStatus.setTitleAt(3, title);
    }

    private long hitungSampah(Connection connection, String table) throws SQLException {
        if (!"pesanan".equals(table) && !"pelanggan".equals(table))
            throw new IllegalArgumentException("Tabel sampah tidak dikenal.");
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(
                        "SELECT COUNT(*) FROM " + table + " WHERE is_deleted=1")) {
            result.next();
            return result.getLong(1);
        }
    }

    private void bersihkanSampahOtomatis() {
        if (lblInfoSampah != null)
            lblInfoSampah.setText("Info: Data di sampah otomatis terhapus permanen setelah 30 hari "
                    + "atau jika kapasitas melebihi 20 item.");
        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                for (int pass = 0; pass < 2; pass++) {
                    boolean deleted = false;
                    for (TrashEntry entry : bacaItemSampah(connection, true)) {
                        if (hapusItemSampahOtomatis(connection, entry)) {
                            deleted = true;
                            AuthService.catatLog(connection, userSession, "AUTO_PURGE",
                                    (entry.pesanan ? "Pesanan" : "Pelanggan")
                                            + " ID " + entry.id + " dihapus setelah lebih dari 30 hari.");
                        }
                    }
                    if (!deleted)
                        break;
                }

                long count = hitungSampah(connection, "pesanan")
                        + hitungSampah(connection, "pelanggan");
                if (count > 20) {
                    for (TrashEntry entry : bacaItemSampah(connection, false)) {
                        if (count <= 20)
                            break;
                        if (hapusItemSampahOtomatis(connection, entry)) {
                            count--;
                            AuthService.catatLog(connection, userSession, "AUTO_PURGE",
                                    (entry.pesanan ? "Pesanan" : "Pelanggan")
                                            + " ID " + entry.id + " dihapus untuk batas kapasitas sampah.");
                        }
                    }
                }
                connection.commit();
                if (count > 20 && lblInfoSampah != null)
                    lblInfoSampah.setText("Sebagian pelanggan masih terhubung ke pesanan atau akun login; "
                            + "data dipertahankan agar transaksi dan akun tidak rusak.");
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private List<TrashEntry> bacaItemSampah(Connection connection, boolean expiredOnly) throws SQLException {
        String cutoff = expiredOnly ? " WHERE deleted_at < DATE_SUB(NOW(), INTERVAL 30 DAY)" : "";
        String sql = "SELECT jenis, id_item FROM ("
                + "SELECT 'PESANAN' AS jenis, id_pesanan AS id_item, deleted_at "
                + "FROM pesanan WHERE is_deleted=1"
                + " UNION ALL SELECT 'PELANGGAN', id_pelanggan, deleted_at "
                + "FROM pelanggan WHERE is_deleted=1) sampah"
                + cutoff
                + " ORDER BY deleted_at IS NULL DESC, deleted_at ASC, jenis ASC, id_item ASC";
        List<TrashEntry> entries = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next())
                entries.add(new TrashEntry("PESANAN".equals(result.getString("jenis")),
                        result.getInt("id_item")));
        }
        return entries;
    }

    private boolean hapusItemSampahOtomatis(Connection connection, TrashEntry entry) throws SQLException {
        String sql = entry.pesanan
                ? "DELETE FROM pesanan WHERE id_pesanan=? AND is_deleted=1 "
                : "DELETE FROM pelanggan WHERE id_pelanggan=? AND is_deleted=1 "
                        + "AND NOT EXISTS (SELECT 1 FROM pesanan WHERE id_pelanggan=?) "
                        + "AND NOT EXISTS (SELECT 1 FROM users WHERE id_pelanggan=?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entry.id);
            if (!entry.pesanan) {
                statement.setInt(2, entry.id);
                statement.setInt(3, entry.id);
            }
            return statement.executeUpdate() == 1;
        }
    }

    private static final class TrashEntry {
        private final boolean pesanan;
        private final int id;

        private TrashEntry(boolean pesanan, int id) {
            this.pesanan = pesanan;
            this.id = id;
        }
    }

    private void pulihkanSampah(JTable table, boolean pesanan) {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data sampah yang akan dipulihkan.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        int id = ((Number) (pesanan ? modelSampahPesanan : modelSampahPelanggan)
                .getValueAt(row, 0)).intValue();
        String sql = pesanan
                ? "UPDATE pesanan SET is_deleted=0, deleted_at=NULL WHERE id_pesanan=? AND is_deleted=1"
                : "UPDATE pelanggan SET is_deleted=0, deleted_at=NULL WHERE id_pelanggan=? AND is_deleted=1";
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 1)
                throw new SQLException("Data tidak ditemukan di sampah atau sudah dipulihkan.");
            AuthService.catatLog(connection, userSession, "PULIHKAN_SAMPAH",
                    (pesanan ? "Pesanan" : "Pelanggan") + " ID " + id + " dipulihkan.");
            muatUlangTampilan();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void hapusPermanen(JTable table, boolean pesanan) {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data sampah yang akan dihapus permanen.");
            return;
        }
        DefaultTableModel data = pesanan ? modelSampahPesanan : modelSampahPelanggan;
        int row = table.convertRowIndexToModel(selected);
        int id = ((Number) data.getValueAt(row, 0)).intValue();
        if (JOptionPane.showConfirmDialog(this,
                "Data ini akan dihapus permanen dan tidak dapat dipulihkan. Lanjutkan?",
                "Konfirmasi Hapus Permanen", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION)
            return;
        String sql = pesanan
                ? "DELETE FROM pesanan WHERE id_pesanan=? AND is_deleted=1"
                : "DELETE FROM pelanggan WHERE id_pelanggan=? AND is_deleted=1 "
                        + "AND NOT EXISTS (SELECT 1 FROM pesanan WHERE id_pelanggan=?) "
                        + "AND NOT EXISTS (SELECT 1 FROM users WHERE id_pelanggan=?)";
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            if (!pesanan) {
                statement.setInt(2, id);
                statement.setInt(3, id);
            }
            if (statement.executeUpdate() != 1) {
                JOptionPane.showMessageDialog(this,
                        "Pelanggan masih memiliki pesanan atau akun login. Data dipertahankan agar transaksi dan akun tidak rusak.");
                return;
            }
            AuthService.catatLog(connection, userSession, "HAPUS_PERMANEN",
                    (pesanan ? "Pesanan" : "Pelanggan") + " ID " + id + " dihapus permanen.");
            muatUlangTampilan();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void kosongkanSampah() {
        if (JOptionPane.showConfirmDialog(this,
                "Semua pesanan sampah akan dihapus permanen. Lanjutkan?",
                "Konfirmasi Kosongkan Sampah", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION)
            return;
        JTextField confirmation = new JTextField(16);
        confirmation.setPreferredSize(new Dimension(confirmation.getPreferredSize().width, 34));
        JPanel confirmPanel = new JPanel(new GridBagLayout());
        tambahBarisInput(confirmPanel, 0, "Ketik KOSONGKAN untuk konfirmasi:", confirmation);
        if (JOptionPane.showConfirmDialog(this, confirmPanel, "Konfirmasi Kedua",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION
                || !"KOSONGKAN".equals(confirmation.getText()))
            return;
        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (Statement statement = connection.createStatement()) {
                    int orders = statement.executeUpdate("DELETE FROM pesanan WHERE is_deleted=1");
                    int customers = statement.executeUpdate("DELETE FROM pelanggan WHERE is_deleted=1 "
                            + "AND NOT EXISTS (SELECT 1 FROM pesanan WHERE id_pelanggan=pelanggan.id_pelanggan) "
                            + "AND NOT EXISTS (SELECT 1 FROM users WHERE id_pelanggan=pelanggan.id_pelanggan)");
                    AuthService.catatLog(connection, userSession, "KOSONGKAN_SAMPAH",
                            orders + " pesanan dan " + customers + " pelanggan dihapus permanen.");
                }
                connection.commit();
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
            muatUlangTampilan();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void cariPelanggan() {
        cariPelanggan(tfCari.getText());
    }

    private void cariPelanggan(String teks) {
        if (customerMode) {
            JOptionPane.showMessageDialog(this, "Pencarian pelanggan hanya tersedia untuk admin.");
            return;
        }
        String keyword = teks == null ? "" : teks.trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan nama pelanggan atau ID pesanan untuk mencari");
            return;
        }
        kataKunciPelanggan = keyword;
        modelPencarian.setRowCount(0);
        String sql;
        try (Connection c = KoneksiDatabase.getConnection()) {
            if (!hasNomorPesananColumn(c))
                throw new SQLException("Kolom nomor_pesanan belum tersedia. Jalankan database_migration.sql.");
            if (!hasPaymentAndDeliveryColumns(c))
                throw new SQLException("Kolom pembayaran/penyerahan belum tersedia. Jalankan database_migration.sql.");
            if (!hasRecycleColumns(c))
                throw new SQLException("Kolom sampah/return belum tersedia. Jalankan database_migration.sql.");
            boolean adaTarifItem = hasTarifItemColumn(c);
            sql = "SELECT p.id_pesanan, p.nomor_pesanan, pl.nama, p.tipe_layanan, p.jenis_item, p.berat, "
                    + "p.jumlah, p.tarif, " + (adaTarifItem ? "p.tarif_item" : "NULL")
                    + " AS tarif_item, p.status, p.tanggal_masuk, p.estimasi_selesai, "
                    + "p.total_harga, p.metode_ambil, p.alamat_pengiriman, p.metode_bayar, "
                    + "p.status_bayar, p.referensi_bayar, p.jumlah_return, p.is_favorit, "
                    + "dp.detail_kategori, COALESCE(dp.total_kategori, p.jumlah, 0) AS total_item "
                    + "FROM pesanan p JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan "
                    + "LEFT JOIN (SELECT id_pesanan, "
                    + "GROUP_CONCAT(CONCAT(kategori, ': ', jumlah) ORDER BY kategori SEPARATOR ', ') "
                    + "AS detail_kategori, SUM(jumlah) AS total_kategori "
                    + "FROM detail_pakaian GROUP BY id_pesanan) dp ON dp.id_pesanan = p.id_pesanan "
                    + "WHERE p.is_deleted=0 AND (pl.nama LIKE ? OR p.nomor_pesanan LIKE ?) "
                    + "ORDER BY p.id_pesanan DESC";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LayananLaundry layanan = layananDariBaris(rs);
                        modelPencarian.addRow(barisTabel(rs, modelPencarian.getRowCount() + 1, layanan));
                    }
                }
            }
        } catch (SQLException | IllegalArgumentException ex) {
            pesan(ex);
        }
        perbaruiRingkasanPencarian();
        tampilkanHalaman(PAGE_SEARCH);
    }

    private void cariPesananSaya() {
        if (!customerMode)
            return;
        String nomor = tfCariNomorPesanan.getText().trim();
        if (nomor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nomor pesanan yang ingin dilacak.");
            return;
        }
        modelPencarian.setRowCount(0);
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sqlPesananUntukDaftar()
                                + " WHERE p.is_deleted=0 AND p.id_pelanggan=? AND p.nomor_pesanan=?")) {
            statement.setInt(1, userSession.getIdPelanggan());
            statement.setString(2, nomor);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next())
                    modelPencarian.addRow(barisTabel(result, 1, layananDariBaris(result)));
                else
                    JOptionPane.showMessageDialog(this,
                            "Nomor pesanan tidak ditemukan pada akun Anda.");
            }
            lblNamaCocok.setText("Status ditampilkan berdasarkan nomor pesanan " + nomor);
            tampilkanHalaman(PAGE_SEARCH);
            if (modelPencarian.getRowCount() > 0)
                tabelPencarian.setRowSelectionInterval(0, 0);
        } catch (SQLException | IllegalArgumentException ex) {
            pesan(ex);
        }
    }

    private LayananLaundry layananDariBaris(ResultSet rs) throws SQLException {
        String tipeValue = rs.getString("tipe_layanan");
        String tipe = tipeValue == null ? "" : tipeValue.trim().toUpperCase(Locale.ROOT);
        String item = rs.getString("jenis_item");
        if (item == null || item.trim().isEmpty())
            item = "-";
        double tarif = rs.getDouble("tarif");
        double tarifItem = rs.getDouble("tarif_item");
        boolean tarifItemNull = rs.wasNull();
        double berat = rs.getDouble("berat");
        int jumlah = rs.getInt("jumlah");
        if ("KILOAN".equals(tipe) && tarif > 0 && berat > 0)
            return new LaundryKiloan(tarif, berat);
        if ("SATUAN".equals(tipe) && tarif > 0 && jumlah > 0)
            return new LaundrySatuan(tarif, jumlah, item);
        if ("CAMPURAN".equals(tipe) && tarif > 0 && berat > 0
                && (tarifItem > 0 || tarifItemNull) && jumlah > 0) {
            if (tarifItemNull)
                tarifItem = tarif;
            return new LaundryCampuran(tarif, berat, tarifItem, jumlah, item);
        }
        if ("KILOAN".equals(tipe) || "SATUAN".equals(tipe) || "CAMPURAN".equals(tipe))
            return layananBelumDinilai();
        throw new SQLException("Tipe layanan tidak dikenal pada pesanan ID "
                + rs.getInt("id_pesanan") + ": " + tipe);
    }

    private LayananLaundry layananBelumDinilai() {
        return new LayananLaundry(1) {
            @Override
            public double hitungHarga() {
                return 0;
            }

            @Override
            public int estimasiSelesaiJam() {
                return 0;
            }
        };
    }

    private Object[] barisTabel(ResultSet rs, int nomor, LayananLaundry layanan) throws SQLException {
        String tipe = rs.getString("tipe_layanan").toUpperCase(Locale.ROOT);
        String item = rs.getString("jenis_item");
        if (item == null || item.trim().isEmpty())
            item = "-";
        double tarif = rs.getDouble("tarif");
        double tarifItem = rs.getDouble("tarif_item");
        boolean tarifItemNull = rs.wasNull();
        if ("CAMPURAN".equalsIgnoreCase(tipe) && tarifItemNull)
            tarifItem = tarif;
        double berat = rs.getDouble("berat");
        int jumlah = rs.getInt("jumlah");
        Timestamp masuk = rs.getTimestamp("tanggal_masuk");
        Timestamp estimasi = rs.getTimestamp("estimasi_selesai");
        String detailKategori = rs.getString("detail_kategori");
        if (detailKategori == null || detailKategori.trim().isEmpty())
            detailKategori = jumlah > 0 ? item + ": " + jumlah : "Belum dirinci";
        return new Object[] {
                rs.getInt("id_pesanan"), nomor, rs.getString("nama"), tipe, item,
                rincianLayanan(tipe, berat, jumlah), rs.getDouble("total_harga"),
                rs.getString("status"), masuk, estimasi, tarif, tarifItem, berat, jumlah,
                rs.getString("nomor_pesanan"), detailKategori, rs.getInt("total_item"),
                rs.getString("metode_ambil"), rs.getString("alamat_pengiriman"),
                rs.getString("metode_bayar"), rs.getString("status_bayar"),
                rs.getString("referensi_bayar"), rs.getInt("jumlah_return"),
                rs.getBoolean("is_favorit") ? "♥" : ""
        };
    }

    private String rincianLayanan(String tipe, double berat, int jumlah) {
        NumberFormat angka = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        angka.setMaximumFractionDigits(2);
        String rincianBerat = berat < 1
                ? angka.format(berat * 1000) + " gram"
                : angka.format(berat) + " kg";
        if ("KILOAN".equals(tipe))
            return rincianBerat;
        if ("SATUAN".equals(tipe))
            return jumlah + " pcs";
        return rincianBerat + " + " + jumlah + " pcs";
    }

    private boolean hasTarifItemColumn(Connection connection) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(
                connection.getCatalog(), null, "pesanan", null)) {
            while (columns.next()) {
                if ("tarif_item".equalsIgnoreCase(columns.getString("COLUMN_NAME")))
                    return true;
            }
        }
        return false;
    }

    private boolean hasNomorPesananColumn(Connection connection) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(
                connection.getCatalog(), null, "pesanan", null)) {
            while (columns.next()) {
                if ("nomor_pesanan".equalsIgnoreCase(columns.getString("COLUMN_NAME")))
                    return true;
            }
        }
        return false;
    }

    private boolean hasPaymentAndDeliveryColumns(Connection connection) throws SQLException {
        Set<String> columnsFound = new HashSet<>();
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, "pesanan", null)) {
            while (columns.next())
                columnsFound.add(columns.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
        }
        return columnsFound.containsAll(Arrays.asList(
                "metode_ambil", "alamat_pengiriman", "metode_bayar", "status_bayar", "referensi_bayar"));
    }

    private boolean hasRecycleColumns(Connection connection) throws SQLException {
        Set<String> orderColumns = new HashSet<>();
        Set<String> customerColumns = new HashSet<>();
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, "pesanan", null)) {
            while (columns.next())
                orderColumns.add(columns.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
        }
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, "pelanggan", null)) {
            while (columns.next())
                customerColumns.add(columns.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
        }
        return orderColumns.containsAll(Arrays.asList(
                "is_deleted", "deleted_at", "jumlah_return"))
                && customerColumns.containsAll(Arrays.asList("is_deleted", "deleted_at"));
    }

    private boolean hasFavoriteColumn(Connection connection) throws SQLException {
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, "pesanan", null)) {
            while (columns.next()) {
                if ("is_favorit".equalsIgnoreCase(columns.getString("COLUMN_NAME")))
                    return true;
            }
        }
        return false;
    }

    private String kunciUrutanNomorPesanan(Connection connection) throws SQLException {
        String tanggal;
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT DATE_FORMAT(CURRENT_DATE(), '%Y%m%d')");
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next())
                throw new SQLException("Tanggal database tidak dapat dibaca");
            tanggal = rs.getString(1);
        }

        try (PreparedStatement ps = connection.prepareStatement("SELECT GET_LOCK(?, 10)")) {
            ps.setString(1, "laundry-order-" + tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) != 1)
                    throw new SQLException("Tidak dapat mengunci pembuatan nomor pesanan. Coba lagi.");
            }
        }
        return tanggal;
    }

    private String nomorPesananBerikutnya(Connection connection, String tanggal) throws SQLException {
        long nomorTerakhir;
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(nomor_pesanan, '-', -1) AS UNSIGNED)), 0) "
                        + "FROM pesanan WHERE nomor_pesanan LIKE ?")) {
            ps.setString(1, "LDR-" + tanggal + "-%");
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    throw new SQLException("Nomor pesanan berikutnya tidak dapat ditentukan");
                nomorTerakhir = rs.getLong(1);
            }
        }
        if (nomorTerakhir == Long.MAX_VALUE)
            throw new SQLException("Urutan nomor pesanan untuk hari ini sudah mencapai batas");
        return String.format(Locale.ROOT, "LDR-%s-%03d", tanggal, nomorTerakhir + 1);
    }

    private void muatRingkasan(int sudahSelesai, int kiloan, int satuan, int campuran) {
        double totalPendapatan = totalDariModel(model) + totalDariModel(modelRiwayat)
                + totalDariModel(modelDibatalkan);
        int total = daftarLayanan.size();
        lblTotalPesanan.setText(String.valueOf(total));
        lblPendapatan.setText("Rp " + rupiah.format(totalPendapatan));
        int jumlahDibatalkan = modelDibatalkan.getRowCount();
        lblBelum.setText(String.valueOf(Math.max(0, total - sudahSelesai - jumlahDibatalkan)));
        lblSelesai.setText(String.valueOf(sudahSelesai));
        int totalItemTercatat = 0;
        for (int row = 0; row < model.getRowCount(); row++)
            totalItemTercatat += ((Number) model.getValueAt(row, 16)).intValue();
        for (int row = 0; row < modelRiwayat.getRowCount(); row++)
            totalItemTercatat += ((Number) modelRiwayat.getValueAt(row, 16)).intValue();
        for (int row = 0; row < modelDibatalkan.getRowCount(); row++)
            totalItemTercatat += ((Number) modelDibatalkan.getValueAt(row, 16)).intValue();
        lblRingkasanTotalItem.setText(String.valueOf(totalItemTercatat));
        int pakaianAktif = 0;
        int totalReturn = 0;
        for (int row = 0; row < model.getRowCount(); row++)
            pakaianAktif += ((Number) model.getValueAt(row, 16)).intValue();
        for (DefaultTableModel data : Arrays.asList(model, modelRiwayat, modelDibatalkan)) {
            for (int row = 0; row < data.getRowCount(); row++)
                totalReturn += ((Number) data.getValueAt(row, 22)).intValue();
        }
        lblTotalPakaianAktif.setText(String.valueOf(pakaianAktif));
        lblTotalReturn.setText(String.valueOf(totalReturn));
        int sedangDiproses = 0;
        int jumlahDiantar = 0;
        int jumlahAktif = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            String status = String.valueOf(model.getValueAt(row, 7)).toUpperCase(Locale.ROOT);
            if ("DIBATALKAN".equals(status))
                continue;
            jumlahAktif++;
            if ("DIANTAR".equals(status)) {
                jumlahDiantar++;
            } else {
                sedangDiproses++;
            }
        }
        lblAktifTotal.setText(String.valueOf(jumlahAktif));
        lblAktifProses.setText(String.valueOf(sedangDiproses));
        lblDiantar.setText(String.valueOf(jumlahDiantar));
        lblAktifPendapatan.setText("Rp " + rupiah.format(totalPendapatan));
        aturPersentase(progressSelesai, lblPersenSelesai, sudahSelesai, total);
        aturPersentase(progressCuci, lblPersenCuci, jumlahStatus("CUCI"), total);
        aturPersentase(progressKering, lblPersenKering, jumlahStatus("KERING"), total);
        aturPersentase(progressSetrika, lblPersenSetrika, jumlahStatus("SETRIKA"), total);
        aturPersentase(progressDiantar, lblPersenDiantar, jumlahStatus("DIANTAR"), total);
        aturPersentase(progressKiloan, lblPersenKiloan, kiloan, total);
        aturPersentase(progressSatuan, lblPersenSatuan, satuan, total);
        aturPersentase(progressCampuran, lblPersenCampuran, campuran, total);
        if (customerMode)
            perbaruiStatistikPelanggan();
    }

    private void perbaruiStatistikPelanggan() {
        int proses = 0;
        int siap = 0;
        int selesai = 0;
        int favorit = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            String status = String.valueOf(model.getValueAt(row, 7)).toUpperCase(Locale.ROOT);
            if ("CUCI".equals(status) || "KERING".equals(status) || "SETRIKA".equals(status))
                proses++;
            else if ("SIAP DIAMBIL".equals(status) || "DIANTAR".equals(status))
                siap++;
            else if ("SELESAI".equals(status))
                selesai++;
            if ("♥".equals(model.getValueAt(row, 23)))
                favorit++;
        }
        lblStatProses.setText(String.valueOf(proses));
        lblStatSiap.setText(String.valueOf(siap));
        lblStatSiap.setForeground(siap > 0 ? new Color(0x15803D) : MUTED);
        lblStatRiwayat.setText(String.valueOf(selesai));
        lblStatFavorit.setText(String.valueOf(favorit));
    }

    private double totalDariModel(DefaultTableModel data) {
        double total = 0;
        for (int row = 0; row < data.getRowCount(); row++)
            total += ((Number) data.getValueAt(row, 6)).doubleValue();
        return total;
    }

    private int jumlahStatus(String status) {
        int jumlah = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            if (status.equalsIgnoreCase(String.valueOf(model.getValueAt(row, 7))))
                jumlah++;
        }
        for (int row = 0; row < modelRiwayat.getRowCount(); row++) {
            if (status.equalsIgnoreCase(String.valueOf(modelRiwayat.getValueAt(row, 7))))
                jumlah++;
        }
        for (int row = 0; row < modelDibatalkan.getRowCount(); row++) {
            if (status.equalsIgnoreCase(String.valueOf(modelDibatalkan.getValueAt(row, 7))))
                jumlah++;
        }
        return jumlah;
    }

    private void aturPersentase(JProgressBar progress, JLabel label, int nilai, int total) {
        int persen = total == 0 ? 0 : (int) Math.round(nilai * 100.0 / total);
        progress.setValue(persen);
        label.setText(persen + "%");
    }

    private int idPelanggan(Connection c, String nama) throws SQLException {
        if (customerMode)
            return userSession.getIdPelanggan();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id_pelanggan FROM pelanggan WHERE nama = ?")) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO pelanggan (nama) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next())
                    throw new SQLException("ID pelanggan baru tidak ditemukan");
                return keys.getInt(1);
            }
        }
    }

    private void simpanKategoriPakaian(Connection connection, int idPesanan) throws SQLException {
        if (modelKategori.getRowCount() == 0)
            return;
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO detail_pakaian (id_pesanan, kategori, jumlah) VALUES (?, ?, ?)")) {
            for (int row = 0; row < modelKategori.getRowCount(); row++) {
                ps.setInt(1, idPesanan);
                ps.setString(2, String.valueOf(modelKategori.getValueAt(row, 0)));
                ps.setInt(3, ((Number) modelKategori.getValueAt(row, 1)).intValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void tambah() {
        try {
            bersihkanValidasi(tfPelanggan);
            bersihkanValidasi(cbItem);
            bersihkanValidasi(tfTarif);
            bersihkanValidasi(tfTarifItem);
            bersihkanValidasi(tfBerat);
            bersihkanValidasi(tfJumlah);
            String nama = tfPelanggan.getText().trim();
            if (nama.isEmpty()) {
                tandaiTidakValid(tfPelanggan);
                JOptionPane.showMessageDialog(this, "Nama pelanggan harus diisi");
                return;
            }
            String tipe = String.valueOf(cbTipe.getSelectedItem()).trim().toUpperCase(Locale.ROOT);
            if (!"KILOAN".equals(tipe) && !"SATUAN".equals(tipe) && !"CAMPURAN".equals(tipe)) {
                JOptionPane.showMessageDialog(this, "Tipe layanan harus KILOAN, SATUAN, atau CAMPURAN");
                return;
            }
            String item = String.valueOf(cbItem.getEditor().getItem()).trim();
            if (item.isEmpty() || item.length() > 30) {
                tandaiTidakValid(cbItem);
                JOptionPane.showMessageDialog(this, "Jenis item harus diisi (maksimal 30 karakter)");
                return;
            }

            String metodeAmbil = String.valueOf(cbMetodeAmbil.getSelectedItem());
            String alamat = tfAlamatPengiriman.getText().trim();
            if ("DIANTAR".equals(metodeAmbil) && alamat.isEmpty()) {
                tandaiTidakValid(tfAlamatPengiriman);
                JOptionPane.showMessageDialog(this,
                        "Alamat pengiriman wajib diisi untuk metode DIANTAR.");
                return;
            }
            if (alamat.length() > 255) {
                tandaiTidakValid(tfAlamatPengiriman);
                JOptionPane.showMessageDialog(this, "Alamat pengiriman maksimal 255 karakter.");
                return;
            }
            String metodeBayar = String.valueOf(cbMetodeBayar.getSelectedItem());
            String referensiBayar = tfReferensiBayar.getText().trim();
            if (referensiBayar.length() > 255) {
                tandaiTidakValid(tfReferensiBayar);
                JOptionPane.showMessageDialog(this, "Referensi pembayaran maksimal 255 karakter.");
                return;
            }
            int totalKategori = totalJumlahKategori();
            if (customerMode && totalKategori == 0) {
                JOptionPane.showMessageDialog(this, "Tambahkan minimal satu kategori pakaian.");
                return;
            }

            double tarif = customerMode ? 0 : angkaPositif(tfTarif, "Tarif");
            double tarifItem = 0;
            double berat = 0;
            int jumlah = 0;
            LayananLaundry layanan = null;
            if ("KILOAN".equals(tipe)) {
                if (!customerMode) {
                    berat = beratDalamKg();
                    layanan = new LaundryKiloan(tarif, berat);
                }
            } else if ("SATUAN".equals(tipe)) {
                jumlah = customerMode || totalKategori > 0
                        ? totalKategori
                        : jumlahPositif(tfJumlah.getText());
                if (!customerMode)
                    layanan = new LaundrySatuan(tarif, jumlah, item);
            } else {
                if (!customerMode)
                    berat = beratDalamKg();
                jumlah = customerMode || totalKategori > 0
                        ? totalKategori
                        : jumlahPositif(tfJumlah.getText());
                if (!customerMode) {
                    tarifItem = angkaPositif(tfTarifItem, "Tarif item");
                    layanan = new LaundryCampuran(tarif, berat, tarifItem, jumlah, item);
                }
            }

            String nomorPesanan;
            try (Connection c = KoneksiDatabase.getConnection()) {
                if (!hasNomorPesananColumn(c)) {
                    JOptionPane.showMessageDialog(this,
                            "Kolom nomor pesanan belum tersedia. Jalankan database_migration.sql terlebih dahulu.");
                    return;
                }
                if (!hasPaymentAndDeliveryColumns(c)) {
                    JOptionPane.showMessageDialog(this,
                            "Kolom pembayaran/penyerahan belum tersedia. Jalankan database_migration.sql.");
                    return;
                }
                boolean adaTarifItem = hasTarifItemColumn(c);
                if ("CAMPURAN".equals(tipe) && !adaTarifItem) {
                    JOptionPane.showMessageDialog(this,
                            "Database belum siap untuk layanan CAMPURAN. Jalankan database_migration.sql "
                                    + "sekali di database db_laundry, lalu muat ulang aplikasi.");
                    return;
                }
                c.setAutoCommit(false);
                try {
                    String tanggalUrutan = kunciUrutanNomorPesanan(c);
                    nomorPesanan = nomorPesananBerikutnya(c, tanggalUrutan);
                    String sql = "INSERT INTO pesanan (nomor_pesanan, id_pelanggan, tipe_layanan, berat, jenis_item, jumlah, "
                            + "tarif" + (adaTarifItem ? ", tarif_item" : "")
                            + ", total_harga, estimasi_selesai, metode_ambil, alamat_pengiriman, "
                            + "metode_bayar, status_bayar, referensi_bayar) VALUES ("
                            + (adaTarifItem
                                    ? "?,?,?,?,?,?,?,?,?,TIMESTAMPADD(HOUR, ?, CURRENT_TIMESTAMP),?,?,?,?,?"
                                    : "?,?,?,?,?,?,?,?,TIMESTAMPADD(HOUR, ?, CURRENT_TIMESTAMP),?,?,?,?,?")
                            + ")";
                    int idPel = idPelanggan(c, nama);
                    int idPesanan;
                    try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, nomorPesanan);
                        ps.setInt(2, idPel);
                        ps.setString(3, tipe);
                        if ("KILOAN".equals(tipe)) {
                            ps.setDouble(4, berat);
                            ps.setString(5, item);
                            ps.setNull(6, Types.INTEGER);
                        } else if ("SATUAN".equals(tipe)) {
                            ps.setNull(4, Types.DECIMAL);
                            ps.setString(5, item);
                            ps.setInt(6, jumlah);
                        } else {
                            ps.setDouble(4, berat);
                            ps.setString(5, item);
                            ps.setInt(6, jumlah);
                        }
                        ps.setDouble(7, tarif);
                        int index = 8;
                        if (adaTarifItem) {
                            if ("CAMPURAN".equals(tipe))
                                ps.setDouble(index, tarifItem);
                            else
                                ps.setNull(index, Types.DECIMAL);
                            index++;
                        }
                        ps.setDouble(index++, customerMode ? 0 : layanan.hitungHarga());
                        ps.setInt(index++, customerMode
                                ? estimasiSelesaiJam(tipe, item)
                                : layanan.estimasiSelesaiJam());
                        ps.setString(index++, metodeAmbil);
                        if (alamat.isEmpty())
                            ps.setNull(index++, Types.VARCHAR);
                        else
                            ps.setString(index++, alamat);
                        ps.setString(index++, metodeBayar);
                        ps.setString(index++, "BELUM_LUNAS");
                        if (referensiBayar.isEmpty())
                            ps.setNull(index, Types.VARCHAR);
                        else
                            ps.setString(index, referensiBayar);
                        if (ps.executeUpdate() != 1)
                            throw new SQLException("Pesanan tidak berhasil disimpan");
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next())
                                throw new SQLException("ID pesanan baru tidak ditemukan");
                            idPesanan = keys.getInt(1);
                        }
                    }
                    simpanKategoriPakaian(c, idPesanan);
                    AuthService.catatLog(c, userSession, "BUAT_PESANAN",
                            "Pesanan " + nomorPesanan + " dibuat.");
                    c.commit();
                } catch (SQLException | RuntimeException ex) {
                    try {
                        c.rollback();
                    } catch (SQLException rollbackError) {
                        ex.addSuppressed(rollbackError);
                    }
                    throw ex;
                }
            }
            lblNomorPesanan.setText(nomorPesanan);
            if (!customerMode)
                tfPelanggan.setText("");
            tfTarif.setText("");
            tfTarifItem.setText("");
            tfBerat.setText("");
            tfJumlah.setText("");
            jumlahManual = "";
            modelKategori.setRowCount(0);
            perbaruiJumlahKategori();
            cbSatuanBerat.setSelectedItem("kg");
            cbMetodeAmbil.setSelectedItem("AMBIL SENDIRI");
            cbMetodeBayar.setSelectedItem("TUNAI");
            tfAlamatPengiriman.setText("");
            tfReferensiBayar.setText("");
            dialogPesanan.setVisible(false);
            tfCari.setText("");
            kataKunciPelanggan = "";
            tampilkanHalaman(PAGE_ACTIVE);
            muatData();
            JOptionPane.showMessageDialog(this,
                    "Pesanan berhasil disimpan.\nID Pesanan: " + nomorPesanan
                            + (customerMode ? "\nTotal final dihitung admin setelah penimbangan." : ""),
                    "Pesanan Tersimpan", JOptionPane.INFORMATION_MESSAGE);
            bunyiKonfirmasi();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private int estimasiSelesaiJam(String tipe, String item) {
        if ("KILOAN".equals(tipe))
            return 48;
        if ("Karpet".equalsIgnoreCase(item))
            return 72;
        return "SATUAN".equals(tipe) ? 24 : 48;
    }

    private double beratDalamKg() {
        double berat = angkaPositif(tfBerat, "Berat");
        if ("gram".equals(cbSatuanBerat.getSelectedItem()))
            berat /= 1000.0;
        return berat;
    }

    private double angkaPositif(JTextField field, String namaField) {
        try {
            return angkaPositif(field.getText(), namaField);
        } catch (IllegalArgumentException ex) {
            tandaiTidakValid(field);
            throw ex;
        }
    }

    private int jumlahPositif(JTextField field) {
        try {
            return jumlahPositif(field.getText());
        } catch (IllegalArgumentException ex) {
            tandaiTidakValid(field);
            throw ex;
        }
    }

    private double angkaPositif(String value, String namaField) {
        double valueAsNumber;
        try {
            valueAsNumber = Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
        if (!Double.isFinite(valueAsNumber) || valueAsNumber <= 0) {
            throw new IllegalArgumentException(namaField + " harus lebih dari 0");
        }
        return valueAsNumber;
    }

    private int jumlahPositif(String value) {
        double number = angkaPositif(value, "Jumlah item");
        if (number != Math.floor(number) || number > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Jumlah item harus bilangan bulat");
        }
        return (int) number;
    }

    private boolean pastikanAdmin() {
        if (customerMode) {
            JOptionPane.showMessageDialog(this, "Aksi ini hanya dapat dilakukan oleh admin.");
            return false;
        }
        return true;
    }

    private void timbangDanHitung() {
        if (!pastikanAdmin())
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel selectedModel = modelTerpilih();
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan ditimbang.");
            return;
        }
        int row = table.convertRowIndexToModel(selectedRow);
        String tipe = String.valueOf(selectedModel.getValueAt(row, 3));
        String item = String.valueOf(selectedModel.getValueAt(row, 4));
        JTextField tarifField = new JTextField(String.valueOf(selectedModel.getValueAt(row, 10)), 12);
        JTextField beratField = new JTextField(String.valueOf(selectedModel.getValueAt(row, 12)), 12);
        JTextField jumlahField = new JTextField(String.valueOf(selectedModel.getValueAt(row, 13)), 12);
        JTextField tarifItemField = new JTextField(String.valueOf(selectedModel.getValueAt(row, 11)), 12);
        JPanel input = new JPanel(new GridBagLayout());
        int inputRow = 0;
        inputRow = tambahBarisInput(input, inputRow, "Tarif layanan (Rp)", tarifField);
        if (!"SATUAN".equals(tipe)) {
            inputRow = tambahBarisInput(input, inputRow, "Berat (kg)", beratField);
        }
        if (!"KILOAN".equals(tipe)) {
            inputRow = tambahBarisInput(input, inputRow, "Jumlah item", jumlahField);
        }
        if ("CAMPURAN".equals(tipe)) {
            tambahBarisInput(input, inputRow, "Tarif item (Rp)", tarifItemField);
        }
        if (JOptionPane.showConfirmDialog(this, input, "Timbang & Hitung Harga",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            return;
        try {
            double tarif = angkaPositif(tarifField.getText(), "Tarif");
            double berat = 0;
            int jumlah = 0;
            double tarifItem = 0;
            LayananLaundry layanan;
            if ("KILOAN".equals(tipe)) {
                berat = angkaPositif(beratField.getText(), "Berat");
                layanan = new LaundryKiloan(tarif, berat);
            } else if ("SATUAN".equals(tipe)) {
                jumlah = jumlahPositif(jumlahField.getText());
                layanan = new LaundrySatuan(tarif, jumlah, item);
            } else if ("CAMPURAN".equals(tipe)) {
                berat = angkaPositif(beratField.getText(), "Berat");
                jumlah = jumlahPositif(jumlahField.getText());
                tarifItem = angkaPositif(tarifItemField.getText(), "Tarif item");
                layanan = new LaundryCampuran(tarif, berat, tarifItem, jumlah, item);
            } else {
                throw new IllegalArgumentException("Tipe layanan tidak dikenal.");
            }
            int idPesanan = ((Number) selectedModel.getValueAt(row, 0)).intValue();
            String sql = "UPDATE pesanan SET berat=?, jumlah=?, tarif=?, tarif_item=?, total_harga=?, "
                    + "estimasi_selesai=TIMESTAMPADD(HOUR, ?, CURRENT_TIMESTAMP) WHERE id_pesanan=?";
            try (Connection connection = KoneksiDatabase.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                if ("SATUAN".equals(tipe))
                    statement.setNull(1, Types.DECIMAL);
                else
                    statement.setDouble(1, berat);
                if ("KILOAN".equals(tipe))
                    statement.setNull(2, Types.INTEGER);
                else
                    statement.setInt(2, jumlah);
                statement.setDouble(3, tarif);
                if ("CAMPURAN".equals(tipe))
                    statement.setDouble(4, tarifItem);
                else
                    statement.setNull(4, Types.DECIMAL);
                statement.setDouble(5, layanan.hitungHarga());
                statement.setInt(6, layanan.estimasiSelesaiJam());
                statement.setInt(7, idPesanan);
                if (statement.executeUpdate() != 1)
                    throw new SQLException("Pesanan tidak ditemukan atau gagal diperbarui.");
            }
            muatUlangTampilan();
            JOptionPane.showMessageDialog(this, "Berat/item dan total harga berhasil diperbarui.");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghitung Harga",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void verifikasiLunas() {
        if (!pastikanAdmin())
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel selectedModel = modelTerpilih();
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan diverifikasi.");
            return;
        }
        int row = table.convertRowIndexToModel(selectedRow);
        double total = ((Number) selectedModel.getValueAt(row, 6)).doubleValue();
        if (total <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Pembayaran belum dapat dilunasi sebelum total harga lebih dari Rp 0.",
                    "Harga Belum Final", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("LUNAS".equalsIgnoreCase(String.valueOf(selectedModel.getValueAt(row, 20)))) {
            JOptionPane.showMessageDialog(this, "Pesanan ini sudah berstatus LUNAS.");
            return;
        }
        int idPesanan = ((Number) selectedModel.getValueAt(row, 0)).intValue();
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE pesanan SET status_bayar='LUNAS', tanggal_bayar=CURRENT_TIMESTAMP "
                                + "WHERE id_pesanan=? AND total_harga > 0 AND status_bayar='BELUM_LUNAS'")) {
            statement.setInt(1, idPesanan);
            if (statement.executeUpdate() != 1) {
                JOptionPane.showMessageDialog(this,
                        "Status bayar tidak berubah. Pastikan total masih lebih dari Rp 0 "
                                + "dan pesanan belum lunas.");
                return;
            }
            AuthService.catatLog(connection, userSession, "PELUNASAN",
                    "Pembayaran pesanan " + selectedModel.getValueAt(row, 14) + " disahkan.");
            muatUlangTampilan();
            bunyiKonfirmasi();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void bayarSekarang() {
        if (!customerMode)
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel data = modelTerpilih();
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan dibayar.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        double total = ((Number) data.getValueAt(row, 6)).doubleValue();
        if (total <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Pesanan belum ditimbang oleh Admin sehingga belum bisa dibayar.",
                    "Menunggu Penimbangan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("LUNAS".equalsIgnoreCase(String.valueOf(data.getValueAt(row, 20)))) {
            JOptionPane.showMessageDialog(this, "Pesanan ini sudah lunas.");
            return;
        }

        String nomor = String.valueOf(data.getValueAt(row, 14));
        JComboBox<String> metode = new JComboBox<>(new String[] { "TUNAI", "QRIS/TRANSFER" });
        JTextField referensi = new JTextField(22);
        JLabel info = new JLabel("Pembayaran tunai dilakukan saat serah terima.");
        metode.addActionListener(event -> info.setText(
                "QRIS/TRANSFER".equals(metode.getSelectedItem())
                        ? "Tujuan: Cuciin Aja. Gunakan QRIS/transfer resmi dari admin."
                        : "Pembayaran tunai dilakukan saat serah terima."));
        JPanel form = new JPanel(new GridBagLayout());
        int inputRow = 0;
        inputRow = tambahBarisInput(form, inputRow, "Nomor Pesanan", new JLabel(nomor));
        inputRow = tambahBarisInput(form, inputRow, "Total Tagihan", new JLabel("Rp " + rupiah.format(total)));
        inputRow = tambahBarisInput(form, inputRow, "Metode Pembayaran", metode);
        inputRow = tambahBarisInput(form, inputRow, "Info Pembayaran", info);
        tambahBarisInput(form, inputRow, "Nomor Referensi / Bukti Transfer", referensi);
        if (JOptionPane.showConfirmDialog(this, form, "Pembayaran Pesanan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            return;
        String metodeBayar = String.valueOf(metode.getSelectedItem());
        String catatan = referensi.getText().trim();
        if ("QRIS/TRANSFER".equals(metodeBayar) && catatan.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan nomor referensi atau catatan transfer.",
                    "Referensi Dibutuhkan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (catatan.length() > 255) {
            JOptionPane.showMessageDialog(this, "Referensi maksimal 255 karakter.");
            return;
        }
        int idPesanan = ((Number) data.getValueAt(row, 0)).intValue();
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE pesanan SET metode_bayar=?, status_bayar='LUNAS', referensi_bayar=?, "
                                + "tanggal_bayar=CURRENT_TIMESTAMP "
                                + "WHERE id_pesanan=? AND id_pelanggan=? AND is_deleted=0 "
                                + "AND total_harga>0 AND status_bayar='BELUM_LUNAS'")) {
            statement.setString(1, metodeBayar);
            if (catatan.isEmpty())
                statement.setNull(2, Types.VARCHAR);
            else
                statement.setString(2, catatan);
            statement.setInt(3, idPesanan);
            statement.setInt(4, userSession.getIdPelanggan());
            if (statement.executeUpdate() != 1) {
                JOptionPane.showMessageDialog(this,
                        "Pembayaran tidak dapat disimpan. Periksa kembali status atau total pesanan.");
                return;
            }
            AuthService.catatLog(connection, userSession, "PELUNASAN",
                    "Pelanggan melunasi pesanan " + nomor + " dengan metode " + metodeBayar + ".");
            muatUlangTampilan();
            bunyiKonfirmasi();
            JOptionPane.showMessageDialog(this,
                    "Pembayaran berhasil dicatat. Bukti Pembayaran kini tersedia.");
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void tandaiFavorit() {
        if (!customerMode)
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel data = modelTerpilih();
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan ditandai.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        int idPesanan = ((Number) data.getValueAt(row, 0)).intValue();
        boolean favorit = "♥".equals(data.getValueAt(row, 23));
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE pesanan SET is_favorit=? "
                                + "WHERE id_pesanan=? AND id_pelanggan=? AND is_deleted=0")) {
            statement.setBoolean(1, !favorit);
            statement.setInt(2, idPesanan);
            statement.setInt(3, userSession.getIdPelanggan());
            if (statement.executeUpdate() != 1)
                throw new SQLException("Pesanan tidak ditemukan pada akun Anda.");
            muatUlangTampilan();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void pesanLagi() {
        if (!customerMode)
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel data = modelTerpilih();
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan dipesan kembali.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        if (!"♥".equals(data.getValueAt(row, 23))) {
            JOptionPane.showMessageDialog(this,
                    "Tandai pesanan sebagai favorit terlebih dahulu sebelum memesan ulang.");
            return;
        }
        int idPesanan = ((Number) data.getValueAt(row, 0)).intValue();
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT tipe_layanan, jenis_item, metode_ambil, alamat_pengiriman, metode_bayar "
                                + "FROM pesanan WHERE id_pesanan=? AND id_pelanggan=? "
                                + "AND is_deleted=0")) {
            statement.setInt(1, idPesanan);
            statement.setInt(2, userSession.getIdPelanggan());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next())
                    throw new SQLException("Pesanan tidak ditemukan pada akun Anda.");
                cbTipe.setSelectedItem(result.getString("tipe_layanan"));
                cbItem.setSelectedItem(result.getString("jenis_item"));
                cbMetodeAmbil.setSelectedItem(result.getString("metode_ambil"));
                cbMetodeBayar.setSelectedItem(result.getString("metode_bayar"));
                String address = result.getString("alamat_pengiriman");
                tfAlamatPengiriman.setText(address == null ? "" : address);
            }
            modelKategori.setRowCount(0);
            try (PreparedStatement detail = connection.prepareStatement(
                    "SELECT kategori, jumlah FROM detail_pakaian WHERE id_pesanan=? ORDER BY kategori")) {
                detail.setInt(1, idPesanan);
                try (ResultSet result = detail.executeQuery()) {
                    while (result.next())
                        modelKategori.addRow(new Object[] {
                                result.getString("kategori"), result.getInt("jumlah")
                        });
                }
            }
            if (modelKategori.getRowCount() == 0) {
                int jumlah = ((Number) data.getValueAt(row, 13)).intValue();
                modelKategori.addRow(new Object[] {
                        "Pakaian", Math.max(1, jumlah)
                });
            }
            tfPelanggan.setText(userSession.getNamaLengkap());
            tfTarif.setText("");
            tfTarifItem.setText("");
            tfBerat.setText("");
            tfJumlah.setText("");
            tfReferensiBayar.setText("");
            perbaruiFormLayanan();
            perbaruiFormPenyerahan();
            perbaruiFormPembayaran();
            perbaruiJumlahKategori();
            dialogPesanan.setTitle("Pesan Lagi - berdasarkan " + data.getValueAt(row, 14));
            dialogPesanan.setVisible(true);
            dialogPesanan.setTitle("Buat Pesanan Baru");
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void lanjutTahap() {
        if (!pastikanAdmin())
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel selectedModel = modelTerpilih();
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris dulu");
            return;
        }
        int row = table.convertRowIndexToModel(r);
        String sekarang = String.valueOf(selectedModel.getValueAt(row, 7));
        String berikutnya;
        if ("SETRIKA".equalsIgnoreCase(sekarang)) {
            String metodeAmbil = String.valueOf(selectedModel.getValueAt(row, 17));
            berikutnya = "DIANTAR".equalsIgnoreCase(metodeAmbil) ? "DIANTAR" : "SIAP DIAMBIL";
        } else if ("SIAP DIAMBIL".equalsIgnoreCase(sekarang)
                || "DIANTAR".equalsIgnoreCase(sekarang)) {
            berikutnya = "SELESAI";
        } else if ("CUCI".equalsIgnoreCase(sekarang)) {
            berikutnya = "KERING";
        } else if ("KERING".equalsIgnoreCase(sekarang)) {
            berikutnya = "SETRIKA";
        } else {
            JOptionPane.showMessageDialog(this, "Status pesanan tidak valid atau sudah selesai.");
            return;
        }
        perbaruiStatus((int) selectedModel.getValueAt(row, 0), berikutnya);
    }

    private void perbaruiStatus(int idPesanan, String statusBaru) {
        if (!pastikanAdmin())
            return;
        try (Connection c = KoneksiDatabase.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE pesanan SET status=? WHERE id_pesanan=? AND is_deleted=0")) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idPesanan);
            if (ps.executeUpdate() != 1)
                throw new SQLException("Pesanan tidak ditemukan atau status tidak berubah.");
            AuthService.catatLog(c, userSession, "UBAH_STATUS",
                    "Pesanan ID " + idPesanan + " diubah ke " + statusBaru + ".");
            muatUlangTampilan();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void batalkanPesanan() {
        if (!pastikanAdmin())
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel data = modelTerpilih();
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan aktif yang akan dibatalkan.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        if (JOptionPane.showConfirmDialog(this,
                "Batalkan pesanan " + data.getValueAt(row, 14) + "?",
                "Batalkan Pesanan", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            perbaruiStatus(((Number) data.getValueAt(row, 0)).intValue(), "DIBATALKAN");
    }

    private void pulihkanPembatalan() {
        if (!pastikanAdmin())
            return;
        int selected = tabelDibatalkan.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan dipulihkan.");
            return;
        }
        int row = tabelDibatalkan.convertRowIndexToModel(selected);
        perbaruiStatus(((Number) modelDibatalkan.getValueAt(row, 0)).intValue(), "CUCI");
    }

    private void catatReturn() {
        if (!pastikanAdmin())
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel data = modelTerpilih();
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan dicatat return-nya.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        int totalItem = ((Number) data.getValueAt(row, 16)).intValue();
        int existing = ((Number) data.getValueAt(row, 22)).intValue();
        JTextField valueField = new JTextField(String.valueOf(existing), 12);
        valueField.setPreferredSize(new Dimension(valueField.getPreferredSize().width, 34));
        JPanel input = new JPanel(new GridBagLayout());
        tambahBarisInput(input, 0, "Jumlah pakaian diretur (0-" + totalItem + ")", valueField);
        if (JOptionPane.showConfirmDialog(this, input, "Catat Return",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            return;
        try {
            int jumlah = Integer.parseInt(valueField.getText().trim());
            if (jumlah < 0 || jumlah > totalItem)
                throw new IllegalArgumentException("Jumlah return harus antara 0 dan total item pesanan.");
            int id = ((Number) data.getValueAt(row, 0)).intValue();
            try (Connection connection = KoneksiDatabase.getConnection();
                    PreparedStatement statement = connection.prepareStatement(
                            "UPDATE pesanan SET jumlah_return=? WHERE id_pesanan=? AND is_deleted=0")) {
                statement.setInt(1, jumlah);
                statement.setInt(2, id);
                if (statement.executeUpdate() != 1)
                    throw new SQLException("Pesanan tidak ditemukan atau sudah berada di sampah.");
            }
            muatUlangTampilan();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah return harus berupa bilangan bulat.");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Mencatat Return",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusPelanggan() {
        if (!pastikanAdmin())
            return;
        int selected = tabelPelanggan.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan yang akan dipindahkan ke sampah.");
            return;
        }
        int row = tabelPelanggan.convertRowIndexToModel(selected);
        int id = ((Number) modelPelanggan.getValueAt(row, 0)).intValue();
        if (JOptionPane.showConfirmDialog(this,
                "Pindahkan data pelanggan " + modelPelanggan.getValueAt(row, 1) + " ke sampah?",
                "Pindahkan Pelanggan", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE pelanggan SET is_deleted=1, deleted_at=NOW() "
                                + "WHERE id_pelanggan=? AND is_deleted=0")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 1)
                throw new SQLException("Data pelanggan tidak ditemukan atau sudah dihapus.");
            AuthService.catatLog(connection, userSession, "HAPUS_PELANGGAN",
                    "Pelanggan ID " + id + " dipindahkan ke sampah.");
            muatUlangTampilan();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void hapus() {
        if (!pastikanAdmin())
            return;
        JTable table = tabelTerpilih();
        DefaultTableModel selectedModel = modelTerpilih();
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris dulu");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Pindahkan pesanan ini ke Riwayat Sampah?")
                != JOptionPane.YES_OPTION)
            return;
        int row = table.convertRowIndexToModel(r);
        try (Connection c = KoneksiDatabase.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE pesanan SET is_deleted=1, deleted_at=NOW() "
                                + "WHERE id_pesanan=? AND is_deleted=0")) {
            ps.setInt(1, (int) selectedModel.getValueAt(row, 0));
            if (ps.executeUpdate() != 1)
                throw new SQLException("Pesanan tidak ditemukan atau sudah berada di sampah.");
            AuthService.catatLog(c, userSession, "HAPUS_PESANAN",
                    "Pesanan ID " + selectedModel.getValueAt(row, 0) + " dipindahkan ke sampah.");
            muatUlangTampilan();
        } catch (SQLException ex) {
            pesan(ex);
        }
    }

    private void cetakStruk() {
        JTable table = tabelTerpilih();
        DefaultTableModel selectedModel = modelTerpilih();
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang ingin dicetak.");
            return;
        }
        int row = table.convertRowIndexToModel(selectedRow);
        tampilkanPilihanBukti(selectedModel, row);
    }

    private void tampilkanBuktiTerpilih(boolean pembayaran) {
        JTable table = tabelTerpilih();
        DefaultTableModel selectedModel = modelTerpilih();
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang ingin ditampilkan.");
            return;
        }
        int row = table.convertRowIndexToModel(selectedRow);
        if (pembayaran && !"LUNAS".equalsIgnoreCase(
                String.valueOf(selectedModel.getValueAt(row, 20)))) {
            JOptionPane.showMessageDialog(this,
                    "Bukti pembayaran hanya tersedia setelah status pembayaran LUNAS.");
            return;
        }
        tampilkanDialogStruk(selectedModel, row, pembayaran);
    }

    private void tampilkanPilihanBukti(DefaultTableModel data, int row) {
        boolean lunas = "LUNAS".equalsIgnoreCase(String.valueOf(data.getValueAt(row, 20)));
        Object[] opsi = lunas
                ? new Object[] { "Bukti Pesanan (Tanda Terima)", "Bukti Pembayaran (Struk Lunas)" }
                : new Object[] { "Bukti Pesanan (Tanda Terima)" };
        int pilihan = JOptionPane.showOptionDialog(this, "Pilih bukti yang akan ditampilkan:",
                "Pilih Struk", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, opsi, opsi[0]);
        if (pilihan >= 0)
            tampilkanDialogStruk(data, row, pilihan == 1);
    }

    private void tampilkanDialogStruk(DefaultTableModel data, int row, boolean pembayaran) {
        String tipe = String.valueOf(data.getValueAt(row, 3));
        String item = String.valueOf(data.getValueAt(row, 4));
        double berat = ((Number) data.getValueAt(row, 12)).doubleValue();
        int jumlah = ((Number) data.getValueAt(row, 13)).intValue();
        double tarif = ((Number) data.getValueAt(row, 10)).doubleValue();
        double tarifItem = ((Number) data.getValueAt(row, 11)).doubleValue();
        double total = ((Number) data.getValueAt(row, 6)).doubleValue();
        String detailKategori = String.valueOf(data.getValueAt(row, 15));
        int totalItem = ((Number) data.getValueAt(row, 16)).intValue();
        String metodeAmbil = String.valueOf(data.getValueAt(row, 17));
        String alamatPengiriman = String.valueOf(data.getValueAt(row, 18));
        String metodeBayar = String.valueOf(data.getValueAt(row, 19));
        String statusBayar = String.valueOf(data.getValueAt(row, 20));
        Object referensiValue = data.getValueAt(row, 21);
        String referensiBayar = referensiValue == null ? "" : String.valueOf(referensiValue);
        if (pembayaran && (!"LUNAS".equalsIgnoreCase(statusBayar) || total <= 0)) {
            JOptionPane.showMessageDialog(this,
                    "Bukti pembayaran hanya tersedia untuk pesanan berstatus LUNAS dengan total lebih dari Rp 0.");
            return;
        }

        JDialog dialog = new JDialog(this,
                pembayaran ? "Bukti Pembayaran - Struk Lunas" : "Bukti Pesanan - Tanda Terima", true);
        JPanel luar = new JPanel(new BorderLayout(0, 12));
        luar.setBackground(new Color(0xE2E6E9));
        luar.setBorder(new EmptyBorder(18, 24, 16, 24));

        JPanel kertas = new JPanel(new BorderLayout(0, 10));
        kertas.setBackground(Color.WHITE);
        kertas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createDashedBorder(GARIS),
                new EmptyBorder(18, 18, 16, 18)));
        kertas.setPreferredSize(new Dimension(360, 500));

        JPanel isiKertas = new JPanel(new BorderLayout(0, 10));
        isiKertas.setOpaque(false);
        JPanel header = new JPanel(new GridLayout(4, 1, 0, 3));
        header.setOpaque(false);
        JLabel logoUsaha = new JLabel(BrandLogoHelper.logoIcon(128, 38));
        logoUsaha.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel namaUsaha = new JLabel("CUCIIN AJA");
        namaUsaha.setFont(new Font("Segoe UI", Font.BOLD, 15));
        namaUsaha.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel judulBukti = new JLabel(pembayaran ? "BUKTI PEMBAYARAN - STRUK LUNAS"
                : "BUKTI PESANAN - TANDA TERIMA");
        judulBukti.setFont(FONT_BOLD);
        judulBukti.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel alamat = new JLabel("Layanan Laundry | Alamat dan telepon: hubungi admin");
        alamat.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        alamat.setForeground(new Color(0x6B7785));
        alamat.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(logoUsaha);
        header.add(namaUsaha);
        header.add(judulBukti);
        header.add(alamat);
        isiKertas.add(header, BorderLayout.NORTH);

        JPanel detail = new JPanel(new BorderLayout(0, 8));
        detail.setOpaque(false);
        detail.add(garisPutusPutus(), BorderLayout.NORTH);
        JPanel informasi = new JPanel(new GridLayout(0, 2, 6, 5));
        informasi.setOpaque(false);
        informasi.add(labelStruk("ORDER #" + data.getValueAt(row, 14), true, SwingConstants.LEFT));
        informasi.add(labelStruk(String.valueOf(data.getValueAt(row, 2)), true, SwingConstants.RIGHT));
        informasi.add(labelStruk("Masuk: " + formatTanggal(data.getValueAt(row, 8)),
                false, SwingConstants.LEFT));
        informasi.add(labelStruk("Estimasi: " + formatTanggal(data.getValueAt(row, 9)),
                false, SwingConstants.RIGHT));
        informasi.add(labelStruk("Item: " + item, false, SwingConstants.LEFT));
        informasi.add(labelStruk("Kategori: " + detailKategori, false, SwingConstants.LEFT));
        informasi.add(labelStruk("Total item: " + totalItem, false, SwingConstants.RIGHT));
        informasi.add(labelStruk("Penyerahan: " + metodeAmbil, false, SwingConstants.LEFT));
        informasi.add(labelStruk("Pembayaran: " + metodeBayar, false, SwingConstants.RIGHT));
        if ("DIANTAR".equalsIgnoreCase(metodeAmbil))
            informasi.add(labelStruk("Alamat antar: " + alamatPengiriman, false, SwingConstants.LEFT));
        informasi.add(labelStruk("Status bayar: " + statusBayar, true, SwingConstants.RIGHT));
        if (!referensiBayar.trim().isEmpty())
            informasi.add(labelStruk("Referensi: " + referensiBayar, false, SwingConstants.LEFT));
        detail.add(informasi, BorderLayout.CENTER);

        JPanel rincian = new JPanel(new BorderLayout(0, 5));
        rincian.setOpaque(false);
        rincian.add(garisPutusPutus(), BorderLayout.NORTH);
        JPanel kolom = new JPanel(new GridLayout(0, 3, 5, 5));
        kolom.setOpaque(false);
        kolom.add(labelStruk("QTY", true, SwingConstants.LEFT));
        kolom.add(labelStruk("DESKRIPSI", true, SwingConstants.LEFT));
        kolom.add(labelStruk("HARGA", true, SwingConstants.RIGHT));
        if (pembayaran && ("KILOAN".equalsIgnoreCase(tipe) || "CAMPURAN".equalsIgnoreCase(tipe))) {
            kolom.add(labelStruk(formatBeratStruk(berat), false, SwingConstants.LEFT));
            kolom.add(labelStruk("Layanan kiloan", false, SwingConstants.LEFT));
            kolom.add(labelStruk(rupiah.format(tarif * berat), false, SwingConstants.RIGHT));
        }
        if (pembayaran && ("SATUAN".equalsIgnoreCase(tipe) || "CAMPURAN".equalsIgnoreCase(tipe))) {
            double hargaSatuan = "SATUAN".equalsIgnoreCase(tipe) ? tarif : tarifItem;
            kolom.add(labelStruk(jumlah + " pcs", false, SwingConstants.LEFT));
            kolom.add(labelStruk(item, false, SwingConstants.LEFT));
            kolom.add(labelStruk(rupiah.format(hargaSatuan * jumlah), false, SwingConstants.RIGHT));
        }
        rincian.add(kolom, BorderLayout.CENTER);
        JPanel seluruhRincian = new JPanel(new BorderLayout(0, 8));
        seluruhRincian.setOpaque(false);
        seluruhRincian.add(detail, BorderLayout.NORTH);
        seluruhRincian.add(rincian, BorderLayout.CENTER);

        JPanel bawahKertas = new JPanel(new BorderLayout(0, 7));
        bawahKertas.setOpaque(false);
        bawahKertas.add(garisPutusPutus(), BorderLayout.NORTH);
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setOpaque(false);
        JLabel totalLabel = new JLabel("TOTAL :");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel totalNilai = new JLabel("Rp " + rupiah.format(total));
        totalNilai.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalPanel.add(totalLabel, BorderLayout.WEST);
        totalPanel.add(totalNilai, BorderLayout.EAST);
        JLabel status = new JLabel("Status pesanan: " + data.getValueAt(row, 7));
        status.setFont(FONT_BOLD);
        status.setForeground(warnaStatus(String.valueOf(data.getValueAt(row, 7)))[0]);
        JLabel catatan = new JLabel("<html><center>Terima kasih telah menggunakan layanan kami.</center></html>");
        catatan.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        catatan.setForeground(new Color(0x6B7785));
        catatan.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel footer = new JPanel(new GridLayout(0, 1, 0, 5));
        footer.setOpaque(false);
        if (pembayaran) {
            footer.add(totalPanel);
            footer.add(labelStruk("METODE BAYAR: " + metodeBayar, true, SwingConstants.LEFT));
            footer.add(labelStruk("LUNAS", true, SwingConstants.CENTER));
        } else {
            footer.add(labelStruk("STATUS PEMBAYARAN: " + statusBayar, true, SwingConstants.CENTER));
        }
        footer.add(status);
        footer.add(catatan);
        bawahKertas.add(footer, BorderLayout.CENTER);

        JPanel pusat = new JPanel(new BorderLayout());
        pusat.setOpaque(false);
        pusat.add(isiKertas, BorderLayout.NORTH);
        pusat.add(seluruhRincian, BorderLayout.CENTER);
        pusat.add(bawahKertas, BorderLayout.SOUTH);
        kertas.add(pusat, BorderLayout.CENTER);
        luar.add(kertas, BorderLayout.CENTER);

        JButton tutup = tombol("Tutup", PRIMARY);
        tutup.addActionListener(e -> dialog.dispose());
        JButton simpanPng = tombol("Simpan PNG", new Color(0x25845D));
        simpanPng.addActionListener(e -> simpanStrukPng(dialog, kertas,
                namaFileBukti(data, row, pembayaran) + ".png"));
        JButton cetak = tombol("Cetak / Simpan PDF", new Color(0x5865A8));
        cetak.addActionListener(e -> cetakAtauPdf(dialog, kertas,
                namaFileBukti(data, row, pembayaran)));
        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombolPanel.setOpaque(false);
        tombolPanel.add(simpanPng);
        tombolPanel.add(cetak);
        tombolPanel.add(tutup);
        luar.add(tombolPanel, BorderLayout.SOUTH);
        dialog.setContentPane(luar);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(440, 600));
        dialog.setSize(440, 640);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private String namaFileBukti(DefaultTableModel data, int row, boolean pembayaran) {
        String nomor = String.valueOf(data.getValueAt(row, 14));
        String nama = String.valueOf(data.getValueAt(row, 2));
        String statusBayar = String.valueOf(data.getValueAt(row, 20));
        String prefix = pembayaran ? "BuktiPembayaran_CuciinAja_"
                : "BuktiPesanan_CuciinAja_";
        String suffix = pembayaran ? "LUNAS" : statusBayar;
        return bersihkanNamaFile(prefix + nomor + "_" + nama + "_" + suffix);
    }

    private String bersihkanNamaFile(String nama) {
        String normalized = Normalizer.normalize(nama, Normalizer.Form.NFKD)
                .replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_")
                .replaceAll("\\s+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^[._ ]+|[._ ]+$", "");
        return normalized.isEmpty() ? "Bukti_CuciinAja" : normalized;
    }

    private void simpanStrukPng(JDialog dialog, JPanel kertas, String namaFile) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Bukti sebagai PNG");
        chooser.setSelectedFile(new File(namaFile));
        if (chooser.showSaveDialog(dialog) != JFileChooser.APPROVE_OPTION)
            return;
        File tujuan = denganEkstensi(chooser.getSelectedFile(), ".png");
        BufferedImage image = new BufferedImage(kertas.getWidth(), kertas.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            kertas.printAll(graphics);
        } finally {
            graphics.dispose();
        }
        try {
            if (!ImageIO.write(image, "png", tujuan))
                throw new IOException("Encoder PNG tidak tersedia.");
            JOptionPane.showMessageDialog(dialog, "Bukti PNG disimpan di:\n" + tujuan.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(dialog, "Gagal menyimpan PNG: " + ex.getMessage(),
                    "Kesalahan Simpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private File denganEkstensi(File file, String ekstensi) {
        String nama = file.getName();
        if (!nama.toLowerCase(Locale.ROOT).endsWith(ekstensi))
            return new File(file.getParentFile(), nama + ekstensi);
        return file;
    }

    private void cetakAtauPdf(JDialog dialog, JPanel kertas, String namaFile) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan PDF (pilih printer PDF) atau cetak");
        chooser.setSelectedFile(new File(namaFile + ".pdf"));
        if (chooser.showSaveDialog(dialog) != JFileChooser.APPROVE_OPTION)
            return;
        File tujuan = denganEkstensi(chooser.getSelectedFile(), ".pdf");
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName(namaFile);
            PageFormat pageFormat = job.defaultPage();
            pageFormat.setOrientation(PageFormat.PORTRAIT);
            Paper paper = pageFormat.getPaper();
            double marginX = paper.getWidth() * 0.04;
            double marginY = paper.getHeight() * 0.04;
            paper.setImageableArea(marginX, marginY,
                    paper.getWidth() - 2 * marginX, paper.getHeight() - 2 * marginY);
            pageFormat.setPaper(paper);
            job.setPrintable(new Printable() {
                @Override
                public int print(java.awt.Graphics graphics, PageFormat printableFormat, int pageIndex) {
                    if (pageIndex > 0)
                        return NO_SUCH_PAGE;
                    double scale = Math.min(
                            printableFormat.getImageableWidth() / kertas.getWidth(),
                            printableFormat.getImageableHeight() / kertas.getHeight());
                    double width = kertas.getWidth() * scale;
                    double height = kertas.getHeight() * scale;
                    Graphics2D graphics2D = (Graphics2D) graphics.create();
                    try {
                        graphics2D.translate(
                                printableFormat.getImageableX()
                                        + (printableFormat.getImageableWidth() - width) / 2,
                                printableFormat.getImageableY()
                                        + (printableFormat.getImageableHeight() - height) / 2);
                        graphics2D.scale(scale, scale);
                        kertas.printAll(graphics2D);
                    } finally {
                        graphics2D.dispose();
                    }
                    return PAGE_EXISTS;
                }
            }, pageFormat);
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new JobName(namaFile, Locale.ROOT));
            attributes.add(OrientationRequested.PORTRAIT);
            attributes.add(new Destination(tujuan.toURI()));
            if (job.printDialog(attributes))
                job.print(attributes);
        } catch (PrinterException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(dialog, "Gagal mencetak/menyimpan PDF: " + ex.getMessage(),
                    "Kesalahan Cetak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel labelStruk(String teks, boolean tebal, int alignment) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", tebal ? Font.BOLD : Font.PLAIN, 11));
        label.setHorizontalAlignment(alignment);
        return label;
    }

    private JLabel garisPutusPutus() {
        JLabel garis = new JLabel("-----------------------------------------------");
        garis.setFont(new Font("Consolas", Font.PLAIN, 10));
        garis.setForeground(GARIS);
        garis.setHorizontalAlignment(SwingConstants.CENTER);
        return garis;
    }

    private String formatBeratStruk(double berat) {
        NumberFormat angka = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        angka.setMaximumFractionDigits(2);
        return berat < 1 ? angka.format(berat * 1000) + " gram" : angka.format(berat) + " kg";
    }

    private String formatTanggal(Object value) {
        if (!(value instanceof java.util.Date))
            return "-";
        return fmtTanggal.format((java.util.Date) value);
    }

    private JTable tabelTerpilih() {
        if (PAGE_HISTORY.equals(halamanSaatIni))
            return tabelRiwayat;
        if (PAGE_CANCELLED.equals(halamanSaatIni))
            return tabelDibatalkan;
        if (PAGE_SEARCH.equals(halamanSaatIni))
            return tabelPencarian;
        return tabel;
    }

    private DefaultTableModel modelTerpilih() {
        if (PAGE_HISTORY.equals(halamanSaatIni))
            return modelRiwayat;
        if (PAGE_CANCELLED.equals(halamanSaatIni))
            return modelDibatalkan;
        if (PAGE_SEARCH.equals(halamanSaatIni))
            return modelPencarian;
        return model;
    }

    private void pesan(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }

    @Override
    public void dispose() {
        if (timerNotifikasi != null)
            timerNotifikasi.stop();
        super.dispose();
    }

    private static void setupLookAndFeel() {
        try {
            Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            flatLafClass.getMethod("setup").invoke(null);
        } catch (ClassNotFoundException ex) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback: keep default Swing look when FlatLaf is not available.
            }
        } catch (ReflectiveOperationException ex) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback: keep default Swing look when FlatLaf setup fails.
            }
        }
    }

    public static void main(String[] args) {
        setupLookAndFeel();
        UIManager.put("Button.arc", 14);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
