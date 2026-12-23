package api;

import java.net.URI;

import javax.swing.SwingUtilities;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class TransaksiRealtimeHandler {

    private static final String WS_URL =
            "ws://localhost:3000";

    private WebSocketClientHandler wsClient;

    private final Runnable onPeminjamanUpdated;

    private final Runnable onPengembalianUpdated;

    private final Runnable onRiwayatUpdated;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public TransaksiRealtimeHandler(
            Runnable onPeminjamanUpdated,
            Runnable onPengembalianUpdated,
            Runnable onRiwayatUpdated) {

        this.onPeminjamanUpdated =
                onPeminjamanUpdated;

        this.onPengembalianUpdated =
                onPengembalianUpdated;

        this.onRiwayatUpdated =
                onRiwayatUpdated;
    }

    // =========================================
    // KONEKSI WEBSOCKET SERVER
    // =========================================

    public synchronized void connect() {

        if (wsClient != null) {

            return;
        }

        try {

            URI uri = URI.create(WS_URL);

            wsClient = new WebSocketClientHandler(
                    uri,
                    this::handleMessage
            );

            wsClient.connect();

            System.out.println(
                    "[PINJAMBU] Menghubungkan WebSocket..."
            );

        } catch (Exception e) {

            wsClient = null;

            System.err.println(
                    "[PINJAMBU] Gagal menghubungkan WebSocket: "
                    + e.getMessage()
            );
        }
    }

    // =========================================
    // MENERIMA PESAN WEBSOCKET
    // =========================================

    private void handleMessage(String message) {

        try {

            JsonElement parsed =
                    JsonParser.parseString(message);

            if (!parsed.isJsonObject()) {

                return;
            }

            JsonObject json =
                    parsed.getAsJsonObject();

            if (!json.has("event")
                    || !json.get("event").isJsonPrimitive()) {

                return;
            }

            String event =
                    json.get("event").getAsString();

            System.out.println(
                    "[PINJAMBU] Event diterima: " + event
            );

            // Memproses event sesuai jenis transaksi.
            switch (event) {

                case "peminjaman_updated":

                case "pengembalian_updated":

                    refreshTransaksi();

                    break;

                case "riwayat_transaksi_updated":

                    refreshRiwayat();

                    break;

                default:

                    // Event modul lain tidak diproses.
                    break;
            }

        } catch (Exception e) {

            System.err.println(
                    "[PINJAMBU] Pesan WebSocket tidak valid: "
                    + e.getMessage()
            );
        }
    }

    // =========================================
    // REFRESH SELURUH MODUL TRANSAKSI
    // =========================================

    private void refreshTransaksi() {

        SwingUtilities.invokeLater(() -> {

            runCallback(onPeminjamanUpdated);

            runCallback(onPengembalianUpdated);

            runCallback(onRiwayatUpdated);

            System.out.println(
                    "[PINJAMBU] Event pembaruan transaksi diproses"
            );
        });
    }

    // =========================================
    // REFRESH RIWAYAT TRANSAKSI
    // =========================================

    private void refreshRiwayat() {

        SwingUtilities.invokeLater(() -> {

            runCallback(onRiwayatUpdated);
        });
    }

    // =========================================
    // MENJALANKAN CALLBACK
    // =========================================

    private void runCallback(Runnable callback) {

        if (callback != null) {

            try {

                callback.run();

            } catch (RuntimeException e) {

                System.err.println(
                        "[PINJAMBU] Gagal memproses pembaruan: "
                        + e.getMessage()
                );
            }
        }
    }

    // =========================================
    // MEMERIKSA STATUS KONEKSI
    // =========================================

    public synchronized boolean isConnected() {

        return wsClient != null
                && wsClient.isOpen();
    }

    // =========================================
    // MEMUTUS KONEKSI WEBSOCKET
    // =========================================

    public synchronized void disconnect() {

        if (wsClient != null) {

            wsClient.close();

            wsClient = null;

            System.out.println(
                    "[PINJAMBU] Koneksi WebSocket ditutup."
            );
        }
    }
}