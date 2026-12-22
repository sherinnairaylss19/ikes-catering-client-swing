package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.KategoriPaketApiClient;
import model.KategoriPaket;
import view.KategoriPaketDialog;
import view.KategoriPaketFrame;
import worker.kategori.DeleteKategoriPaketWorker;
import worker.kategori.LoadKategoriPaketWorker;
import worker.kategori.SaveKategoriPaketWorker;
import worker.kategori.UpdateKategoriPaketWorker;

/**
 * Controller Kategori Paket. Semua request jaringan berjalan di SwingWorker; selama request
 * berjalan, progress bar aktif dan tombol aksi dikunci lewat {@link KategoriPaketFrame#setBusy}.
 */
public class KategoriPaketController {
    private final KategoriPaketFrame frame;
    private final KategoriPaketApiClient apiClient = new KategoriPaketApiClient();

    private List<KategoriPaket> allKategori = new ArrayList<>();
    private boolean busy;

    public KategoriPaketController(KategoriPaketFrame frame) {
        this.frame = frame;
        setupEventListeners();
        loadAllKategori();
    }

    private void setupEventListeners() {
        frame.getAddButton().addActionListener(e -> openKategoriDialog(null));
        frame.getEditButton().addActionListener(e -> ubahTerpilih());
        frame.getRefreshButton().addActionListener(e -> loadAllKategori());
        frame.getDeleteButton().addActionListener(e -> deleteSelectedKategori());

        frame.getKategoriTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ubahTerpilih();
                }
            }
        });

        frame.getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applySearchFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applySearchFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applySearchFilter();
            }
        });
    }

    private void applySearchFilter() {
        String keyword = frame.getSearchField().getText().toLowerCase(Locale.ROOT).trim();
        List<KategoriPaket> hasil = new ArrayList<>();
        for (KategoriPaket k : allKategori) {
            if (aman(k.getKodeKategori()).contains(keyword)
                    || aman(k.getNamaKategori()).contains(keyword)
                    || aman(k.getDeskripsi()).contains(keyword)) {
                hasil.add(k);
            }
        }
        frame.showKategori(hasil);
    }

    private static String aman(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    private void setBusy(boolean value, String message) {
        busy = value;
        frame.setBusy(value, message);
    }

    // ---- READ ----

    private void loadAllKategori() {
        setBusy(true, "Memuat kategori paket...");
        new LoadKategoriPaketWorker(apiClient,
                list -> {
                    allKategori = list;
                    applySearchFilter();
                    setBusy(false, list.size() + " kategori dimuat");
                },
                err -> {
                    setBusy(false, "Gagal memuat kategori paket");
                    frame.showError("Gagal memuat kategori paket:\n" + err);
                }).execute();
    }

    // ---- CREATE / UPDATE ----

    private void ubahTerpilih() {
        if (busy) {
            return;
        }
        KategoriPaket dipilih = frame.getSelectedKategori();
        if (dipilih == null) {
            frame.showInfo("Pilih kategori paket yang ingin diubah.");
            return;
        }
        openKategoriDialog(dipilih);
    }

    private void openKategoriDialog(KategoriPaket kategoriToEdit) {
        if (busy) {
            return;
        }
        boolean baru = kategoriToEdit == null;
        KategoriPaketDialog dialog = baru
                ? new KategoriPaketDialog(frame)
                : new KategoriPaketDialog(frame, kategoriToEdit);

        dialog.getSaveButton().addActionListener(e -> {
            if (!dialog.isInputValid()) {
                return;
            }
            KategoriPaket kategori = dialog.getKategoriPaket();

            dialog.setBusy(true);
            setBusy(true, baru ? "Menyimpan kategori baru..." : "Memperbarui kategori paket...");

            Runnable onSuccess = () -> {
                dialog.dispose();
                setBusy(false, baru ? "Kategori berhasil disimpan" : "Kategori berhasil diperbarui");
                frame.showInfo("Kategori \"" + kategori.getNamaKategori() + "\" berhasil "
                        + (baru ? "disimpan." : "diperbarui."));
                loadAllKategori();
            };
            Consumer<String> onError = err -> {
                // dialog tetap terbuka supaya isian pengguna tidak hilang
                dialog.setBusy(false);
                setBusy(false, baru ? "Gagal menyimpan kategori" : "Gagal memperbarui kategori");
                dialog.showError(err);
            };

            if (baru) {
                new SaveKategoriPaketWorker(apiClient, kategori, onSuccess, onError).execute();
            } else {
                new UpdateKategoriPaketWorker(apiClient, kategori, onSuccess, onError).execute();
            }
        });

        dialog.setVisible(true);
    }

    // ---- DELETE ----

    private void deleteSelectedKategori() {
        if (busy) {
            return;
        }
        KategoriPaket kategori = frame.getSelectedKategori();
        if (kategori == null) {
            frame.showInfo("Pilih kategori paket yang ingin dihapus.");
            return;
        }
        if (!frame.confirm("Hapus kategori \"" + kategori.getNamaKategori() + "\"?")) {
            return;
        }
        setBusy(true, "Menghapus kategori paket...");
        new DeleteKategoriPaketWorker(apiClient, kategori.getId(),
                () -> {
                    setBusy(false, "Kategori berhasil dihapus");
                    frame.showInfo("Kategori \"" + kategori.getNamaKategori() + "\" berhasil dihapus.");
                    loadAllKategori();
                },
                err -> {
                    setBusy(false, "Gagal menghapus kategori");
                    frame.showError("Gagal menghapus kategori:\n" + err);
                }).execute();
    }
}
