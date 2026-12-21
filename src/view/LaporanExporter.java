package view;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import model.LaporanItem;
import ui.ComponentStyler;

/**
 * Pembuat file laporan sederhana (CSV dan TXT) dari data laporan yang sedang tampil di tabel.
 *
 * <p>Kelas ini tidak bergantung pada komponen Swing sehingga mudah diuji; penulisan file
 * dipanggil dari SwingWorker di {@link LaporanFrame} agar UI tidak freeze.
 */
public final class LaporanExporter {

    public enum Format {
        CSV("csv", "File CSV (*.csv)"),
        TXT("txt", "File teks (*.txt)");

        private final String extension;
        private final String description;

        Format(String extension, String description) {
            this.extension = extension;
            this.description = description;
        }

        public String extension() {
            return extension;
        }

        public String description() {
            return description;
        }
    }

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final String NAMA_USAHA = "Ike's Catering";
    private static final String CRLF = "\r\n";

    private LaporanExporter() {
    }

    /** Judul kolom pertama menyesuaikan jenis laporan. */
    public static String labelHeader(String jenis) {
        if ("Harian".equalsIgnoreCase(jenis)) {
            return "Tanggal";
        }
        if ("Per Paket".equalsIgnoreCase(jenis)) {
            return "Nama Paket";
        }
        return "Keterangan";
    }

    /** Nama file bawaan, misalnya {@code laporan-per-paket-2026-12-01_sd_2026-12-20.csv}. */
    public static String defaultFileName(String jenis, String dari, String sampai, Format format) {
        String slug = (jenis == null ? "laporan" : jenis).toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return "laporan-" + slug + "-" + dari + "_sd_" + sampai + "." + format.extension();
    }

    /** Menulis laporan ke file (UTF-8; CSV diberi BOM agar Excel membaca karakter dengan benar). */
    public static void write(Path target, Format format, String jenis, String dari, String sampai,
            List<LaporanItem> items, LocalDateTime dicetakPada) throws IOException {
        String content = format == Format.CSV
                ? "\uFEFF" + toCsv(jenis, dari, sampai, items, dicetakPada)
                : toTxt(jenis, dari, sampai, items, dicetakPada);
        Files.write(target, content.getBytes(StandardCharsets.UTF_8));
    }

    // ------------------------------------------------------------------ CSV

    /**
     * Isi CSV. Baris pertama {@code sep=,} adalah petunjuk bagi Excel agar memakai koma sebagai
     * pemisah apa pun pengaturan regional (Excel Indonesia biasanya memakai titik koma).
     */
    public static String toCsv(String jenis, String dari, String sampai, List<LaporanItem> items,
            LocalDateTime dicetakPada) {
        StringBuilder sb = new StringBuilder();
        sb.append("sep=,").append(CRLF);
        sb.append(csv(NAMA_USAHA + " - Laporan Penjualan")).append(CRLF);
        sb.append("Jenis Laporan,").append(csv(jenis)).append(CRLF);
        sb.append("Periode,").append(csv(dari + " s/d " + sampai)).append(CRLF);
        sb.append("Dicetak pada,").append(csv(dicetakPada.format(STAMP))).append(CRLF);
        sb.append(CRLF);
        sb.append(csv(labelHeader(jenis))).append(",Jumlah Pesanan,Total Porsi,Total Pendapatan").append(CRLF);

        int totalPesanan = 0;
        int totalPorsi = 0;
        BigDecimal totalPendapatan = BigDecimal.ZERO;
        for (LaporanItem item : items) {
            totalPesanan += item.getJumlahPesanan();
            totalPorsi += item.getTotalPorsi();
            totalPendapatan = totalPendapatan.add(nilai(item.getTotalPendapatan()));
            sb.append(csv(item.getLabel())).append(',')
                    .append(item.getJumlahPesanan()).append(',')
                    .append(item.getTotalPorsi()).append(',')
                    .append(angka(item.getTotalPendapatan())).append(CRLF);
        }
        sb.append("TOTAL,").append(totalPesanan).append(',').append(totalPorsi).append(',')
                .append(angka(totalPendapatan)).append(CRLF);
        return sb.toString();
    }

    /** Escape sel CSV (RFC 4180) dan cegah teks diperlakukan Excel sebagai rumus. */
    static String csv(String value) {
        if (value == null) {
            return "";
        }
        String s = value;
        if (!s.isEmpty() && "=+-@\t\r".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    // ------------------------------------------------------------------ TXT

    public static String toTxt(String jenis, String dari, String sampai, List<LaporanItem> items,
            LocalDateTime dicetakPada) {
        String[] header = { labelHeader(jenis), "Pesanan", "Porsi", "Pendapatan" };

        int totalPesanan = 0;
        int totalPorsi = 0;
        BigDecimal totalPendapatan = BigDecimal.ZERO;
        String[][] rows = new String[items.size()][];
        for (int i = 0; i < items.size(); i++) {
            LaporanItem item = items.get(i);
            totalPesanan += item.getJumlahPesanan();
            totalPorsi += item.getTotalPorsi();
            totalPendapatan = totalPendapatan.add(nilai(item.getTotalPendapatan()));
            rows[i] = new String[] {
                    item.getLabel() == null ? "-" : item.getLabel(),
                    String.valueOf(item.getJumlahPesanan()),
                    String.valueOf(item.getTotalPorsi()),
                    ComponentStyler.formatRupiah(item.getTotalPendapatan()) };
        }
        String[] total = { "TOTAL", String.valueOf(totalPesanan), String.valueOf(totalPorsi),
                ComponentStyler.formatRupiah(totalPendapatan) };

        int[] width = new int[4];
        for (int c = 0; c < 4; c++) {
            width[c] = Math.max(header[c].length(), total[c].length());
            for (String[] row : rows) {
                width[c] = Math.max(width[c], row[c].length());
            }
        }
        int lineWidth = width[0] + width[1] + width[2] + width[3] + 6;

        StringBuilder sb = new StringBuilder();
        String title = NAMA_USAHA.toUpperCase(Locale.ROOT) + " - LAPORAN PENJUALAN";
        lineWidth = Math.max(lineWidth, title.length());
        String sep = "=".repeat(lineWidth);
        String thin = "-".repeat(lineWidth);

        sb.append(title).append('\n');
        sb.append("Jenis laporan : ").append(jenis).append('\n');
        sb.append("Periode       : ").append(dari).append(" s/d ").append(sampai).append('\n');
        sb.append("Dicetak pada  : ").append(dicetakPada.format(STAMP)).append('\n');
        sb.append(sep).append('\n');
        appendRow(sb, header, width);
        sb.append(thin).append('\n');
        if (rows.length == 0) {
            sb.append("(tidak ada data)").append('\n');
        }
        for (String[] row : rows) {
            appendRow(sb, row, width);
        }
        sb.append(thin).append('\n');
        appendRow(sb, total, width);
        sb.append(sep).append('\n');
        return sb.toString();
    }

    private static void appendRow(StringBuilder sb, String[] cells, int[] width) {
        sb.append(String.format("%-" + width[0] + "s", cells[0]));
        for (int c = 1; c < 4; c++) {
            sb.append("  ").append(String.format("%" + width[c] + "s", cells[c]));
        }
        sb.append('\n');
    }

    // ------------------------------------------------------------------ util

    private static BigDecimal nilai(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    /** Angka polos tanpa pemisah ribuan agar dikenali sebagai angka oleh Excel. */
    private static String angka(BigDecimal v) {
        BigDecimal n = nilai(v).stripTrailingZeros();
        return n.signum() == 0 ? "0" : n.toPlainString();
    }
}
