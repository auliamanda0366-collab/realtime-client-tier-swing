package worker.transaksi;

import javax.swing.SwingWorker;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;

import com.google.gson.JsonElement;

import api.TransaksiApiClient;

public class LoadPengembalianWorker
        extends SwingWorker<JsonElement, Void> {

    private final TransaksiApiClient apiClient;

    private final Consumer<JsonElement> onSuccess;

    private final Consumer<String> onError;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public LoadPengembalianWorker(
            TransaksiApiClient apiClient,
            Consumer<JsonElement> onSuccess,
            Consumer<String> onError) {

        this.apiClient = apiClient;

        this.onSuccess = onSuccess;

        this.onError = onError;
    }

    // =========================================
    // MENGAMBIL DATA PEMINJAMAN AKTIF
    // =========================================

    @Override
    protected JsonElement doInBackground()
            throws Exception {

        return apiClient.findAllPengembalian();
    }

    // =========================================
    // PROSES SETELAH BACKGROUND SELESAI
    // =========================================

    @Override
    protected void done() {

        try {

            JsonElement result = get();

            if (onSuccess != null) {

                onSuccess.accept(result);
            }

        } catch (CancellationException e) {

            System.out.println(
                    "Pemuatan pengembalian dibatalkan"
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            if (onError != null) {

                onError.accept(
                        "Pemuatan data pengembalian terhenti"
                );
            }

        } catch (ExecutionException e) {

            Throwable cause = e.getCause();

            String message = cause != null
                    ? cause.getMessage()
                    : e.getMessage();

            if (message == null || message.isBlank()) {

                message =
                        "Gagal mengambil data pengembalian";
            }

            if (onError != null) {

                onError.accept(message);
            }
        }
    }
}