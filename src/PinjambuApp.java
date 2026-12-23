import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme;

import controller.LoginController;
import view.LoginFrame;

public class PinjambuApp {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                new FlatLightFlatIJTheme()
            );

        } catch (Exception e) {
            System.err.println("Gagal mengatur tema FlatLaf.");
        }

        SwingUtilities.invokeLater(() -> {

            LoginFrame frame = new LoginFrame();

            new LoginController(frame);

            frame.setVisible(true);
        });
    }
}