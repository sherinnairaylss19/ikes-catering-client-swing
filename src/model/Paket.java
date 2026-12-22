package model;

import java.math.BigDecimal;

import com.google.gson.annotations.SerializedName;

/**
 * Model paket catering. Nama field JSON bawaan (camelCase) tetap dipakai saat serialisasi;
 * varian snake_case hanya diterima tambahan saat membaca respons server.
 */
public class Paket {
    private int id;
    @SerializedName(value = "kategoriId", alternate = { "kategori_id" })
    private int kategoriId;
    @SerializedName(value = "kodePaket", alternate = { "kode_paket" })
    private String kodePaket;
    @SerializedName(value = "namaPaket", alternate = { "nama_paket" })
    private String namaPaket;
    @SerializedName(value = "namaKategori", alternate = { "nama_kategori" })
    private String namaKategori;
    private BigDecimal harga;
    private String satuan;
    private String deskripsi;
    private boolean tersedia;

    public Paket() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public String getKodePaket() {
        return kodePaket;
    }

    public void setKodePaket(String kodePaket) {
        this.kodePaket = kodePaket;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public void setNamaPaket(String namaPaket) {
        this.namaPaket = namaPaket;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        this.harga = harga;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    /** Teks yang tampil di JComboBox kasir. */
    @Override
    public String toString() {
        return namaPaket;
    }
}
