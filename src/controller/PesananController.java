package controller;

import java.util.ArrayList;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PesananApiClient;
import api.PesananApiClient.PesananPage;
import model.Pesanan;
import view.PesananFrame;
import view.StrukDialog;
import worker.pesanan.LoadPesananWorker;
import worker.pesanan.UpdateStatusPesananWorker;

public class PesananController {
    private static final int PAGE_SIZE = 50;

    private final PesananFrame frame;
    private final PesananApiClient pesananApiClient = new PesananApiClient();

    private int currentPage = 1;
    private long totalRecords = 0;

    public PesananController(PesananFrame frame) {
        this.frame = frame;
        setupEventListeners();
        loadPage(1);
        realtime.RealtimeClient.listen(frame, "pesanan_updated", () -> loadPage(currentPage));
    }

    private void setupEventListeners() {
        frame.getCariButton().addActionListener(e -> loadPage(1));
        frame.getSearchField().addActionListener(e -> loadPage(1));
        frame.getStatusFilterCombo().addActionListener(e -> loadPage(1));
        frame.getRefreshButton().addActionListener(e -> loadPage(currentPage));
        frame.getPrevButton().addActionListener(e -> {
            if (currentPage > 1) {
                loadPage(currentPage - 1);
            }
        });
        frame.getNextButton().addActionListener(e -> {
            if ((long) currentPage * PAGE_SIZE < totalRecords) {
                loadPage(currentPage + 1);
            }
        });
        frame.getUbahStatusButton().addActionListener(e -> ubahStatusTerpilih());
        frame.getLihatStrukButton().addActionListener(e -> lihatStruk());
    }

    private void lihatStruk() {
        int selectedRow = frame.getPesananTable().getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih pesanan terlebih dahulu.");
            return;
        }
        Pesanan dipilih = frame.getPesananTableModel().getPesananAt(selectedRow);
        new SwingWorker<Pesanan, Void>() {
            @Override
            protected Pesanan doInBackground() throws Exception {
                return pesananApiClient.findById(dipilih.getId());
            }

            @Override
            protected void done() {
                try {
                    new StrukDialog(frame, get()).setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Gagal memuat struk:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void ubahStatusTerpilih() {
        int selectedRow = frame.getPesananTable().getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih pesanan yang ingin diubah statusnya.");
            return;
        }
        Pesanan pesanan = frame.getPesananTableModel().getPesananAt(selectedRow);
        String statusBaru = (String) frame.getStatusBaruCombo().getSelectedItem();

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Ubah status " + pesanan.getKodePesanan() + " dari " + pesanan.getStatusPesanan()
                        + " menjadi " + statusBaru + "?",
                "Konfirmasi Ubah Status", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        UpdateStatusPesananWorker worker = new UpdateStatusPesananWorker(frame, pesananApiClient, pesanan,
                statusBaru);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                loadPage(currentPage);
            }
        });
        worker.execute();
    }

    public void loadPage(int page) {
        String keyword = frame.getSearchField().getText().trim();
        String status = (String) frame.getStatusFilterCombo().getSelectedItem();
        if ("SEMUA".equals(status)) {
            status = "";
        }

        LoadPesananWorker worker = new LoadPesananWorker(frame, pesananApiClient, page, PAGE_SIZE, keyword,
                status);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    PesananPage result = worker.get();
                    currentPage = page;
                    totalRecords = result.total;
                    frame.getPesananTableModel().setPesananList(
                            result.items != null ? result.items : new ArrayList<>());
                    long totalPages = Math.max(1, (totalRecords + PAGE_SIZE - 1) / PAGE_SIZE);
                    frame.getPageLabel().setText("Halaman " + currentPage + " / " + totalPages);
                    frame.getTotalRecordsLabel().setText(totalRecords + " Pesanan");
                } catch (Exception ex) {
                    // pesan error sudah ditampilkan oleh LoadPesananWorker.done()
                } finally {
                    frame.getProgressBar().setIndeterminate(false);
                }
            }
        });
        worker.execute();
    }
}