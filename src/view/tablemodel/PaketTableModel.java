package view.tablemodel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Paket;

public class PaketTableModel extends AbstractTableModel {
    private List<Paket> paketList = new ArrayList<>();
    private final String[] columnNames = { "ID", "Kode Paket", "Nama Paket", "Kategori", "Harga", "Satuan", "Status" };

    public void setPaketList(List<Paket> paketList) {
        this.paketList = paketList != null ? paketList : new ArrayList<>();
        fireTableDataChanged();
    }

    public Paket getPaketAt(int rowIndex) {
        return paketList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return paketList.size();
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
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0 -> Integer.class;
            case 4 -> BigDecimal.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Paket paket = paketList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> paket.getId();
            case 1 -> paket.getKodePaket();
            case 2 -> paket.getNamaPaket();
            case 3 -> paket.getNamaKategori();
            case 4 -> paket.getHarga();
            case 5 -> paket.getSatuan();
            case 6 -> paket.isTersedia() ? "Tersedia" : "Tidak Tersedia";
            default -> null;
        };
    }
}