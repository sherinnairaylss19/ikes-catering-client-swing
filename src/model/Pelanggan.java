package model;

import com.google.gson.annotations.SerializedName;

public class Pelanggan {
    @SerializedName("id_pelanggan")
    private int id;
    @SerializedName("nama_pelanggan")
    private String namaPelanggan;
    @SerializedName("no_hp")
    private String noHp;
    @SerializedName("alamat")
    private String alamat;

    public Pelanggan() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    /** Dipakai JComboBox di KasirFrame untuk menampilkan nama pelanggan. */
    @Override
    public String toString() {
        return namaPelanggan;
    }
}