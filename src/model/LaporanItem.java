package model;

import java.math.BigDecimal;

import com.google.gson.annotations.SerializedName;

public class LaporanItem {
    private String label;
    @SerializedName(value = "jumlahPesanan", alternate = { "jumlah_pesanan" })
    private int jumlahPesanan;
    @SerializedName(value = "totalPorsi", alternate = { "total_porsi" })
    private int totalPorsi;
    @SerializedName(value = "totalPendapatan", alternate = { "total_pendapatan" })
    private BigDecimal totalPendapatan;

    public LaporanItem() {
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getJumlahPesanan() {
        return jumlahPesanan;
    }

    public void setJumlahPesanan(int jumlahPesanan) {
        this.jumlahPesanan = jumlahPesanan;
    }

    public int getTotalPorsi() {
        return totalPorsi;
    }

    public void setTotalPorsi(int totalPorsi) {
        this.totalPorsi = totalPorsi;
    }

    public BigDecimal getTotalPendapatan() {
        return totalPendapatan;
    }

    public void setTotalPendapatan(BigDecimal totalPendapatan) {
        this.totalPendapatan = totalPendapatan;
    }
}