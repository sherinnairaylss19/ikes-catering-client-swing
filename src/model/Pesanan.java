package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;

public class Pesanan {
    @SerializedName("id_pesanan")
    private long id;
    @SerializedName("kode_pesanan")
    private String kodePesanan;
    @SerializedName("id_user")
    private int idUser;
    @SerializedName("id_pelanggan")
    private int idPelanggan;
    @SerializedName("nama_pelanggan")
    private String namaPelanggan;
    @SerializedName("id_metode")
    private int idMetode;
    @SerializedName("nama_metode")
    private String namaMetode;
    @SerializedName("id_promo")
    private Integer idPromo; // boleh null
    @SerializedName("tanggal_pesan")
    private String tanggalPesan;
    @SerializedName("tanggal_acara")
    private String tanggalAcara;
    @SerializedName("total_porsi")
    private int totalPorsi;
    @SerializedName("subtotal")
    private BigDecimal subtotal;
    @SerializedName("diskon")
    private BigDecimal diskon;
    @SerializedName("total_bayar")
    private BigDecimal totalBayar;
    @SerializedName("jumlah_bayar")
    private BigDecimal jumlahBayar;
    @SerializedName("kembalian")
    private BigDecimal kembalian;
    @SerializedName("status_pesanan")
    private String statusPesanan;
    @SerializedName("catatan")
    private String catatan;
    @SerializedName("detail")
    private List<PesananDetail> detail = new ArrayList<>();

    public Pesanan() {
    }

    /** Teks yang tampil di JComboBox. */
    @Override
    public String toString() {
        return kodePesanan + " - " + namaPelanggan;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getKodePesanan() {
        return kodePesanan;
    }

    public void setKodePesanan(String kodePesanan) {
        this.kodePesanan = kodePesanan;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public int getIdMetode() {
        return idMetode;
    }

    public void setIdMetode(int idMetode) {
        this.idMetode = idMetode;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public void setNamaMetode(String namaMetode) {
        this.namaMetode = namaMetode;
    }

    public Integer getIdPromo() {
        return idPromo;
    }

    public void setIdPromo(Integer idPromo) {
        this.idPromo = idPromo;
    }

    public String getTanggalPesan() {
        return tanggalPesan;
    }

    public void setTanggalPesan(String tanggalPesan) {
        this.tanggalPesan = tanggalPesan;
    }

    public String getTanggalAcara() {
        return tanggalAcara;
    }

    public void setTanggalAcara(String tanggalAcara) {
        this.tanggalAcara = tanggalAcara;
    }

    public int getTotalPorsi() {
        return totalPorsi;
    }

    public void setTotalPorsi(int totalPorsi) {
        this.totalPorsi = totalPorsi;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDiskon() {
        return diskon;
    }

    public void setDiskon(BigDecimal diskon) {
        this.diskon = diskon;
    }

    public BigDecimal getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(BigDecimal totalBayar) {
        this.totalBayar = totalBayar;
    }

    public BigDecimal getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(BigDecimal jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public BigDecimal getKembalian() {
        return kembalian;
    }

    public void setKembalian(BigDecimal kembalian) {
        this.kembalian = kembalian;
    }

    public String getStatusPesanan() {
        return statusPesanan;
    }

    public void setStatusPesanan(String statusPesanan) {
        this.statusPesanan = statusPesanan;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public List<PesananDetail> getDetail() {
        return detail;
    }

    public void setDetail(List<PesananDetail> detail) {
        this.detail = detail != null ? detail : new ArrayList<>();
    }
}