package view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import model.KategoriPaket;
import model.Paket;
import net.miginfocom.swing.MigLayout;
import ui.ComponentStyler;
import ui.ThemeManager;

/**
 * Form tambah/ubah paket catering.
 *
 * <p>Pilihan kategori tidak lagi ditulis manual di kode: daftar {@link KategoriPaket} diberikan
 * oleh controller (hasil request ke API kategori), sehingga {@code kategori_id} yang dikirim
 * {@code PaketApiClient} selalu merujuk kategori yang benar-benar ada di server.
 */
public class PaketDialog extends JDialog {

    private final JTextField kodePaketField = new JTextField(25);
    private final JTextField namaPaketField = new JTextField(25);
    private final JComboBox<KategoriPaket> kategoriComboBox = new JComboBox<>();
    private final JTextField hargaField = new JTextField(25);
    private final JTextField satuanField = new JTextField(25);
    private final JTextArea deskripsiArea = new JTextArea(3, 25);
    private final JCheckBox tersediaCheckBox = new JCheckBox("Tersedia untuk dipesan", true);

    private final JButton saveButton = new JButton("Simpan");
    private final JButton cancelButton = new JButton("Batal");

    /** Paket asli (mode ubah) atau objek kosong (mode tambah); tidak pernah dimutasi. */
    private final Paket paket;
    private final boolean editMode;

    public PaketDialog(JFrame owner, List<KategoriPaket> kategoriList) {
        this(owner, kategoriList, null);
    }

    public PaketDialog(JFrame owner, List<KategoriPaket> kategoriList, Paket paketToEdit) {
        super(owner, paketToEdit == null ? "Tambah Paket Catering" : "Edit Paket Catering", true);
        this.editMode = paketToEdit != null;
        this.paket = editMode ? paketToEdit : new Paket();
        isiPilihanKategori(kategoriList);
        setupComponents();

        if (editMode) {
            kodePaketField.setText(paketToEdit.getKodePaket());
            namaPaketField.setText(paketToEdit.getNamaPaket());
            hargaField.setText(paketToEdit.getHarga() != null ? paketToEdit.getHarga().toPlainString() : "");
            satuanField.setText(paketToEdit.getSatuan());
            deskripsiArea.setText(paketToEdit.getDeskripsi());
            tersediaCheckBox.setSelected(paketToEdit.isTersedia());
        }
    }

