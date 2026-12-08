package katering.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import katering.controller.MenuResepController;
import katering.model.BahanBaku;
import katering.model.Menu;
import katering.model.ResepItem;
import katering.util.DialogUtil;
import katering.util.FormatUtil;

import java.util.ArrayList;

/**
 * Layar Kelola Menu dan Resep untuk Admin.
 */
public class MenuResepView {

    private final MenuResepController controller = new MenuResepController();
    private final ObservableList<Menu> menuList = FXCollections.observableArrayList();
    private final ObservableList<ResepItem> resepList = FXCollections.observableArrayList();
    private final ObservableList<BahanBaku> bahanAktifList = FXCollections.observableArrayList();
    private Menu menuDipilih = null;

    public Node createView() {
        VBox root = new VBox(16);

        Label title = new Label("Kelola Menu dan Resep");
        title.getStyleClass().add("page-title");

        HBox mainSplit = new HBox(16);
        VBox.setVgrow(mainSplit, Priority.ALWAYS);

        // Panel Kiri: Daftar Menu
        VBox leftCard = new VBox(10);
        leftCard.getStyleClass().add("card");
        leftCard.setPrefWidth(420);
        HBox.setHgrow(leftCard, Priority.SOMETIMES);

        Label lblDaftar = new Label("Daftar Menu");
        lblDaftar.getStyleClass().add("section-title");

        TableView<Menu> tblMenu = new TableView<>(menuList);
        tblMenu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tblMenu, Priority.ALWAYS);

