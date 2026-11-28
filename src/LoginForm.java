import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.prefs.Preferences;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class LoginForm extends JFrame {
    private static final String PREF_USERNAME = "last_username";
    private static final String PREF_PASSWORD = "last_password";
    private static final Preferences PREFERENCES = Preferences.userNodeForPackage(LoginForm.class);

    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JCheckBox ingatSaya = new JCheckBox("Ingat Saya (Simpan Kata Sandi Otomatis)", true);
    private final JButton tombolMata = new JButton("Tampilkan");
    private final char echoChar = password.getEchoChar();

    public LoginForm() {
        setTitle("Masuk - Cuciin Aja");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(BrandLogoHelper.logoImage());
        JPanel root = new JPanel(new BorderLayout());
        root.add(BrandLogoHelper.createBrandPanel(), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout(0, 20));
        kanan.setBorder(BorderFactory.createEmptyBorder(42, 42, 34, 42));
        JLabel heading = new JLabel("Selamat datang kembali", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(24f));
        kanan.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 4, 12, 4));
        tambahField(form, 0, "Username", username);
        JPanel passwordPanel = new JPanel(new BorderLayout(6, 0));
        passwordPanel.add(password, BorderLayout.CENTER);
        tombolMata.addActionListener(event -> togglePasswordVisibility());
        passwordPanel.add(tombolMata, BorderLayout.EAST);
        tambahField(form, 1, "Password", passwordPanel);
        ingatSaya.setOpaque(false);
        GridBagConstraints checkboxConstraints = new GridBagConstraints();
        checkboxConstraints.gridx = 0;
        checkboxConstraints.gridy = 4;
        checkboxConstraints.gridwidth = 2;
        checkboxConstraints.anchor = GridBagConstraints.WEST;
        checkboxConstraints.insets = new Insets(3, 6, 8, 6);
        form.add(ingatSaya, checkboxConstraints);
        kanan.add(form, BorderLayout.CENTER);

        JButton login = new JButton("Masuk");
        login.addActionListener(event -> masuk());
        JButton register = new JButton("Daftar Akun Pelanggan");
        register.addActionListener(event -> new RegisterForm(this).setVisible(true));
        JButton lupa = new JButton("Lupa Kata Sandi?");
        lupa.setBorderPainted(false);
        lupa.setContentAreaFilled(false);
        lupa.addActionListener(event -> dialogLupaPassword());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        actions.add(login);
        actions.add(register);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(lupa, BorderLayout.SOUTH);
        kanan.add(bottom, BorderLayout.SOUTH);
        root.add(kanan, BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(login);
        muatKredensialTersimpan();
        pack();
        setSize(Math.max(840, getWidth()), Math.min(620, Math.max(540, getHeight())));
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void tambahField(JPanel panel, int row, String label, java.awt.Component input) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row * 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(9, 6, 3, 6);
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.gridy++;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(2, 6, 8, 6);
        input.setPreferredSize(new Dimension(input.getPreferredSize().width, 36));
        panel.add(input, constraints);
    }

    private void muatKredensialTersimpan() {
        String savedUsername = PREFERENCES.get(PREF_USERNAME, "");
        String savedPassword = PREFERENCES.get(PREF_PASSWORD, "");
        if (!savedUsername.isEmpty() || !savedPassword.isEmpty()) {
            username.setText(savedUsername);
            password.setText(savedPassword);
        }
    }

    private void togglePasswordVisibility() {
        boolean tampil = password.getEchoChar() != 0;
        password.setEchoChar(tampil ? (char) 0 : echoChar);
        tombolMata.setText(tampil ? "Sembunyikan" : "Tampilkan");
    }

    static void simpanKredensial(String namaPengguna, char[] kataSandi) {
        PREFERENCES.put(PREF_USERNAME, namaPengguna.trim());
        PREFERENCES.put(PREF_PASSWORD, new String(kataSandi));
    }

    private void simpanAtauHapusKredensial() {
        if (ingatSaya.isSelected())
            simpanKredensial(username.getText(), password.getPassword());
        else {
            PREFERENCES.remove(PREF_USERNAME);
            PREFERENCES.remove(PREF_PASSWORD);
        }
    }

    void isiKredensial(String namaPengguna, char[] kataSandi) {
        username.setText(namaPengguna);
        password.setText(new String(kataSandi));
        ingatSaya.setSelected(true);
    }

    public void bukaLogin() {
        setVisible(true);
        toFront();
        username.requestFocusInWindow();
    }

    private void masuk() {
        if (username.getText().trim().isEmpty() || password.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            UserSession session = AuthService.login(username.getText(), password.getPassword());
            if (session == null) {
                Object[] actions = { "Coba Lagi", "Lupa Kata Sandi?" };
                int choice = JOptionPane.showOptionDialog(this,
                        "Username atau password salah. Ingin memulihkan kata sandi?",
                        "Login Gagal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                        null, actions, actions[0]);
                if (choice == 1)
                    dialogLupaPassword();
                return;
            }
            simpanAtauHapusKredensial();
            dispose();
            new FormLaundry(session).setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat login: " + ex.getMessage()
                            + "\nPastikan database_migration.sql sudah dijalankan.",
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void dialogLupaPassword() {
        JTextField namaPengguna = new JTextField(username.getText(), 20);
        JTextField identitas = new JTextField(20);
        JPasswordField passwordBaru = new JPasswordField(20);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        tambahField(form, 0, "Username", namaPengguna);
        tambahField(form, 1, "Nama lengkap atau nomor HP", identitas);
        tambahField(form, 2, "Password baru (minimal 8 karakter)", passwordBaru);
        if (JOptionPane.showConfirmDialog(this, form, "Pulihkan Kata Sandi",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            return;
        try {
            char[] newPassword = passwordBaru.getPassword();
            if (!AuthService.resetPassword(namaPengguna.getText(), identitas.getText(), newPassword)) {
                JOptionPane.showMessageDialog(this,
                        "Data verifikasi tidak cocok dengan akun yang terdaftar.",
                        "Pemulihan Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }
            simpanKredensial(namaPengguna.getText(), newPassword);
            isiKredensial(namaPengguna.getText(), newPassword);
            JOptionPane.showMessageDialog(this,
                    "Password berhasil diperbarui dan disimpan untuk login berikutnya.",
                    "Pemulihan Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Pemulihan Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
