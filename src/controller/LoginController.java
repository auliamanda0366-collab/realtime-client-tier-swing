
package controller;

import api.ApiClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javax.swing.JOptionPane;
import view.LoginFrame;
import view.DashboardFrame;

public class LoginController {

    private final LoginFrame loginFrame;
    private final ApiClient apiClient;

    public LoginController(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.apiClient = new ApiClient();

        this.loginFrame.getLoginButton()
                .addActionListener(e -> login());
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
                    "Username dan password harus diisi!",
                    "Login Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        loginFrame.getLoginButton().setEnabled(false);

        try {
            JsonObject input = new JsonObject();
            input.addProperty("username", username);
            input.addProperty("password", password);

            String response = apiClient.post(
                    "auth",
                    input.toString()
            );

            JsonObject result = JsonParser.parseString(response)
                    .getAsJsonObject();

            if (result.has("success")
                    && result.get("success").getAsBoolean()) {

                DashboardFrame dashboard = new DashboardFrame();

                dashboard.getLogoutButton().addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            dashboard,
                            "Apakah Anda yakin ingin logout?",
                            "Konfirmasi Logout",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        dashboard.dispose();

                        LoginFrame newLogin = new LoginFrame();
                        new LoginController(newLogin);
                        newLogin.setVisible(true);
                    }
                });

                dashboard.setVisible(true);
                loginFrame.dispose();

            } else {
                String message = result.has("message")
                        ? result.get("message").getAsString()
                        : "Login gagal.";

                JOptionPane.showMessageDialog(
                        loginFrame,
                        message,
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    loginFrame,
                    "Gagal menghubungi server PHP: "
                            + ex.getMessage(),
                    "Kesalahan Koneksi",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            loginFrame.getLoginButton().setEnabled(true);
        }
    }
}
