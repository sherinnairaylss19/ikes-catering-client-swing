package view;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import controller.KategoriPaketController;
import controller.PaketController;
import model.User;
import net.miginfocom.swing.MigLayout;

public class MainFrame extends JFrame {

    private final User currentUser;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Dashboard Utama");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new MigLayout("fill, insets 25", "[grow]", "[]8[]20[grow]15[]"));

        String nama = currentUser != null && currentUser.getNamaLengkap() != null
                ? currentUser.getNamaLengkap()
                : "Operator";
        String role = currentUser != null && currentUser.getRole() != null
                ? currentUser.getRole()
                : "STAFF";

        JLabel headerLabel = new JLabel("Ike's Catering POS");
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 20f));

        JLabel userInfoLabel = new JLabel("Pengguna aktif: " + nama + " (" + role + ")");

        JPanel menuPanel = new JPanel(new MigLayout("fillx, wrap 2", "[grow]15[grow]", "[]15[]15[]"));

        JButton paketBtn = createMenuButton("Master Paket Catering",
                "Kelola daftar paket, harga, satuan, dan status ketersediaan");
        paketBtn.addActionListener(e -> {
            PaketFrame paketFrame = new PaketFrame();
            new PaketController(paketFrame);
            paketFrame.setVisible(true);
        });

        JButton kategoriBtn = createMenuButton("Kategori Paket",
                "Kelola klasifikasi kategori paket catering");
        kategoriBtn.addActionListener(e -> {
            KategoriPaketFrame kategoriFrame = new KategoriPaketFrame();
            new KategoriPaketController(kategoriFrame);
            kategoriFrame.setVisible(true);
        });

        // DITAMBAHKAN: menu Manajemen Pengguna (Modul 1)
        // PenggunaFrame sudah membuat PenggunaController sendiri di constructor-nya,
        // jadi di sini cukup membuat frame dan menampilkannya.
        JButton penggunaBtn = createMenuButton("Manajemen Pengguna",
                "Kelola akun pengguna dan role (admin / kasir)");
        penggunaBtn.addActionListener(e -> {
            PenggunaFrame penggunaFrame = new PenggunaFrame();
            penggunaFrame.setVisible(true);
        });

        JButton laporanBtn = createMenuButton("Laporan Penjualan & Paket",
                "Rekap laporan harian, rentang periode, dan performa paket");
        laporanBtn.addActionListener(e -> {
            LaporanFrame laporanFrame = new LaporanFrame();
            laporanFrame.setVisible(true);
        });

        JButton modulTemanBtn = createMenuButton("Pemesanan, Pelanggan & Promo (Tim)",
                "Modul bagian rekan tim (akan diintegrasikan saat bagian teman siap)");
        modulTemanBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Modul Pemesanan, Pelanggan, Promo, Status & Struk merupakan bagian rekan tim.",
                "Info Pembagian Tugas", JOptionPane.INFORMATION_MESSAGE));

        // Urutan: baris 1 = Paket, Kategori | baris 2 = Pengguna, Laporan | baris 3 = modul teman (selebar penuh)
        menuPanel.add(paketBtn, "growx");
        menuPanel.add(kategoriBtn, "growx");
        menuPanel.add(penggunaBtn, "growx");
        menuPanel.add(laporanBtn, "growx");
        menuPanel.add(modulTemanBtn, "growx, span 2");

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        add(headerLabel, "wrap");
        add(userInfoLabel, "wrap");
        add(menuPanel, "grow, wrap");
        add(logoutButton, "right");

        pack();
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
    }

    private JButton createMenuButton(String title, String description) {
        JButton btn = new JButton("<html><b>" + title + "</b><br/><small>" + description + "</small></html>");
        btn.setFont(btn.getFont().deriveFont(13f));
        return btn;
    }
}
