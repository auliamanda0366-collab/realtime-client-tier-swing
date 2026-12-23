package model;

import com.google.gson.annotations.SerializedName;

public class Buku {
    @SerializedName("id_buku")
    private Long idBuku;

    @SerializedName("kode_buku")
    private String kodeBuku;

    private String isbn;
    private String judul;
    private String penulis;

    @SerializedName("id_penerbit")
    private Long idPenerbit;

    @SerializedName("nama_penerbit")
    private String namaPenerbit;

    @SerializedName("id_kategori")
    private Long idKategori;

    @SerializedName("nama_kategori")
    private String namaKategori;

    @SerializedName("tahun_terbit")
    private int tahunTerbit;

    private int stok;

    @SerializedName("stok_tersedia")
    private int stokTersedia;

    @SerializedName("lokasi_rak")
    private String lokasiRak;

    private String deskripsi;

    @SerializedName("created_at")
    private String createdAt;

    public Buku() {
    }

    public Buku(Long idBuku, String kodeBuku, String isbn, String judul, String penulis,
                Long idPenerbit, String namaPenerbit, Long idKategori, String namaKategori,
                int tahunTerbit, int stok, int stokTersedia, String lokasiRak,
                String deskripsi, String createdAt) {
        this.idBuku = idBuku;
        this.kodeBuku = kodeBuku;
        this.isbn = isbn;
        this.judul = judul;
        this.penulis = penulis;
        this.idPenerbit = idPenerbit;
        this.namaPenerbit = namaPenerbit;
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.tahunTerbit = tahunTerbit;
        this.stok = stok;
        this.stokTersedia = stokTersedia;
        this.lokasiRak = lokasiRak;
        this.deskripsi = deskripsi;
        this.createdAt = createdAt;
    }

    public Long getIdBuku() {
        return idBuku;
    }

    public void setIdBuku(Long idBuku) {
        this.idBuku = idBuku;
    }

    public String getKodeBuku() {
        return kodeBuku;
    }

    public void setKodeBuku(String kodeBuku) {
        this.kodeBuku = kodeBuku;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    public Long getIdPenerbit() {
        return idPenerbit;
    }

    public void setIdPenerbit(Long idPenerbit) {
        this.idPenerbit = idPenerbit;
    }

    public String getNamaPenerbit() {
        return namaPenerbit;
    }

    public void setNamaPenerbit(String namaPenerbit) {
        this.namaPenerbit = namaPenerbit;
    }

    public Long getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(Long idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getTahunTerbit() {
        return tahunTerbit;
    }

    public void setTahunTerbit(int tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    public String getLokasiRak() {
        return lokasiRak;
    }

    public void setLokasiRak(String lokasiRak) {
        this.lokasiRak = lokasiRak;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Object[] toRow() {
        return new Object[]{
            kodeBuku,
            judul,
            namaKategori != null && !namaKategori.isBlank() ? namaKategori : "-",
            penulis,
            stok,
            stokTersedia
        };
    }
}
