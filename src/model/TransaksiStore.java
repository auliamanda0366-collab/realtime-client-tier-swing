package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class TransaksiStore {

    private static final Map<String, Peminjaman> DATA =
            new LinkedHashMap<>();

    private TransaksiStore() {
    }

    public static synchronized boolean tambah(Peminjaman peminjaman) {

        if (peminjaman == null
                || peminjaman.getKodePeminjaman() == null) {
            return false;
        }

        String kode = normalisasi(
                peminjaman.getKodePeminjaman()
        );

        if (kode.isEmpty() || DATA.containsKey(kode)) {
            return false;
        }

        DATA.put(kode, peminjaman);

        return true;
    }

    public static synchronized Peminjaman cariByKode(String kode) {

        if (kode == null) {
            return null;
        }

        return DATA.get(normalisasi(kode));
    }

    public static synchronized List<Peminjaman> ambilSemua() {

        return new ArrayList<>(DATA.values());
    }

    public static synchronized String generateKode() {

        int nomor = DATA.size() + 1;

        String kode;

        do {
            kode = String.format(
                    Locale.ROOT,
                    "PJM-%05d",
                    nomor++
            );

        } while (DATA.containsKey(normalisasi(kode)));

        return kode;
    }

    public static synchronized long jumlahAktif() {

        return DATA.values().stream()
                .filter(p ->
                        !"Dikembalikan".equalsIgnoreCase(
                                p.getStatus()
                        )
                )
                .count();
    }

    public static synchronized long jumlahDikembalikan() {

        return DATA.values().stream()
                .filter(p ->
                        "Dikembalikan".equalsIgnoreCase(
                                p.getStatus()
                        )
                )
                .count();
    }

    private static String normalisasi(String kode) {

        return kode.trim().toUpperCase(Locale.ROOT);
    }
}