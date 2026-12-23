package view;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DashboardFrame extends JFrame {

    private static final Color SIDEBAR_ACTIVE_BG = new Color(255, 245, 184);
    private static final Color SIDEBAR_HOVER_BG = new Color(245, 247, 251);
    private static final Color SIDEBAR_BORDER = new Color(231, 234, 240);
    private static final Color AVATAR_YELLOW = new Color(255, 240, 153);

    private final JButton logoutButton = PinjambuStyle.dangerButton("Logout");

    // Layout untuk perpindahan halaman
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    // Map tombol menu sidebar untuk active state
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();
    private String activeKey = "dashboard";

    // Label statistik
    private JLabel totalBukuValue;
    private JLabel anggotaAktifValue;
    private JLabel sedangDipinjamValue;
    private JLabel terlambatValue;

    // Model tabel transaksi
    private DefaultTableModel transactionModel;

    public DashboardFrame() {

        setTitle("PINJAMBU - Dashboard");
        setSize(1240, 760);
        setMinimumSize(new Dimension(1000, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // =================================
        // SIDEBAR (putih modern sesuai mockup)
        // =================================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(228, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, SIDEBAR_BORDER));

        // Brand header dengan logo Polindra
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);
        brandPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandPanel.setBorder(new EmptyBorder(22, 16, 26, 12));
        brandPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel logoIcon = new JLabel(createBrandIcon());
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel brandTitle = new JLabel("PINJAMBU");
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        brandTitle.setForeground(PinjambuStyle.NAVY);

        JLabel brandSub = new JLabel("PERPUSTAKAAN");
        brandSub.setFont(new Font("SansSerif", Font.BOLD, 9));
        brandSub.setForeground(PinjambuStyle.MUTED);

        brandText.add(brandTitle);
        brandText.add(Box.createVerticalStrut(1));
        brandText.add(brandSub);

        brandPanel.add(logoIcon);
        brandPanel.add(brandText);
        sidebar.add(brandPanel);

        // Label MENU UTAMA
        JLabel menuLabel = new JLabel("MENU UTAMA");
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        menuLabel.setForeground(PinjambuStyle.MUTED);
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuLabel.setBorder(new EmptyBorder(0, 22, 10, 0));
        sidebar.add(menuLabel);

        // Tombol menu
        addMenuButton(sidebar, "Dashboard", "dashboard", "grid");
        addMenuButton(sidebar, "Data Buku", "buku", "book");
        addMenuButton(sidebar, "Data Anggota", "anggota", "user");
        addMenuButton(sidebar, "Peminjaman", "peminjaman", "borrow");
        addMenuButton(sidebar, "Pengembalian", "pengembalian", "return");
        addMenuButton(sidebar, "Riwayat Transaksi", "riwayat", "history");

        sidebar.add(Box.createVerticalGlue());

        // Profil petugas di bagian bawah
        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        profilePanel.setOpaque(false);
        profilePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilePanel.setBorder(new EmptyBorder(12, 16, 12, 12));
        profilePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel avatar = new JLabel(createAvatarIcon());

        JPanel profileText = new JPanel();
        profileText.setOpaque(false);
        profileText.setLayout(new BoxLayout(profileText, BoxLayout.Y_AXIS));

        JLabel userName = new JLabel("Petugas Perpustakaan");
        userName.setFont(new Font("SansSerif", Font.BOLD, 11));
        userName.setForeground(PinjambuStyle.TEXT);

        JLabel userRole = new JLabel("Administrator");
        userRole.setFont(new Font("SansSerif", Font.PLAIN, 10));
        userRole.setForeground(PinjambuStyle.MUTED);

        profileText.add(userName);
        profileText.add(Box.createVerticalStrut(2));
        profileText.add(userRole);

        profilePanel.add(avatar);
        profilePanel.add(profileText);
        sidebar.add(profilePanel);

        // Logout button
        JPanel logoutWrap = new JPanel(new BorderLayout());
        logoutWrap.setOpaque(false);
        logoutWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutWrap.setBorder(new EmptyBorder(0, 18, 20, 18));
        logoutWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        logoutButton.setPreferredSize(new Dimension(0, 36));
        logoutWrap.add(logoutButton, BorderLayout.CENTER);
        sidebar.add(logoutWrap);

        // =================================
        // HALAMAN KONTEN
        // =================================
        mainPanel.add(createDashboardPanel(), "dashboard");
        mainPanel.add(new DataBukuPanel(), "buku");
        mainPanel.add(new DataAnggotaPanel(), "anggota");
        mainPanel.add(createPlaceholder("Peminjaman"), "peminjaman");
        mainPanel.add(createPlaceholder("Pengembalian"), "pengembalian");
        mainPanel.add(createPlaceholder("Riwayat Transaksi"), "riwayat");

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        showPage("dashboard");
        loadDashboard();
    }

    private void addMenuButton(JPanel sidebar, String text, String key, String iconType) {
        JButton button = new JButton(text, createNavIcon(iconType, PinjambuStyle.MUTED)) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean isActive = key.equals(activeKey);
                if (isActive || getModel().isRollover()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(isActive ? SIDEBAR_ACTIVE_BG : SIDEBAR_HOVER_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };

        button.setName(iconType);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(PinjambuStyle.TEXT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(12);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 14, 10, 12));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        button.addActionListener(e -> showPage(key));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setBorder(new EmptyBorder(2, 12, 2, 12));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        wrapper.add(button, BorderLayout.CENTER);

        sidebar.add(wrapper);
        menuButtons.put(key, button);
    }

    private void showPage(String key) {
        activeKey = key;
        cardLayout.show(mainPanel, key);
        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(key);
            JButton btn = entry.getValue();
            Color fg = isActive ? PinjambuStyle.NAVY : PinjambuStyle.TEXT;
            Color iconColor = isActive ? PinjambuStyle.NAVY : PinjambuStyle.MUTED;
            btn.setForeground(fg);
            btn.setIcon(createNavIcon(btn.getName(), iconColor));
            btn.repaint();
        }
    }

    private Icon createBrandIcon() {
        BufferedImage loaded = null;
        try {
            try (InputStream in = getClass().getResourceAsStream("/assets/logo-polindra.jpg")) {
                if (in != null) {
                    loaded = ImageIO.read(in);
                }
            }
            if (loaded == null) {
                File f1 = new File("src/assets/logo-polindra.jpg");
                File f2 = new File("assets/logo-polindra.jpeg");
                if (f1.exists()) {
                    loaded = ImageIO.read(f1);
                } else if (f2.exists()) {
                    loaded = ImageIO.read(f2);
                }
            }
        } catch (Exception ignored) {
        }

        final BufferedImage logoImg = loaded;
        final int size = 38;

        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                if (logoImg != null) {
                    g2.setClip(new Ellipse2D.Double(x, y, size, size));
                    g2.drawImage(logoImg, x, y, size, size, null);
                } else {
                    g2.setColor(new Color(245, 200, 35));
                    g2.fill(new Ellipse2D.Double(x, y, size, size));
                    g2.setColor(PinjambuStyle.NAVY);
                    g2.fill(new Ellipse2D.Double(x + 4, y + 4, size - 8, size - 8));
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private Icon createAvatarIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AVATAR_YELLOW);
                g2.fill(new Ellipse2D.Double(x, y, 32, 32));
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 32;
            }

            @Override
            public int getIconHeight() {
                return 32;
            }
        };
    }

    private Icon createNavIcon(String type, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (type) {
                    case "grid" -> {
                        g2.drawRoundRect(x + 2, y + 2, 5, 5, 1, 1);
                        g2.drawRoundRect(x + 9, y + 2, 5, 5, 1, 1);
                        g2.drawRoundRect(x + 2, y + 9, 5, 5, 1, 1);
                        g2.drawRoundRect(x + 9, y + 9, 5, 5, 1, 1);
                    }
                    case "book" -> {
                        g2.drawRoundRect(x + 3, y + 2, 10, 12, 2, 2);
                        g2.drawLine(x + 6, y + 2, x + 6, y + 14);
                        g2.drawLine(x + 8, y + 6, x + 11, y + 6);
                    }
                    case "user" -> {
                        g2.drawOval(x + 5, y + 2, 6, 6);
                        Path2D p = new Path2D.Double();
                        p.moveTo(x + 2, y + 14);
                        p.quadTo(x + 8, y + 8, x + 14, y + 14);
                        g2.draw(p);
                    }
                    case "borrow" -> {
                        g2.drawLine(x + 3, y + 6, x + 13, y + 6);
                        g2.drawLine(x + 10, y + 3, x + 13, y + 6);
                        g2.drawLine(x + 10, y + 9, x + 13, y + 6);
                        g2.drawLine(x + 3, y + 11, x + 11, y + 11);
                    }
                    case "return" -> {
                        g2.drawLine(x + 13, y + 6, x + 3, y + 6);
                        g2.drawLine(x + 6, y + 3, x + 3, y + 6);
                        g2.drawLine(x + 6, y + 9, x + 3, y + 6);
                        g2.drawLine(x + 5, y + 11, x + 13, y + 11);
                    }
                    default -> {
                        g2.drawOval(x + 2, y + 2, 12, 12);
                        g2.drawLine(x + 8, y + 5, x + 8, y + 8);
                        g2.drawLine(x + 8, y + 8, x + 11, y + 10);
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    // =================================
    // HALAMAN DASHBOARD
    // =================================
    private JPanel createDashboardPanel() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(PinjambuStyle.BG);
        content.setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel crumb = PinjambuStyle.breadcrumb("Perpustakaan / PINJAMBU");
        crumb.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(PinjambuStyle.TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel welcome = new JLabel("Ringkasan aktivitas perpustakaan hari ini");
        welcome.setFont(new Font("SansSerif", Font.PLAIN, 12));
        welcome.setForeground(PinjambuStyle.MUTED);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        topSection.add(crumb);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(heading);
        topSection.add(Box.createVerticalStrut(3));
        topSection.add(welcome);

        // STATISTIK (4 kartu terhubung ke API)
        JPanel statistics = new JPanel(new GridLayout(1, 4, 14, 0));
        statistics.setOpaque(false);

        JPanel cardBuku = createCard("Total Buku", "0", "Koleksi terdaftar");
        totalBukuValue = (JLabel) cardBuku.getClientProperty("valueLabel");

        JPanel cardAnggota = createCard("Anggota Aktif", "0", "Anggota perpustakaan");
        anggotaAktifValue = (JLabel) cardAnggota.getClientProperty("valueLabel");

        JPanel cardDipinjam = createCard("Sedang Dipinjam", "0", "Dalam peminjaman");
        sedangDipinjamValue = (JLabel) cardDipinjam.getClientProperty("valueLabel");

        JPanel cardTerlambat = createCard("Terlambat", "0", "Perlu ditindaklanjuti");
        terlambatValue = (JLabel) cardTerlambat.getClientProperty("valueLabel");

        statistics.add(cardBuku);
        statistics.add(cardAnggota);
        statistics.add(cardDipinjam);
        statistics.add(cardTerlambat);

        // TRANSAKSI TERBARU
        JPanel transactionPanel = PinjambuStyle.card();

        JLabel transactionTitle = new JLabel("Transaksi Terbaru");
        transactionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        transactionTitle.setForeground(PinjambuStyle.TEXT);

        String[] columns = { "Kode", "Anggota", "Tanggal", "Status" };
        transactionModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(transactionModel);
        PinjambuStyle.table(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setBackground(Color.WHITE);

        transactionPanel.add(transactionTitle, BorderLayout.NORTH);
        transactionPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(statistics, BorderLayout.NORTH);
        center.add(transactionPanel, BorderLayout.CENTER);

        content.add(topSection, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        return content;
    }

    private JPanel createCard(String title, String value, String description) {
        JPanel card = PinjambuStyle.card();
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        titleLabel.setForeground(PinjambuStyle.MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        valueLabel.setForeground(PinjambuStyle.NAVY);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descriptionLabel.setForeground(PinjambuStyle.MUTED);

        inner.add(titleLabel);
        inner.add(Box.createVerticalStrut(10));
        inner.add(valueLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(descriptionLabel);

        card.add(inner, BorderLayout.CENTER);
        card.putClientProperty("valueLabel", valueLabel);
        return card;
    }

    private JPanel createPlaceholder(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(PinjambuStyle.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel crumb = PinjambuStyle.breadcrumb("Perpustakaan / PINJAMBU");
        crumb.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 25));
        label.setForeground(PinjambuStyle.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        topSection.add(crumb);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(label);

        panel.add(topSection, BorderLayout.NORTH);
        return panel;
    }

    // =========================
    // LOAD DATA DASHBOARD
    // =========================
    private void loadDashboard() {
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
                    JsonObject root = JsonParser.parseString(response).getAsJsonObject();

                    if (!root.has("success") || !root.get("success").getAsBoolean()) {
                        throw new Exception(
                            root.has("message") ? root.get("message").getAsString() : "API Dashboard gagal."
                        );
                    }

                    JsonObject data = root.getAsJsonObject("data");
                    JsonObject summary = data.getAsJsonObject("summary");

                    totalBukuValue.setText(summary.get("total_buku").getAsString());
                    anggotaAktifValue.setText(summary.get("anggota_aktif").getAsString());
                    sedangDipinjamValue.setText(summary.get("sedang_dipinjam").getAsString());
                    terlambatValue.setText(summary.get("terlambat").getAsString());

                    transactionModel.setRowCount(0);
                    JsonArray transactions = data.getAsJsonArray("latest_transactions");

                    for (int i = 0; i < transactions.size(); i++) {
                        JsonObject transaction = transactions.get(i).getAsJsonObject();
                        transactionModel.addRow(new Object[]{
                            transaction.get("kode").getAsString(),
                            transaction.get("anggota").getAsString(),
                            transaction.get("tanggal").getAsString(),
                            transaction.get("status").getAsString()
                        });
                    }
                } catch (Exception e) {
                    System.err.println("Gagal mengambil data Dashboard: " + e.getMessage());
                }
            }
        }.execute();
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }
}
