package view.tablemodel;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Promo;

public class PromoTableModel extends AbstractTableModel {
    private List<Promo> promoList = new ArrayList<>();
    private final String[] columnNames = { "ID", "Nama Promo", "Min. Porsi", "Tipe", "Nilai", "Bonus",
            "Mulai", "Selesai", "Status" };

    public void setPromoList(List<Promo> promoList) {
        this.promoList = promoList != null ? promoList : new ArrayList<>();
        fireTableDataChanged();
    }

    public Promo getPromoAt(int rowIndex) {
        return promoList.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return promoList.size();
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
        Promo promo = promoList.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> promo.getId();
            case 1 -> promo.getNamaPromo();
            case 2 -> promo.getMinPorsi();
            case 3 -> promo.getTipeDiskon();
            case 4 -> promo.getNilaiDiskon();
            case 5 -> promo.getBonusKeterangan();
            case 6 -> promo.getTanggalMulai();
            case 7 -> promo.getTanggalSelesai();
            case 8 -> promo.isAktif() ? "Aktif" : "Nonaktif";
            default -> null;
        };
    }
}