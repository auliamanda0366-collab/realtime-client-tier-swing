package controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import api.TransaksiApiClient;
import view.PengembalianPanel;

import worker.transaksi.LoadPengembalianWorker;
import worker.transaksi.SavePengembalianWorker;

public class PengembalianController {

    private static final long DENDA_PER_HARI = 1000;

    // ID petugas sementara sebelum integrasi login.
    private static final long ID_PETUGAS = 1;

    private static final Locale LOCALE_ID =
            Locale.forLanguageTag("id-ID");

    private static final DateTimeFormatter TANGGAL_TABEL =
            DateTimeFormatter.ofPattern("dd MMM", LOCALE_ID);

    private final PengembalianPanel panel;

    private final RiwayatTransaksiController riwayatController;

    private final TransaksiApiClient apiClient =
            new TransaksiApiClient();

    private final Map<String, JsonObject> dataPeminjaman =
            new HashMap<>();

    private LoadPengembalianWorker loadWorker;

    private boolean menyimpan = false;

    private boolean memuat = false;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public PengembalianController(
            PengembalianPanel panel,
            RiwayatTransaksiController riwayatController
    ) {

        this.panel = panel;
        this.riwayatController = riwayatController;

        setupEventListeners();

        refreshData();
    }

    // =========================================
    // EVENT LISTENER
    // =========================================

