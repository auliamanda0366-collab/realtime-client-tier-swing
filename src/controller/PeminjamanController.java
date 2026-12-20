package controller;

import api.TransaksiApiClient;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JOptionPane;

import view.PeminjamanPanel;
import view.PengembalianPanel;
import worker.transaksi.SavePeminjamanWorker;

public class PeminjamanController {

    private final PeminjamanPanel panel;

    private final TransaksiApiClient apiClient =
            new TransaksiApiClient();

    private boolean sedangMenyimpan = false;

    // ID petugas sementara untuk pengujian.
    // Nantinya menggunakan ID petugas yang login.
    private static final long ID_PETUGAS = 1L;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public PeminjamanController(
            PeminjamanPanel panel,
            RiwayatTransaksiController riwayatController,
            PengembalianPanel pengembalianPanel
    ) {

        this.panel = panel;

        setupEventListeners();

        panel.getTxtAnggota().putClientProperty(
                "JTextField.placeholderText",
                "Masukkan ID anggota"
        );

        panel.getTxtBuku().putClientProperty(
                "JTextField.placeholderText",
                "Masukkan ID buku"
        );
    }

    // =========================================
    // EVENT LISTENER
    // =========================================

    private void setupEventListeners() {

        panel.getBtnSimpan().addActionListener(
                e -> simpanPeminjaman()
        );

        panel.getBtnReset().addActionListener(
                e -> resetForm()
        );
    }

    // =========================================
    // SIMPAN PEMINJAMAN MELALUI REST API
    // =========================================

    private void simpanPeminjaman() {

        if (sedangMenyimpan) {
            return;
        }

        String anggota =
                panel.getTxtAnggota().getText().trim();

        String buku =
                panel.getTxtBuku().getText().trim();

        String tanggalPinjam =
                panel.getTxtTanggalPinjam()
                        .getText().trim();

        String tanggalTempo =
                panel.getTxtTanggalJatuhTempo()
                        .getText().trim();

        String catatan =
                panel.getTxtCatatan().getText().trim();

        // Validasi field wajib
        if (anggota.isEmpty()
                || buku.isEmpty()
                || tanggalPinjam.isEmpty()
                || tanggalTempo.isEmpty()) {

            tampilkanPeringatan(
                    "Lengkapi data anggota, buku, "
                    + "dan tanggal peminjaman!"
            );

            return;
        }

        try {

            long idAnggota = Long.parseLong(anggota);
            long idBuku = Long.parseLong(buku);

            if (idAnggota <= 0 || idBuku <= 0) {

                tampilkanPeringatan(
                        "ID anggota dan ID buku "
                        + "harus lebih dari 0."
                );

                return;
            }

            LocalDate pinjam =
                    LocalDate.parse(tanggalPinjam);

            LocalDate tempo =
                    LocalDate.parse(tanggalTempo);

            if (tempo.isBefore(pinjam)) {

                tampilkanPeringatan(
                        "Batas pengembalian tidak boleh "
                        + "sebelum tanggal pinjam!"
                );

                return;
            }

            // Data JSON untuk REST API
            Map<String, Object> data =
                    new HashMap<>();

            data.put("id_anggota", idAnggota);
            data.put("id_buku", idBuku);
            data.put("id_petugas", ID_PETUGAS);

            data.put(
                    "tanggal_pinjam",
                    pinjam.toString()
            );

            data.put(
                    "tanggal_jatuh_tempo",
                    tempo.toString()
            );

            data.put("catatan", catatan);

            // Menonaktifkan input selama proses
            setLoading(true);

            // Menjalankan SwingWorker
            SavePeminjamanWorker worker =
                    new SavePeminjamanWorker(

                            apiClient,

                            data,

                            this::onSaveSuccess,

                            this::onSaveError
                    );

            worker.execute();

        } catch (NumberFormatException ex) {

            tampilkanPeringatan(
                    "Untuk pengujian ini, masukkan "
                    + "ID anggota dan ID buku "
                    + "berupa angka."
            );

        } catch (DateTimeParseException ex) {

            tampilkanPeringatan(
                    "Format tanggal harus YYYY-MM-DD."
            );
        }
    }

