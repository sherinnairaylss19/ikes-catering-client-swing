package model;

import com.google.gson.annotations.SerializedName;

public class MetodePembayaran {
    @SerializedName("id_metode")
    private int id;
    @SerializedName("nama_metode")
    private String namaMetode;
    @SerializedName("keterangan")
    private String keterangan;
    @SerializedName("is_aktif")
    private boolean aktif;

    public MetodePembayaran() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public void setNamaMetode(String namaMetode) {
        this.namaMetode = namaMetode;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    /** Dipakai JComboBox untuk menampilkan teks. */
    @Override
    public String toString() {
        return namaMetode;
    }
}