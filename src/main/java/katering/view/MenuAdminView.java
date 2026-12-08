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
 * Kerangka menu utama untuk peran ADMIN menggunakan BorderPane dengan sidebar VBox.
 */
public class MenuAdminView {

    private final User user;
    private final Runnable onLogout;
    private final StackPane contentArea = new StackPane();

    public MenuAdminView(User user, Runnable onLogout) {
        this.user = user;
        this.onLogout = onLogout;
    }

    public Parent createView() {
        BorderPane root = new BorderPane();

        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");

        Label brand = new Label("SIKAT");
        brand.getStyleClass().add("sidebar-brand");

        Label userInfo = new Label("Admin: " + user.getUsername());
        userInfo.getStyleClass().add("sidebar-user");
        userInfo.setPadding(new Insets(0, 0, 16, 0));

        Button btnBahan = new Button("Kelola Bahan Baku");
        Button btnMenu = new Button("Kelola Menu dan Resep");
        Button btnAkun = new Button("Kelola Akun Pengguna");
        Button btnPelunasan = new Button("Pelunasan dan Arsip Cetak");
        Button btnLaporan = new Button("Laporan Pendapatan");
        Button btnKeluar = new Button("Keluar");

        List<Button> menuButtons = List.of(btnBahan, btnMenu, btnAkun, btnPelunasan, btnLaporan);
        for (Button btn : menuButtons) {
            btn.getStyleClass().add("sidebar-btn");
        }
        btnKeluar.getStyleClass().add("sidebar-btn-logout");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                brand, userInfo,
                btnBahan, btnMenu, btnAkun, btnPelunasan, btnLaporan,
                spacer, btnKeluar
        );

        contentArea.setPadding(new Insets(20));

        btnBahan.setOnAction(e -> {
            setActiveButton(menuButtons, btnBahan);
            setContent(new BahanBakuView().createView());
        });
        btnMenu.setOnAction(e -> {
            setActiveButton(menuButtons, btnMenu);
            setContent(new MenuResepView().createView());
        });
        btnAkun.setOnAction(e -> {
            setActiveButton(menuButtons, btnAkun);
            setContent(new KelolaAkunView().createView());
        });
        btnPelunasan.setOnAction(e -> {
            setActiveButton(menuButtons, btnPelunasan);
            setContent(new PelunasanArsipView().createView());
        });
        btnLaporan.setOnAction(e -> {
            setActiveButton(menuButtons, btnLaporan);
            setContent(new LaporanPendapatanView().createView());
        });
        btnKeluar.setOnAction(e -> {
            if (DialogUtil.konfirmasi("Konfirmasi Keluar", "Apakah Anda yakin ingin keluar dari aplikasi?")) {
                onLogout.run();
            }
        });

        // Tampilkan fitur pertama secara bawaan
        btnBahan.fire();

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
