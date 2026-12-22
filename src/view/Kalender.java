package view;

import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.*;

/** Menambahkan tombol kalender di samping field tanggal (format YYYY-MM-DD). */
public final class Kalender {

    private Kalender() {
    }

    public static JPanel dengan(JTextField field) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        JButton tombol = new JButton("Pilih");
        tombol.addActionListener(e -> {
            LocalDate awal;
            try {
                awal = LocalDate.parse(field.getText().trim());
            } catch (Exception ex) {
                awal = LocalDate.now();
            }
            JPopupMenu popup = new JPopupMenu();
            tampilkan(popup, field, YearMonth.from(awal));
            popup.show(tombol, 0, tombol.getHeight());
        });
        p.add(field, BorderLayout.CENTER);
        p.add(tombol, BorderLayout.EAST);
        return p;
    }

    private static void tampilkan(JPopupMenu popup, JTextField field, YearMonth bulan) {
        JPanel atas = new JPanel(new BorderLayout());
        JButton mundur = new JButton("<");
        JButton maju = new JButton(">");
        mundur.addActionListener(e -> tampilkan(popup, field, bulan.minusMonths(1)));
        maju.addActionListener(e -> tampilkan(popup, field, bulan.plusMonths(1)));
        String judul = bulan.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id")));
        atas.add(mundur, BorderLayout.WEST);
        atas.add(new JLabel(judul, SwingConstants.CENTER), BorderLayout.CENTER);
        atas.add(maju, BorderLayout.EAST);

        JPanel hari = new JPanel(new GridLayout(0, 7, 2, 2));
        for (String h : new String[] { "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min" }) {
            hari.add(new JLabel(h, SwingConstants.CENTER));
        }
        for (int i = 1; i < bulan.atDay(1).getDayOfWeek().getValue(); i++) {
            hari.add(new JLabel());
        }
        for (int i = 1; i <= bulan.lengthOfMonth(); i++) {
            LocalDate tanggal = bulan.atDay(i);
            JButton b = new JButton(String.valueOf(i));
            b.setMargin(new Insets(2, 2, 2, 2));
            b.addActionListener(e -> {
                field.setText(tanggal.toString());
                popup.setVisible(false);
            });
            hari.add(b);
        }

        popup.removeAll();
        popup.add(atas);
        popup.add(hari);
        popup.pack();
    }
}