    private void setupEventListeners() {

        panel.getBtnCari().addActionListener(
                e -> cariTransaksi()
        );

        panel.getTxtCari().addActionListener(
                e -> cariTransaksi()
        );

        panel.getBtnRefresh().addActionListener(
                e -> resetForm()
        );

        panel.getBtnKonfirmasi().addActionListener(
                e -> konfirmasiPengembalian()
        );

        panel.getTabelPeminjaman()
                .getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {

                        updateEstimasiDenda();
                    }
                });

        panel.getTxtTanggalKembali()
                .getDocument()
                .addDocumentListener(new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        updateEstimasiDenda();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        updateEstimasiDenda();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        updateEstimasiDenda();
                    }
                });
    }

    // =========================================
    // MENGAMBIL TRANSAKSI TERPILIH
    // =========================================

    private JsonObject getSelectedPeminjaman() {

        int selectedRow =
                panel.getTabelPeminjaman().getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow = panel.getTabelPeminjaman()
                .convertRowIndexToModel(selectedRow);

        if (modelRow >= panel.getTableModel().getRowCount()) {
            return null;
        }

        String kode = String.valueOf(
                panel.getTableModel().getValueAt(modelRow, 0)
        );

        return dataPeminjaman.get(kode);
    }

    // =========================================
    // REFRESH DATA MELALUI REST API
    // =========================================

    public final void refreshData() {

        if (!SwingUtilities.isEventDispatchThread()) {

            SwingUtilities.invokeLater(this::refreshData);
            return;
        }

        if (loadWorker != null && !loadWorker.isDone()) {

            loadWorker.cancel(true);
        }

        JsonObject selected = getSelectedPeminjaman();

        String selectedKode = selected == null
                ? ""
                : getString(selected, "kode_transaksi");

        memuat = true;

        updateButtonState();

        panel.getLblInfoDenda().setText(
                "Memuat data peminjaman aktif..."
        );

        loadWorker = new LoadPengembalianWorker(

                apiClient,

                result -> {

                    memuat = false;

                    tampilkanData(result, selectedKode);

                    updateButtonState();
                },

                error -> {

                    memuat = false;

                    updateButtonState();

                    panel.getLblInfoDenda().setText(
                            "Gagal memuat data peminjaman."
                    );

                    System.err.println(
                            "[PENGEMBALIAN] " + error
                    );
                }
        );

        loadWorker.execute();
    }

    // =========================================
    // MENAMPILKAN DATA API KE TABEL
    // =========================================

    private void tampilkanData(
            JsonElement result,
            String selectedKode
    ) {

        DefaultTableModel tableModel =
                panel.getTableModel();

        panel.getTabelPeminjaman().clearSelection();

        tableModel.setRowCount(0);

        dataPeminjaman.clear();

        if (result == null || result.isJsonNull()) {

            updateEstimasiDenda();
            return;
        }

        if (result.isJsonObject()
                && result.getAsJsonObject().has("data")) {

            result = result.getAsJsonObject().get("data");
        }

        if (!result.isJsonArray()) {

            panel.getLblInfoDenda().setText(
                    "Format data API tidak sesuai."
            );

            return;
        }

        int selectedModelRow = -1;

        for (JsonElement element : result.getAsJsonArray()) {

            if (!element.isJsonObject()) {
                continue;
            }

            JsonObject data = element.getAsJsonObject();

            String kode =
                    getString(data, "kode_transaksi");

            String status =
                    getString(data, "status");

            if (kode.isEmpty()
                    || "Dikembalikan".equalsIgnoreCase(status)) {

                continue;
            }

            dataPeminjaman.put(kode, data);

            String statusTampilan = status;

            try {

                LocalDate tempo = LocalDate.parse(
                        getString(data, "tanggal_jatuh_tempo")
                );

                if (LocalDate.now().isAfter(tempo)) {

                    statusTampilan = "Terlambat";
                }

            } catch (DateTimeParseException ex) {

                // Menggunakan status dari database.
            }

            tableModel.addRow(new Object[]{

                kode,

                getString(data, "anggota"),

                getString(data, "buku"),

                formatTanggal(
                        getString(data, "tanggal_pinjam")
                ),

                formatTanggal(
                        getString(data, "tanggal_jatuh_tempo")
                ),

                statusTampilan

            });

            if (kode.equals(selectedKode)) {

                selectedModelRow =
                        tableModel.getRowCount() - 1;
            }
        }

        if (selectedModelRow >= 0) {

            int viewRow = panel.getTabelPeminjaman()
                    .convertRowIndexToView(selectedModelRow);

            if (viewRow >= 0) {

                panel.getTabelPeminjaman()
                        .setRowSelectionInterval(
                                viewRow,
                                viewRow
                        );
            }
        }

        updateEstimasiDenda();
    }

    // =========================================
    // PENCARIAN TRANSAKSI
    // =========================================

    private void cariTransaksi() {

        String keyword = panel.getTxtCari()
                .getText()
                .trim()
                .toLowerCase(LOCALE_ID);

        if (keyword.isEmpty()) {
            return;
        }

        DefaultTableModel tableModel =
                panel.getTableModel();

        panel.getTabelPeminjaman().clearSelection();

        for (int row = 0;
                row < tableModel.getRowCount();
                row++) {

            for (int col = 0; col < 3; col++) {

                Object value =
                        tableModel.getValueAt(row, col);

                if (value != null
                        && value.toString()
                                .toLowerCase(LOCALE_ID)
                                .contains(keyword)) {

                    int viewRow =
                            panel.getTabelPeminjaman()
                                    .convertRowIndexToView(row);

                    if (viewRow >= 0) {

                        panel.getTabelPeminjaman()
                                .setRowSelectionInterval(
                                        viewRow,
                                        viewRow
                                );

                        panel.getTabelPeminjaman()
                                .scrollRectToVisible(
                                        panel.getTabelPeminjaman()
                                                .getCellRect(
                                                        viewRow,
                                                        0,
                                                        true
                                                )
                                );

                        return;
                    }
                }
            }
        }

        JOptionPane.showMessageDialog(

                panel,

                "Transaksi tidak ditemukan pada daftar "
                + "peminjaman aktif yang dimuat.",

                "Data Tidak Ditemukan",

                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =========================================
    // ESTIMASI DENDA OTOMATIS
    // =========================================

    private void updateEstimasiDenda() {

        JsonObject data = getSelectedPeminjaman();

        updateButtonState();

        if (data == null) {

            panel.getLblDenda().setText("Rp 0");

            panel.getLblInfoDenda().setText(
                    "Pilih transaksi untuk menghitung estimasi denda."
            );

            return;
        }

        try {

            LocalDate kembali = LocalDate.parse(

                    panel.getTxtTanggalKembali()
                            .getText().trim()
            );

            LocalDate pinjam = LocalDate.parse(
                    getString(data, "tanggal_pinjam")
            );

            LocalDate tempo = LocalDate.parse(
                    getString(data, "tanggal_jatuh_tempo")
            );

            if (kembali.isBefore(pinjam)) {

                panel.getLblDenda().setText("Rp 0");

                panel.getLblInfoDenda().setText(
                        "Tanggal kembali tidak valid."
                );

                return;
            }

            long terlambat = Math.max(
                    0,
                    ChronoUnit.DAYS.between(tempo, kembali)
            );

            long denda = terlambat * DENDA_PER_HARI;

            panel.getLblDenda().setText(
                    formatRupiah(denda)
            );

            panel.getLblInfoDenda().setText(

                    terlambat > 0

                    ? "Terlambat " + terlambat + " hari."

                    : "Tidak ada keterlambatan."
            );

        } catch (DateTimeParseException ex) {

            panel.getLblDenda().setText("Rp 0");

            panel.getLblInfoDenda().setText(
                    "Format tanggal harus YYYY-MM-DD."
            );
        }
    }

    // =========================================
    // KONFIRMASI PENGEMBALIAN
    // =========================================

    private void konfirmasiPengembalian() {

        if (menyimpan || memuat) {
            return;
        }

        JsonObject peminjaman =
                getSelectedPeminjaman();

        if (peminjaman == null) {

            tampilkanError(
                    "Pilih transaksi peminjaman terlebih dahulu!"
            );

            return;
        }

        String tanggalKembali =
                panel.getTxtTanggalKembali()
                        .getText().trim();

        String kondisi =
                panel.getTxtKondisiBuku()
                        .getText().trim();

        if (tanggalKembali.isEmpty()
                || kondisi.isEmpty()) {

            tampilkanError(
                    "Tanggal kembali dan kondisi buku wajib diisi!"
            );

            return;
        }

        try {

            LocalDate kembali =
                    LocalDate.parse(tanggalKembali);

            LocalDate pinjam = LocalDate.parse(
                    getString(peminjaman, "tanggal_pinjam")
            );

            LocalDate tempo = LocalDate.parse(
                    getString(peminjaman, "tanggal_jatuh_tempo")
            );

            if (kembali.isBefore(pinjam)) {

                tampilkanError(
                        "Tanggal kembali tidak boleh "
                        + "sebelum tanggal pinjam!"
                );

                return;
            }

            long terlambat = Math.max(
                    0,
                    ChronoUnit.DAYS.between(tempo, kembali)
            );

            long denda = terlambat * DENDA_PER_HARI;

            String kode = getString(
                    peminjaman,
                    "kode_transaksi"
            );

            int konfirmasi = JOptionPane.showConfirmDialog(

                    panel,

                    "Konfirmasi pengembalian buku?\n\n"

                    + "Kode: " + kode

                    + "\nAnggota: "
                    + getString(peminjaman, "anggota")

                    + "\nBuku: "
                    + getString(peminjaman, "buku")

                    + "\nTanggal Kembali: " + kembali

                    + "\nKondisi Buku: " + kondisi

                    + "\nTerlambat: " + terlambat + " hari"

                    + "\nEstimasi Denda: "
                    + formatRupiah(denda),

                    "Konfirmasi Pengembalian",

                    JOptionPane.YES_NO_OPTION,

                    JOptionPane.QUESTION_MESSAGE
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            // Data yang dikirim ke REST API.

            Map<String, Object> request = new HashMap<>();

            request.put(
                    "id_peminjaman",
                    peminjaman.get("id_peminjaman").getAsLong()
            );

            request.put(
                    "id_petugas",
                    ID_PETUGAS
            );

            request.put(
                    "tanggal_kembali",
                    kembali.toString()
            );

            request.put(
                    "kondisi_buku",
                    kondisi
            );

            menyimpan = true;

            updateButtonState();

            panel.getBtnKonfirmasi().setText(
                    "Memproses..."
            );

            // Proses penyimpanan menggunakan SwingWorker.

            SavePengembalianWorker worker =
                    new SavePengembalianWorker(

                            apiClient,

                            request,

                            result -> {

                                menyimpan = false;

                                panel.getBtnKonfirmasi().setText(
                                        "Konfirmasi Pengembalian"
                                );

                                updateButtonState();

                                if (result == null
                                        || !result.isJsonObject()) {

                                    tampilkanError(
                                            "Respons penyimpanan tidak sesuai. "
                                            + "Periksa status transaksi."
                                    );

                                    refreshData();
                                    return;
                                }

                                JsonObject response =
                                        result.getAsJsonObject();

                                long dendaServer =
                                        getLong(response, "total_denda");

                                long hariTerlambat =
                                        getLong(
                                                response,
                                                "jumlah_hari_terlambat"
                                        );

                                resetForm();

                                riwayatController.refreshData();

                                JOptionPane.showMessageDialog(

                                        panel,

                                        "Pengembalian berhasil disimpan "
                                        + "ke database!\n\n"

                                        + "Kode Transaksi: " + kode

                                        + "\nTanggal Kembali: " + kembali

                                        + "\nKondisi Buku: " + kondisi

                                        + "\nTerlambat: "
                                        + hariTerlambat + " hari"

                                        + "\nDenda: "
                                        + formatRupiah(dendaServer)

                                        + "\nStok tersedia: "
                                        + getString(
                                                response,
                                                "stok_tersedia"
                                        ),

                                        "Berhasil",

                                        JOptionPane.INFORMATION_MESSAGE
                                );
                            },

                            error -> {

                                menyimpan = false;

                                panel.getBtnKonfirmasi().setText(
                                        "Konfirmasi Pengembalian"
                                );

                                updateButtonState();

                                refreshData();

                                tampilkanError(

                                        "Gagal mendapatkan konfirmasi "
                                        + "pengembalian!\n\n"

                                        + error

                                        + "\nPeriksa status transaksi "
                                        + "sebelum mencoba lagi."
                                );
                            }
                    );

            worker.execute();

        } catch (DateTimeParseException ex) {

            tampilkanError(
                    "Format tanggal harus YYYY-MM-DD."
            );

        } catch (RuntimeException ex) {

            tampilkanError(
                    "Data transaksi tidak valid: "
                    + ex.getMessage()
            );
        }
    }

    // =========================================
    // RESET FORM
    // =========================================

    private void resetForm() {

        panel.getTxtCari().setText("");

        panel.getTabelPeminjaman().clearSelection();

        panel.getTxtTanggalKembali().setText(
                LocalDate.now().toString()
        );

        panel.getTxtKondisiBuku().setText("Baik");

        panel.getLblDenda().setText("Rp 0");

        refreshData();
    }

    // =========================================
    // STATUS TOMBOL
    // =========================================

    private void updateButtonState() {

        panel.getBtnKonfirmasi().setEnabled(

                !menyimpan

                && !memuat

                && getSelectedPeminjaman() != null
        );
    }

    // =========================================
    // HELPER JSON
    // =========================================

    private String getString(
            JsonObject data,
            String key
    ) {

        if (data == null
                || !data.has(key)
                || data.get(key).isJsonNull()
                || !data.get(key).isJsonPrimitive()) {

            return "";
        }

        return data.get(key).getAsString();
    }

    private long getLong(
            JsonObject data,
            String key
    ) {

        try {

            return data.get(key).getAsLong();

        } catch (RuntimeException ex) {

            return 0;
        }
    }

    // =========================================
    // FORMAT TANGGAL
    // =========================================

    private String formatTanggal(String value) {

        try {

            return LocalDate.parse(value)
                    .format(TANGGAL_TABEL);

        } catch (RuntimeException ex) {

            return value == null ? "-" : value;
        }
    }

    // =========================================
    // FORMAT RUPIAH
    // =========================================

    private String formatRupiah(long value) {

        return String.format(
                LOCALE_ID,
                "Rp %,d",
                value
        ).replace(',', '.');
    }

    // =========================================
    // PESAN ERROR
    // =========================================

    private void tampilkanError(String message) {

        JOptionPane.showMessageDialog(

                panel,

                message,

                "Kesalahan",

                JOptionPane.ERROR_MESSAGE
        );
    }
}