package view;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controller.KasirController;
import controller.KategoriPaketController;
import controller.PaketController;
import controller.PelangganController;
import controller.PesananController;
import controller.PromoController;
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

        JButton laporanBtn = createMenuButton("Laporan Penjualan & Paket",
                "Rekap laporan harian, rentang periode, dan performa paket");
        laporanBtn.addActionListener(e -> {
            LaporanFrame laporanFrame = new LaporanFrame();
            laporanFrame.setVisible(true);
        });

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

        menuPanel.add(kasirBtn, "growx");
        menuPanel.add(pesananBtn, "growx");
        menuPanel.add(pelangganBtn, "growx");
        menuPanel.add(promoBtn, "growx");
        menuPanel.add(paketBtn, "growx");
        menuPanel.add(kategoriBtn, "growx");
        menuPanel.add(laporanBtn, "growx");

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