package view;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import model.Pengguna;
import ui.ComponentStyler;

/**
 * Formulir tambah / ubah pengguna.
 * Jika parameter existing null maka mode tambah, selain itu mode ubah.
 */
public class PenggunaDialog extends JDialog {

    /** Pilihan role. Nilai id mengikuti data awal tabel role (1 = ADMIN, 2 = KASIR). */
    private static class RoleItem {
        final int id;
        final String nama;

        RoleItem(int id, String nama) {
            this.id = id;
            this.nama = nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }

    private final JTextField txtUsername = new JTextField(22);
    private final JTextField txtNama = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);
    private final JComboBox<RoleItem> cmbRole = new JComboBox<>(new RoleItem[] {
            new RoleItem(1, "ADMIN"), new RoleItem(2, "KASIR") });
    private final JCheckBox chkAktif = new JCheckBox("Akun aktif", true);

    private final Pengguna existing;
    private boolean saved = false;
    private Pengguna result;
    private String password;

    public PenggunaDialog(Frame owner, Pengguna existing) {
        super(owner, existing == null ? "Tambah Pengguna" : "Ubah Pengguna", true);
        this.existing = existing;
        buildUi();
        if (existing != null) {
            fillForm(existing);
        }
        pack();
        setMinimumSize(new Dimension(420, getHeight()));
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Username", txtUsername);
        addRow(form, c, 1, "Nama Lengkap", txtNama);
        addRow(form, c, 2, "Password", txtPassword);
        addRow(form, c, 3, "Role", cmbRole);

        c.gridx = 1;
        c.gridy = 4;
        form.add(chkAktif, c);

        if (existing != null) {
            JLabel hint = new JLabel("Kosongkan password jika tidak ingin mengubahnya");
            hint.setFont(hint.getFont().deriveFont(11f));
            c.gridx = 1;
            c.gridy = 5;
            form.add(hint, c);
        }

        JButton btnBatal = new JButton("Batal");
        JButton btnSimpan = new JButton("Simpan");
        ComponentStyler.stylePrimaryButton(btnSimpan);
        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpan());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        buttons.add(btnBatal);
        buttons.add(btnSimpan);

        setLayout(new java.awt.BorderLayout());
        add(form, java.awt.BorderLayout.CENTER);
        add(buttons, java.awt.BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnSimpan);
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridx = 0;
        c.gridy = row;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
    }

    private void fillForm(Pengguna p) {
        txtUsername.setText(p.getUsername());
        txtNama.setText(p.getNamaLengkap());
        chkAktif.setSelected(p.isAktif());
        for (int i = 0; i < cmbRole.getItemCount(); i++) {
            if (cmbRole.getItemAt(i).id == p.getIdRole()) {
                cmbRole.setSelectedIndex(i);
                break;
            }
        }
    }

    private void simpan() {
        String username = txtUsername.getText().trim();
        String nama = txtNama.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (username.length() < 3) {
            tampilkanError("Username minimal 3 karakter");
            return;
        }
        if (!username.matches("[A-Za-z0-9_.-]+")) {
            tampilkanError("Username hanya boleh berisi huruf, angka, titik, garis bawah, dan tanda hubung");
            return;
        }
        if (nama.isEmpty()) {
            tampilkanError("Nama lengkap wajib diisi");
            return;
        }
        if (existing == null && pass.isEmpty()) {
            tampilkanError("Password wajib diisi untuk pengguna baru");
            return;
        }
        if (!pass.isEmpty() && pass.length() < 6) {
            tampilkanError("Password minimal 6 karakter");
            return;
        }

        RoleItem role = (RoleItem) cmbRole.getSelectedItem();
        Pengguna p = new Pengguna();
        if (existing != null) {
            p.setId(existing.getId());
        }
        p.setUsername(username);
        p.setNamaLengkap(nama);
        p.setIdRole(role.id);
        p.setRole(role.nama);
        p.setAktif(chkAktif.isSelected());

        this.result = p;
        this.password = pass;
        this.saved = true;
        dispose();
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isSaved() {
        return saved;
    }

    public Pengguna getResult() {
        return result;
    }

    /** Password yang diketik (string kosong bila tidak diisi). */
    public String getPassword() {
        return password;
    }
}
