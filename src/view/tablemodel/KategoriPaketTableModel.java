package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.KategoriPaket;

public class KategoriPaketTableModel extends AbstractTableModel {
    private List<KategoriPaket> kategoriList = new ArrayList<>();
    private final String[] columnNames = { "ID", "Kode Kategori", "Nama Kategori", "Deskripsi", "Status" };

    public void setKategoriList(List<KategoriPaket> kategoriList) {
        this.kategoriList = kategoriList != null ? kategoriList : new ArrayList<>();
        fireTableDataChanged();
    }

    public KategoriPaket getKategoriAt(int rowIndex) {
        return kategoriList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return kategoriList.size();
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
        KategoriPaket kategori = kategoriList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> kategori.getId();
            case 1 -> kategori.getKodeKategori();
            case 2 -> kategori.getNamaKategori();
            case 3 -> kategori.getDeskripsi();
            case 4 -> kategori.isAktif() ? "Aktif" : "Nonaktif";
            default -> null;
        };
    }
}