package controller;

import api.PesananApiClient;
import model.Pesanan;
import view.StrukFrame;

public class StrukController {
    private final StrukFrame frame;
    private final PesananApiClient api = new PesananApiClient();

    public StrukController(StrukFrame frame) {
        this.frame = frame;
        frame.refreshButton.addActionListener(e -> load());
        frame.tampilkanButton.addActionListener(e -> PesananComboLoader.struk(frame, api,
                (Pesanan) frame.pesananCombo.getSelectedItem()));
        load();
    }

    private void load() {
        PesananComboLoader.load(frame, api, "", page -> {
            PesananComboLoader.isi(frame.pesananCombo, page.items);
            frame.infoLabel.setText(page.items.size() + " pesanan terbaru dimuat.");
        });
    }
}
