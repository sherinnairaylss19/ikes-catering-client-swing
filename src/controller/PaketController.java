package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.KategoriPaketApiClient;
import api.PaketApiClient;
import model.KategoriPaket;
import model.Paket;
import view.PaketDialog;
import view.PaketFrame;
import worker.kategori.LoadKategoriPaketWorker;
import worker.paket.DeletePaketWorker;
import worker.paket.LoadPaketWorker;
import worker.paket.SavePaketWorker;
import worker.paket.UpdatePaketWorker;

/**
 * Controller Master Paket. Semua request jaringan berjalan di SwingWorker; selama request
 * berjalan, progress bar aktif dan tombol aksi dikunci lewat {@link PaketFrame#setBusy}.
 */
public class PaketController {
    private final PaketFrame frame;
    private final PaketApiClient paketApiClient = new PaketApiClient();
    private final KategoriPaketApiClient kategoriApiClient = new KategoriPaketApiClient();

    private List<Paket> allPaket = new ArrayList<>();
    private boolean busy;

    public PaketController(PaketFrame frame) {
        this.frame = frame;
        setupEventListeners();
        frame.enableRealtimeUpdates(this::loadAllPaket);
        loadAllPaket();
    }

    private void setupEventListeners() {
        frame.getAddButton().addActionListener(e -> bukaDialog(null));
        frame.getEditButton().addActionListener(e -> ubahTerpilih());
        frame.getRefreshButton().addActionListener(e -> loadAllPaket());
        frame.getDeleteButton().addActionListener(e -> hapusTerpilih());

        frame.getPaketTable().addMouseListener(new MouseAdapter() {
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
        List<Paket> hasil = new ArrayList<>();
        for (Paket paket : allPaket) {
            if (aman(paket.getKodePaket()).contains(keyword)
                    || aman(paket.getNamaPaket()).contains(keyword)
                    || aman(paket.getNamaKategori()).contains(keyword)) {
                hasil.add(paket);
            }
        }
        frame.showPaket(hasil);
    }

    private static String aman(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    private void setBusy(boolean value, String message) {
        busy = value;
        frame.setBusy(value, message);
    }

    // ---- READ ----

    private void loadAllPaket() {
        if (busy) {
            return;
        }
        setBusy(true, "Memuat data paket...");
        new LoadPaketWorker(paketApiClient,
                list -> {
                    allPaket = list;
                    applySearchFilter();
                    setBusy(false, list.size() + " paket dimuat");
                },
                err -> {
                    setBusy(false, "Gagal memuat data paket");
                    frame.showError("Gagal memuat data paket:\n" + err);
                }).execute();
    }

    // ---- CREATE / UPDATE ----

    private void ubahTerpilih() {
        if (busy) {
            return;
        }
        Paket dipilih = frame.getSelectedPaket();
        if (dipilih == null) {
            frame.showInfo("Pilih paket yang ingin diubah terlebih dahulu.");
            return;
        }
        bukaDialog(dipilih);
    }

    /**
     * Memuat daftar kategori dari server (di background) lalu membuka dialog, sehingga
     * dropdown kategori selalu sinkron dengan data Kategori Paket terbaru.
     */
    private void bukaDialog(Paket paketToEdit) {
        if (busy) {
            return;
        }
        setBusy(true, "Memuat daftar kategori...");
        new LoadKategoriPaketWorker(kategoriApiClient,
                kategori -> {
                    setBusy(false, "Siap");
                    if (!adaKategoriAktif(kategori, paketToEdit)) {
                        frame.showInfo("Belum ada kategori paket yang aktif.\n"
                                + "Tambahkan kategori terlebih dahulu di menu Kategori Paket.");
                        return;
                    }
                    tampilkanDialog(paketToEdit, kategori);
                },
                err -> {
                    setBusy(false, "Gagal memuat kategori");
                    frame.showError("Gagal memuat daftar kategori:\n" + err);
                }).execute();
    }

    private boolean adaKategoriAktif(List<KategoriPaket> kategori, Paket paketToEdit) {
        if (paketToEdit != null) {
            return !kategori.isEmpty();
        }
        return kategori.stream().anyMatch(KategoriPaket::isAktif);
    }

    private void tampilkanDialog(Paket paketToEdit, List<KategoriPaket> kategori) {
        PaketDialog dialog = new PaketDialog(frame, kategori, paketToEdit);

        dialog.getSaveButton().addActionListener(e -> {
            if (!dialog.isInputValid()) {
                return;
            }
            Paket paket = dialog.getPaket();
            boolean baru = paketToEdit == null;

            dialog.setBusy(true);
            setBusy(true, baru ? "Menyimpan paket baru..." : "Memperbarui data paket...");

            Runnable onSuccess = () -> {
                dialog.dispose();
                setBusy(false, baru ? "Paket berhasil disimpan" : "Paket berhasil diperbarui");
                frame.showInfo("Paket \"" + paket.getNamaPaket() + "\" berhasil "
                        + (baru ? "disimpan." : "diperbarui."));
                loadAllPaket();
            };
            java.util.function.Consumer<String> onError = err -> {
                // dialog tetap terbuka supaya isian pengguna tidak hilang
                dialog.setBusy(false);
                setBusy(false, baru ? "Gagal menyimpan paket" : "Gagal memperbarui paket");
                dialog.showError(err);
            };

            if (baru) {
                new SavePaketWorker(paketApiClient, paket, onSuccess, onError).execute();
            } else {
                new UpdatePaketWorker(paketApiClient, paket, onSuccess, onError).execute();
            }
        });

        dialog.setVisible(true);
    }

    // ---- DELETE ----

    private void hapusTerpilih() {
        if (busy) {
            return;
        }
        Paket paket = frame.getSelectedPaket();
        if (paket == null) {
            frame.showInfo("Pilih data paket yang ingin dihapus terlebih dahulu.");
            return;
        }
        if (!frame.confirm("Hapus paket \"" + paket.getNamaPaket() + "\"?")) {
            return;
        }
        setBusy(true, "Menghapus data paket...");
        new DeletePaketWorker(paketApiClient, paket.getId(),
                () -> {
                    setBusy(false, "Paket berhasil dihapus");
                    frame.showInfo("Data paket \"" + paket.getNamaPaket() + "\" berhasil dihapus.");
                    loadAllPaket();
                },
                err -> {
                    setBusy(false, "Gagal menghapus paket");
                    frame.showError("Gagal menghapus paket:\n" + err);
                }).execute();
    }
}