
package view;

import api.ApiClient;
import api.TransaksiRealtimeHandler;
import controller.PeminjamanController;
import controller.PengembalianController;
import controller.RiwayatTransaksiController;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardFrame extends JFrame {

    private JButton logoutButton = new JButton("Logout");

    // Label statistik
    private JLabel totalBukuValue;
    private JLabel anggotaAktifValue;
    private JLabel sedangDipinjamValue;
    private JLabel terlambatValue;

    // Model tabel transaksi
    private DefaultTableModel transactionModel;

    // =========================================
        // NAVIGASI HALAMAN
        // =========================================

        private final CardLayout cardLayout =
                new CardLayout();

        private final JPanel pageContainer =
                new JPanel(cardLayout);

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
        // CONTROLLER TRANSAKSI
        // =========================================

        private PeminjamanController peminjamanController;

        private PengembalianController pengembalianController;

        private RiwayatTransaksiController riwayatTransaksiController;

        private TransaksiRealtimeHandler realtimeHandler;

    public DashboardFrame() {

        setTitle("PINJAMBU - Dashboard");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // =========================
        // SIDEBAR
        // =========================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(
                0, 0, 0, 1, new Color(225, 228, 235)));

        // LOGO POLINDRA
        JLabel logoPolindra = new JLabel();
        java.io.File logoFile =
                new java.io.File("assets/logo-polindra.jpeg");

        if (logoFile.exists()) {
            ImageIcon originalIcon =
                    new ImageIcon(logoFile.getAbsolutePath());

            Image scaledImage = originalIcon.getImage()
                    .getScaledInstance(48, 48, Image.SCALE_SMOOTH);

            logoPolindra.setIcon(new ImageIcon(scaledImage));
        } else {
            logoPolindra.setText("POLINDRA");
            System.err.println(
                    "Logo POLINDRA tidak ditemukan: "
                    + logoFile.getAbsolutePath());
        }

        // BRAND PINJAMBU
        JLabel logoText = new JLabel("PINJAMBU");
        logoText.setFont(new Font("Arial", Font.BOLD, 19));
        logoText.setForeground(new Color(22, 20, 120));

        JPanel brandPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandPanel.setBackground(Color.WHITE);
        brandPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 12, 25, 5));

        brandPanel.add(logoPolindra);
        brandPanel.add(logoText);

        sidebar.add(brandPanel);

        // MENU UTAMA
        JLabel menuTitle = new JLabel("MENU UTAMA");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 10));
        menuTitle.setForeground(Color.GRAY);
        menuTitle.setBorder(
                BorderFactory.createEmptyBorder(0, 25, 15, 0));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuTitle);

        sidebar.add(createMenuButton("Dashboard"));
        sidebar.add(createMenuButton("Data Buku"));
        sidebar.add(createMenuButton("Data Anggota"));
        sidebar.add(createMenuButton("Peminjaman"));
        sidebar.add(createMenuButton("Pengembalian"));
        sidebar.add(createMenuButton("Riwayat Transaksi"));

        sidebar.add(Box.createVerticalGlue());

        // IDENTITAS PETUGAS
        JLabel petugas = new JLabel(
                "<html><b>Petugas Perpustakaan</b><br>"
                + "<font color='gray'>Petugas</font></html>");

        petugas.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 10));
        petugas.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(petugas);

        // TOMBOL LOGOUT
        logoutButton.setMaximumSize(new Dimension(170, 38));
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(170, 40, 40));
        logoutButton.setFocusPainted(false);

        sidebar.add(logoutButton);
        sidebar.add(Box.createVerticalStrut(20));

        // =========================
        // CONTENT
        // =========================
        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(new Color(245, 246, 250));
        content.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel welcome = new JLabel(
                "Ringkasan aktivitas perpustakaan hari ini");
        welcome.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(
                headingPanel, BoxLayout.Y_AXIS));

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(welcome);

        JLabel userInfo = new JLabel("Petugas  •  Petugas");
        userInfo.setFont(new Font("Arial", Font.BOLD, 13));

        header.add(headingPanel, BorderLayout.WEST);
        header.add(userInfo, BorderLayout.EAST);

        // =========================
        // STATISTIK
        // =========================
        JPanel statistics = new JPanel(
                new GridLayout(1, 4, 12, 0));
        statistics.setOpaque(false);

        JPanel cardBuku = createCard(
                "Total Buku", "0", "Koleksi terdaftar");
        totalBukuValue =
                (JLabel) cardBuku.getClientProperty("valueLabel");

        JPanel cardAnggota = createCard(
                "Anggota Aktif", "0", "Anggota perpustakaan");
        anggotaAktifValue =
                (JLabel) cardAnggota.getClientProperty("valueLabel");

        JPanel cardDipinjam = createCard(
                "Sedang Dipinjam", "0", "Dalam peminjaman");
        sedangDipinjamValue =
                (JLabel) cardDipinjam.getClientProperty("valueLabel");

        JPanel cardTerlambat = createCard(
                "Terlambat", "0", "Perlu ditindaklanjuti");
        terlambatValue =
                (JLabel) cardTerlambat.getClientProperty("valueLabel");

        statistics.add(cardBuku);
        statistics.add(cardAnggota);
        statistics.add(cardDipinjam);
        statistics.add(cardTerlambat);

        // =========================
        // TRANSAKSI TERBARU
        // =========================
        JPanel transactionPanel = new JPanel(
                new BorderLayout(0, 15));

        transactionPanel.setBackground(Color.WHITE);
        transactionPanel.setBorder(
                BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel transactionTitle =
                new JLabel("Transaksi Terbaru");
        transactionTitle.setFont(
                new Font("Arial", Font.BOLD, 18));

        String[] columns = {
            "Kode", "Anggota", "Tanggal", "Status"
        };

        transactionModel = new DefaultTableModel(
                columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(transactionModel);
        table.setRowHeight(38);
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);

        transactionPanel.add(
                transactionTitle, BorderLayout.NORTH);
        transactionPanel.add(
                scrollPane, BorderLayout.CENTER);

        // =========================
        // BAGIAN BAWAH
        // =========================
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(transactionPanel, BorderLayout.CENTER);

        // =========================
        // SUSUN CONTENT
        // =========================
        JPanel center = new JPanel(
                new BorderLayout(0, 20));

        center.setOpaque(false);

        center.add(statistics, BorderLayout.NORTH);
        center.add(bottom, BorderLayout.CENTER);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        // =========================================
        // MENDAFTARKAN HALAMAN APLIKASI
        // =========================================

        pageContainer.add(content, "DASHBOARD");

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

        // Menampilkan sidebar dan halaman utama
        add(sidebar, BorderLayout.WEST);
        add(pageContainer, BorderLayout.CENTER);

        // Halaman pertama setelah login
        cardLayout.show(pageContainer, "DASHBOARD");

        // =========================================
        // INISIALISASI CONTROLLER TRANSAKSI
        // =========================================

        // Controller Riwayat Transaksi
        riwayatTransaksiController =
                new RiwayatTransaksiController(
                        riwayatTransaksiPanel
                );

        // Controller Peminjaman
        peminjamanController =
                new PeminjamanController(
                        peminjamanPanel,
                        riwayatTransaksiController,
                        pengembalianPanel
                );

        // Controller Pengembalian
        pengembalianController =
                new PengembalianController(
                        pengembalianPanel,
                        riwayatTransaksiController
                );

        // =========================================
        // KONEKSI WEBSOCKET REAL-TIME
        // =========================================

        realtimeHandler =
                new TransaksiRealtimeHandler(
                        null,
                        pengembalianController::refreshData,
                        riwayatTransaksiController::refreshData
                );

        realtimeHandler.connect();

        // Ambil data Dashboard dari API
        loadDashboard();
                }

    // =========================
    // METHOD MENU
    // =========================
    private JButton createMenuButton(String text) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(190, 43));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(new Color(40, 50, 80));
        button.setBackground(Color.WHITE);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 10, 10));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.PLAIN, 13));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Navigasi halaman
        button.addActionListener(e -> {

                switch (text) {

                case "Dashboard":
                        cardLayout.show(pageContainer, "DASHBOARD");
                        break;

                case "Peminjaman":
                        cardLayout.show(pageContainer, "PEMINJAMAN");
                        break;

                case "Pengembalian":
                        cardLayout.show(pageContainer, "PENGEMBALIAN");
                        break;

                case "Riwayat Transaksi":
                        cardLayout.show(pageContainer, "RIWAYAT");
                        break;

                default:
                        break;
                }
        });

        return button;
        }

    // =========================
    // METHOD KARTU STATISTIK
    // =========================
    private JPanel createCard(
            String title, String value, String description) {

        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(
                card, BoxLayout.Y_AXIS));

        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 232, 238)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 27));
        valueLabel.setForeground(new Color(22, 20, 120));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(
                new Font("Arial", Font.PLAIN, 10));
        descriptionLabel.setForeground(Color.GRAY);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(descriptionLabel);

        card.putClientProperty("valueLabel", valueLabel);

        return card;
    }

    // =========================
    // LOAD DATA DASHBOARD
    // =========================
    private void loadDashboard() {

        SwingWorker<String, Void> worker =
                new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() throws Exception {

                ApiClient api = new ApiClient();

                return api.get("dashboard");
            }

            @Override
            protected void done() {

                try {

                    String response = get();

                    JsonObject root =
                            new JsonParser().parse(response)
                                    .getAsJsonObject();

                    if (!root.get("success").getAsBoolean()) {
                        throw new Exception(
                                "API Dashboard gagal.");
                    }

                    JsonObject data =
                            root.getAsJsonObject("data");

                    // Mengisi statistik
                    JsonObject summary =
                            data.getAsJsonObject("summary");

                    totalBukuValue.setText(
                            summary.get("total_buku").getAsString());

                    anggotaAktifValue.setText(
                            summary.get("anggota_aktif").getAsString());

                    sedangDipinjamValue.setText(
                            summary.get("sedang_dipinjam").getAsString());

                    terlambatValue.setText(
                            summary.get("terlambat").getAsString());

                    // Mengisi tabel transaksi terbaru
                    transactionModel.setRowCount(0);

                    JsonArray transactions =
                            data.getAsJsonArray("latest_transactions");

                    for (int i = 0; i < transactions.size(); i++) {

                        JsonObject transaction =
                                transactions.get(i).getAsJsonObject();

                        transactionModel.addRow(new Object[]{
                            transaction.get("kode").getAsString(),
                            transaction.get("anggota").getAsString(),
                            transaction.get("tanggal").getAsString(),
                            transaction.get("status").getAsString()
                        });
                    }

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                            DashboardFrame.this,
                            "Gagal mengambil data Dashboard: "
                                    + e.getMessage(),
                            "Kesalahan API",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    // =========================
    // GETTER LOGOUT
    // =========================
    // =========================================
        // MENUTUP KONEKSI WEBSOCKET
        // =========================================

        @Override
        public void dispose() {

        if (realtimeHandler != null) {

                realtimeHandler.disconnect();
        }

        super.dispose();
        }

        // =========================================
        // GETTER LOGOUT
        // =========================================

        public JButton getLogoutButton() {
        return logoutButton;
        }
}
