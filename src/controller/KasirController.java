package controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PesananApiClient;
import model.MetodePembayaran;
import model.Paket;
import model.Pelanggan;
import model.Pesanan;
import model.PesananDetail;
import model.Promo;
import view.KasirFrame;
import worker.pesanan.LoadKasirDataWorker;
import worker.pesanan.SavePesananWorker;

public class KasirController {
    private final KasirFrame frame;
    private final PesananApiClient pesananApiClient = new PesananApiClient();

    private List<Promo> promoList = new ArrayList<>();
    private Promo promoTerpilih;
    private BigDecimal diskon = BigDecimal.ZERO;
    private BigDecimal totalBayar = BigDecimal.ZERO;

    public KasirController(KasirFrame frame) {
        this.frame = frame;
        setupEventListeners();
        frame.getTanggalAcaraField().setText(LocalDate.now().plusDays(7).toString());
        loadData();
    }

    private void setupEventListeners() {
        frame.getTambahItemButton().addActionListener(e -> tambahItem());
        frame.getHapusItemButton().addActionListener(e -> hapusItem());
        frame.getResetButton().addActionListener(e -> reset());
        frame.getSimpanButton().addActionListener(e -> simpan());
        frame.getJumlahBayarField().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                hitungKembalian();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                hitungKembalian();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                hitungKembalian();
            }
        });
    }

    private void loadData() {
        LoadKasirDataWorker worker = new LoadKasirDataWorker(frame);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    LoadKasirDataWorker.KasirData d = worker.get();
                    frame.setPelangganList(d.pelanggan);
                    frame.setPaketList(d.paket);
                    frame.setMetodeList(d.metode);
                    promoList = d.promo != null ? d.promo : new ArrayList<>();
                } catch (Exception ex) {
                    // pesan error sudah ditampilkan oleh worker
                }
            }
        });
        worker.execute();
    }

    private void tambahItem() {
        Paket paket = (Paket) frame.getPaketCombo().getSelectedItem();
        if (paket == null) {
            JOptionPane.showMessageDialog(frame, "Pilih paket terlebih dahulu.");
            return;
        }
        int porsi;
        try {
            porsi = Integer.parseInt(frame.getPorsiField().getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Jumlah porsi harus berupa angka bulat.");
            return;
        }
        if (porsi < 1) {
            JOptionPane.showMessageDialog(frame, "Jumlah porsi minimal 1.");
            return;
        }

        PesananDetail d = new PesananDetail();
        d.setIdPaket(paket.getId());
        d.setNamaPaket(paket.getNamaPaket());
        d.setJumlahPorsi(porsi);
        d.setHargaSatuan(paket.getHarga());
        d.setSubtotalItem(paket.getHarga().multiply(BigDecimal.valueOf(porsi)));
        frame.getDetailTableModel().addItem(d);
        hitungTotal();
    }

    private void hapusItem() {
        int row = frame.getDetailTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih baris yang ingin dihapus.");
            return;
        }
        frame.getDetailTableModel().removeItem(row);
        hitungTotal();
    }

    private void hitungTotal() {
        int totalPorsi = frame.getDetailTableModel().getTotalPorsi();
        BigDecimal subtotal = frame.getDetailTableModel().getSubtotal();

        promoTerpilih = null;
        for (Promo p : promoList) {
            if (p.isAktif() && berlakuHariIni(p) && totalPorsi >= p.getMinPorsi()
                    && (promoTerpilih == null || p.getMinPorsi() > promoTerpilih.getMinPorsi())) {
                promoTerpilih = p;
            }
        }

        diskon = BigDecimal.ZERO;
        if (promoTerpilih != null && promoTerpilih.getNilaiDiskon() != null) {
            if ("PERSEN".equals(promoTerpilih.getTipeDiskon())) {
                diskon = subtotal.multiply(promoTerpilih.getNilaiDiskon())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            } else if ("NOMINAL".equals(promoTerpilih.getTipeDiskon())) {
                diskon = promoTerpilih.getNilaiDiskon().min(subtotal);
            }
        }
        totalBayar = subtotal.subtract(diskon);

        frame.getTotalPorsiLabel().setText("Total porsi: " + totalPorsi);
        frame.getSubtotalLabel().setText("Subtotal: Rp " + subtotal.toPlainString());
        if (promoTerpilih != null) {
            String bonus = promoTerpilih.getBonusKeterangan();
            frame.getPromoLabel().setText("Promo: " + promoTerpilih.getNamaPromo()
                    + (bonus != null && !bonus.isBlank() ? " (" + bonus + ")" : ""));
        } else {
            frame.getPromoLabel().setText("Promo: -");
        }
        frame.getDiskonLabel().setText("Diskon: Rp " + diskon.toPlainString());
        frame.getTotalBayarLabel().setText("Total bayar: Rp " + totalBayar.toPlainString());
        hitungKembalian();
    }

    /** Aturan tanggal harus sama dengan server: promo dilihat dari tanggal pesan. */
    private boolean berlakuHariIni(Promo p) {
        String hariIni = LocalDate.now().toString();
        String mulai = p.getTanggalMulai();
        String selesai = p.getTanggalSelesai();
        return (mulai == null || mulai.isEmpty() || mulai.compareTo(hariIni) <= 0)
                && (selesai == null || selesai.isEmpty() || selesai.compareTo(hariIni) >= 0);
    }

    private BigDecimal parseJumlahBayar() {
        try {
            return new BigDecimal(frame.getJumlahBayarField().getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void hitungKembalian() {
        BigDecimal bayar = parseJumlahBayar();
        if (bayar == null) {
            frame.getKembalianLabel().setText("Kembalian: -");
            return;
        }
        BigDecimal kembali = bayar.subtract(totalBayar);
        frame.getKembalianLabel().setText("Kembalian: Rp " + kembali.max(BigDecimal.ZERO).toPlainString());
    }

    private void simpan() {
        if (frame.getDetailTableModel().getItems().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Tambahkan minimal satu paket.");
            return;
        }
        Pelanggan pelanggan = (Pelanggan) frame.getPelangganCombo().getSelectedItem();
        MetodePembayaran metode = (MetodePembayaran) frame.getMetodeCombo().getSelectedItem();
        if (pelanggan == null || metode == null) {
            JOptionPane.showMessageDialog(frame, "Pilih pelanggan dan metode pembayaran.");
            return;
        }
        String tanggalAcara = frame.getTanggalAcaraField().getText().trim();
        try {
            LocalDate.parse(tanggalAcara);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(frame, "Tanggal acara harus berformat YYYY-MM-DD.");
            return;
        }
        BigDecimal bayar = parseJumlahBayar();
        if (bayar == null) {
            JOptionPane.showMessageDialog(frame, "Jumlah bayar harus berupa angka.");
            return;
        }
        if (bayar.compareTo(totalBayar) < 0) {
            JOptionPane.showMessageDialog(frame, "Jumlah bayar kurang dari total bayar.");
            return;
        }

        Pesanan p = new Pesanan();
        p.setIdPelanggan(pelanggan.getId());
        p.setIdMetode(metode.getId());
        p.setIdPromo(promoTerpilih != null ? promoTerpilih.getId() : null);
        p.setTanggalAcara(tanggalAcara);
        p.setTotalPorsi(frame.getDetailTableModel().getTotalPorsi());
        p.setSubtotal(frame.getDetailTableModel().getSubtotal());
        p.setDiskon(diskon);
        p.setTotalBayar(totalBayar);
        p.setJumlahBayar(bayar);
        p.setKembalian(bayar.subtract(totalBayar));
        p.setStatusPesanan("MENUNGGU");
        p.setDetail(new ArrayList<>(frame.getDetailTableModel().getItems()));
        p.setNamaPelanggan(pelanggan.getNamaPelanggan());
        p.setNamaMetode(metode.getNamaMetode());

        SavePesananWorker worker = new SavePesananWorker(frame, pesananApiClient, p);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    worker.get();
                    reset();
                } catch (Exception ex) {
                    // pesan error sudah ditampilkan oleh worker
                }
            }
        });
        worker.execute();
    }

    private void reset() {
        frame.getDetailTableModel().clear();
        frame.getPorsiField().setText("1");
        frame.getJumlahBayarField().setText("0");
        hitungTotal();
    }
}