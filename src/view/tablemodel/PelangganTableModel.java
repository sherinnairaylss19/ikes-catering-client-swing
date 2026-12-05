package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Pelanggan;

public class PelangganTableModel extends AbstractTableModel {
    private List<Pelanggan> pelangganList = new ArrayList<>();
    private final String[] columnNames = { "ID", "Nama Pelanggan", "No. HP", "Alamat" };

    public void setPelangganList(List<Pelanggan> pelangganList) {
        this.pelangganList = pelangganList != null ? pelangganList : new ArrayList<>();
        fireTableDataChanged();
    }

    public Pelanggan getPelangganAt(int rowIndex) {
        return pelangganList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return pelangganList.size();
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
        Pelanggan pelanggan = pelangganList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> pelanggan.getId();
            case 1 -> pelanggan.getNamaPelanggan();
            case 2 -> pelanggan.getNoHp();
            case 3 -> pelanggan.getAlamat();
            default -> null;
        };
    }
}