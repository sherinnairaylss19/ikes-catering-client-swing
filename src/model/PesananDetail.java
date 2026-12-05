package model;

import java.math.BigDecimal;

import com.google.gson.annotations.SerializedName;

public class PesananDetail {
    @SerializedName("id_detail")
    private long id;
    @SerializedName("id_paket")
    private int idPaket;
    @SerializedName("nama_paket")
    private String namaPaket;
    @SerializedName("jumlah_porsi")
    private int jumlahPorsi;
    @SerializedName("harga_satuan")
    private BigDecimal hargaSatuan;
    @SerializedName("subtotal_item")
    private BigDecimal subtotalItem;
    @SerializedName("catatan_item")
    private String catatanItem;

    public PesananDetail() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getIdPaket() {
        return idPaket;
    }

    public void setIdPaket(int idPaket) {
        this.idPaket = idPaket;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public void setNamaPaket(String namaPaket) {
        this.namaPaket = namaPaket;
    }

    public int getJumlahPorsi() {
        return jumlahPorsi;
    }

    public void setJumlahPorsi(int jumlahPorsi) {
        this.jumlahPorsi = jumlahPorsi;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public BigDecimal getSubtotalItem() {
        return subtotalItem;
    }

    public void setSubtotalItem(BigDecimal subtotalItem) {
        this.subtotalItem = subtotalItem;
    }

    public String getCatatanItem() {
        return catatanItem;
    }

    public void setCatatanItem(String catatanItem) {
        this.catatanItem = catatanItem;
    }
}