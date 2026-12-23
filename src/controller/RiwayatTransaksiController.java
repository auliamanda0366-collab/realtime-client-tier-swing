package controller;

import java.awt.Component;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import api.TransaksiApiClient;
import view.RiwayatTransaksiPanel;
import worker.transaksi.LoadRiwayatTransaksiWorker;

public class RiwayatTransaksiController {

    private static final Locale LOCALE_ID =
            Locale.forLanguageTag("id-ID");

    private static final DateTimeFormatter PERIODE_FORMAT =
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("MMMM yyyy")
                    .toFormatter(LOCALE_ID);

    private static final String CSV_SEPARATOR = ";";

    private static final int LIMIT = 100;

    private final RiwayatTransaksiPanel panel;

    private final TransaksiApiClient apiClient =
            new TransaksiApiClient();

    private LoadRiwayatTransaksiWorker loadWorker;

    private final Timer searchTimer;

    private int currentPage = 1;

    private int requestVersion = 0;

    private boolean hasNextPage = false;

    private boolean loading = false;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public RiwayatTransaksiController(
            RiwayatTransaksiPanel panel
    ) {

        this.panel = panel;

        // Memberikan jeda ketika pengguna mengetik.
        searchTimer = new Timer(500, e -> refreshData());

        searchTimer.setRepeats(false);

        // Format tanggal pada tabel.
        panel.getTableRiwayat()
                .getColumnModel()
                .getColumn(3)
                .setCellRenderer(new TanggalRenderer());

        setupEventListeners();

        refreshData();
    }

    // ==========================================
    // EVENT LISTENER
    // ==========================================

