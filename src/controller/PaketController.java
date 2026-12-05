package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.PaketApiClient;
import model.Paket;
import view.PaketDialog;
import view.PaketFrame;
import worker.paket.DeletePaketWorker;
import worker.paket.LoadPaketWorker;
import worker.paket.SavePaketWorker;
import worker.paket.UpdatePaketWorker;

public class PaketController {
    private final PaketFrame frame;
    private final PaketApiClient paketApiClient = new PaketApiClient();

    private List<Paket> allPaket = new ArrayList<>();
    private List<Paket> displayedPaket = new ArrayList<>();

    public PaketController(PaketFrame frame) {
        this.frame = frame;
        setupEventListeners();
        loadAllPaket();
    }

    private void setupEventListeners() {
        frame.getAddButton().addActionListener(e -> openPaketDialog(null));
        frame.getRefreshButton().addActionListener(e -> loadAllPaket());
        frame.getDeleteButton().addActionListener(e -> deleteSelectedPaket());

        frame.getPaketTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = frame.getPaketTable().getSelectedRow();
                    if (selectedRow >= 0) {
                        openPaketDialog(displayedPaket.get(selectedRow));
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
                displayedPaket = new ArrayList<>();
                for (Paket paket : allPaket) {
                    String kode = paket.getKodePaket() != null ? paket.getKodePaket().toLowerCase() : "";
                    String nama = paket.getNamaPaket() != null ? paket.getNamaPaket().toLowerCase() : "";
                    String kategori = paket.getNamaKategori() != null ? paket.getNamaKategori().toLowerCase() : "";

                    if (kode.contains(keyword) || nama.contains(keyword) || kategori.contains(keyword)) {
                        displayedPaket.add(paket);
                    }
                }
                frame.getPaketTableModel().setPaketList(displayedPaket);
                updateTotalRecordsLabel();
            }
        });
    }

    private void openPaketDialog(Paket paketToEdit) {
        PaketDialog dialog;
        if (paketToEdit == null) {
            dialog = new PaketDialog(frame);
        } else {
            dialog = new PaketDialog(frame, paketToEdit);
        }

        dialog.getSaveButton().addActionListener(e -> {
            Paket paket = dialog.getPaket();
            SwingWorker<Void, Void> worker;
            if (paketToEdit == null) {
                worker = new SavePaketWorker(frame, paketApiClient, paket);
            } else {
                worker = new UpdatePaketWorker(frame, paketApiClient, paket);
            }
            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    dialog.dispose();
                    loadAllPaket();
                }
            });
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedPaket() {
        int selectedRow = frame.getPaketTable().getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih data paket yang ingin dihapus terlebih dahulu.");
            return;
        }

        Paket paket = displayedPaket.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus paket \"" + paket.getNamaPaket() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            DeletePaketWorker worker = new DeletePaketWorker(frame, paketApiClient, paket);
            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    loadAllPaket();
                }
            });
            worker.execute();
        }
    }

    private void loadAllPaket() {
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat data paket...");
        LoadPaketWorker worker = new LoadPaketWorker(frame, paketApiClient);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    allPaket = worker.get();
                    displayedPaket = new ArrayList<>(allPaket);
                    frame.getPaketTableModel().setPaketList(displayedPaket);
                    updateTotalRecordsLabel();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Gagal memuat data paket.");
                } finally {
                    frame.getProgressBar().setIndeterminate(false);
                    frame.getProgressBar().setString("Siap");
                }
            }
        });
        worker.execute();
    }

    private void updateTotalRecordsLabel() {
        frame.getTotalRecordsLabel().setText(displayedPaket.size() + " Paket");
    }
}