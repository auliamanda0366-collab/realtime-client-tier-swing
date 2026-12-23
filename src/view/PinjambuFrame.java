package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PinjambuFrame extends JFrame {

    private final CardLayout layout = new CardLayout();
    private final JPanel pages = new JPanel(layout);

    public PinjambuFrame() {

        setTitle("PINJAMBU - Perpustakaan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setSize(1180, 720);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel side = new JPanel();

        side.setBackground(Color.WHITE);
        side.setPreferredSize(new Dimension(185, 0));

        side.setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 0, 1,
                new Color(231, 234, 240)
            )
        );

        side.setLayout(
            new BoxLayout(side, BoxLayout.Y_AXIS)
        );

        JLabel brand = new JLabel(
            "<html><b>◉ PINJAMBU</b><br>"
            + "<small>　　 PERPUSTAKAAN</small></html>"
        );

        brand.setForeground(PinjambuStyle.NAVY);
        brand.setFont(new Font("SansSerif", Font.BOLD, 17));
        brand.setBorder(
            new EmptyBorder(22, 15, 28, 5)
        );

        side.add(brand);

        JLabel menu = new JLabel("MENU UTAMA");

        menu.setFont(new Font("SansSerif", Font.BOLD, 10));
        menu.setForeground(PinjambuStyle.MUTED);

        menu.setBorder(
            new EmptyBorder(0, 16, 12, 0)
        );

        side.add(menu);

        nav(side, "Dashboard", "dashboard");
        nav(side, "Data Buku", "buku");
        nav(side, "Data Anggota", "anggota");
        nav(side, "Peminjaman", "dashboard");
        nav(side, "Pengembalian", "dashboard");
        nav(side, "Riwayat Transaksi", "dashboard");

        side.add(Box.createVerticalGlue());

        JLabel user = new JLabel(
            "<html><b>Petugas Perpustakaan</b><br>"
            + "<small>Administrator</small></html>"
        );

        user.setBorder(
            new EmptyBorder(20, 15, 25, 5)
        );

        side.add(user);

        pages.add(
            placeholder("Dashboard"),
            "dashboard"
        );

        pages.add(
            new DataBukuPanel(),
            "buku"
        );

        pages.add(
            new DataAnggotaPanel(),
            "anggota"
        );

        add(side, BorderLayout.WEST);
        add(pages, BorderLayout.CENTER);

        layout.show(pages, "buku");
    }

    private void nav(
        JPanel panel,
        String text,
        String key
    ) {

        JButton b = new JButton(text);

        b.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        b.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        b.setForeground(PinjambuStyle.TEXT);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);

        b.setBorder(
            new EmptyBorder(12, 16, 12, 8)
        );

        b.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        b.addActionListener(
            e -> layout.show(pages, key)
        );

        panel.add(b);
    }

    private JPanel placeholder(String s) {

        JPanel p = new JPanel(new BorderLayout());

        p.setBackground(PinjambuStyle.BG);

        JLabel l = new JLabel(
            s + " - halaman contoh"
        );

        l.setFont(
            new Font("SansSerif", Font.BOLD, 24)
        );

        l.setForeground(PinjambuStyle.TEXT);

        l.setBorder(
            new EmptyBorder(30, 30, 30, 30)
        );

        p.add(l, BorderLayout.NORTH);

        return p;
    }
}