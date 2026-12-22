import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme;

import view.LoginFrame;

public class IkesCateringApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightFlatIJTheme());
        } catch (Exception ex) {
            System.err.println("Gagal mengatur tema FlatLaf");
        }

        // Warna tema: krem, merah, oranye
        UIManager.put("Panel.background", new java.awt.Color(0xFFF8F3));
        UIManager.put("Button.default.background", new java.awt.Color(0xC62828));
        UIManager.put("Button.default.foreground", java.awt.Color.WHITE);
        UIManager.put("TableHeader.background", new java.awt.Color(0xFFF0E0));
        UIManager.put("TableHeader.foreground", new java.awt.Color(0xC62828));

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}