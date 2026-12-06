package view.tablemodel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.PesananDetail;

public class PesananDetailTableModel extends AbstractTableModel {
    private final List<PesananDetail> items = new ArrayList<>();
    private final String[] columnNames = { "Paket", "Porsi", "Harga Satuan", "Subtotal" };

    public void addItem(PesananDetail item) {
        items.add(item);
        fireTableDataChanged();
    }

    public void removeItem(int rowIndex) {
        items.remove(rowIndex);
        fireTableDataChanged();
    }

    public void clear() {
        items.clear();
        fireTableDataChanged();
    }

    public List<PesananDetail> getItems() {
        return items;
    }

    public int getTotalPorsi() {
        int total = 0;
        for (PesananDetail d : items) {
            total += d.getJumlahPorsi();
        }
        return total;
    }

    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (PesananDetail d : items) {
            total = total.add(d.getSubtotalItem());
        }
        return total;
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
        PesananDetail d = items.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> d.getNamaPaket();
            case 1 -> d.getJumlahPorsi();
            case 2 -> d.getHargaSatuan();
            case 3 -> d.getSubtotalItem();
            default -> null;
        };
    }
}