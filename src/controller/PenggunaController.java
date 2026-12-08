package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import api.PenggunaApiClient;
import model.Pengguna;
import view.PenggunaDialog;
import view.PenggunaFrame;
import worker.pengguna.DeletePenggunaWorker;
import worker.pengguna.LoadPenggunaWorker;
import worker.pengguna.SavePenggunaWorker;
import worker.pengguna.UpdatePenggunaWorker;

/**
 * Controller modul Manajemen Pengguna: menghubungkan view, API, dan worker.
 * Semua proses jaringan dijalankan melalui SwingWorker agar UI tetap responsif.
 */
public class PenggunaController {
    private final PenggunaFrame view;
    private final PenggunaApiClient api = new PenggunaApiClient();
    private List<Pengguna> semuaData = new ArrayList<>();

    public PenggunaController(PenggunaFrame view) {
        this.view = view;
    }

    /** Memuat ulang seluruh data dari server. */
    public void load() {
        view.setBusy(true, "Memuat data pengguna...");
        new LoadPenggunaWorker(api,
                list -> {
                    semuaData = list;
                    cari();
                    view.setBusy(false, "Data berhasil dimuat");
                },
                err -> {
                    view.setBusy(false, "Gagal memuat data");
                    view.showError(err);
                }).execute();
    }

    /** Menyaring data yang sudah dimuat berdasarkan kata kunci pada kolom cari. */
    public void cari() {
        String kata = view.getKeyword().toLowerCase(Locale.ROOT);
        List<Pengguna> hasil = new ArrayList<>();
        for (Pengguna p : semuaData) {
            if (kata.isEmpty() || cocok(p, kata)) {
                hasil.add(p);
            }
        }
        view.showData(hasil);
    }

    private boolean cocok(Pengguna p, String kata) {
        return aman(p.getUsername()).contains(kata)
                || aman(p.getNamaLengkap()).contains(kata)
                || aman(p.getRole()).contains(kata);
    }

    private String aman(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    public void tambah() {
        PenggunaDialog dialog = new PenggunaDialog(view, null);
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        view.setBusy(true, "Menyimpan pengguna baru...");
        new SavePenggunaWorker(api, dialog.getResult(), dialog.getPassword(),
                () -> {
                    view.showInfo("Pengguna baru berhasil disimpan");
                    load();
                },
                err -> {
                    view.setBusy(false, "Gagal menyimpan");
                    view.showError(err);
                }).execute();
    }

    public void ubah() {
        Pengguna dipilih = view.getSelected();
        if (dipilih == null) {
            view.showInfo("Pilih pengguna yang ingin diubah terlebih dahulu");
            return;
        }
        PenggunaDialog dialog = new PenggunaDialog(view, dipilih);
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        view.setBusy(true, "Menyimpan perubahan...");
        new UpdatePenggunaWorker(api, dialog.getResult(), dialog.getPassword(),
                () -> {
                    view.showInfo("Data pengguna berhasil diperbarui");
                    load();
                },
                err -> {
                    view.setBusy(false, "Gagal memperbarui");
                    view.showError(err);
                }).execute();
    }

    public void hapus() {
        Pengguna dipilih = view.getSelected();
        if (dipilih == null) {
            view.showInfo("Pilih pengguna yang ingin dihapus terlebih dahulu");
            return;
        }
        if (!view.confirm("Hapus pengguna \"" + dipilih.getUsername() + "\"?")) {
            return;
        }
        view.setBusy(true, "Menghapus pengguna...");
        new DeletePenggunaWorker(api, dipilih.getId(),
                () -> {
                    view.showInfo("Pengguna berhasil dihapus");
                    load();
                },
                err -> {
                    view.setBusy(false, "Gagal menghapus");
                    view.showError(err);
                }).execute();
    }
}
