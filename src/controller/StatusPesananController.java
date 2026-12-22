package controller;

import api.PesananApiClient;
import realtime.RealtimeClient;
import view.StatusPesananFrame;

public class StatusPesananController {
    private final StatusPesananFrame frame;
    private final PesananApiClient api = new PesananApiClient();

    public StatusPesananController(StatusPesananFrame frame) {
        this.frame = frame;
        frame.filterCombo.addActionListener(e -> load());
        frame.refreshButton.addActionListener(e -> load());
        load();
        RealtimeClient.listen(frame, "pesanan_updated", this::load);
    }

    private void load() {
        String s = (String) frame.filterCombo.getSelectedItem();
        PesananComboLoader.load(frame, api, "SEMUA".equals(s) ? "" : s, page -> {
            frame.tableModel.setPesananList(page.items);
            frame.jumlahLabel.setText(page.total + " pesanan");
        });
    }
}
