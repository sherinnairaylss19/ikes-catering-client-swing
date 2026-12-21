package view;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import controller.KasirController;
import controller.KategoriPaketController;
import controller.PaketController;
import controller.PelangganController;
import controller.PesananController;
import controller.PromoController;
import model.User;
import net.miginfocom.swing.MigLayout;

/**
 * Dashboard Utama (frame utama) yang dipakai bersama oleh kedua anggota tim.
 * Berisi 8 menu: modul Transaksi dan Data Master Pelanggan & Promo (Juli),
 * serta Data Master Paket, Manajemen Pengguna, dan Laporan (Sherin).
 */
public class MainFrame extends JFrame {

    private static final String TINGGI_TOMBOL = "h 70!";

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

        // 8 menu = 4 baris x 2 kolom; tombol rata atas dengan jarak antarbaris sama
        JPanel menuPanel = new JPanel(new MigLayout("fillx, wrap 2, aligny top",
                "[grow, fill]15[grow, fill]", "[]15[]15[]15[]"));

        // ---- Modul Transaksi & Data Master Pelanggan/Promo (Juli) ----
        JButton kasirBtn = createMenuButton("Pemesanan Baru (Kasir)",
                "Buat pesanan, pilih pelanggan, promo otomatis, pembayaran, dan cetak struk");
        kasirBtn.addActionListener(e -> {
            KasirFrame kasirFrame = new KasirFrame();
            new KasirController(kasirFrame);
            kasirFrame.setVisible(true);
        });

        JButton pesananBtn = createMenuButton("Riwayat & Status Pesanan",
                "Lihat riwayat pesanan, ubah status, dan cetak ulang struk");
        pesananBtn.addActionListener(e -> {
            PesananFrame pesananFrame = new PesananFrame();
            new PesananController(pesananFrame);
            pesananFrame.setVisible(true);
        });

        JButton pelangganBtn = createMenuButton("Data Pelanggan",
                "Kelola data pelanggan catering");
        pelangganBtn.addActionListener(e -> {
            PelangganFrame pelangganFrame = new PelangganFrame();
            new PelangganController(pelangganFrame);
            pelangganFrame.setVisible(true);
        });

        JButton promoBtn = createMenuButton("Promo",
                "Kelola promo, diskon, dan bonus pemesanan");
        promoBtn.addActionListener(e -> {
            PromoFrame promoFrame = new PromoFrame();
            new PromoController(promoFrame);
            promoFrame.setVisible(true);
        });

        // ---- Data Master Paket, Manajemen Pengguna, dan Laporan (Sherin) ----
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

        // PenggunaFrame membuat PenggunaController sendiri di constructor-nya,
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

        menuPanel.add(kasirBtn, "growx, " + TINGGI_TOMBOL);
        menuPanel.add(pesananBtn, "growx, " + TINGGI_TOMBOL);
        menuPanel.add(pelangganBtn, "growx, " + TINGGI_TOMBOL);
        menuPanel.add(promoBtn, "growx, " + TINGGI_TOMBOL);
        menuPanel.add(paketBtn, "growx, " + TINGGI_TOMBOL);
        menuPanel.add(kategoriBtn, "growx, " + TINGGI_TOMBOL);
        menuPanel.add(penggunaBtn, "growx, " + TINGGI_TOMBOL);
        menuPanel.add(laporanBtn, "growx, " + TINGGI_TOMBOL);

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
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
    }

    private JButton createMenuButton(String title, String description) {
        JButton btn = new JButton("<html><b>" + title + "</b><br/><small>" + description + "</small></html>");
        btn.setFont(btn.getFont().deriveFont(13f));
        btn.setHorizontalAlignment(SwingConstants.LEFT);   // teks rata kiri
        btn.setMargin(new Insets(12, 18, 12, 18));          // ruang dalam tombol
        btn.setFocusPainted(false);
        return btn;
    }
}