    /**
     * Mengisi combo dari data server. Kategori nonaktif hanya ditampilkan bila sedang dipakai
     * paket yang diedit, supaya paket lama tidak kehilangan kategorinya.
     */
    private void isiPilihanKategori(List<KategoriPaket> kategoriList) {
        DefaultComboBoxModel<KategoriPaket> model = new DefaultComboBoxModel<>();
        KategoriPaket terpilih = null;
        if (kategoriList != null) {
            for (KategoriPaket k : kategoriList) {
                boolean dipakaiPaketIni = editMode && sama(k, paket);
                if (k.isAktif() || dipakaiPaketIni) {
                    model.addElement(k);
                    if (dipakaiPaketIni) {
                        terpilih = k;
                    }
                }
            }
        }
        kategoriComboBox.setModel(model);
        kategoriComboBox.setSelectedItem(terpilih); // null = belum memilih (pengguna wajib memilih)
        kategoriComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof KategoriPaket k) {
                    setText(k.getNamaKategori() + (k.isAktif() ? "" : " (nonaktif)"));
                } else {
                    setText("Pilih kategori...");
                    if (!isSelected) {
                        setForeground(ThemeManager.MUTED);
                    }
                }
                return c;
            }
        });
    }

    /** Mencocokkan kategori dengan paket: utama lewat id, cadangan lewat nama. */
    private static boolean sama(KategoriPaket k, Paket p) {
        if (p.getKategoriId() > 0) {
            return k.getId() == p.getKategoriId();
        }
        return p.getNamaKategori() != null && p.getNamaKategori().equalsIgnoreCase(k.getNamaKategori());
    }

    private void setupComponents() {
        setLayout(new MigLayout("fill, insets 22", "[right]16[grow,fill,260:380:]",
                "[]10[]10[]10[]10[]10[grow,fill]10[]16[]"));

        add(new JLabel("Kode Paket"));
        add(kodePaketField, "growx, wrap");

        add(new JLabel("Nama Paket"));
        add(namaPaketField, "growx, wrap");

        add(new JLabel("Kategori"));
        add(kategoriComboBox, "growx, wrap");

        add(new JLabel("Harga (Rp)"));
        add(hargaField, "growx, wrap");

        add(new JLabel("Satuan"));
        add(satuanField, "growx, wrap");

        add(new JLabel("Deskripsi"), "top");
        deskripsiArea.setLineWrap(true);
        deskripsiArea.setWrapStyleWord(true);
        add(new JScrollPane(deskripsiArea), "grow, h 70:90:, wrap");

        add(new JLabel("Status"));
        add(tersediaCheckBox, "growx, wrap");

        ComponentStyler.stylePrimaryButton(saveButton);
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new MigLayout("insets 0", "[]10[]"));
        buttonPanel.setOpaque(false);
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        add(buttonPanel, "span, right");

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        pack();
        setMinimumSize(new Dimension(Math.max(480, getWidth()), getHeight()));
        setLocationRelativeTo(getOwner());
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    /** Mengunci/membuka tombol saat request berjalan agar tidak terkirim dua kali. */
    public void setBusy(boolean busy) {
        saveButton.setEnabled(!busy);
        cancelButton.setEnabled(!busy);
        saveButton.setText(busy ? "Menyimpan..." : "Simpan");
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    /** Memvalidasi isian; menampilkan peringatan dan memfokuskan field bermasalah bila tidak valid. */
    public boolean isInputValid() {
        if (kodePaketField.getText().trim().isEmpty()) {
            return invalid("Kode paket wajib diisi.", kodePaketField);
        }
        if (namaPaketField.getText().trim().isEmpty()) {
            return invalid("Nama paket wajib diisi.", namaPaketField);
        }
        if (kategoriComboBox.getSelectedItem() == null) {
            return invalid("Pilih kategori paket terlebih dahulu.", kategoriComboBox);
        }
        try {
            BigDecimal harga = parseHarga(hargaField.getText());
            if (harga.signum() <= 0) {
                return invalid("Harga harus lebih dari 0.", hargaField);
            }
        } catch (NumberFormatException ex) {
            return invalid("Harga tidak valid. Masukkan angka, misalnya 25000 atau 25.000.", hargaField);
        }
        return true;
    }

    private boolean invalid(String message, JComponent focusTarget) {
        JOptionPane.showMessageDialog(this, message, "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
        focusTarget.requestFocusInWindow();
        return false;
    }

    /**
     * Membangun objek Paket dari isian form (objek baru, paket asli tidak diubah).
     * Panggil {@link #isInputValid()} lebih dulu.
     */
    public Paket getPaket() {
        Paket hasil = new Paket();
        hasil.setId(paket.getId());
        hasil.setKodePaket(kodePaketField.getText().trim());
        hasil.setNamaPaket(namaPaketField.getText().trim());

        KategoriPaket kategori = (KategoriPaket) kategoriComboBox.getSelectedItem();
        if (kategori != null) {
            hasil.setKategoriId(kategori.getId());
            hasil.setNamaKategori(kategori.getNamaKategori());
        }

        hasil.setHarga(parseHarga(hargaField.getText()));
        hasil.setSatuan(satuanField.getText().trim());
        hasil.setDeskripsi(deskripsiArea.getText().trim());
        hasil.setTersedia(tersediaCheckBox.isSelected());
        return hasil;
    }

    /**
     * Mengurai harga yang diketik pengguna. Mendukung "25000", "25.000", "25,000",
     * "Rp 25.000", dan "1.500.000,50". Titik berpola ribuan (1-3 digit diikuti kelompok
     * 3 digit) dianggap pemisah ribuan, sesuai kebiasaan penulisan rupiah.
     *
     * @throws NumberFormatException bila kosong, bukan angka, atau negatif
     */
    public static BigDecimal parseHarga(String raw) {
        String s = raw == null ? "" : raw.trim().replaceAll("(?i)^rp\\.?", "").replace(" ", "");
        if (s.isEmpty()) {
            throw new NumberFormatException("Harga kosong");
        }
        int lastDot = s.lastIndexOf('.');
        int lastComma = s.lastIndexOf(',');
        if (lastDot >= 0 && lastComma >= 0) {
            char desimal = lastDot > lastComma ? '.' : ',';
            char ribuan = desimal == '.' ? ',' : '.';
            s = s.replace(String.valueOf(ribuan), "").replace(desimal, '.');
        } else if (lastComma >= 0) {
            boolean desimalTunggal = s.indexOf(',') == lastComma && s.length() - lastComma - 1 <= 2;
            s = desimalTunggal ? s.replace(',', '.') : s.replace(",", "");
        } else if (lastDot >= 0 && s.matches("\\d{1,3}(\\.\\d{3})+")) {
            s = s.replace(".", "");
        }
        if (!s.matches("\\d+(\\.\\d+)?")) {
            throw new NumberFormatException("Format harga tidak valid: " + raw);
        }
        return new BigDecimal(s);
    }
}