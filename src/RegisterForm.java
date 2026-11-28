import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class RegisterForm extends JDialog {
    private final LoginForm loginForm;
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JTextField namaLengkap = new JTextField(20);
    private final JTextField noHp = new JTextField(20);
    private final JTextField alamat = new JTextField(20);

    public RegisterForm(LoginForm loginForm) {
        super(loginForm, "Daftar Akun - Cuciin Aja", true);
        this.loginForm = loginForm;
        JPanel root = new JPanel(new BorderLayout());
        root.add(BrandLogoHelper.createBrandPanel(), BorderLayout.WEST);
        JPanel kanan = new JPanel(new BorderLayout(0, 8));
        kanan.setBorder(BorderFactory.createEmptyBorder(20, 28, 16, 28));
        JLabel heading = new JLabel("Buat akun pelanggan", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(22f));
        kanan.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        tambahField(form, 0, "Username", username);
        tambahField(form, 1, "Password (minimal 8 karakter)", password);
        tambahField(form, 2, "Nama lengkap", namaLengkap);
        tambahField(form, 3, "Nomor HP", noHp);
        tambahField(form, 4, "Alamat", alamat);
        kanan.add(form, BorderLayout.CENTER);

        JButton simpan = new JButton("Daftar");
        simpan.addActionListener(event -> daftar());
        JButton batal = new JButton("Batal");
        batal.addActionListener(event -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        actions.add(simpan);
        actions.add(batal);
        kanan.add(actions, BorderLayout.SOUTH);
        root.add(kanan, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(simpan);
        pack();
        setSize(Math.max(840, getWidth()), Math.min(620, Math.max(560, getHeight())));
        setResizable(false);
        setLocationRelativeTo(loginForm);
    }

    private void tambahField(JPanel panel, int row, String label, java.awt.Component input) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row * 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(5, 6, 2, 6);
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 0;
        constraints.gridy++;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(2, 6, 5, 6);
        input.setPreferredSize(new Dimension(input.getPreferredSize().width, 34));
        panel.add(input, constraints);
    }

    private void daftar() {
        if (username.getText().trim().isEmpty() || namaLengkap.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan nama lengkap wajib diisi.");
            return;
        }
        char[] kataSandi = password.getPassword();
        try {
            AuthService.register(username.getText(), kataSandi,
                    namaLengkap.getText(), noHp.getText(), alamat.getText());
            LoginForm.simpanKredensial(username.getText(), kataSandi);
            loginForm.isiKredensial(username.getText(), kataSandi);
            JOptionPane.showMessageDialog(this,
                    "Akun pelanggan berhasil dibuat. Username dan password sudah diisi otomatis.");
            dispose();
            loginForm.bukaLogin();
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pendaftaran Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
