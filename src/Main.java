import java.io.IOException;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            UIManager.put("Button.arc", 14);
            UIManager.put("Component.arc", 10);
            BrandLogoHelper.ensureLogoExists();
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                | UnsupportedLookAndFeelException | IOException ex) {
            throw new IllegalStateException("Tampilan CUCIIN AJA gagal disiapkan.", ex);
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
