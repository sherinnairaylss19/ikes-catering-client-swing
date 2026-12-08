package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Pengguna;

public class PenggunaTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = { "ID", "Username", "Nama Lengkap", "Role", "Status" };
    private List<Pengguna> data = new ArrayList<>();

    public void setData(List<Pengguna> data) {
        this.data = data != null ? data : new ArrayList<>();
        fireTableDataChanged();
    }

    public Pengguna getPengguna(int row) {
        return data.get(row);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Pengguna p = data.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return p.getId();
            case 1:
                return p.getUsername();
            case 2:
                return p.getNamaLengkap();
            case 3:
                return p.getRole();
            case 4:
                return p.isAktif() ? "Aktif" : "Nonaktif";
            default:
                return "";
        }
    }
}
