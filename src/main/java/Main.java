import view.LoginForm;

import javax.swing.JOptionPane;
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
        // Jaring pengaman Q1: kesalahan tak terduga tampil ramah, aplikasi tidak mati diam-diam
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> JOptionPane.showMessageDialog(null,
                "Terjadi kesalahan tak terduga: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE));
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
