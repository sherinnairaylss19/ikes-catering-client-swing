package view;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;

import api.AuthApiClient;
import model.User;
import net.miginfocom.swing.MigLayout;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JButton loginButton = new JButton("Masuk");
    private final JButton bypassDevButton = new JButton("Masuk Mode Dev (Tanpa API)");

    private final AuthApiClient authApiClient = new AuthApiClient();

    public LoginFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new MigLayout("fill, insets 30", "[grow]", "[]15[]10[]20[]"));

        JLabel titleLabel = new JLabel("Ike's Catering POS");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));

        JLabel subtitleLabel = new JLabel("Silakan masuk menggunakan akun petugas / admin");

        JPanel formPanel = new JPanel(new MigLayout("fillx", "[right]15[grow]", "[]12[]"));
        formPanel.add(new JLabel("Username"), "");
        formPanel.add(usernameField, "growx, wrap");
        formPanel.add(new JLabel("Password"), "");
        formPanel.add(passwordField, "growx");

        loginButton.setBackground(UIManager.getColor("Button.default.background"));
        loginButton.setForeground(UIManager.getColor("Button.default.foreground"));
        loginButton.setFont(loginButton.getFont().deriveFont(Font.BOLD));

        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        bypassDevButton.addActionListener(e -> {
            User devUser = new User();
            devUser.setUsername("ketua_dev");
            devUser.setNamaLengkap("Ketua Tim (Dev)");
            devUser.setRole("ADMIN");
            openMainFrame(devUser);
        });

        JPanel actionPanel = new JPanel(new MigLayout("right", "[]10[]"));
        actionPanel.add(bypassDevButton);
        actionPanel.add(loginButton);

        add(titleLabel, "wrap");
        add(subtitleLabel, "wrap");
        add(formPanel, "growx, wrap");
        add(actionPanel, "right");

        pack();
        setMinimumSize(new Dimension(440, 290));
        setLocationRelativeTo(null);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authApiClient.login(username, password);
            openMainFrame(user);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Login gagal: " + ex.getMessage() + "\nGunakan 'Masuk Mode Dev' jika backend belum aktif.",
                    "Error Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openMainFrame(User user) {
        MainFrame mainFrame = new MainFrame(user);
        mainFrame.setVisible(true);
        dispose();
    }
}