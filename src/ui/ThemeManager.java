package ui;

import java.awt.Color;
import java.awt.Font;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

/** Shared red-orange visual language for all Swing windows and dialogs. */
public final class ThemeManager {
    // Main palette: warm red, vibrant orange, and warm neutral surfaces.
    public static final Color SIDEBAR = new Color(137, 29, 35);       // #891D23
    public static final Color SIDEBAR_HOVER = new Color(168, 45, 38); // #A82D26
    public static final Color PRIMARY = new Color(211, 47, 47);       // #D32F2F
    public static final Color PRIMARY_DARK = new Color(183, 28, 28);  // #B71C1C
    public static final Color ACCENT = new Color(245, 124, 0);        // #F57C00
    public static final Color ACCENT_DARK = new Color(230, 81, 0);    // #E65100

    public static final Color CANVAS = new Color(255, 248, 243);      // #FFF8F3
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(63, 41, 37);           // #3F2925
    public static final Color MUTED = new Color(141, 119, 112);       // #8D7770
    public static final Color BORDER = new Color(240, 216, 206);      // #F0D8CE
    public static final Color SOFT_RED = new Color(252, 232, 230);    // #FCE8E6
    public static final Color SOFT_ORANGE = new Color(255, 240, 224);// #FFF0E0
    public static final Color PALE_ORANGE = new Color(255, 247, 237);// #FFF7ED

    private ThemeManager() {
    }

    public static void setup() {
        try {
            FlatLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("FlatLaf tidak dapat diaktifkan: " + ex.getMessage());
        }

        Font base = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("defaultFont", base);
        UIManager.put("Panel.background", CANVAS);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 11);
        UIManager.put("TextComponent.arc", 9);
        UIManager.put("ProgressBar.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", new Color(245, 124, 0, 105));
        UIManager.put("Button.default.background", PRIMARY);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.hoverBackground", new Color(220, 63, 52));
        UIManager.put("Button.background", SOFT_ORANGE);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("Table.rowHeight", 34);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", SOFT_RED);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.alternateRowColor", PALE_ORANGE);
        UIManager.put("TableHeader.background", SOFT_ORANGE);
        UIManager.put("TableHeader.foreground", PRIMARY_DARK);
        UIManager.put("ProgressBar.foreground", ACCENT);
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.underlineColor", PRIMARY);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("TabbedPane.showTabSeparators", true);
    }
}
