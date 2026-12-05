package view;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;

import model.Pelanggan;
import net.miginfocom.swing.MigLayout;

public class PelangganDialog extends JDialog {

    private final JTextField namaField = new JTextField(25);
    private final JTextField noHpField = new JTextField(25);
    private final JTextArea alamatArea = new JTextArea(3, 25);
    private final JButton saveButton = new JButton("Simpan");
    private final JButton cancelButton = new JButton("Batal");

    private final Pelanggan pelanggan;

    public PelangganDialog(JFrame owner) {
        super(owner, "Tambah Pelanggan", true);
        this.pelanggan = new Pelanggan();
        setupComponents();
    }

    public PelangganDialog(JFrame owner, Pelanggan pelangganToEdit) {
        super(owner, "Edit Pelanggan", true);
        this.pelanggan = pelangganToEdit;
        setupComponents();

        namaField.setText(pelangganToEdit.getNamaPelanggan());
        noHpField.setText(pelangganToEdit.getNoHp());
        alamatArea.setText(pelangganToEdit.getAlamat());
    }

    private void setupComponents() {
        setLayout(new MigLayout("fill, insets 25", "[right]20[grow]"));

        add(new JLabel("Nama Pelanggan"), "");
        add(namaField, "growx, wrap");
        add(new JLabel("No. HP"), "");
        add(noHpField, "growx, wrap");
        add(new JLabel("Alamat"), "top");
        alamatArea.setLineWrap(true);
        alamatArea.setWrapStyleWord(true);
        add(new JScrollPane(alamatArea), "growx, wrap");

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

    public Pelanggan getPelanggan() {
        pelanggan.setNamaPelanggan(namaField.getText().trim());
        pelanggan.setNoHp(noHpField.getText().trim());
        pelanggan.setAlamat(alamatArea.getText().trim());
        return pelanggan;
    }
}