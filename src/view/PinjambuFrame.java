package view;

import api.TransaksiRealtimeHandler;
import controller.PeminjamanController;
import controller.PengembalianController;
import controller.RiwayatTransaksiController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import view.tablemodel.MahasiswaTableModel;

public class PinjambuFrame extends JFrame {

    // =========================================
    // WARNA TAMPILAN
    // =========================================

    private static final Color NAVY =
            new Color(31, 42, 85);

    private static final Color INDIGO =
            new Color(26, 20, 125);

    private static final Color BG =
            new Color(244, 245, 250);

    private static final Color YELLOW =
            new Color(255, 244, 166);

    private static final Color MUTED =
            new Color(132, 142, 158);

    private static final Color BORDER =
            new Color(231, 234, 240);

    // =========================================
    // KOMPATIBILITAS MODUL DATA ANGGOTA
    // Tidak ditampilkan pada halaman utama.
    // Dipertahankan agar controller lama
    // tidak mengalami error.
    // =========================================

    private final JTextField searchField =
            new JTextField(25);

    private final JButton addButton =
            new JButton("Tambah Anggota");

    private final JButton refreshButton =
            new JButton("Refresh");

    private final JButton deleteButton =
            new JButton("Hapus");

    private final JLabel totalRecordsLabel =
            new JLabel("0 Records");

    private final JTable mahasiswaTable =
            new JTable();

    private final MahasiswaTableModel mahasiswaTableModel =
            new MahasiswaTableModel();

    private final JProgressBar progressBar =
            new JProgressBar();

    // =========================================
    // PANEL MODUL TRANSAKSI
    // =========================================

    private final PeminjamanPanel peminjamanPanel =
            new PeminjamanPanel();

    private final PengembalianPanel pengembalianPanel =
            new PengembalianPanel();

    private final RiwayatTransaksiPanel riwayatTransaksiPanel =
            new RiwayatTransaksiPanel();

    // =========================================
    // NAVIGASI
    // =========================================

    private final CardLayout cardLayout =
            new CardLayout();

    private final JPanel pageContainer =
            new JPanel(cardLayout);

    private final JPanel sidebar =
            new JPanel(new BorderLayout());

    private JButton activeNavigationButton;

    private JButton peminjamanButton;

    private JButton pengembalianButton;

    private JButton riwayatButton;

    // =========================================
    // CONTROLLER TRANSAKSI
    // =========================================

    private final PeminjamanController peminjamanController;

    private final PengembalianController pengembalianController;

    private final RiwayatTransaksiController riwayatTransaksiController;

    private final TransaksiRealtimeHandler realtimeHandler;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public PinjambuFrame() {

        initializeUI();

        // Controller riwayat transaksi
        riwayatTransaksiController =
                new RiwayatTransaksiController(
                        riwayatTransaksiPanel
                );

        // Controller peminjaman
        peminjamanController =
                new PeminjamanController(
                        peminjamanPanel,
                        riwayatTransaksiController,
                        pengembalianPanel
                );

        // Controller pengembalian
        pengembalianController =
                new PengembalianController(
                        pengembalianPanel,
                        riwayatTransaksiController
                );

        // Koneksi WebSocket khusus transaksi PINJAMBU
        realtimeHandler =
                new TransaksiRealtimeHandler(
                        null,
                        pengembalianController::refreshData,
                        riwayatTransaksiController::refreshData
                );

        realtimeHandler.connect();
    }

    // =========================================
    // INITIALIZE UI
    // =========================================

