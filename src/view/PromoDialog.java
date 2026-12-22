package view;

import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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

import model.Promo;
import net.miginfocom.swing.MigLayout;

public class PromoDialog extends JDialog {

    private final JTextField namaField = new JTextField(25);
    private final JTextField minPorsiField = new JTextField(25);
    private final JComboBox<String> tipeComboBox = new JComboBox<>(
            new String[] { "BONUS_PORSI", "PERSEN", "NOMINAL" });
    private final JTextField nilaiField = new JTextField("0", 25);
    private final JTextArea bonusArea = new JTextArea(3, 25);
    private final JTextField mulaiField = new JTextField(25);
    private final JTextField selesaiField = new JTextField(25);
    private final JCheckBox aktifCheckBox = new JCheckBox("Promo aktif", true);

    private final JButton saveButton = new JButton("Simpan");
    private final JButton cancelButton = new JButton("Batal");

    private final Promo promo;

    public PromoDialog(JFrame owner) {
        super(owner, "Tambah Promo", true);
        this.promo = new Promo();
        this.promo.setAktif(true);
        setupComponents();
        minPorsiField.setText("1000");
    }

    public PromoDialog(JFrame owner, Promo promoToEdit) {
        super(owner, "Edit Promo", true);
        this.promo = promoToEdit;
        setupComponents();

        namaField.setText(promoToEdit.getNamaPromo());
        minPorsiField.setText(String.valueOf(promoToEdit.getMinPorsi()));
        if (promoToEdit.getTipeDiskon() != null) {
            tipeComboBox.setSelectedItem(promoToEdit.getTipeDiskon());
        }
        nilaiField.setText(promoToEdit.getNilaiDiskon() != null
                ? promoToEdit.getNilaiDiskon().toPlainString()
                : "0");
        bonusArea.setText(promoToEdit.getBonusKeterangan());
        mulaiField.setText(promoToEdit.getTanggalMulai());
        selesaiField.setText(promoToEdit.getTanggalSelesai());
        aktifCheckBox.setSelected(promoToEdit.isAktif());
    }

    private void setupComponents() {
        setLayout(new MigLayout("fill, insets 25", "[right]20[grow]"));

        add(new JLabel("Nama Promo"), "");
        add(namaField, "growx, wrap");
        add(new JLabel("Min. Porsi"), "");
        add(minPorsiField, "growx, wrap");
        add(new JLabel("Tipe Diskon"), "");
        add(tipeComboBox, "growx, wrap");
        add(new JLabel("Nilai Diskon"), "");
        add(nilaiField, "growx, wrap");
        add(new JLabel("Keterangan Bonus"), "top");
        bonusArea.setLineWrap(true);
        bonusArea.setWrapStyleWord(true);
        add(new JScrollPane(bonusArea), "growx, wrap");
        add(new JLabel("Mulai (YYYY-MM-DD)"), "");
        add(Kalender.dengan(mulaiField), "growx, wrap");
        add(new JLabel("Selesai (YYYY-MM-DD)"), "");
        add(Kalender.dengan(selesaiField), "growx, wrap");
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
        setMinimumSize(new Dimension(540, 520));
        setLocationRelativeTo(getOwner());
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    /** Return true jika semua input valid. Jika tidak, tampilkan pesan dan return false. */
    public boolean validateInput() {
        if (namaField.getText().trim().isEmpty()) {
            warn("Nama promo wajib diisi.");
            return false;
        }
        try {
            int minPorsi = Integer.parseInt(minPorsiField.getText().trim());
            if (minPorsi < 1) {
                warn("Min. porsi harus lebih dari 0.");
                return false;
            }
        } catch (NumberFormatException ex) {
            warn("Min. porsi harus berupa angka bulat.");
            return false;
        }
        try {
            BigDecimal nilai = new BigDecimal(nilaiField.getText().trim().replace(",", ""));
            if (nilai.signum() < 0) {
                warn("Nilai diskon tidak boleh negatif.");
                return false;
            }
        } catch (NumberFormatException ex) {
            warn("Nilai diskon harus berupa angka.");
            return false;
        }
        if (!isTanggalValid(mulaiField.getText().trim()) || !isTanggalValid(selesaiField.getText().trim())) {
            warn("Tanggal harus berformat YYYY-MM-DD, atau dikosongkan.");
            return false;
        }
        return true;
    }

    private boolean isTanggalValid(String text) {
        if (text.isEmpty()) {
            return true;
        }
        try {
            LocalDate.parse(text);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public Promo getPromo() {
        promo.setNamaPromo(namaField.getText().trim());
        promo.setMinPorsi(Integer.parseInt(minPorsiField.getText().trim()));
        promo.setTipeDiskon((String) tipeComboBox.getSelectedItem());
        promo.setNilaiDiskon(new BigDecimal(nilaiField.getText().trim().replace(",", "")));
        promo.setBonusKeterangan(bonusArea.getText().trim());
        String mulai = mulaiField.getText().trim();
        String selesai = selesaiField.getText().trim();
        promo.setTanggalMulai(mulai.isEmpty() ? null : mulai);
        promo.setTanggalSelesai(selesai.isEmpty() ? null : selesai);
        promo.setAktif(aktifCheckBox.isSelected());
        return promo;
    }
}