package view;

import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;

import model.Paket;
import net.miginfocom.swing.MigLayout;

public class PaketDialog extends JDialog {

    private final JTextField kodePaketField = new JTextField(25);
    private final JTextField namaPaketField = new JTextField(25);
    private final JComboBox<String> kategoriComboBox = new JComboBox<>(
            new String[] { "Nasi Box", "Prasmanan", "Snack Box", "Tumpeng", "Coffee Break" });
    private final JTextField hargaField = new JTextField(25);
    private final JTextField satuanField = new JTextField(25);
    private final JTextArea deskripsiArea = new JTextArea(3, 25);
    private final JCheckBox tersediaCheckBox = new JCheckBox("Tersedia untuk dipesan", true);

    private final JButton saveButton = new JButton("Simpan");
    private final JButton cancelButton = new JButton("Batal");

    private final Paket paket;

    public PaketDialog(JFrame owner) {
        super(owner, "Tambah Paket Catering", true);
        this.paket = new Paket();
        this.paket.setTersedia(true);
        setupComponents();
    }

    public PaketDialog(JFrame owner, Paket paketToEdit) {
        super(owner, "Edit Paket Catering", true);
        this.paket = paketToEdit;
        setupComponents();

        kodePaketField.setText(paketToEdit.getKodePaket());
        namaPaketField.setText(paketToEdit.getNamaPaket());
        if (paketToEdit.getNamaKategori() != null) {
            kategoriComboBox.setSelectedItem(paketToEdit.getNamaKategori());
        }
        hargaField.setText(paketToEdit.getHarga() != null ? paketToEdit.getHarga().toPlainString() : "");
        satuanField.setText(paketToEdit.getSatuan());
        deskripsiArea.setText(paketToEdit.getDeskripsi());
        tersediaCheckBox.setSelected(paketToEdit.isTersedia());
    }

    private void setupComponents() {
        setLayout(new MigLayout("fill, insets 25", "[right]20[grow]"));

        add(new JLabel("Kode Paket"), "");
        add(kodePaketField, "growx, wrap");

        add(new JLabel("Nama Paket"), "");
        add(namaPaketField, "growx, wrap");

        add(new JLabel("Kategori"), "");
        add(kategoriComboBox, "growx, wrap");

        add(new JLabel("Harga"), "");
        add(hargaField, "growx, wrap");

        add(new JLabel("Satuan"), "");
        add(satuanField, "growx, wrap");

        add(new JLabel("Deskripsi"), "top");
        deskripsiArea.setLineWrap(true);
        deskripsiArea.setWrapStyleWord(true);
        add(new JScrollPane(deskripsiArea), "growx, wrap");

        add(new JLabel("Status"), "");
        add(tersediaCheckBox, "growx, wrap");

        saveButton.setBackground(UIManager.getColor("Button.default.background"));
        saveButton.setForeground(UIManager.getColor("Button.default.foreground"));
        saveButton.setFont(saveButton.getFont().deriveFont(Font.BOLD));

        JPanel buttonPanel = new JPanel(new MigLayout("", "[]10[]"));
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        add(buttonPanel, "span, right");

        pack();
        setMinimumSize(new Dimension(520, 440));
        setLocationRelativeTo(getOwner());
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public Paket getPaket() {
        paket.setKodePaket(kodePaketField.getText().trim());
        paket.setNamaPaket(namaPaketField.getText().trim());
        Object selectedKategori = kategoriComboBox.getSelectedItem();
        paket.setNamaKategori(selectedKategori != null ? selectedKategori.toString() : "");
        paket.setSatuan(satuanField.getText().trim());
        paket.setDeskripsi(deskripsiArea.getText().trim());
        paket.setTersedia(tersediaCheckBox.isSelected());

        String hargaText = hargaField.getText().trim().replace(",", "");
        if (hargaText.isEmpty()) {
            paket.setHarga(BigDecimal.ZERO);
        } else {
            try {
                paket.setHarga(new BigDecimal(hargaText));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Format harga tidak valid. Masukkan angka yang benar.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                paket.setHarga(BigDecimal.ZERO);
            }
        }

        return paket;
    }
}