import view.LoginForm;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik masuk aplikasi GUI. Demo konsol Hari 1 ada di DemoPolymorphism. */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai tampilan bawaan Swing
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
