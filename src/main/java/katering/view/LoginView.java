package katering.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import katering.controller.LoginController;
import katering.model.User;
import katering.util.DatabaseInitializer;

import java.util.function.Consumer;

/**
 * Layar login aplikasi SIKAT.
 */
public class LoginView {

    private final LoginController controller = new LoginController();
    private final Consumer<User> onLoginSuccess;

    public LoginView(Consumer<User> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    public Parent createView() {
        StackPane root = new StackPane();
        root.getStyleClass().add("login-bg");

        VBox card = new VBox(14);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(400);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        card.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label("SIKAT");
        lblTitle.getStyleClass().add("app-title");

        Label lblSubtitle = new Label("Sistem Informasi Katering");
        lblSubtitle.getStyleClass().add("app-subtitle");

        VBox headerBox = new VBox(2, lblTitle, lblSubtitle);
        headerBox.setPadding(new Insets(0, 0, 8, 0));

        Label lblUser = new Label("Username");
        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Masukkan username");

        Label lblPass = new Label("Password");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Masukkan password");

        Label lblError = new Label();
        lblError.getStyleClass().add("error-label");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnLogin = new Button("Masuk");
        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setDefaultButton(true);

        Runnable handleLogin = () -> {
            lblError.setVisible(false);
            lblError.setManaged(false);
            try {
                User user = controller.prosesLogin(txtUsername.getText(), txtPassword.getText());
                onLoginSuccess.accept(user);
            } catch (IllegalArgumentException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
                txtPassword.clear();
                txtPassword.requestFocus();
            } catch (Exception ex) {
                lblError.setText("Terjadi kesalahan sistem: " + ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
            }
        };

        btnLogin.setOnAction(e -> handleLogin.run());

        card.getChildren().addAll(headerBox);

        if (DatabaseInitializer.isAdminBawaanBaruDibuat()) {
            Label lblInfoSeed = new Label(
                    "Akun admin bawaan baru dibuat (admin / admin123). " +
                    "Segera ganti password setelah masuk melalui menu Kelola Akun Pengguna."
            );
            lblInfoSeed.getStyleClass().add("info-banner");
            lblInfoSeed.setWrapText(true);
            lblInfoSeed.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().add(lblInfoSeed);
        }

        card.getChildren().addAll(lblUser, txtUsername, lblPass, txtPassword, lblError, btnLogin);
        root.getChildren().add(card);
        return root;
    }
}
