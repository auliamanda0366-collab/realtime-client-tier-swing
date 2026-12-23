package worker.transaksi;

import javax.swing.SwingWorker;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;

import com.google.gson.JsonElement;

import api.TransaksiApiClient;

public class LoadPeminjamanWorker
        extends SwingWorker<JsonElement, Void> {

    private final TransaksiApiClient apiClient;

    private final Consumer<JsonElement> onSuccess;

    private final Consumer<String> onError;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public LoadPeminjamanWorker(
            TransaksiApiClient apiClient,
            Consumer<JsonElement> onSuccess,
            Consumer<String> onError) {

        this.apiClient = apiClient;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    // =========================================
    // PROSES BACKGROUND
    // =========================================

    @Override
    protected JsonElement doInBackground()
            throws Exception {

        return apiClient.findAllPeminjaman();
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
                    "Pemuatan peminjaman dibatalkan"
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            if (onError != null) {

                onError.accept(
                        "Pemuatan data terhenti"
                );
            }

        } catch (ExecutionException e) {

            Throwable cause = e.getCause();

            String message = cause != null
                    ? cause.getMessage()
                    : e.getMessage();

            if (onError != null) {

                onError.accept(message);
            }
        }
    }
}