    // =========================================
    // PENYIMPANAN BERHASIL
    // =========================================

    private void onSaveSuccess(JsonElement result) {

        setLoading(false);

        if (result == null || !result.isJsonObject()) {

            tampilkanPeringatan(
                    "Respons transaksi tidak lengkap. "
                    + "Periksa database sebelum mencoba lagi."
            );

            return;
        }

        JsonObject data = result.getAsJsonObject();

        String kode =
                getString(data, "kode_transaksi");

        String anggota =
                getString(data, "anggota");

        String buku =
                getString(data, "buku");

        String tanggalPinjam =
                getString(data, "tanggal_pinjam");

        String tanggalTempo =
                getString(data, "tanggal_jatuh_tempo");

        panel.getTxtKodePeminjaman().setText(kode);

        JOptionPane.showMessageDialog(

                panel,

                "Peminjaman berhasil disimpan ke database!"
                + "\n\nKode: " + kode
                + "\nAnggota: " + anggota
                + "\nBuku: " + buku
                + "\nTanggal Pinjam: " + tanggalPinjam
                + "\nBatas Pengembalian: " + tanggalTempo,

                "Berhasil",

                JOptionPane.INFORMATION_MESSAGE
        );

        resetForm();

        System.out.println(
                "[PINJAMBU] Peminjaman tersimpan: "
                + kode
        );
    }

    // =========================================
    // PENYIMPANAN GAGAL
    // =========================================

    private void onSaveError(String message) {

        setLoading(false);

        JOptionPane.showMessageDialog(

                panel,

                "Gagal mendapatkan konfirmasi penyimpanan!\n\n"
                + message
                + "\nPeriksa status transaksi sebelum mencoba lagi.",

                "Kesalahan",

                JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================================
    // STATUS LOADING
    // =========================================

    private void setLoading(boolean loading) {

        sedangMenyimpan = loading;

        panel.getBtnSimpan().setEnabled(!loading);
        panel.getBtnReset().setEnabled(!loading);

        panel.getTxtAnggota().setEnabled(!loading);
        panel.getTxtBuku().setEnabled(!loading);
        panel.getTxtTanggalPinjam().setEnabled(!loading);
        panel.getTxtTanggalJatuhTempo().setEnabled(!loading);
        panel.getTxtCatatan().setEnabled(!loading);

        panel.getBtnSimpan().setText(
                loading
                        ? "Menyimpan..."
                        : "Simpan Peminjaman"
        );
    }

    // =========================================
    // REFRESH DATA
    // =========================================

    public final void refreshData() {

        // Tabel pengembalian dan riwayat
        // akan dimuat melalui controller
        // masing-masing menggunakan REST API.
    }

    // =========================================
    // MEMBACA RESPONSE JSON
    // =========================================

    private String getString(
            JsonObject object,
            String key
    ) {

        if (!object.has(key)
                || object.get(key).isJsonNull()) {

            return "-";
        }

        return object.get(key).getAsString();
    }

    // =========================================
    // PESAN PERINGATAN
    // =========================================

    private void tampilkanPeringatan(String message) {

        JOptionPane.showMessageDialog(
                panel,
                message,
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // =========================================
    // RESET FORM
    // =========================================

    private void resetForm() {

        panel.getTxtKodePeminjaman().setText("");
        panel.getTxtAnggota().setText("");
        panel.getTxtBuku().setText("");
        panel.getTxtCatatan().setText("");

        panel.getLblStok().setText(
                "Stok tersedia: -"
        );

        panel.getTxtTanggalPinjam().setText(
                LocalDate.now().toString()
        );

        panel.getTxtTanggalJatuhTempo().setText(
                LocalDate.now().plusDays(7).toString()
        );
    }
}