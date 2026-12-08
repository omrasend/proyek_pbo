package katering;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import katering.model.User;
import katering.service.AuthService;
import katering.util.DatabaseInitializer;
import katering.view.LoginView;
import katering.view.MenuAdminView;
import katering.view.MenuKasirView;

import java.net.URL;

/**
 * Kelas utama aplikasi JavaFX SIKAT (Sistem Informasi Katering).
 */
public class Main extends Application {

    private static boolean demoMode = false;
    private Stage primaryStage;

    public static boolean isDemoMode() {
        return demoMode;
    }

    public static void main(String[] args) {
        if (args != null) {
            for (String arg : args) {
                if ("--demo".equalsIgnoreCase(arg)) {
                    demoMode = true;
                    break;
                }
            }
        }
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        DatabaseInitializer.initialize();
        if (demoMode) {
            DatabaseInitializer.seedDemoDataJikaKosong();
        }

        primaryStage.setTitle("SIKAT - Sistem Informasi Katering");
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(640);

        tampilkanLogin();
        primaryStage.show();
    }

    private void tampilkanLogin() {
        LoginView loginView = new LoginView(this::onLoginSukses);
        gantiScene(loginView.createView(), 960, 640);
    }

    private void onLoginSukses(User user) {
        if (user.isAdmin()) {
            MenuAdminView adminView = new MenuAdminView(user, this::onLogout);
            gantiScene(adminView.createView(), 1150, 720);
        } else {
            MenuKasirView kasirView = new MenuKasirView(user, this::onLogout);
            gantiScene(kasirView.createView(), 1150, 720);
        }
    }

    private void onLogout() {
        AuthService.logout();
        tampilkanLogin();
    }

    private void gantiScene(Parent root, double width, double height) {
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root, width, height);
            URL cssUrl = getClass().getResource("/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
            primaryStage.setWidth(width);
            primaryStage.setHeight(height);
            primaryStage.centerOnScreen();
        }
    }
}
