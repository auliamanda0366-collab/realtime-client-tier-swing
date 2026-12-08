
package controller;

import javax.swing.JOptionPane;
import view.LoginFrame;
import view.DashboardFrame;

public class LoginController {

    private final LoginFrame loginFrame;

    public LoginController(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;

        loginFrame.getLoginButton().addActionListener(e -> login());
    }

    private void login() {
        String username = loginFrame.getUsernameField()
                .getText().trim();

        String password = new String(
                loginFrame.getPasswordField().getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    loginFrame,
                    "Username dan password harus diisi!"
            );
            return;
        }

        JOptionPane.showMessageDialog(
                loginFrame,
                "Login berhasil!"
        );

        DashboardFrame dashboard = new DashboardFrame();
        dashboard.setVisible(true);

        loginFrame.dispose();
    }
}
