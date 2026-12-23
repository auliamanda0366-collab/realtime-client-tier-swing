package model;

import java.time.LocalDate;

public class Peminjaman {

    private String kodePeminjaman;
    private String anggota;
    private String buku;
    private String tanggalPinjam;
    private String tanggalJatuhTempo;
    private String catatan;

    private String tanggalKembali;
    private String kondisiBuku;
    private String status;
    private long denda;

    public Peminjaman() {
        this.tanggalKembali = "";
        this.kondisiBuku = "";
        this.catatan = "";
        this.status = "Dipinjam";
        this.denda = 0;
    }

    public Peminjaman(String kodePeminjaman, String anggota, String buku,
            String tanggalPinjam, String tanggalJatuhTempo) {
        this();
        this.kodePeminjaman = kodePeminjaman;
        this.anggota = anggota;
        this.buku = buku;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public String getKodePeminjaman() {
        return kodePeminjaman;
    }

    public void setKodePeminjaman(String kodePeminjaman) {
        this.kodePeminjaman = kodePeminjaman;
    }

    public String getAnggota() {
        return anggota;
    }

    public void setAnggota(String anggota) {
        this.anggota = anggota;
    }

    public String getBuku() {
        return buku;
    }

    public void setBuku(String buku) {
        this.buku = buku;
    }

    public String getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(String tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public String getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public void setTanggalJatuhTempo(String tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan;
    }

    public String getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(String tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public String getKondisiBuku() {
        return kondisiBuku;
    }

    public void setKondisiBuku(String kondisiBuku) {
        this.kondisiBuku = kondisiBuku;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getDenda() {
        return denda;
    }

    public void setDenda(long denda) {
        this.denda = denda;
    }

    public String getStatusTampilan() {

        if ("Dikembalikan".equalsIgnoreCase(status)) {
            return "Dikembalikan";
        }

        try {
            LocalDate tempo = LocalDate.parse(tanggalJatuhTempo);

            return LocalDate.now().isAfter(tempo)
                    ? "Terlambat"
                    : "Aktif";

        } catch (RuntimeException ex) {
            return "Aktif";
        }
    }
}