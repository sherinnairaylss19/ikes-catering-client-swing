package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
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

public class KategoriPaketController {
    private final KategoriPaketFrame frame;
    private final KategoriPaketApiClient apiClient = new KategoriPaketApiClient();

    private List<KategoriPaket> allKategori = new ArrayList<>();
    private List<KategoriPaket> displayedKategori = new ArrayList<>();

    public KategoriPaketController(KategoriPaketFrame frame) {
        this.frame = frame;
        setupEventListeners();
        loadAllKategori();
    }

    private void setupEventListeners() {
        frame.getAddButton().addActionListener(e -> openKategoriDialog(null));
        frame.getRefreshButton().addActionListener(e -> loadAllKategori());
        frame.getDeleteButton().addActionListener(e -> deleteSelectedKategori());

        frame.getKategoriTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = frame.getKategoriTable().getSelectedRow();
                    if (selectedRow >= 0) {
                        openKategoriDialog(displayedKategori.get(selectedRow));
                    }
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

            private void applySearchFilter() {
                String keyword = frame.getSearchField().getText().toLowerCase().trim();
                displayedKategori = new ArrayList<>();
                for (KategoriPaket k : allKategori) {
                    String kode = k.getKodeKategori() != null ? k.getKodeKategori().toLowerCase() : "";
                    String nama = k.getNamaKategori() != null ? k.getNamaKategori().toLowerCase() : "";
                    String desk = k.getDeskripsi() != null ? k.getDeskripsi().toLowerCase() : "";
                    if (kode.contains(keyword) || nama.contains(keyword) || desk.contains(keyword)) {
                        displayedKategori.add(k);
                    }
                }
                frame.getKategoriTableModel().setKategoriList(displayedKategori);
                updateTotalRecordsLabel();
            }
        });
    }

    private void openKategoriDialog(KategoriPaket kategoriToEdit) {
        KategoriPaketDialog dialog = kategoriToEdit == null
                ? new KategoriPaketDialog(frame)
                : new KategoriPaketDialog(frame, kategoriToEdit);

        dialog.getSaveButton().addActionListener(e -> {
            KategoriPaket kategori = dialog.getKategoriPaket();
            SwingWorker<Void, Void> worker = kategoriToEdit == null
                    ? new SaveKategoriPaketWorker(frame, apiClient, kategori)
                    : new UpdateKategoriPaketWorker(frame, apiClient, kategori);

            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    dialog.dispose();
                    loadAllKategori();
                }
            });
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedKategori() {
        int selectedRow = frame.getKategoriTable().getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih kategori paket yang ingin dihapus.");
            return;
        }

        KategoriPaket kategori = displayedKategori.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus kategori \"" + kategori.getNamaKategori() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            DeleteKategoriPaketWorker worker = new DeleteKategoriPaketWorker(frame, apiClient, kategori);
            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    loadAllKategori();
                }
            });
            worker.execute();
        }
    }

    private void loadAllKategori() {
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat kategori paket...");
        LoadKategoriPaketWorker worker = new LoadKategoriPaketWorker(frame, apiClient);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    allKategori = worker.get();
                    displayedKategori = new ArrayList<>(allKategori);
                    frame.getKategoriTableModel().setKategoriList(displayedKategori);
                    updateTotalRecordsLabel();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Gagal memuat kategori paket.");
                } finally {
                    frame.getProgressBar().setIndeterminate(false);
                    frame.getProgressBar().setString("Siap");
                }
            }
        });
        worker.execute();
    }

    private void updateTotalRecordsLabel() {
        frame.getTotalRecordsLabel().setText(displayedKategori.size() + " Kategori");
    }
}