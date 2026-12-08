package model;

import com.google.gson.annotations.SerializedName;

/**
 * Model data pengguna (akun aplikasi). Nama field JSON mengikuti respons API PHP.
 */
public class Pengguna {
    private int id;
    private String username;

    @SerializedName("nama_lengkap")
    private String namaLengkap;

    @SerializedName("id_role")
    private int idRole;

    private String role;
    private boolean aktif;

    public Pengguna() {
    }

    public Pengguna(int id, String username, String namaLengkap, int idRole, String role, boolean aktif) {
        this.id = id;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.idRole = idRole;
        this.role = role;
        this.aktif = aktif;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public int getIdRole() { return idRole; }
    public void setIdRole(int idRole) { this.idRole = idRole; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
}
