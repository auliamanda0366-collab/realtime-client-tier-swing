
package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardFrame extends JFrame {

    private JButton logoutButton = new JButton("Logout");

    public DashboardFrame() {
        setTitle("PINJAMBU - Dashboard");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(22, 20, 120));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  PINJAMBU");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setBorder(BorderFactory.createEmptyBorder(30, 10, 40, 10));

        sidebar.add(logo);
        sidebar.add(createMenuButton("Dashboard"));
        sidebar.add(createMenuButton("Data Buku"));
        sidebar.add(createMenuButton("Data Anggota"));
        sidebar.add(createMenuButton("Peminjaman"));
        sidebar.add(createMenuButton("Pengembalian"));
        sidebar.add(createMenuButton("Riwayat Transaksi"));

        sidebar.add(Box.createVerticalGlue());

        JButton logout = new JButton("Logout");
        logout.setMaximumSize(new Dimension(190, 45));
        logout.setAlignmentX(Component.CENTER_ALIGNMENT);
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(170, 40, 40));
        sidebar.add(logout);
        sidebar.add(Box.createVerticalStrut(25));

        // CONTENT
        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(new Color(245, 246, 250));
        content.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel welcome = new JLabel("Selamat datang di PINJAMBU");
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.NORTH);
        header.add(welcome, BorderLayout.SOUTH);

        // STATISTIK
        JPanel statistics = new JPanel(new GridLayout(1, 3, 15, 0));
        statistics.setOpaque(false);

        statistics.add(createCard("Total Buku", "0"));
        statistics.add(createCard("Total Anggota", "0"));
        statistics.add(createCard("Peminjaman Aktif", "0"));

        // TRANSAKSI TERLAMBAT
        JLabel overdueTitle = new JLabel("Transaksi Terlambat");
        overdueTitle.setFont(new Font("Arial", Font.BOLD, 20));

        String[] columns = {
            "Kode Transaksi",
            "Nama Peminjam",
            "Tanggal Pinjam",
            "Batas Pengembalian",
            "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(35);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );
        tablePanel.add(overdueTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 25));
        center.setOpaque(false);
        center.add(statistics, BorderLayout.NORTH);
        center.add(tablePanel, BorderLayout.CENTER);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(220, 48));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(22, 20, 120));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }

    private JPanel createCard(String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 30));
        valueLabel.setForeground(new Color(22, 20, 120));

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(valueLabel);

        return card;
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }
}
