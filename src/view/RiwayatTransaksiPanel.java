package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class RiwayatTransaksiPanel extends JPanel {

    private static final Color NAVY =
            new Color(31, 42, 85);

    private static final Color INDIGO =
            new Color(26, 20, 125);

    private static final Color BG =
            new Color(244, 245, 250);

    private static final Color MUTED =
            new Color(126, 137, 155);

    private static final Color BORDER =
            new Color(226, 230, 237);

    // ==========================================
    // KOMPONEN FILTER
    // ==========================================

    private final JTextField txtCari =
            new JTextField(22);

    private final JComboBox<String> cbJenis =
            new JComboBox<>(new String[]{

                "Semua transaksi",
                "Peminjaman",
                "Pengembalian"

            });

    private final JTextField txtPeriode =
            new JTextField(13);

    private final JButton btnEkspor =
            new JButton("Ekspor");

    // Dipertahankan untuk kompatibilitas.
    private final JButton btnRefresh =
            new JButton("Refresh");

    // ==========================================
    // KOMPONEN PAGINATION
    // ==========================================

    private final JButton btnPrevious =
            new JButton("Sebelumnya");

    private final JButton btnNext =
            new JButton("Selanjutnya");

    private final JLabel lblHalaman =
            new JLabel("Halaman 1");

    // ==========================================
    // TABLE MODEL
    // ==========================================

    private final DefaultTableModel tableModel =
            new DefaultTableModel(

                    new Object[]{

                        "Kode",
                        "Anggota",
                        "Buku",
                        "Tanggal",
                        "Jenis",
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

    private final JTable tableRiwayat =
            new JTable(tableModel);

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public RiwayatTransaksiPanel() {

        setLayout(new BorderLayout(0, 18));

        setBackground(BG);

        setBorder(new EmptyBorder(24, 26, 24, 26));

        add(createHeader(), BorderLayout.NORTH);

        add(createTableCard(), BorderLayout.CENTER);

        // Periode awal menggunakan bulan berjalan.
        txtPeriode.setText(

                LocalDate.now().format(

                        DateTimeFormatter.ofPattern(

                                "MMMM yyyy",

                                Locale.forLanguageTag("id-ID")
                        )
                )
        );

        btnPrevious.setEnabled(false);

        btnNext.setEnabled(false);

        btnEkspor.setEnabled(false);
    }

    // ==========================================
    // HEADER DAN FILTER
    // ==========================================

    private JPanel createHeader() {

        JPanel header =
                new JPanel(new BorderLayout(0, 15));

        header.setOpaque(false);

        JPanel titlePanel = new JPanel();

        titlePanel.setOpaque(false);

        titlePanel.setLayout(

                new javax.swing.BoxLayout(

                        titlePanel,

                        javax.swing.BoxLayout.Y_AXIS
                )
        );

        JLabel breadcrumb =
                new JLabel("Perpustakaan / PINJAMBU");

        breadcrumb.setFont(

                new Font("SansSerif", Font.PLAIN, 11)
        );

        breadcrumb.setForeground(MUTED);

        JLabel title =
                new JLabel("Riwayat Transaksi");

        title.setFont(

                new Font("SansSerif", Font.BOLD, 25)
        );

        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(

                "Pantau seluruh aktivitas "
                + "peminjaman dan pengembalian"
        );

        subtitle.setFont(

                new Font("SansSerif", Font.PLAIN, 12)
        );

        subtitle.setForeground(MUTED);

        titlePanel.add(breadcrumb);

        titlePanel.add(
                javax.swing.Box.createVerticalStrut(10)
        );

        titlePanel.add(title);

        titlePanel.add(
                javax.swing.Box.createVerticalStrut(4)
        );

        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.NORTH);

        // ======================================
        // FILTER PANEL
        // ======================================

        JPanel filterPanel = new JPanel(

                new FlowLayout(FlowLayout.LEFT, 10, 2)
        );

        filterPanel.setOpaque(false);

        JLabel searchLabel =
                new JLabel("Pencarian");

        JLabel typeLabel =
                new JLabel("Jenis transaksi");

        JLabel periodLabel =
                new JLabel("Periode");

        Font labelFont =
                new Font("SansSerif", Font.PLAIN, 11);

        searchLabel.setFont(labelFont);

        typeLabel.setFont(labelFont);

        periodLabel.setFont(labelFont);

        searchLabel.setForeground(NAVY);

        typeLabel.setForeground(NAVY);

        periodLabel.setForeground(NAVY);

        styleField(txtCari);

        txtCari.setPreferredSize(
                new Dimension(245, 35)
        );

        txtCari.putClientProperty(

                "JTextField.placeholderText",

                "Cari kode, anggota atau buku"
        );

        styleCombo(cbJenis);

        cbJenis.setPreferredSize(
                new Dimension(155, 35)
        );

        styleField(txtPeriode);

        txtPeriode.setPreferredSize(
                new Dimension(140, 35)
        );

        txtPeriode.setToolTipText(

                "Contoh: Desember 2026. "
                + "Kosongkan untuk semua periode."
        );

        txtPeriode.putClientProperty(

                "JTextField.placeholderText",

                "Semua periode"
        );

        stylePrimaryButton(btnEkspor);

        btnEkspor.setPreferredSize(
                new Dimension(85, 35)
        );

        btnEkspor.setToolTipText(

                "Ekspor data pada halaman yang ditampilkan"
        );

        styleSecondaryButton(btnRefresh);

        filterPanel.add(searchLabel);

        filterPanel.add(txtCari);

        filterPanel.add(typeLabel);

        filterPanel.add(cbJenis);

        filterPanel.add(periodLabel);

        filterPanel.add(txtPeriode);

        filterPanel.add(btnEkspor);

        // Tombol refresh tidak ditampilkan.
        // Refresh dipanggil otomatis oleh controller.

        header.add(filterPanel, BorderLayout.CENTER);

        return header;
    }

    // ==========================================
    // CARD TABEL RIWAYAT
    // ==========================================

    private JPanel createTableCard() {

        JPanel card =
                new JPanel(new BorderLayout(0, 12));

        card.setBackground(Color.WHITE);

        card.setBorder(

                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(BORDER),

                        new EmptyBorder(16, 16, 16, 16)
                )
        );

        JLabel tableTitle =
                new JLabel("Riwayat Aktivitas");

        tableTitle.setFont(

                new Font("SansSerif", Font.BOLD, 15)
        );

        tableTitle.setForeground(NAVY);

        card.add(tableTitle, BorderLayout.NORTH);

        // ======================================
        // STYLE TABEL
        // ======================================

        tableRiwayat.setRowHeight(38);

        tableRiwayat.setFont(

                new Font("SansSerif", Font.PLAIN, 12)
        );

        tableRiwayat.setForeground(NAVY);

        tableRiwayat.setFillsViewportHeight(true);

        tableRiwayat.setShowVerticalLines(false);

        tableRiwayat.setGridColor(
                new Color(239, 241, 245)
        );

        tableRiwayat.setSelectionBackground(
                new Color(220, 231, 247)
        );

        tableRiwayat.setSelectionForeground(NAVY);

        tableRiwayat.getTableHeader()
                .setReorderingAllowed(false);

        JTableHeader header =
                tableRiwayat.getTableHeader();

        header.setFont(

                new Font("SansSerif", Font.BOLD, 12)
        );

        header.setForeground(
                new Color(91, 101, 119)
        );

        header.setBackground(
                new Color(235, 237, 243)
        );

        header.setPreferredSize(
                new Dimension(0, 38)
        );

        int[] widths = {

            170, 180, 220, 120, 130, 100

        };

        for (int i = 0; i < widths.length; i++) {

            tableRiwayat.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane scroll =
                new JScrollPane(tableRiwayat);

        scroll.setBorder(

                BorderFactory.createLineBorder(BORDER)
        );

        scroll.getViewport().setBackground(Color.WHITE);

        card.add(scroll, BorderLayout.CENTER);

        // Menambahkan pagination di bawah tabel.
        card.add(
                createPagination(),
                BorderLayout.SOUTH
        );

        return card;
    }

    // ==========================================
    // PAGINATION
    // ==========================================

    private JPanel createPagination() {

        JPanel footer =
                new JPanel(new BorderLayout());

        footer.setOpaque(false);

        lblHalaman.setFont(

                new Font("SansSerif", Font.PLAIN, 12)
        );

        lblHalaman.setForeground(MUTED);

        JPanel buttons = new JPanel(

                new FlowLayout(
                        FlowLayout.RIGHT, 8, 0
                )
        );

        buttons.setOpaque(false);

        styleSecondaryButton(btnPrevious);

        styleSecondaryButton(btnNext);

        btnPrevious.setPreferredSize(
                new Dimension(115, 35)
        );

        btnNext.setPreferredSize(
                new Dimension(115, 35)
        );

        buttons.add(btnPrevious);

        buttons.add(btnNext);

        footer.add(lblHalaman, BorderLayout.WEST);

        footer.add(buttons, BorderLayout.EAST);

        return footer;
    }

    // ==========================================
    // STYLE TEXT FIELD
    // ==========================================

    private void styleField(JTextField field) {

        field.setFont(

                new Font("SansSerif", Font.PLAIN, 12)
        );

        field.setForeground(NAVY);

        field.setBackground(Color.WHITE);

        field.setBorder(

                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(BORDER),

                        new EmptyBorder(7, 9, 7, 9)
                )
        );
    }

    // ==========================================
    // STYLE COMBOBOX
    // ==========================================

    private void styleCombo(JComboBox<String> combo) {

        combo.setFont(

                new Font("SansSerif", Font.PLAIN, 12)
        );

        combo.setForeground(NAVY);

        combo.setBackground(Color.WHITE);

        combo.setBorder(

                BorderFactory.createLineBorder(BORDER)
        );
    }

    // ==========================================
    // STYLE PRIMARY BUTTON
    // ==========================================

    private void stylePrimaryButton(JButton button) {

        button.setFont(

                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setBackground(INDIGO);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(8, 14, 8, 14)
        );

        button.setCursor(

                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    // ==========================================
    // STYLE SECONDARY BUTTON
    // ==========================================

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

                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    // ==========================================
    // GETTER
    // ==========================================

    public JTextField getTxtCari() {

        return txtCari;
    }

    public JComboBox<String> getCbJenis() {

        return cbJenis;
    }

    public JTextField getTxtPeriode() {

        return txtPeriode;
    }

    public JButton getBtnEkspor() {

        return btnEkspor;
    }

    public JButton getBtnRefresh() {

        return btnRefresh;
    }

    public JButton getBtnPrevious() {

        return btnPrevious;
    }

    public JButton getBtnNext() {

        return btnNext;
    }

    public JLabel getLblHalaman() {

        return lblHalaman;
    }

    public JTable getTableRiwayat() {

        return tableRiwayat;
    }

    public DefaultTableModel getTableModel() {

        return tableModel;
    }
}