    private void setupEventListeners() {

        panel.getBtnEkspor().addActionListener(
                e -> eksporCSV()
        );

        panel.getBtnRefresh().addActionListener(
                e -> refreshData()
        );

        // Pencarian otomatis.
        panel.getTxtCari()
                .getDocument()
                .addDocumentListener(new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilter();
                    }
                });

        // Filter jenis transaksi.
        panel.getCbJenis().addActionListener(
                e -> applyFilter()
        );

        // Filter periode.
        panel.getTxtPeriode()
                .getDocument()
                .addDocumentListener(new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilter();
                    }
                });

        // Tombol halaman sebelumnya.
        panel.getBtnPrevious().addActionListener(e -> {

            if (!loading && currentPage > 1) {

                currentPage--;

                refreshData();
            }
        });

        // Tombol halaman selanjutnya.
        panel.getBtnNext().addActionListener(e -> {

            if (!loading && hasNextPage) {

                currentPage++;

                refreshData();
            }
        });
    }

    // ==========================================
    // FILTER DAN PENCARIAN
    // ==========================================

    private void applyFilter() {

        currentPage = 1;

        requestVersion++;

        if (loadWorker != null && !loadWorker.isDone()) {

            loadWorker.cancel(true);
        }

        loading = true;

        hasNextPage = false;

        panel.getTableModel().setRowCount(0);

        panel.getLblHalaman().setText(
                "Memproses filter..."
        );

        updateButtonState();

        searchTimer.restart();
    }

    // ==========================================
    // REFRESH DATA MELALUI REST API
    // ==========================================

    public final void refreshData() {

        // Memastikan perubahan Swing dilakukan pada EDT.
        if (!SwingUtilities.isEventDispatchThread()) {

            SwingUtilities.invokeLater(this::refreshData);

            return;
        }

        searchTimer.stop();

        final int version = ++requestVersion;

        if (loadWorker != null && !loadWorker.isDone()) {

            loadWorker.cancel(true);
        }

        String keyword = panel.getTxtCari()
                .getText()
                .trim();

        String jenis = String.valueOf(
                panel.getCbJenis().getSelectedItem()
        );

        if ("Semua transaksi".equalsIgnoreCase(jenis)) {

            jenis = "semua";

        } else {

            jenis = jenis.toLowerCase(LOCALE_ID);
        }

        String periodeText = panel.getTxtPeriode()
                .getText()
                .trim();

        YearMonth periode = parsePeriode(periodeText);

        Integer bulan = null;

        Integer tahun = null;

        if (!periodeText.isEmpty()) {

            if (periode == null) {

                loading = false;

                hasNextPage = false;

                panel.getTableModel().setRowCount(0);

                panel.getLblHalaman().setText(
                        "Format periode: Desember 2026"
                );

                updateButtonState();

                return;
            }

            bulan = periode.getMonthValue();

            tahun = periode.getYear();
        }

        loading = true;

        panel.getTableModel().setRowCount(0);

        panel.getLblHalaman().setText(
                "Memuat riwayat transaksi..."
        );

        updateButtonState();

        // ======================================
        // MENGAMBIL DATA DENGAN SWINGWORKER
        // ======================================

        loadWorker = new LoadRiwayatTransaksiWorker(

                apiClient,

                keyword,

                jenis,

                bulan,

                tahun,

                currentPage,

                LIMIT,

                result -> {

                    if (version != requestVersion) {
                        return;
                    }

                    loading = false;

                    tampilkanData(result);

                    updateButtonState();
                },

                error -> {

                    if (version != requestVersion) {
                        return;
                    }

                    loading = false;

                    hasNextPage = false;

                    panel.getTableModel().setRowCount(0);

                    panel.getLblHalaman().setText(
                            "Gagal memuat riwayat transaksi"
                    );

                    updateButtonState();

                    System.err.println(
                            "[RIWAYAT TRANSAKSI] " + error
                    );
                }
        );

        loadWorker.execute();
    }

    // ==========================================
    // MENAMPILKAN DATA API KE TABEL
    // ==========================================

    private void tampilkanData(JsonElement result) {

        DefaultTableModel model = panel.getTableModel();

        model.setRowCount(0);

        hasNextPage = false;

        if (result == null || result.isJsonNull()) {

            panel.getLblHalaman().setText(
                    "Data riwayat tidak tersedia"
            );

            return;
        }

        // Mendukung response yang memiliki objek data.
        if (result.isJsonObject()
                && result.getAsJsonObject().has("data")) {

            result = result.getAsJsonObject().get("data");
        }

        if (!result.isJsonArray()) {

            panel.getLblHalaman().setText(
                    "Format response API tidak sesuai"
            );

            return;
        }

        int jumlahData = result.getAsJsonArray().size();

        for (JsonElement element : result.getAsJsonArray()) {

            if (!element.isJsonObject()) {
                continue;
            }

            JsonObject data = element.getAsJsonObject();

            String kode = getString(data, "kode");

            if (kode.isEmpty()) {

                kode = getString(data, "kode_transaksi");
            }

            String jenis = getString(data, "jenis");

            if (jenis.isEmpty()) {

                jenis = getString(data, "jenis_aktivitas");
            }

            model.addRow(new Object[]{

                kode,

                getString(data, "anggota"),

                getString(data, "buku"),

                parseDate(getString(data, "tanggal")),

                jenis,

                getString(data, "status")

            });
        }

        hasNextPage = jumlahData == LIMIT;

        panel.getLblHalaman().setText(

                "Halaman " + currentPage

                + " | " + model.getRowCount()

                + " data ditampilkan"
        );

        if (model.getRowCount() == 0) {

            panel.getLblHalaman().setText(

                    "Halaman " + currentPage

                    + " | Tidak ada transaksi"
            );
        }
    }

    // ==========================================
    // STATUS TOMBOL PAGINATION
    // ==========================================

    private void updateButtonState() {

        panel.getBtnPrevious().setEnabled(

                !loading && currentPage > 1
        );

        panel.getBtnNext().setEnabled(

                !loading && hasNextPage
        );

        panel.getBtnEkspor().setEnabled(

                !loading
                && panel.getTableModel().getRowCount() > 0
        );
    }

    // ==========================================
    // MEMBACA PERIODE
    // ==========================================

    private YearMonth parsePeriode(String text) {

        if (text == null || text.isBlank()) {

            return null;
        }

        try {

            return YearMonth.parse(text, PERIODE_FORMAT);

        } catch (DateTimeParseException ex) {

            // Mendukung format alternatif YYYY-MM.
            try {

                return YearMonth.parse(text);

            } catch (DateTimeParseException ignored) {

                return null;
            }
        }
    }

    // ==========================================
    // KONVERSI TANGGAL
    // ==========================================

    private LocalDate parseDate(String value) {

        try {

            return value == null || value.isBlank()

                    ? null

                    : LocalDate.parse(value);

        } catch (DateTimeParseException ex) {

            return null;
        }
    }

    // ==========================================
    // HELPER JSON
    // ==========================================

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

    // ==========================================
    // EKSPOR RIWAYAT KE CSV
    // ==========================================

    private void eksporCSV() {

        JTable table = panel.getTableRiwayat();

        DefaultTableModel model = panel.getTableModel();

        if (loading || table.getRowCount() == 0) {

            JOptionPane.showMessageDialog(

                    panel,

                    "Tidak ada data transaksi untuk diekspor!",

                    "Peringatan",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Menyalin data halaman yang sedang ditampilkan.
        List<String[]> rows = new ArrayList<>();

        for (int viewRow = 0;
                viewRow < table.getRowCount();
                viewRow++) {

            int modelRow =
                    table.convertRowIndexToModel(viewRow);

            String[] row = new String[model.getColumnCount()];

            for (int col = 0;
                    col < model.getColumnCount();
                    col++) {

                Object value = model.getValueAt(modelRow, col);

                row[col] = value == null
                        ? ""
                        : value.toString();
            }

            rows.add(row);
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Simpan Riwayat Transaksi - Halaman Aktif"
        );

        chooser.setFileFilter(

                new FileNameExtensionFilter(

                        "CSV File (*.csv)",

                        "csv"
                )
        );

        chooser.setAcceptAllFileFilterUsed(false);

        chooser.setSelectedFile(

                new File(
                        "riwayat-transaksi-pinjambu-halaman-"
                        + currentPage + ".csv"
                )
        );

        if (chooser.showSaveDialog(panel)
                != JFileChooser.APPROVE_OPTION) {

            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName()
                .toLowerCase(Locale.ROOT)
                .endsWith(".csv")) {

            file = new File(
                    file.getAbsolutePath() + ".csv"
            );
        }

        if (file.exists()) {

            int konfirmasi =
                    JOptionPane.showConfirmDialog(

                            panel,

                            "File sudah tersedia.\n"
                            + "Apakah ingin mengganti file tersebut?",

                            "Konfirmasi Penyimpanan",

                            JOptionPane.YES_NO_OPTION
                    );

            if (konfirmasi != JOptionPane.YES_OPTION) {

                return;
            }
        }

        try {

            try (BufferedWriter writer =
                    Files.newBufferedWriter(

                            file.toPath(),

                            StandardCharsets.UTF_8
                    )) {

                // UTF-8 BOM agar kompatibel dengan Excel.
                writer.write('\uFEFF');

                writer.write(
                        "Kode;Anggota;Buku;Tanggal;Jenis;Status"
                );

                writer.newLine();

                for (String[] row : rows) {

                    for (int col = 0;
                            col < row.length;
                            col++) {

                        if (col > 0) {

                            writer.write(CSV_SEPARATOR);
                        }

                        writer.write(csv(row[col]));
                    }

                    writer.newLine();
                }
            }

            JOptionPane.showMessageDialog(

                    panel,

                    "Riwayat transaksi berhasil diekspor!\n\n"

                    + "Jumlah data: " + rows.size()

                    + "\nData yang diekspor: halaman aktif"

                    + "\n\nLokasi file:\n"

                    + file.getAbsolutePath(),

                    "Ekspor Berhasil",

                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(

                    panel,

                    "Gagal mengekspor data:\n"
                    + ex.getMessage(),

                    "Ekspor Gagal",

                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================
    // FORMAT DATA CSV
    // ==========================================

    private String csv(String value) {

        String trimmed = value.stripLeading();

        if (!trimmed.isEmpty()) {

            char first = trimmed.charAt(0);

            if (first == '='
                    || first == '+'
                    || first == '-'
                    || first == '@') {

                value = "'" + value;
            }
        }

        return "\""

                + value.replace("\"", "\"\"")

                + "\"";
    }

    // ==========================================
    // FORMAT TANGGAL PADA TABEL
    // ==========================================

    private static class TanggalRenderer
            extends DefaultTableCellRenderer {

        private final DateTimeFormatter formatter =

                DateTimeFormatter.ofPattern(

                        "dd MMM yyyy",

                        LOCALE_ID
                );

        @Override
        public Component getTableCellRendererComponent(

                JTable table,

                Object value,

                boolean isSelected,

                boolean hasFocus,

                int row,

                int column
        ) {

            String text = value instanceof LocalDate

                    ? ((LocalDate) value).format(formatter)

                    : "-";

            return super.getTableCellRendererComponent(

                    table,

                    text,

                    isSelected,

                    hasFocus,

                    row,

                    column
            );
        }
    }
}