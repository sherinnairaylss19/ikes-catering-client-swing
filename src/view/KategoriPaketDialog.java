package view;

import java.awt.Dimension;
import java.awt.event.KeyEvent;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import model.KategoriPaket;
import net.miginfocom.swing.MigLayout;
import ui.ComponentStyler;

public class KategoriPaketDialog extends JDialog {

    private final JTextField kodeField = new JTextField(25);
    private final JTextField namaField = new JTextField(25);
    private final JTextArea deskripsiArea = new JTextArea(3, 25);
    private final JCheckBox aktifCheckBox = new JCheckBox("Kategori aktif", true);

    private final JButton saveButton = new JButton("Simpan");
    private final JButton cancelButton = new JButton("Batal");

    /** Kategori asli (mode ubah) atau objek kosong (mode tambah); tidak pernah dimutasi. */
    private final KategoriPaket kategori;

    public KategoriPaketDialog(JFrame owner) {
        super(owner, "Tambah Kategori Paket", true);
        this.kategori = new KategoriPaket();
        this.kategori.setAktif(true);
        setupComponents();
    }

    public KategoriPaketDialog(JFrame owner, KategoriPaket kategoriToEdit) {
        super(owner, "Edit Kategori Paket", true);
        this.kategori = kategoriToEdit;
        setupComponents();

        kodeField.setText(kategoriToEdit.getKodeKategori());
        namaField.setText(kategoriToEdit.getNamaKategori());
        deskripsiArea.setText(kategoriToEdit.getDeskripsi());
        aktifCheckBox.setSelected(kategoriToEdit.isAktif());
    }

    private void setupComponents() {
        setLayout(new MigLayout("fill, insets 22", "[right]16[grow,fill,260:380:]",
                "[]10[]10[grow,fill]10[]16[]"));

        add(new JLabel("Kode Kategori"));
        add(kodeField, "growx, wrap");

        add(new JLabel("Nama Kategori"));
        add(namaField, "growx, wrap");

        add(new JLabel("Deskripsi"), "top");
        deskripsiArea.setLineWrap(true);
        deskripsiArea.setWrapStyleWord(true);
        add(new JScrollPane(deskripsiArea), "grow, h 70:90:, wrap");

        add(new JLabel("Status"));
        add(aktifCheckBox, "growx, wrap");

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
        setMinimumSize(new Dimension(Math.max(460, getWidth()), getHeight()));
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
        if (kodeField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode kategori wajib diisi.", "Data belum lengkap",
                    JOptionPane.WARNING_MESSAGE);
            kodeField.requestFocusInWindow();
            return false;
        }
        if (namaField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori wajib diisi.", "Data belum lengkap",
                    JOptionPane.WARNING_MESSAGE);
            namaField.requestFocusInWindow();
            return false;
        }
        return true;
    }

    /** Membangun objek kategori dari isian form (objek baru, data asli tidak diubah). */
    public KategoriPaket getKategoriPaket() {
        KategoriPaket hasil = new KategoriPaket();
        hasil.setId(kategori.getId());
        hasil.setKodeKategori(kodeField.getText().trim());
        hasil.setNamaKategori(namaField.getText().trim());
        hasil.setDeskripsi(deskripsiArea.getText().trim());
        hasil.setAktif(aktifCheckBox.isSelected());
        return hasil;
    }
}
