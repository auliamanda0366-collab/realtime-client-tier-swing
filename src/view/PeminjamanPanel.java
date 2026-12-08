package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PeminjamanPanel extends JPanel {

    private final JTextField txtKodePeminjaman = new JTextField(20);
    private final JTextField txtAnggota = new JTextField(20);
    private final JTextField txtBuku = new JTextField(20);
    private final JTextField txtTanggalPinjam = new JTextField(20);
    private final JTextField txtTanggalJatuhTempo = new JTextField(20);

    private final JButton btnSimpan = new JButton("Simpan Peminjaman");
    private final JButton btnReset = new JButton("Reset");

    public PeminjamanPanel() {

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Transaksi Peminjaman Buku");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));

        form.add(new JLabel("Kode Peminjaman"));
        form.add(txtKodePeminjaman);

        form.add(new JLabel("Anggota (NIM/ID)"));
        form.add(txtAnggota);

        form.add(new JLabel("Buku (Kode/ISBN)"));
        form.add(txtBuku);

        form.add(new JLabel("Tanggal Pinjam (YYYY-MM-DD)"));
        form.add(txtTanggalPinjam);

        form.add(new JLabel("Tanggal Jatuh Tempo (YYYY-MM-DD)"));
        form.add(txtTanggalJatuhTempo);

        add(form, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(btnReset);
        buttonPanel.add(btnSimpan);

        add(buttonPanel, BorderLayout.SOUTH);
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

    public JButton getBtnSimpan() {
        return btnSimpan;
    }

    public JButton getBtnReset() {
        return btnReset;
    }
}