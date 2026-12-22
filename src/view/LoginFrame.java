
package view;

import java.awt.*;
import java.io.File;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;

public class LoginFrame extends JFrame {

    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JButton loginButton = new JButton("Masuk ke Dashboard");

    // Tombol untuk melihat password
    private JButton togglePasswordButton = new JButton("👁");

    public LoginFrame() {
        setTitle("PINJAMBU - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // =========================
        // PANEL KIRI
        // =========================
        JPanel leftPanel = new JPanel(
            new MigLayout(
                "fill, insets 40",
                "[grow]",
                "[]push[]20[]20[]push"
            )
        );

        leftPanel.setBackground(new Color(22, 20, 120));

        // LOGO POLINDRA
        JLabel logoImageLabel = new JLabel();

        File logoFile = new File("assets/logo-polindra.jpeg");

        if (logoFile.exists()) {
            ImageIcon originalIcon = new ImageIcon(
                logoFile.getAbsolutePath()
            );

            Image logoImage = originalIcon.getImage()
                .getScaledInstance(50, 50, Image.SCALE_SMOOTH);

            logoImageLabel.setIcon(new ImageIcon(logoImage));
        } else {
            System.err.println(
                "Logo POLINDRA tidak ditemukan: "
                + logoFile.getAbsolutePath()
            );
        }

        // NAMA APLIKASI
        JLabel logoText = new JLabel("PINJAMBU");
        logoText.setForeground(Color.WHITE);
        logoText.setFont(
            new Font("Arial", Font.BOLD, 24)
        );

        // PANEL BRAND
        JPanel brandPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        brandPanel.setOpaque(false);
        brandPanel.add(logoImageLabel);
        brandPanel.add(logoText);

        // JUDUL
        JLabel heading = new JLabel(
            "<html>Kelola perpustakaan<br>"
            + "lebih mudah dan teratur.</html>"
        );

        heading.setForeground(Color.WHITE);
        heading.setFont(
            new Font("Arial", Font.BOLD, 30)
        );

        // DESKRIPSI
        JLabel description = new JLabel(
            "<html>Sistem Peminjaman dan Pengembalian Buku<br>"
            + "Perpustakaan Politeknik Negeri Indramayu.</html>"
        );

        description.setForeground(Color.WHITE);

        leftPanel.add(brandPanel, "wrap");
        leftPanel.add(heading, "wrap");
        leftPanel.add(description, "wrap");

        // =========================
        // PANEL KANAN
        // =========================
        JPanel rightPanel = new JPanel(
            new MigLayout(
                "fill, insets 40",
                "[grow]",
                "[grow]"
            )
        );

        rightPanel.setBackground(
            new Color(245, 246, 250)
        );

        JPanel card = new JPanel(
            new MigLayout(
                "fillx, insets 30",
                "[grow]",
                "[]15[]10[]10[]10[]"
            )
        );

        card.setBackground(Color.WHITE);

        JLabel title = new JLabel("Selamat datang!");
        title.setFont(
            new Font("Arial", Font.BOLD, 26)
        );

        JLabel subtitle = new JLabel(
            "Masuk ke akun petugas untuk melanjutkan."
        );

        card.add(title, "wrap");
        card.add(subtitle, "wrap");

        // USERNAME
        card.add(new JLabel("Username"), "wrap");
        card.add(usernameField, "growx, h 38!, wrap");

        // =========================
        // PASSWORD DENGAN MATA
        // =========================
        card.add(new JLabel("Password"), "wrap");

        JPanel passwordPanel = new JPanel(
            new BorderLayout()
        );

        passwordPanel.setBackground(Color.WHITE);

        passwordPanel.setBorder(
            BorderFactory.createLineBorder(
                new Color(210, 210, 210)
            )
        );

        passwordField.setBorder(
            BorderFactory.createEmptyBorder(5, 8, 5, 5)
        );

        togglePasswordButton.setBorder(
            BorderFactory.createEmptyBorder(0, 10, 0, 10)
        );

        togglePasswordButton.setBackground(Color.WHITE);
        togglePasswordButton.setFocusPainted(false);
        togglePasswordButton.setBorderPainted(false);
        togglePasswordButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        // Simpan karakter password asli
        final char defaultEchoChar = passwordField.getEchoChar();

        togglePasswordButton.addActionListener(e -> {
            if (passwordField.getEchoChar() == 0) {
                passwordField.setEchoChar(defaultEchoChar);
                togglePasswordButton.setText("👁");
            } else {
                passwordField.setEchoChar((char) 0);
                togglePasswordButton.setText("🙈");
            }
        });

        passwordPanel.add(
            passwordField,
            BorderLayout.CENTER
        );

        passwordPanel.add(
            togglePasswordButton,
            BorderLayout.EAST
        );

        card.add(
            passwordPanel,
            "growx, h 38!, wrap"
        );

        // =========================
        // TOMBOL LOGIN
        // =========================
        loginButton.setBackground(
            new Color(22, 20, 120)
        );

        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        card.add(
            loginButton,
            "left, gaptop 10, wrap"
        );

        // FOOTER
        card.add(
            new JLabel(
                "PINJAMBU • Perpustakaan Politeknik Negeri Indramayu"
            ),
            "gaptop 10"
        );

        rightPanel.add(
            card,
            "w 85%, h 55%, center"
        );

        // TAMBAHKAN PANEL KE FRAME
        add(leftPanel);
        add(rightPanel);
    }

    // =========================
    // GETTER USERNAME
    // =========================
    public JTextField getUsernameField() {
        return usernameField;
    }

    // =========================
    // GETTER PASSWORD
    // =========================
    public JPasswordField getPasswordField() {
        return passwordField;
    }

    // =========================
    // GETTER TOMBOL LOGIN
    // =========================
    public JButton getLoginButton() {
        return loginButton;
    }
}
