package model;

import com.google.gson.annotations.SerializedName;

public class Anggota {
    @SerializedName("id_anggota")
    private Long idAnggota;

    private String nim;
    private String nama;
    private String email;

    @SerializedName("program_studi")
    private String programStudi;

    @SerializedName("no_telepon")
    private String noTelepon;

    private String alamat;
    private String status;

    @SerializedName("created_at")
    private String createdAt;

    public Anggota() {
    }

    public Anggota(Long idAnggota, String nim, String nama, String email,
                   String programStudi, String noTelepon, String alamat,
                   String status, String createdAt) {
        this.idAnggota = idAnggota;
        this.nim = nim;
        this.nama = nama;
        this.email = email;
        this.programStudi = programStudi;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(Long idAnggota) {
        this.idAnggota = idAnggota;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProgramStudi() {
        return programStudi;
    }

    public void setProgramStudi(String programStudi) {
        this.programStudi = programStudi;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getTahun() {
        if (createdAt != null && createdAt.length() >= 4) {
            return createdAt.substring(0, 4);
        }
        return "-";
    }

    public Object[] toRow() {
        return new Object[]{
            nama, nim, programStudi, email, status, getTahun()
        };
    }
}
