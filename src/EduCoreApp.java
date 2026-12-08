
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme;
import controller.LoginController;
import view.LoginFrame;

public class EduCoreApp {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                new FlatLightFlatIJTheme()
            );
        } catch (Exception e) {
            System.err.println("Gagal mengatur tema.");
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            new LoginController(frame);
            frame.setVisible(true);
        });
    }
}
