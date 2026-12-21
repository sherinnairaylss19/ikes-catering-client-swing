package model;

import com.google.gson.annotations.SerializedName;

public class KategoriPaket {
    private int id;
    @SerializedName(value = "kodeKategori", alternate = { "kode_kategori" })
    private String kodeKategori;
    @SerializedName(value = "namaKategori", alternate = { "nama_kategori" })
    private String namaKategori;
    private String deskripsi;
    private boolean aktif;

    public KategoriPaket() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeKategori() {
        return kodeKategori;
    }

    public void setKodeKategori(String kodeKategori) {
        this.kodeKategori = kodeKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}