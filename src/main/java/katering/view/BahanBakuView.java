package katering.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import katering.controller.BahanBakuController;
import katering.model.BahanBaku;
import katering.util.DialogUtil;

/**
 * Layar Kelola Bahan Baku untuk Admin.
 */
public class BahanBakuView {

    private final BahanBakuController controller = new BahanBakuController();
    private final ObservableList<BahanBaku> data = FXCollections.observableArrayList();
    private BahanBaku bahanDipilih = null;

    public Node createView() {
        VBox root = new VBox(16);

        Label title = new Label("Kelola Bahan Baku");
        title.getStyleClass().add("page-title");

        // Form Tambah / Ubah
        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("card");

        Label formTitle = new Label("Tambah / Ubah Bahan Baku");
        formTitle.getStyleClass().add("section-title");

        TextField txtNama = new TextField();
        txtNama.setPromptText("Nama bahan baku (misal: Beras)");
        txtNama.setPrefWidth(260);

        TextField txtSatuan = new TextField();
        txtSatuan.setPromptText("Satuan (misal: kg, liter, butir)");
        txtSatuan.setPrefWidth(180);

        Label lblSatuanHint = new Label();
        lblSatuanHint.getStyleClass().add("app-subtitle");

        Button btnSimpan = new Button("Tambah");
        btnSimpan.getStyleClass().add("btn-primary");

        Button btnBatal = new Button("Batal");
        btnBatal.getStyleClass().add("btn-secondary");
        btnBatal.setVisible(false);
        btnBatal.setManaged(false);

        HBox formRow = new HBox(10,
                new VBox(4, new Label("Nama Bahan"), txtNama),
                new VBox(4, new Label("Satuan Ukur"), txtSatuan),
                new VBox(4, new Label(" "), new HBox(8, btnSimpan, btnBatal))
        );
        formCard.getChildren().addAll(formTitle, formRow, lblSatuanHint);

        // Tabel Bahan Baku
        TableView<BahanBaku> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<BahanBaku, String> colNama = new TableColumn<>("Nama Bahan Baku");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));

        TableColumn<BahanBaku, String> colSatuan = new TableColumn<>("Satuan");
        colSatuan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSatuan()));

        TableColumn<BahanBaku, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAktif() ? "Aktif" : "Nonaktif"));

        table.getColumns().addAll(colNama, colSatuan, colStatus);

        Button btnUbah = new Button("Ubah Terpilih");
        btnUbah.getStyleClass().add("btn-warning");
        btnUbah.setDisable(true);

        Button btnToggleAktif = new Button("Nonaktifkan");
        btnToggleAktif.getStyleClass().add("btn-danger");
        btnToggleAktif.setDisable(true);

        HBox actionBar = new HBox(10, btnUbah, btnToggleAktif);

        Runnable resetForm = () -> {
            bahanDipilih = null;
            txtNama.clear();
            txtSatuan.clear();
            txtSatuan.setDisable(false);
            lblSatuanHint.setText("");
            btnSimpan.setText("Tambah");
            btnBatal.setVisible(false);
            btnBatal.setManaged(false);
        };

        Runnable refreshTable = () -> {
            try {
                data.setAll(controller.muatSemuaBahan());
            } catch (Exception ex) {
                DialogUtil.error("Gagal Memuat Data", ex.getMessage());
            }
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean ada = newVal != null;
            btnUbah.setDisable(!ada);
            btnToggleAktif.setDisable(!ada);
            if (ada) {
                if (newVal.isAktif()) {
                    btnToggleAktif.setText("Nonaktifkan");
                    btnToggleAktif.getStyleClass().setAll("btn-danger");
                } else {
                    btnToggleAktif.setText("Aktifkan Kembali");
                    btnToggleAktif.getStyleClass().setAll("btn-success");
                }
            }
        });

        btnUbah.setOnAction(e -> {
            BahanBaku selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            bahanDipilih = selected;
            txtNama.setText(selected.getNama());
            txtSatuan.setText(selected.getSatuan());
            boolean dipakai = controller.cekDipakaiDiResep(selected.getId());
            txtSatuan.setDisable(dipakai);
            lblSatuanHint.setText(dipakai
                    ? "Satuan dikunci karena bahan baku sudah dipakai di resep menu."
                    : "");
            btnSimpan.setText("Simpan Perubahan");
            btnBatal.setVisible(true);
            btnBatal.setManaged(true);
        });

        btnBatal.setOnAction(e -> resetForm.run());

        btnSimpan.setOnAction(e -> {
            try {
                if (bahanDipilih == null) {
                    controller.tambahBahan(txtNama.getText(), txtSatuan.getText());
                    DialogUtil.info("Berhasil", "Bahan baku berhasil ditambahkan.");
                } else {
                    controller.ubahBahan(bahanDipilih.getId(), txtNama.getText(), txtSatuan.getText());
                    DialogUtil.info("Berhasil", "Data bahan baku berhasil diperbarui.");
                }
                resetForm.run();
                refreshTable.run();
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        btnToggleAktif.setOnAction(e -> {
            BahanBaku selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            boolean targetAktif = !selected.isAktif();
            String aksi = targetAktif ? "mengaktifkan kembali" : "menonaktifkan";
            if (!DialogUtil.konfirmasi("Konfirmasi", "Apakah Anda yakin ingin " + aksi + " bahan '" + selected.getNama() + "'?")) {
                return;
            }
            try {
                controller.ubahStatusAktif(selected.getId(), targetAktif);
                DialogUtil.info("Berhasil", "Status bahan baku berhasil diperbarui.");
                if (bahanDipilih != null && bahanDipilih.getId() == selected.getId()) {
                    resetForm.run();
                }
                refreshTable.run();
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Tidak Dapat Diproses", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        VBox tableCard = new VBox(10, table, actionBar);
        tableCard.getStyleClass().add("card");
        tableCard.setPadding(new Insets(16));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        root.getChildren().addAll(title, formCard, tableCard);
        refreshTable.run();
        return root;
    }
}
