package katering.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Utilitas dialog JavaFX dengan label tombol berbahasa Indonesia.
 */
public class DialogUtil {

    private static final ButtonType BTN_TUTUP = new ButtonType("Tutup", ButtonBar.ButtonData.OK_DONE);
    private static final ButtonType BTN_YA = new ButtonType("Ya", ButtonBar.ButtonData.YES);
    private static final ButtonType BTN_BATAL = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);

    private DialogUtil() {
    }

    public static void info(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, pesan, BTN_TUTUP);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void error(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.ERROR, pesan, BTN_TUTUP);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void peringatan(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING, pesan, BTN_TUTUP);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, BTN_YA, BTN_BATAL);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == BTN_YA;
    }
}
