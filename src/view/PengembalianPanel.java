package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class PengembalianPanel extends JPanel {

    private static final Color NAVY = new Color(31, 42, 85);
    private static final Color INDIGO = new Color(26, 20, 125);
    private static final Color BG = new Color(244, 245, 250);
    private static final Color MUTED = new Color(126, 137, 155);
    private static final Color BORDER = new Color(226, 230, 237);

    private final JTextField txtCari = new JTextField(25);

    private final JButton btnCari =
            new JButton("Cari Transaksi");

    private final JButton btnRefresh =
            new JButton("Refresh");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                        "Kode",
                        "Anggota",
                        "Buku",
                        "Tgl Pinjam",
                        "Jatuh Tempo",
                        "Status"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(
                        int row, int column
                ) {
                    return false;
                }
            };

    private final JTable tabelPeminjaman =
            new JTable(tableModel);

    private final JTextField txtTanggalKembali =
            new JTextField(20);

    private final JTextField txtKondisiBuku =
            new JTextField(20);

    private final JLabel lblDenda =
            new JLabel("Rp 0");

    private final JLabel lblInfoDenda =
            new JLabel(
                    "Pilih transaksi untuk menghitung estimasi denda."
            );

    private final JButton btnKonfirmasi =
            new JButton("Konfirmasi Pengembalian");

    public PengembalianPanel() {

        setLayout(new BorderLayout(0, 18));
        setBackground(BG);
        setBorder(new EmptyBorder(24, 26, 24, 26));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        txtTanggalKembali.setText(
                LocalDate.now().toString()
        );

        txtKondisiBuku.setText("Baik");
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout(0, 12)
        );

        header.setOpaque(false);

        JPanel titlePanel = new JPanel();

        titlePanel.setOpaque(false);

        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        JLabel breadcrumb = new JLabel(
                "Perpustakaan / PINJAMBU"
        );

        breadcrumb.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        breadcrumb.setForeground(MUTED);

        JLabel title = new JLabel(
                "Pengembalian Buku"
        );

        title.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Proses pengembalian dan pencatatan denda"
        );

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        subtitle.setForeground(MUTED);

        titlePanel.add(breadcrumb);
        titlePanel.add(Box.createVerticalStrut(10));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 4)
        );

        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Cari transaksi");

        searchLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        searchLabel.setForeground(NAVY);

        styleField(txtCari);

        txtCari.setPreferredSize(
                new Dimension(310, 36)
        );

        stylePrimaryButton(btnCari);

        btnCari.setPreferredSize(
                new Dimension(125, 36)
        );

        styleSecondaryButton(btnRefresh);

        btnRefresh.setPreferredSize(
                new Dimension(90, 36)
        );

        searchPanel.add(searchLabel);
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        //searchPanel.add(btnRefresh);

        header.add(searchPanel, BorderLayout.CENTER);

        return header;
    }

    private JPanel createMainContent() {

        JPanel main = new JPanel(
                new BorderLayout(0, 18)
        );

        main.setOpaque(false);

        JPanel tableCard = createCard();

        tableCard.setLayout(
                new BorderLayout(0, 12)
        );

        JLabel tableTitle = new JLabel(
                "Peminjaman Aktif"
        );

        tableTitle.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        tableTitle.setForeground(NAVY);

        tableCard.add(tableTitle, BorderLayout.NORTH);

        tabelPeminjaman.setRowHeight(36);

        tabelPeminjaman.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        tabelPeminjaman.setForeground(NAVY);

        tabelPeminjaman.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabelPeminjaman.setFillsViewportHeight(true);
        tabelPeminjaman.setShowVerticalLines(false);

        tabelPeminjaman.setGridColor(
                new Color(239, 241, 245)
        );

        tabelPeminjaman.setSelectionBackground(
                new Color(220, 231, 247)
        );

        tabelPeminjaman.setSelectionForeground(NAVY);

        JTableHeader tableHeader =
                tabelPeminjaman.getTableHeader();

        tableHeader.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tableHeader.setForeground(
                new Color(91, 101, 119)
        );

        tableHeader.setBackground(
                new Color(235, 237, 243)
        );

        tableHeader.setPreferredSize(
                new Dimension(0, 36)
        );

        JScrollPane tableScroll =
                new JScrollPane(tabelPeminjaman);

        tableScroll.setBorder(
                BorderFactory.createLineBorder(BORDER)
        );

        tableScroll.getViewport().setBackground(Color.WHITE);

        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel detailRow = new JPanel(
                new GridLayout(1, 2, 18, 0)
        );

        detailRow.setOpaque(false);

        detailRow.add(createDetailCard());
        detailRow.add(createFineCard());

        main.add(tableCard, BorderLayout.CENTER);
        main.add(detailRow, BorderLayout.SOUTH);

        return main;
    }

    private JPanel createDetailCard() {

        JPanel card = createCard();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel(
                "Detail Pengembalian"
        );

        title.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(14));

        addInput(
                card,
                "Tanggal Kembali (YYYY-MM-DD)",
                txtTanggalKembali
        );

        card.add(Box.createVerticalStrut(12));

        addInput(
                card,
                "Kondisi Buku",
                txtKondisiBuku
        );

        return card;
    }

    private JPanel createFineCard() {

        JPanel card = createCard();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Estimasi Denda");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel("Total Denda");

        label.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDenda.setFont(
                new Font("SansSerif", Font.BOLD, 28)
        );

        lblDenda.setForeground(INDIGO);
        lblDenda.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblInfoDenda.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        lblInfoDenda.setForeground(MUTED);
        lblInfoDenda.setAlignmentX(Component.LEFT_ALIGNMENT);

        stylePrimaryButton(btnKonfirmasi);

        btnKonfirmasi.setPreferredSize(
                new Dimension(205, 36)
        );

        btnKonfirmasi.setMaximumSize(
                new Dimension(230, 36)
        );

        btnKonfirmasi.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(label);
        card.add(Box.createVerticalStrut(4));
        card.add(lblDenda);
        card.add(Box.createVerticalStrut(5));
        card.add(lblInfoDenda);
        card.add(Box.createVerticalStrut(14));
        card.add(btnKonfirmasi);

        return card;
    }

    private void addInput(
            JPanel parent,
            String labelText,
            JTextField field
    ) {

        JLabel label = new JLabel(labelText);

        label.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleField(field);

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36)
        );

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(label);
        parent.add(Box.createVerticalStrut(6));
        parent.add(field);
    }

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(16, 16, 16, 16)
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

        field.putClientProperty(
                "JTextField.placeholderText",
                ""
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

    public JTextField getTxtCari() {
        return txtCari;
    }

    public JButton getBtnCari() {
        return btnCari;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JTable getTabelPeminjaman() {
        return tabelPeminjaman;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JTextField getTxtTanggalKembali() {
        return txtTanggalKembali;
    }

    public JTextField getTxtKondisiBuku() {
        return txtKondisiBuku;
    }

    public JLabel getLblDenda() {
        return lblDenda;
    }

    public JLabel getLblInfoDenda() {
        return lblInfoDenda;
    }

    public JButton getBtnKonfirmasi() {
        return btnKonfirmasi;
    }
}