        TableColumn<Menu, String> colNamaMenu = new TableColumn<>("Nama Menu");
        colNamaMenu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));

        TableColumn<Menu, String> colHarga = new TableColumn<>("Harga / Porsi");
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getHarga())));

        TableColumn<Menu, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAktif() ? "Aktif" : "Nonaktif"));

        tblMenu.getColumns().addAll(colNamaMenu, colHarga, colStatus);

        Button btnMenuBaru = new Button("Menu Baru");
        btnMenuBaru.getStyleClass().add("btn-primary");

        Button btnToggleAktif = new Button("Nonaktifkan");
        btnToggleAktif.getStyleClass().add("btn-danger");
        btnToggleAktif.setDisable(true);

        leftCard.getChildren().addAll(lblDaftar, tblMenu, new HBox(8, btnMenuBaru, btnToggleAktif));

        // Panel Kanan: Form Menu & Resep
        VBox rightCard = new VBox(12);
        rightCard.getStyleClass().add("card");
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        Label lblFormTitle = new Label("Form Menu Baru");
        lblFormTitle.getStyleClass().add("section-title");

        TextField txtNamaMenu = new TextField();
        txtNamaMenu.setPromptText("Contoh: Nasi Box Ayam Bakar");

        TextField txtHarga = new TextField();
        txtHarga.setPromptText("Contoh: 25000");

        HBox menuFields = new HBox(12,
                new VBox(4, new Label("Nama Menu"), txtNamaMenu),
                new VBox(4, new Label("Harga per Porsi (Rp)"), txtHarga)
        );
        HBox.setHgrow(menuFields.getChildren().get(0), Priority.ALWAYS);

        Label lblResepTitle = new Label("Komposisi Resep (per 1 Porsi)");
        lblResepTitle.getStyleClass().add("section-title");

        ComboBox<BahanBaku> cmbBahan = new ComboBox<>(bahanAktifList);
        cmbBahan.setPromptText("Pilih bahan baku aktif");
        cmbBahan.setPrefWidth(220);

        Label lblTakaran = new Label("Takaran per porsi");
        TextField txtTakaran = new TextField();
        txtTakaran.setPromptText("Contoh: 0.15");
        txtTakaran.setPrefWidth(110);

        cmbBahan.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                lblTakaran.setText("Takaran per porsi (" + newVal.getSatuan() + ")");
            } else {
                lblTakaran.setText("Takaran per porsi");
            }
        });

        Button btnTambahBahan = new Button("Tambah Bahan");
        btnTambahBahan.getStyleClass().add("btn-secondary");

        HBox resepInputRow = new HBox(10,
                new VBox(4, new Label("Bahan Baku"), cmbBahan),
                new VBox(4, lblTakaran, txtTakaran),
                new VBox(4, new Label(" "), btnTambahBahan)
        );

        TableView<ResepItem> tblResep = new TableView<>(resepList);
        tblResep.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tblResep, Priority.ALWAYS);

        TableColumn<ResepItem, String> colBahan = new TableColumn<>("Bahan Baku");
        colBahan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaBahan()));

        TableColumn<ResepItem, String> colTakaran = new TableColumn<>("Takaran / Porsi");
        colTakaran.setCellValueFactory(c -> new SimpleStringProperty(
                FormatUtil.formatDesimal(c.getValue().getTakaranPerPorsi()) + " " + c.getValue().getSatuanBahan()
        ));

        tblResep.getColumns().addAll(colBahan, colTakaran);

        Button btnHapusBahan = new Button("Hapus Bahan Terpilih");
        btnHapusBahan.getStyleClass().add("btn-danger");
        btnHapusBahan.setDisable(true);

        tblResep.getSelectionModel().selectedItemProperty().addListener((obs, o, n) ->
                btnHapusBahan.setDisable(n == null));

        Button btnSimpanMenu = new Button("Simpan Menu & Resep");
        btnSimpanMenu.getStyleClass().add("btn-success");

        HBox rightBottomBar = new HBox(10, btnHapusBahan, btnSimpanMenu);
        rightCard.getChildren().addAll(lblFormTitle, menuFields, lblResepTitle, resepInputRow, tblResep, rightBottomBar);

        Runnable resetForm = () -> {
            menuDipilih = null;
            lblFormTitle.setText("Form Menu Baru");
            txtNamaMenu.clear();
            txtHarga.clear();
            resepList.clear();
            cmbBahan.getSelectionModel().clearSelection();
            txtTakaran.clear();
            tblMenu.getSelectionModel().clearSelection();
        };

        Runnable refreshData = () -> {
            try {
                menuList.setAll(controller.muatSemuaMenu());
                bahanAktifList.setAll(controller.muatBahanAktif());
            } catch (Exception ex) {
                DialogUtil.error("Gagal Memuat Data", ex.getMessage());
            }
        };

        tblMenu.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            btnToggleAktif.setDisable(newVal == null);
            if (newVal != null) {
                if (newVal.isAktif()) {
                    btnToggleAktif.setText("Nonaktifkan");
                    btnToggleAktif.getStyleClass().setAll("btn-danger");
                } else {
                    btnToggleAktif.setText("Aktifkan Kembali");
                    btnToggleAktif.getStyleClass().setAll("btn-success");
                }
                menuDipilih = newVal;
                lblFormTitle.setText("Ubah Menu: " + newVal.getNama());
                txtNamaMenu.setText(newVal.getNama());
                txtHarga.setText(String.valueOf(newVal.getHarga()));
                try {
                    resepList.setAll(controller.muatResepMenu(newVal.getId()));
                } catch (Exception ex) {
                    DialogUtil.error("Gagal Memuat Resep", ex.getMessage());
                }
            }
        });

        btnMenuBaru.setOnAction(e -> resetForm.run());

        btnTambahBahan.setOnAction(e -> {
            BahanBaku bahan = cmbBahan.getValue();
            if (bahan == null) {
                DialogUtil.peringatan("Validasi", "Pilih bahan baku terlebih dahulu.");
                return;
            }
            for (ResepItem item : resepList) {
                if (item.getIdBahan() == bahan.getId()) {
                    DialogUtil.peringatan("Validasi", "Bahan '" + bahan.getNama() + "' sudah ada di resep.");
                    return;
                }
            }
            double takaran;
            try {
                takaran = Double.parseDouble(txtTakaran.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                DialogUtil.peringatan("Validasi", "Takaran harus berupa angka yang valid.");
                return;
            }
            if (takaran <= 0) {
                DialogUtil.peringatan("Validasi", "Takaran harus lebih dari 0.");
                return;
            }
            resepList.add(new ResepItem(0, bahan.getId(), bahan.getNama(), bahan.getSatuan(), takaran));
            cmbBahan.getSelectionModel().clearSelection();
            txtTakaran.clear();
        });

        btnHapusBahan.setOnAction(e -> {
            ResepItem selected = tblResep.getSelectionModel().getSelectedItem();
            if (selected != null) {
                resepList.remove(selected);
            }
        });

        btnSimpanMenu.setOnAction(e -> {
            long harga;
            try {
                harga = Long.parseLong(txtHarga.getText().trim());
            } catch (NumberFormatException ex) {
                DialogUtil.peringatan("Validasi", "Harga menu harus berupa angka bulat positif.");
                return;
            }
            Menu menu = new Menu();
            if (menuDipilih != null) {
                menu.setId(menuDipilih.getId());
                menu.setAktif(menuDipilih.isAktif());
            } else {
                menu.setAktif(true);
            }
            menu.setNama(txtNamaMenu.getText());
            menu.setHarga(harga);

            try {
                controller.simpanMenuDanResep(menu, new ArrayList<>(resepList));
                DialogUtil.info("Berhasil", "Menu dan resep berhasil disimpan.");
                resetForm.run();
                refreshData.run();
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        btnToggleAktif.setOnAction(e -> {
            Menu selected = tblMenu.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            boolean targetAktif = !selected.isAktif();
            String aksi = targetAktif ? "mengaktifkan kembali" : "menonaktifkan";
            if (!DialogUtil.konfirmasi("Konfirmasi", "Apakah Anda yakin ingin " + aksi + " menu '" + selected.getNama() + "'?")) {
                return;
            }
            try {
                controller.ubahStatusAktif(selected.getId(), targetAktif);
                DialogUtil.info("Berhasil", "Status menu berhasil diperbarui.");
                resetForm.run();
                refreshData.run();
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        mainSplit.getChildren().addAll(leftCard, rightCard);
        root.getChildren().addAll(title, mainSplit);
        refreshData.run();
        return root;
    }
}
