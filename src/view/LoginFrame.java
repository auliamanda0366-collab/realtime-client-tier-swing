
package view;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;

public class LoginFrame extends JFrame {

    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JButton loginButton = new JButton("Masuk ke Dashboard");

    public LoginFrame() {
        setTitle("PINJAMBU - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // Panel kiri
        JPanel leftPanel = new JPanel(
            new MigLayout("fill, insets 40", "[grow]", "[]push[]20[]20[]push")
        );
        leftPanel.setBackground(new Color(22, 20, 120));

        JLabel logo = new JLabel("◉  PINJAMBU");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel heading = new JLabel(
            "<html>Kelola perpustakaan<br>lebih mudah dan teratur.</html>"
        );
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel description = new JLabel(
            "<html>Sistem Peminjaman dan Pengembalian Buku<br>" +
            "Perpustakaan Politeknik Negeri Indramayu.</html>"
        );
        description.setForeground(Color.WHITE);

        leftPanel.add(logo, "wrap");
        leftPanel.add(heading, "wrap");
        leftPanel.add(description, "wrap");

        // Panel kanan
        JPanel rightPanel = new JPanel(
            new MigLayout("fill, insets 40", "[grow]", "[grow]")
        );
        rightPanel.setBackground(new Color(245, 246, 250));

        JPanel card = new JPanel(
            new MigLayout("fillx, insets 30", "[grow]", "[]15[]10[]10[]10[]")
        );
        card.setBackground(Color.WHITE);

        JLabel title = new JLabel("Selamat datang!");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel subtitle = new JLabel(
            "Masuk ke akun petugas untuk melanjutkan."
        );

        card.add(title, "wrap");
        card.add(subtitle, "wrap");

        card.add(new JLabel("Username"), "wrap");
        card.add(usernameField, "growx, h 38!, wrap");

        card.add(new JLabel("Password"), "wrap");
        card.add(passwordField, "growx, h 38!, wrap");

        loginButton.setBackground(new Color(22, 20, 120));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        card.add(loginButton, "left, gaptop 10, wrap");

        card.add(new JLabel(
            "PINJAMBU • Perpustakaan Politeknik Negeri Indramayu"
        ), "gaptop 10");

        rightPanel.add(card, "w 85%, h 55%, center");

        add(leftPanel);
        add(rightPanel);
    }

    public JTextField getUsernameField() {
        return usernameField;
    }

    public JPasswordField getPasswordField() {
        return passwordField;
    }

    public JButton getLoginButton() {
        return loginButton;
    }
}
