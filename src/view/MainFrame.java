package view;

import java.awt.*;
import javax.swing.*;

import controller.*;
import model.User;
import net.miginfocom.swing.MigLayout;

/** Dashboard Utama: sidebar + kartu lima modul. */
public class MainFrame extends JFrame {

    private static final Color MERAH_TUA = new Color(0x8B1E23);
    private static final Color MERAH = new Color(0xC62828);
    private static final Color ORANYE = new Color(0xF57C00);
    private static final Color KREM = new Color(0xFFF8F3);

    private final User currentUser;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Ike's Catering POS - Dashboard Utama");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new MigLayout("fill, insets 0, gap 0", "[220!][grow]", "[grow]"));
        add(sidebar(), "grow");
        JScrollPane scroll = new JScrollPane(konten());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, "grow");
        setMinimumSize(new Dimension(900, 600));
        setSize(1100, 720);
        setLocationRelativeTo(null);
    }

    private String nama() {
        return currentUser != null && currentUser.getNamaLengkap() != null ? currentUser.getNamaLengkap() : "Operator";
    }

    private String role() {
        return currentUser != null && currentUser.getRole() != null ? currentUser.getRole() : "STAFF";
    }

    private JPanel sidebar() {
        JPanel p = new JPanel(new MigLayout("fillx, wrap, insets 16", "[grow,fill]", "[]20[]8[][][][][][]push[]10[]"));
        p.setBackground(MERAH_TUA);
        p.add(label("<html><b>IKE'S CATERING</b><br><small>MANAGEMENT SYSTEM</small></html>", Color.WHITE, 14f));
        p.add(label("MENU UTAMA", new Color(0xFFCC99), 11f));
        String[] menu = { "Dashboard", "Autentikasi & Pengguna", "Data Master Paket",
                "Data Master Pelanggan & Promo", "Transaksi", "Laporan" };
        for (int i = 0; i < menu.length; i++) {
            final int modul = i;
            JButton b = new JButton("<html>" + menu[i].replace("&", "&amp;") + "</html>");
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setForeground(Color.WHITE);
            b.setBackground(MERAH_TUA);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            if (i > 0) {
                b.addActionListener(e -> bukaMenu(b, modul));
            }
            p.add(b, "hmin 36");
        }
        p.add(label("<html><small>LOGIN SEBAGAI</small><br><b>" + nama() + "</b><br><small>" + role()
                + "</small></html>", Color.WHITE, 12f));
        JButton keluar = new JButton("Keluar Aplikasi");
        keluar.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        p.add(keluar);
        return p;
    }

    private JPanel konten() {
        JPanel p = new JPanel(new MigLayout("fillx, wrap 2, insets 24, gap 14", "[grow,fill,sg][grow,fill,sg]"));
        p.setBackground(KREM);

        JPanel header = new JPanel(new MigLayout("wrap, insets 22")) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, MERAH, getWidth(), 0, ORANYE));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.add(label("<html><b>Halo, " + nama() + "!</b></html>", Color.WHITE, 24f));
        header.add(label("Kelola pesanan, pelanggan, paket, dan laporan dalam satu aplikasi.", Color.WHITE, 13f));
        p.add(header, "span 2");
        p.add(label("<html><b>Modul Utama</b></html>", Color.DARK_GRAY, 15f), "span 2");

        p.add(kartu(1, "Autentikasi & Pengguna", "Login serta pengelolaan pengguna dan role (Admin / Kasir).", "LIHAT ROLE"));
        p.add(kartu(2, "Data Master Paket", "Kelola kategori paket dan data paket catering.", "KELOLA PAKET"));
        p.add(kartu(3, "Data Master Pelanggan & Promo", "Kelola data pelanggan dan promo untuk pemesanan.", "KELOLA DATA"));
        p.add(kartu(4, "Transaksi", "Pemesanan, pembayaran, status, riwayat, dan cetak struk.", "BUKA TRANSAKSI"));
        p.add(kartu(5, "Laporan", "Laporan harian, per periode, dan per paket.", "BUKA LAPORAN"));
        return p;
    }

    private JPanel kartu(int no, String judul, String isi, String aksi) {
        JPanel k = new JPanel(new MigLayout("fillx, wrap, insets 16", "[grow,fill]"));
        k.setBackground(Color.WHITE);
        k.setBorder(BorderFactory.createLineBorder(new Color(0xF0D9D0)));
        k.add(label("<html><b>Modul " + no + ": " + judul.replace("&", "&amp;") + "</b></html>", Color.DARK_GRAY, 13f));
        k.add(label("<html>" + isi + "</html>", Color.GRAY, 12f), "w 100:250:");
        JButton b = new JButton(aksi + " \u2192");
        b.setForeground(MERAH);
        b.setBackground(new Color(0xFDE8E8));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(e -> bukaMenu(b, no));
        k.add(b);
        return k;
    }

    private JLabel label(String teks, Color warna, float ukuran) {
        JLabel l = new JLabel(teks);
        l.setForeground(warna);
        l.setFont(l.getFont().deriveFont(ukuran));
        return l;
    }

    /** Menampilkan daftar sub-modul dari modul yang diklik. */
    private void bukaMenu(Component sumber, int modul) {
        JPopupMenu m = new JPopupMenu();
        switch (modul) {
            case 1 -> item(m, "Manajemen Pengguna", () -> new PenggunaFrame().setVisible(true));
            case 2 -> {
                item(m, "Kategori Paket", () -> {
                    KategoriPaketFrame f = new KategoriPaketFrame();
                    new KategoriPaketController(f);
                    f.setVisible(true);
                });
                item(m, "Paket", () -> {
                    PaketFrame f = new PaketFrame();
                    new PaketController(f);
                    f.setVisible(true);
                });
            }
            case 3 -> {
                item(m, "Pelanggan", () -> {
                    PelangganFrame f = new PelangganFrame();
                    new PelangganController(f);
                    f.setVisible(true);
                });
                item(m, "Promo", () -> {
                    PromoFrame f = new PromoFrame();
                    new PromoController(f);
                    f.setVisible(true);
                });
            }
            case 4 -> {
                item(m, "Pemesanan", () -> {
                    KasirFrame f = new KasirFrame();
                    new KasirController(f);
                    f.setVisible(true);
                });
                item(m, "Pembayaran", () -> {
                    PembayaranFrame f = new PembayaranFrame();
                    new PembayaranController(f);
                    f.setVisible(true);
                });
                item(m, "Status Pesanan", () -> {
                    StatusPesananFrame f = new StatusPesananFrame();
                    new StatusPesananController(f);
                    f.setVisible(true);
                });
                item(m, "Riwayat Pesanan", () -> {
                    PesananFrame f = new PesananFrame();
                    new PesananController(f);
                    f.setVisible(true);
                });
                item(m, "Cetak Struk Pesanan", () -> {
                    StrukFrame f = new StrukFrame();
                    new StrukController(f);
                    f.setVisible(true);
                });
            }
            default -> item(m, "Laporan", () -> new LaporanFrame().setVisible(true));
        }
        m.show(sumber, 0, sumber.getHeight());
    }

    private void item(JPopupMenu m, String teks, Runnable aksi) {
        JMenuItem i = new JMenuItem(teks);
        i.addActionListener(e -> aksi.run());
        m.add(i);
    }
}
