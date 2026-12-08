package controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.JOptionPane;

import model.Peminjaman;
import view.PeminjamanPanel;

public class PeminjamanController {

    private final PeminjamanPanel panel;

    public PeminjamanController(PeminjamanPanel panel) {
        this.panel = panel;

        panel.getBtnSimpan().addActionListener(e -> simpanPeminjaman());
        panel.getBtnReset().addActionListener(e -> resetForm());
    }

    private void simpanPeminjaman() {

        String kode = panel.getTxtKodePeminjaman().getText().trim();
        String anggota = panel.getTxtAnggota().getText().trim();
        String buku = panel.getTxtBuku().getText().trim();
        String tanggalPinjam = panel.getTxtTanggalPinjam().getText().trim();
        String tanggalTempo = panel.getTxtTanggalJatuhTempo().getText().trim();

        if (kode.isEmpty() || anggota.isEmpty() ||
            buku.isEmpty() || tanggalPinjam.isEmpty() ||
            tanggalTempo.isEmpty()) {

            JOptionPane.showMessageDialog(
                panel,
                "Semua data harus diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            LocalDate pinjam = LocalDate.parse(tanggalPinjam);
            LocalDate tempo = LocalDate.parse(tanggalTempo);

            if (tempo.isBefore(pinjam)) {
                JOptionPane.showMessageDialog(
                    panel,
                    "Tanggal jatuh tempo tidak boleh sebelum tanggal pinjam!"
                );
                return;
            }

            Peminjaman peminjaman = new Peminjaman(
                kode,
                anggota,
                buku,
                tanggalPinjam,
                tanggalTempo
            );

            JOptionPane.showMessageDialog(
                panel,
                "Data transaksi berhasil divalidasi!\n\n" +
                "Kode: " + peminjaman.getKodePeminjaman() +
                "\nAnggota: " + peminjaman.getAnggota() +
                "\nBuku: " + peminjaman.getBuku() +
                "\nTanggal Pinjam: " + peminjaman.getTanggalPinjam() +
                "\nJatuh Tempo: " + peminjaman.getTanggalJatuhTempo(),
                "Transaksi Peminjaman",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                panel,
                "Format tanggal harus YYYY-MM-DD!",
                "Kesalahan Format",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetForm() {
        panel.getTxtKodePeminjaman().setText("");
        panel.getTxtAnggota().setText("");
        panel.getTxtBuku().setText("");
        panel.getTxtTanggalPinjam().setText("");
        panel.getTxtTanggalJatuhTempo().setText("");
    }
}