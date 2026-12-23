package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PeminjamanPanel extends JPanel {

    private static final Color NAVY = new Color(31, 42, 85);
    private static final Color INDIGO = new Color(26, 20, 125);
    private static final Color BG = new Color(244, 245, 250);
    private static final Color MUTED = new Color(126, 137, 155);
    private static final Color BORDER = new Color(226, 230, 237);

    private final JTextField txtKodePeminjaman = new JTextField();
    private final JTextField txtAnggota = new JTextField();
    private final JTextField txtBuku = new JTextField();
    private final JTextField txtTanggalPinjam = new JTextField();
    private final JTextField txtTanggalJatuhTempo = new JTextField();
    private final JTextField txtCatatan = new JTextField();

    private final JButton btnSimpan =
            new JButton("Simpan Peminjaman");

    private final JButton btnReset =
            new JButton("Reset");

    private final JLabel lblAnggota =
            new JLabel("Belum dipilih");

    private final JLabel lblBuku =
            new JLabel("Belum dipilih");

    private final JLabel lblStok =
            new JLabel("Stok tersedia: -");

    public PeminjamanPanel() {

        setLayout(new BorderLayout(0, 18));
        setBackground(BG);
        setBorder(new EmptyBorder(24, 26, 24, 26));

        txtTanggalPinjam.setText(
                LocalDate.now().toString()
        );

        txtTanggalJatuhTempo.setText(
                LocalDate.now().plusDays(7).toString()
        );

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        bindSummary(txtAnggota, lblAnggota);
        bindSummary(txtBuku, lblBuku);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel();
        header.setOpaque(false);

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        JLabel breadcrumb = new JLabel(
                "Perpustakaan / PINJAMBU"
        );

        breadcrumb.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        breadcrumb.setForeground(MUTED);

        JLabel title = new JLabel(
                "Peminjaman Buku"
        );

        title.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Catat transaksi peminjaman buku oleh anggota"
        );

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        subtitle.setForeground(MUTED);

        header.add(breadcrumb);
        header.add(Box.createVerticalStrut(10));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        return header;
    }

    private JPanel createContent() {

        JPanel content = new JPanel(
                new GridBagLayout()
        );

        content.setOpaque(false);

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridy = 0;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.weightx = 0.68;
        gbc.insets = new Insets(0, 0, 0, 16);

        content.add(createFormCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.32;
        gbc.insets = new Insets(70, 0, 0, 0);

        content.add(createSummaryCard(), gbc);

        return content;
    }

    private JPanel createFormCard() {

        JPanel card = createCard();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Form Peminjaman");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(16));

        addField(
                card,
                "Anggota",
                txtAnggota,
                "Pilih anggota / masukkan NIM"
        );

        addField(
                card,
                "Buku",
                txtBuku,
                "Cari / pilih buku"
        );

        JPanel dates = new JPanel(
                new GridLayout(1, 2, 12, 0)
        );

        dates.setOpaque(false);
        dates.setAlignmentX(Component.LEFT_ALIGNMENT);

        dates.add(
                createField(
                        "Tanggal Pinjam",
                        txtTanggalPinjam,
                        "YYYY-MM-DD"
                )
        );

        dates.add(
                createField(
                        "Batas Pengembalian",
                        txtTanggalJatuhTempo,
                        "YYYY-MM-DD"
                )
        );

        dates.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 62)
        );

        card.add(dates);
        card.add(Box.createVerticalStrut(12));

        addField(
                card,
                "Catatan",
                txtCatatan,
                "Opsional"
        );

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);

        stylePrimaryButton(btnSimpan);
        btnSimpan.setPreferredSize(
                new Dimension(165, 36)
        );

        styleSecondaryButton(btnReset);
        btnReset.setPreferredSize(
                new Dimension(78, 36)
        );

        buttons.add(btnSimpan);
        buttons.add(Box.createHorizontalStrut(9));
        buttons.add(btnReset);

        card.add(Box.createVerticalStrut(2));
        card.add(buttons);

        return card;
    }

    private JPanel createSummaryCard() {

        JPanel card = createCard();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Ringkasan");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(16));

        addSummary(card, "Anggota", lblAnggota);
        addSummary(card, "Buku dipilih", lblBuku);

        lblStok.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        lblStok.setForeground(INDIGO);
        lblStok.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblStok);
        card.add(Box.createVerticalStrut(12));

        JLabel note = new JLabel(
                "<html>Periksa data sebelum menyimpan transaksi.</html>"
        );

        note.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        note.setForeground(MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(note);

        return card;
    }

    private JPanel createField(
            String labelText,
            JTextField field,
            String placeholder
    ) {

        JPanel panel = new JPanel();

        panel.setOpaque(false);

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);

        label.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleField(field);

        field.putClientProperty(
                "JTextField.placeholderText",
                placeholder
        );

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36)
        );

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field);

        return panel;
    }

    private void addField(
            JPanel parent,
            String label,
            JTextField field,
            String placeholder
    ) {

        parent.add(
                createField(label, field, placeholder)
        );

        parent.add(Box.createVerticalStrut(12));
    }

    private void addSummary(
            JPanel parent,
            String labelText,
            JLabel value
    ) {

        JLabel label = new JLabel(labelText);

        label.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        value.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        value.setForeground(NAVY);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(label);
        parent.add(Box.createVerticalStrut(5));
        parent.add(value);
        parent.add(Box.createVerticalStrut(14));
    }

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(18, 18, 18, 18)
                )
        );

        return card;
    }

    private void styleField(JTextField field) {

        field.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        field.setForeground(NAVY);
        field.setBackground(Color.WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(7, 10, 7, 10)
                )
        );
    }

    private void stylePrimaryButton(JButton button) {

        button.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setBackground(INDIGO);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    private void styleSecondaryButton(JButton button) {

        button.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        button.setBackground(Color.WHITE);
        button.setForeground(NAVY);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(7, 12, 7, 12)
                )
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    private void bindSummary(
            JTextField field,
            JLabel label
    ) {

        field.getDocument().addDocumentListener(
                new DocumentListener() {

                    private void update() {

                        String value = field.getText().trim();

                        label.setText(
                                value.isEmpty()
                                ? "Belum dipilih"
                                : value
                        );
                    }

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        update();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        update();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        update();
                    }
                }
        );
    }

    public JTextField getTxtKodePeminjaman() {
        return txtKodePeminjaman;
    }

    public JTextField getTxtAnggota() {
        return txtAnggota;
    }

    public JTextField getTxtBuku() {
        return txtBuku;
    }

    public JTextField getTxtTanggalPinjam() {
        return txtTanggalPinjam;
    }

    public JTextField getTxtTanggalJatuhTempo() {
        return txtTanggalJatuhTempo;
    }

    public JTextField getTxtCatatan() {
        return txtCatatan;
    }

    public JButton getBtnSimpan() {
        return btnSimpan;
    }

    public JButton getBtnReset() {
        return btnReset;
    }

    public JLabel getLblStok() {
        return lblStok;
    }
}