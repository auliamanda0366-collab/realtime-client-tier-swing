import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme;

import view.PinjambuFrame;

public class PinjambuApp {

    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(
                    new FlatLightFlatIJTheme()
            );

        } catch (Exception ex) {

            System.err.println(
                    "Gagal mengatur tema FlatLaf"
            );
        }

        SwingUtilities.invokeLater(() -> {

            PinjambuFrame frame =
                    new PinjambuFrame();

            frame.setVisible(true);

        });
    }
}