    private void initializeUI() {

        setTitle("PINJAMBU - Sistem Perpustakaan");

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setLayout(new BorderLayout());

        getContentPane().setBackground(BG);

        // Kompatibilitas controller lama.
        mahasiswaTable.setModel(
                mahasiswaTableModel
        );

        progressBar.setStringPainted(true);

        progressBar.setString("Siap");

        // =====================================
        // SIDEBAR
        // =====================================

        sidebar.setBackground(Color.WHITE);

        sidebar.setPreferredSize(
                new Dimension(198, 0)
        );

        sidebar.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 0, 1, BORDER
                )
        );

        sidebar.add(
                createBrandPanel(),
                BorderLayout.NORTH
        );

        sidebar.add(
                createNavigationPanel(),
                BorderLayout.CENTER
        );

        sidebar.add(
                createProfilePanel(),
                BorderLayout.SOUTH
        );

        // =====================================
        // HALAMAN MODUL TRANSAKSI
        // =====================================

        pageContainer.setBackground(BG);

        pageContainer.add(
                peminjamanPanel,
                "PEMINJAMAN"
        );

        pageContainer.add(
                pengembalianPanel,
                "PENGEMBALIAN"
        );

        pageContainer.add(
                riwayatTransaksiPanel,
                "RIWAYAT"
        );

        add(
                sidebar,
                BorderLayout.WEST
        );

        add(
                pageContainer,
                BorderLayout.CENTER
        );

        setSize(1440, 850);

        setMinimumSize(
                new Dimension(1120, 700)
        );

        setLocationRelativeTo(null);

        // Halaman awal aplikasi
        showPage(
                "PEMINJAMAN",
                peminjamanButton
        );
    }

    // =========================================
    // BRAND DAN LOGO
    // =========================================

    private JPanel createBrandPanel() {

        JPanel brand = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        12,
                        18
                )
        );

        brand.setBackground(Color.WHITE);

        brand.setBorder(
                new EmptyBorder(2, 14, 8, 8)
        );

        JLabel logo = new JLabel();

        ImageIcon icon = loadLogo();

        if (icon != null) {

            Image image = icon.getImage()
                    .getScaledInstance(
                            42,
                            42,
                            Image.SCALE_SMOOTH
                    );

            logo.setIcon(
                    new ImageIcon(image)
            );

        } else {

            logo.setText("P");

            logo.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            25
                    )
            );

            logo.setForeground(INDIGO);
        }

        JPanel text = new JPanel();

        text.setOpaque(false);

        text.setLayout(
                new BoxLayout(
                        text,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel name =
                new JLabel("PINJAMBU");

        name.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        name.setForeground(INDIGO);

        JLabel sub =
                new JLabel("PERPUSTAKAAN");

        sub.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        9
                )
        );

        sub.setForeground(MUTED);

        text.add(name);

        text.add(sub);

        brand.add(logo);

        brand.add(text);

        return brand;
    }

    // =========================================
    // LOAD LOGO
    // =========================================

    private ImageIcon loadLogo() {

        try {

            java.net.URL resource =
                    getClass().getResource(
                            "/assets/polin.jpg"
                    );

            if (resource != null) {

                return new ImageIcon(resource);
            }

            File file =
                    new File("src/assets/polin.jpg");

            if (file.exists()) {

                return new ImageIcon(
                        file.getAbsolutePath()
                );
            }

        } catch (Exception ignored) {
        }

        return null;
    }

    // =========================================
    // SIDEBAR NAVIGATION
    // =========================================

    private JPanel createNavigationPanel() {

        JPanel nav = new JPanel();

        nav.setBackground(Color.WHITE);

        nav.setLayout(
                new BoxLayout(
                        nav,
                        BoxLayout.Y_AXIS
                )
        );

        nav.setBorder(
                new EmptyBorder(12, 10, 12, 10)
        );

        JLabel section =
                new JLabel("MENU UTAMA");

        section.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        9
                )
        );

        section.setForeground(MUTED);

        section.setBorder(
                new EmptyBorder(4, 12, 12, 0)
        );

        section.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        nav.add(section);

        // =====================================
        // MENU PEMINJAMAN
        // =====================================

        peminjamanButton =
                createNavigationButton(
                        "⇄",
                        "Peminjaman",
                        "PEMINJAMAN"
                );

        // =====================================
        // MENU PENGEMBALIAN
        // =====================================

        pengembalianButton =
                createNavigationButton(
                        "↶",
                        "Pengembalian",
                        "PENGEMBALIAN"
                );

        // =====================================
        // MENU RIWAYAT TRANSAKSI
        // =====================================

        riwayatButton =
                createNavigationButton(
                        "◷",
                        "Riwayat Transaksi",
                        "RIWAYAT"
                );

        nav.add(peminjamanButton);

        nav.add(
                Box.createVerticalStrut(5)
        );

        nav.add(pengembalianButton);

        nav.add(
                Box.createVerticalStrut(5)
        );

        nav.add(riwayatButton);

        return nav;
    }

    // =========================================
    // MEMBUAT TOMBOL NAVIGASI
    // =========================================

    private JButton createNavigationButton(
            String icon,
            String label,
            String page
    ) {

        JButton button = new JButton(
                icon + "    " + label
        );

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        11
                )
        );

        button.setForeground(NAVY);

        button.setBackground(Color.WHITE);

        button.setBorder(
                new EmptyBorder(12, 12, 12, 8)
        );

        button.setFocusPainted(false);

        button.setOpaque(true);

        button.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        42
                )
        );

        button.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.addActionListener(
                e -> showPage(page, button)
        );

        return button;
    }

    // =========================================
    // PROFIL PETUGAS
    // =========================================

    private JPanel createProfilePanel() {

        JPanel profile = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        10,
                        15
                )
        );

        profile.setBackground(Color.WHITE);

        profile.setBorder(
                new EmptyBorder(8, 12, 12, 8)
        );

        JLabel avatar = new JLabel(
                "A",
                SwingConstants.CENTER
        );

        avatar.setOpaque(true);

        avatar.setBackground(YELLOW);

        avatar.setForeground(INDIGO);

        avatar.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        16
                )
        );

        avatar.setPreferredSize(
                new Dimension(34, 34)
        );

        JPanel info = new JPanel();

        info.setOpaque(false);

        info.setLayout(
                new BoxLayout(
                        info,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel name = new JLabel(
                "Petugas Perpustakaan"
        );

        name.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        10
                )
        );

        name.setForeground(NAVY);

        JLabel role =
                new JLabel("Administrator");

        role.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        9
                )
        );

        role.setForeground(MUTED);

        info.add(name);

        info.add(role);

        profile.add(avatar);

        profile.add(info);

        return profile;
    }

    // =========================================
    // PINDAH HALAMAN
    // =========================================

    private void showPage(
            String page,
            JButton selectedButton
    ) {

        cardLayout.show(
                pageContainer,
                page
        );

        if (activeNavigationButton != null) {

            activeNavigationButton.setBackground(
                    Color.WHITE
            );

            activeNavigationButton.setForeground(
                    NAVY
            );
        }

        activeNavigationButton = selectedButton;

        if (selectedButton != null) {

            selectedButton.setBackground(YELLOW);

            selectedButton.setForeground(INDIGO);
        }
    }

    // =========================================
    // GETTER KOMPATIBILITAS DATA ANGGOTA
    // =========================================

    public JTextField getSearchField() {
        return searchField;
    }

    public JButton getAddButton() {
        return addButton;
    }

    public JButton getRefreshButton() {
        return refreshButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JTable getMahasiswaTable() {
        return mahasiswaTable;
    }

    public MahasiswaTableModel getMahasiswaTableModel() {
        return mahasiswaTableModel;
    }

    public JProgressBar getProgressBar() {
        return progressBar;
    }

    public JLabel getTotalRecordsLabel() {
        return totalRecordsLabel;
    }

    // =========================================
    // GETTER PANEL TRANSAKSI
    // =========================================

    public PeminjamanPanel getPeminjamanPanel() {
        return peminjamanPanel;
    }

    public PengembalianPanel getPengembalianPanel() {
        return pengembalianPanel;
    }

    public RiwayatTransaksiPanel getRiwayatTransaksiPanel() {
        return riwayatTransaksiPanel;
    }

    // =========================================
    // GETTER CONTROLLER TRANSAKSI
    // =========================================

    public PeminjamanController getPeminjamanController() {
        return peminjamanController;
    }

    public PengembalianController getPengembalianController() {
        return pengembalianController;
    }

    public RiwayatTransaksiController getRiwayatTransaksiController() {
        return riwayatTransaksiController;
    }
}