package view;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;

import model.KategoriPaket;
import net.miginfocom.swing.MigLayout;

public class KategoriPaketDialog extends JDialog {

    private final JTextField kodeField = new JTextField(25);
    private final JTextField namaField = new JTextField(25);
    private final JTextArea deskripsiArea = new JTextArea(3, 25);
    private final JCheckBox aktifCheckBox = new JCheckBox("Kategori aktif", true);

    private final JButton saveButton = new JButton("Simpan");
    private final JButton cancelButton = new JButton("Batal");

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
        setLayout(new MigLayout("fill, insets 25", "[right]20[grow]"));

        add(new JLabel("Kode Kategori"), "");
        add(kodeField, "growx, wrap");

        add(new JLabel("Nama Kategori"), "");
        add(namaField, "growx, wrap");

        add(new JLabel("Deskripsi"), "top");
        deskripsiArea.setLineWrap(true);
        deskripsiArea.setWrapStyleWord(true);
        add(new JScrollPane(deskripsiArea), "growx, wrap");

        add(new JLabel("Status"), "");
        add(aktifCheckBox, "growx, wrap");

        saveButton.setBackground(UIManager.getColor("Button.default.background"));
        saveButton.setForeground(UIManager.getColor("Button.default.foreground"));
        saveButton.setFont(saveButton.getFont().deriveFont(Font.BOLD));

        JPanel buttonPanel = new JPanel(new MigLayout("", "[]10[]"));
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        add(buttonPanel, "span, right");

        pack();
        setMinimumSize(new Dimension(480, 340));
        setLocationRelativeTo(getOwner());
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public KategoriPaket getKategoriPaket() {
        kategori.setKodeKategori(kodeField.getText().trim());
        kategori.setNamaKategori(namaField.getText().trim());
        kategori.setDeskripsi(deskripsiArea.getText().trim());
        kategori.setAktif(aktifCheckBox.isSelected());
        return kategori;
    }
}