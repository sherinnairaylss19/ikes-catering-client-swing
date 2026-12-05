package model;

import java.math.BigDecimal;

import com.google.gson.annotations.SerializedName;

public class Promo {
    @SerializedName("id_promo")
    private int id;
    @SerializedName("nama_promo")
    private String namaPromo;
    @SerializedName("min_porsi")
    private int minPorsi;
    @SerializedName("tipe_diskon")
    private String tipeDiskon; // PERSEN, NOMINAL, atau BONUS_PORSI
    @SerializedName("nilai_diskon")
    private BigDecimal nilaiDiskon;
    @SerializedName("bonus_keterangan")
    private String bonusKeterangan;
    @SerializedName("tanggal_mulai")
    private String tanggalMulai; // format yyyy-MM-dd
    @SerializedName("tanggal_selesai")
    private String tanggalSelesai; // format yyyy-MM-dd
    @SerializedName("is_aktif")
    private boolean aktif;

    public Promo() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaPromo() {
        return namaPromo;
    }

    public void setNamaPromo(String namaPromo) {
        this.namaPromo = namaPromo;
    }

    public int getMinPorsi() {
        return minPorsi;
    }

    public void setMinPorsi(int minPorsi) {
        this.minPorsi = minPorsi;
    }

    public String getTipeDiskon() {
        return tipeDiskon;
    }

    public void setTipeDiskon(String tipeDiskon) {
        this.tipeDiskon = tipeDiskon;
    }

    public BigDecimal getNilaiDiskon() {
        return nilaiDiskon;
    }

    public void setNilaiDiskon(BigDecimal nilaiDiskon) {
        this.nilaiDiskon = nilaiDiskon;
    }

    public String getBonusKeterangan() {
        return bonusKeterangan;
    }

    public void setBonusKeterangan(String bonusKeterangan) {
        this.bonusKeterangan = bonusKeterangan;
    }

    public String getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(String tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public String getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(String tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}