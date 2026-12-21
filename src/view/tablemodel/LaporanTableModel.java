package view.tablemodel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.LaporanItem;

public class LaporanTableModel extends AbstractTableModel {
    private List<LaporanItem> items = new ArrayList<>();
    private final String[] columnNames = { "Keterangan / Tanggal / Paket", "Jumlah Pesanan", "Total Porsi", "Total Pendapatan" };

    public void setItems(List<LaporanItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        fireTableDataChanged();
    }

    /** Data yang sedang ditampilkan (read-only), dipakai untuk export laporan. */
    public List<LaporanItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 1, 2 -> Integer.class;
            case 3 -> BigDecimal.class;
            default -> String.class;
        };
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        LaporanItem item = items.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> item.getLabel();
            case 1 -> item.getJumlahPesanan();
            case 2 -> item.getTotalPorsi();
            case 3 -> item.getTotalPendapatan();
            default -> null;
        };
    }
}