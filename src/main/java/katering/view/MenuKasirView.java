package katering.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import katering.model.User;
import katering.util.DialogUtil;

import java.util.List;

/**
 * Kerangka menu utama untuk peran KASIR menggunakan BorderPane dengan sidebar VBox.
 */
public class MenuKasirView {

    private final User user;
    private final Runnable onLogout;
    private final StackPane contentArea = new StackPane();

    public MenuKasirView(User user, Runnable onLogout) {
        this.user = user;
        this.onLogout = onLogout;
    }

    public Parent createView() {
        BorderPane root = new BorderPane();

        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");

        Label brand = new Label("SIKAT");
        brand.getStyleClass().add("sidebar-brand");

        Label userInfo = new Label("Kasir: " + user.getUsername());
        userInfo.getStyleClass().add("sidebar-user");
        userInfo.setPadding(new Insets(0, 0, 16, 0));

        Button btnPesanan = new Button("Input Pesanan & DP");
        Button btnPelunasan = new Button("Pelunasan & Arsip Cetak");
        Button btnProduksi = new Button("Rekap Produksi & Bahan");
        Button btnKeluar = new Button("Keluar");

        List<Button> menuButtons = List.of(btnPesanan, btnPelunasan, btnProduksi);
        for (Button btn : menuButtons) {
            btn.getStyleClass().add("sidebar-btn");
        }
        btnKeluar.getStyleClass().add("sidebar-btn-logout");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                brand, userInfo,
                btnPesanan, btnPelunasan, btnProduksi,
                spacer, btnKeluar
        );

        contentArea.setPadding(new Insets(20));

        btnPesanan.setOnAction(e -> {
            setActiveButton(menuButtons, btnPesanan);
            setContent(new InputPesananView().createView());
        });
        btnPelunasan.setOnAction(e -> {
            setActiveButton(menuButtons, btnPelunasan);
            setContent(new PelunasanArsipView().createView());
        });
        btnProduksi.setOnAction(e -> {
            setActiveButton(menuButtons, btnProduksi);
            setContent(new RekapProduksiView().createView());
        });
        btnKeluar.setOnAction(e -> {
            if (DialogUtil.konfirmasi("Konfirmasi Keluar", "Apakah Anda yakin ingin keluar dari aplikasi?")) {
                onLogout.run();
            }
        });

        // Tampilkan fitur pertama secara bawaan
        btnPesanan.fire();

        root.setLeft(sidebar);
        root.setCenter(contentArea);
        return root;
    }

    private void setActiveButton(List<Button> buttons, Button active) {
        for (Button btn : buttons) {
            btn.getStyleClass().remove("sidebar-btn-active");
        }
        active.getStyleClass().add("sidebar-btn-active");
    }

    private void setContent(Node node) {
        contentArea.getChildren().setAll(node);
    }

    private Node createPlaceholder(String judul) {
        VBox box = new VBox(10);
        box.getStyleClass().add("card");
        Label lbl = new Label(judul);
        lbl.getStyleClass().add("page-title");
        box.getChildren().addAll(lbl, new Label("Layar " + judul + " sedang disiapkan."));
        return box;
    }
}
