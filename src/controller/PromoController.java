package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.PromoApiClient;
import model.Promo;
import view.PromoDialog;
import view.PromoFrame;
import worker.promo.DeletePromoWorker;
import worker.promo.LoadPromoWorker;
import worker.promo.SavePromoWorker;
import worker.promo.UpdatePromoWorker;

public class PromoController {
    private final PromoFrame frame;
    private final PromoApiClient promoApiClient = new PromoApiClient();

    private List<Promo> allPromo = new ArrayList<>();
    private List<Promo> displayedPromo = new ArrayList<>();

    public PromoController(PromoFrame frame) {
        this.frame = frame;
        setupEventListeners();
        loadAllPromo();
        realtime.RealtimeClient.listen(frame, "promo_updated", this::loadAllPromo);
    }

    private void setupEventListeners() {
        frame.getAddButton().addActionListener(e -> openPromoDialog(null));
        frame.getRefreshButton().addActionListener(e -> loadAllPromo());
        frame.getDeleteButton().addActionListener(e -> deleteSelectedPromo());

        frame.getPromoTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = frame.getPromoTable().getSelectedRow();
                    if (selectedRow >= 0) {
                        openPromoDialog(displayedPromo.get(selectedRow));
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
                displayedPromo = new ArrayList<>();
                for (Promo p : allPromo) {
                    String nama = p.getNamaPromo() != null ? p.getNamaPromo().toLowerCase() : "";
                    String tipe = p.getTipeDiskon() != null ? p.getTipeDiskon().toLowerCase() : "";
                    String bonus = p.getBonusKeterangan() != null ? p.getBonusKeterangan().toLowerCase() : "";
                    if (nama.contains(keyword) || tipe.contains(keyword) || bonus.contains(keyword)) {
                        displayedPromo.add(p);
                    }
                }
                frame.getPromoTableModel().setPromoList(displayedPromo);
                updateTotalRecordsLabel();
            }
        });
    }

    private void openPromoDialog(Promo promoToEdit) {
        PromoDialog dialog = promoToEdit == null
                ? new PromoDialog(frame)
                : new PromoDialog(frame, promoToEdit);

        dialog.getSaveButton().addActionListener(e -> {
            if (!dialog.validateInput()) {
                return;
            }
            Promo promo = dialog.getPromo();
            SwingWorker<Void, Void> worker = promoToEdit == null
                    ? new SavePromoWorker(frame, promoApiClient, promo)
                    : new UpdatePromoWorker(frame, promoApiClient, promo);

            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    dialog.dispose();
                    loadAllPromo();
                }
            });
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedPromo() {
        int selectedRow = frame.getPromoTable().getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih data promo yang ingin dihapus terlebih dahulu.");
            return;
        }

        Promo promo = displayedPromo.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus promo \"" + promo.getNamaPromo() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            DeletePromoWorker worker = new DeletePromoWorker(frame, promoApiClient, promo);
            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    loadAllPromo();
                }
            });
            worker.execute();
        }
    }

    private void loadAllPromo() {
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat data promo...");
        LoadPromoWorker worker = new LoadPromoWorker(frame, promoApiClient);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    allPromo = worker.get();
                    displayedPromo = new ArrayList<>(allPromo);
                    frame.getPromoTableModel().setPromoList(displayedPromo);
                    updateTotalRecordsLabel();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Gagal memuat data promo.");
                } finally {
                    frame.getProgressBar().setIndeterminate(false);
                    frame.getProgressBar().setString("Siap");
                }
            }
        });
        worker.execute();
    }

    private void updateTotalRecordsLabel() {
        frame.getTotalRecordsLabel().setText(displayedPromo.size() + " Promo");
    }
}