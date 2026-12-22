package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.PelangganApiClient;
import model.Pelanggan;
import view.PelangganDialog;
import view.PelangganFrame;
import worker.pelanggan.DeletePelangganWorker;
import worker.pelanggan.LoadPelangganWorker;
import worker.pelanggan.SavePelangganWorker;
import worker.pelanggan.UpdatePelangganWorker;

public class PelangganController {
    private final PelangganFrame frame;
    private final PelangganApiClient pelangganApiClient = new PelangganApiClient();

    private List<Pelanggan> allPelanggan = new ArrayList<>();
    private List<Pelanggan> displayedPelanggan = new ArrayList<>();

    public PelangganController(PelangganFrame frame) {
        this.frame = frame;
        setupEventListeners();
        loadAllPelanggan();
        realtime.RealtimeClient.listen(frame, "pelanggan_updated", this::loadAllPelanggan);
    }

    private void setupEventListeners() {
        frame.getAddButton().addActionListener(e -> openPelangganDialog(null));
        frame.getRefreshButton().addActionListener(e -> loadAllPelanggan());
        frame.getDeleteButton().addActionListener(e -> deleteSelectedPelanggan());

        frame.getPelangganTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = frame.getPelangganTable().getSelectedRow();
                    if (selectedRow >= 0) {
                        openPelangganDialog(displayedPelanggan.get(selectedRow));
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
                displayedPelanggan = new ArrayList<>();
                for (Pelanggan p : allPelanggan) {
                    String nama = p.getNamaPelanggan() != null ? p.getNamaPelanggan().toLowerCase() : "";
                    String noHp = p.getNoHp() != null ? p.getNoHp().toLowerCase() : "";
                    String alamat = p.getAlamat() != null ? p.getAlamat().toLowerCase() : "";
                    if (nama.contains(keyword) || noHp.contains(keyword) || alamat.contains(keyword)) {
                        displayedPelanggan.add(p);
                    }
                }
                frame.getPelangganTableModel().setPelangganList(displayedPelanggan);
                updateTotalRecordsLabel();
            }
        });
    }

    private void openPelangganDialog(Pelanggan pelangganToEdit) {
        PelangganDialog dialog = pelangganToEdit == null
                ? new PelangganDialog(frame)
                : new PelangganDialog(frame, pelangganToEdit);

        dialog.getSaveButton().addActionListener(e -> {
            Pelanggan pelanggan = dialog.getPelanggan();
            SwingWorker<Void, Void> worker = pelangganToEdit == null
                    ? new SavePelangganWorker(frame, pelangganApiClient, pelanggan)
                    : new UpdatePelangganWorker(frame, pelangganApiClient, pelanggan);

            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    dialog.dispose();
                    loadAllPelanggan();
                }
            });
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedPelanggan() {
        int selectedRow = frame.getPelangganTable().getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih data pelanggan yang ingin dihapus terlebih dahulu.");
            return;
        }

        Pelanggan pelanggan = displayedPelanggan.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus pelanggan \"" + pelanggan.getNamaPelanggan() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            DeletePelangganWorker worker = new DeletePelangganWorker(frame, pelangganApiClient, pelanggan);
            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    loadAllPelanggan();
                }
            });
            worker.execute();
        }
    }

    private void loadAllPelanggan() {
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat data pelanggan...");
        LoadPelangganWorker worker = new LoadPelangganWorker(frame, pelangganApiClient);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    allPelanggan = worker.get();
                    displayedPelanggan = new ArrayList<>(allPelanggan);
                    frame.getPelangganTableModel().setPelangganList(displayedPelanggan);
                    updateTotalRecordsLabel();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Gagal memuat data pelanggan.");
                } finally {
                    frame.getProgressBar().setIndeterminate(false);
                    frame.getProgressBar().setString("Siap");
                }
            }
        });
        worker.execute();
    }

    private void updateTotalRecordsLabel() {
        frame.getTotalRecordsLabel().setText(displayedPelanggan.size() + " Pelanggan");
    }
}