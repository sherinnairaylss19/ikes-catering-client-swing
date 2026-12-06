package view;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;

import net.miginfocom.swing.MigLayout;
import view.tablemodel.PesananTableModel;

public class PesananFrame extends JFrame {

    private final JTextField searchField = new JTextField(20);
    private final JComboBox<String> statusFilterCombo = new JComboBox<>(
            new String[] { "SEMUA", "MENUNGGU", "DIPROSES", "DIKIRIM", "SELESAI", "DIBATALKAN" });
    private final JComboBox<String> statusBaruCombo = new JComboBox<>(
            new String[] { "MENUNGGU", "DIPROSES", "DIKIRIM", "SELESAI", "DIBATALKAN" });
    private final JButton cariButton = new JButton("Cari");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton ubahStatusButton = new JButton("Ubah Status");
    private final JButton lihatStrukButton = new JButton("Lihat Struk");
    private final JButton prevButton = new JButton("< Sebelumnya");
    private final JButton nextButton = new JButton("Berikutnya >");
    private final JLabel pageLabel = new JLabel("Halaman 1");
    private final JLabel totalRecordsLabel = new JLabel("0 Pesanan");

    private final JTable pesananTable = new JTable();
    private final PesananTableModel pesananTableModel = new PesananTableModel();
    private final JProgressBar progressBar = new JProgressBar();

    public PesananFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Riwayat & Status Pesanan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[]10[]10[grow]10[]10[]"));

        pesananTable.setModel(pesananTableModel);
        progressBar.setStringPainted(true);

        add(new JLabel("Riwayat Pesanan"), "wrap");
        add(createFilterPanel(), "growx, wrap");
        add(new JScrollPane(pesananTable), "grow, wrap");
        add(createBottomPanel(), "growx, wrap");
        add(progressBar, "growx, h 20!");

        pack();
        setMinimumSize(new Dimension(1100, 600));
        setLocationRelativeTo(null);
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new MigLayout("insets 0", "[]8[]15[]8[]8[]8[]"));
        panel.add(new JLabel("Cari:"));
        panel.add(searchField);
        panel.add(new JLabel("Status:"));
        panel.add(statusFilterCombo);
        cariButton.setBackground(UIManager.getColor("Button.default.background"));
        cariButton.setForeground(UIManager.getColor("Button.default.foreground"));
        cariButton.setFont(cariButton.getFont().deriveFont(Font.BOLD));
        panel.add(cariButton);
        panel.add(refreshButton);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new MigLayout("insets 0, fillx", "[]8[]8[]push[]8[]8[]8[]"));
        panel.add(statusBaruCombo);
        panel.add(ubahStatusButton);
        panel.add(lihatStrukButton);
        panel.add(totalRecordsLabel);
        panel.add(prevButton);
        panel.add(pageLabel);
        panel.add(nextButton);
        return panel;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public JComboBox<String> getStatusFilterCombo() {
        return statusFilterCombo;
    }

    public JComboBox<String> getStatusBaruCombo() {
        return statusBaruCombo;
    }

    public JButton getCariButton() {
        return cariButton;
    }

    public JButton getRefreshButton() {
        return refreshButton;
    }

    public JButton getUbahStatusButton() {
        return ubahStatusButton;
    }

    public JButton getLihatStrukButton() {
        return lihatStrukButton;
    }

    public JButton getPrevButton() {
        return prevButton;
    }

    public JButton getNextButton() {
        return nextButton;
    }

    public JLabel getPageLabel() {
        return pageLabel;
    }

    public JLabel getTotalRecordsLabel() {
        return totalRecordsLabel;
    }

    public JTable getPesananTable() {
        return pesananTable;
    }

    public PesananTableModel getPesananTableModel() {
        return pesananTableModel;
    }

    public JProgressBar getProgressBar() {
        return progressBar;
    }
}