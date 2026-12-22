package controller;

import java.awt.Component;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.*;

import api.PesananApiClient;
import model.Pesanan;
import view.StrukDialog;

/** Dipakai bersama oleh layar Pembayaran, Struk, dan Status. */
final class PesananComboLoader {

    private PesananComboLoader() {
    }

    /** Ambil 50 pesanan terbaru di background thread. */
    static void load(Component parent, PesananApiClient api, String status, Consumer<PesananApiClient.PesananPage> sukses) {
        new SwingWorker<PesananApiClient.PesananPage, Void>() {
            @Override
            protected PesananApiClient.PesananPage doInBackground() throws Exception {
                return api.findPage(1, 50, "", status);
            }

            @Override
            protected void done() {
                try {
                    sukses.accept(get());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(parent, "Gagal memuat pesanan:\n" + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    static void isi(JComboBox<Pesanan> combo, List<Pesanan> items) {
        Pesanan lama = (Pesanan) combo.getSelectedItem();
        combo.removeAllItems();
        items.forEach(combo::addItem);
        if (lama != null) {
            items.stream().filter(p -> p.getId() == lama.getId()).findFirst().ifPresent(combo::setSelectedItem);
        }
    }

    static void struk(JFrame owner, PesananApiClient api, Pesanan dipilih) {
        if (dipilih == null) {
            JOptionPane.showMessageDialog(owner, "Pilih pesanan terlebih dahulu.");
            return;
        }
        new SwingWorker<Pesanan, Void>() {
            @Override
            protected Pesanan doInBackground() throws Exception {
                return api.findById(dipilih.getId());
            }

            @Override
            protected void done() {
                try {
                    new StrukDialog(owner, get()).setVisible(true);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(owner, "Gagal memuat struk:\n" + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
