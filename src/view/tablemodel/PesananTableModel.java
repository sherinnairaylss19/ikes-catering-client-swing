package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Pesanan;

public class PesananTableModel extends AbstractTableModel {
    private List<Pesanan> pesananList = new ArrayList<>();
    private final String[] columnNames = { "Kode", "Pelanggan", "Tgl Pesan", "Tgl Acara", "Porsi",
            "Total Bayar", "Metode", "Status" };

    public void setPesananList(List<Pesanan> pesananList) {
        this.pesananList = pesananList != null ? pesananList : new ArrayList<>();
        fireTableDataChanged();
    }

    public Pesanan getPesananAt(int rowIndex) {
        return pesananList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return pesananList.size();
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
        Pesanan p = pesananList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> p.getKodePesanan();
            case 1 -> p.getNamaPelanggan();
            case 2 -> p.getTanggalPesan();
            case 3 -> p.getTanggalAcara();
            case 4 -> p.getTotalPorsi();
            case 5 -> p.getTotalBayar();
            case 6 -> p.getNamaMetode();
            case 7 -> p.getStatusPesanan();
            default -> null;
        };
    }
}