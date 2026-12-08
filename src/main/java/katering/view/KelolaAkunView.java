package katering.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import katering.controller.KelolaAkunController;
import katering.model.User;
import katering.util.DialogUtil;

/**
 * Layar Kelola Akun Pengguna untuk Admin.
 */
public class KelolaAkunView {

    private final KelolaAkunController controller = new KelolaAkunController();
    private final ObservableList<User> data = FXCollections.observableArrayList();

    public Node createView() {
        VBox root = new VBox(16);

        Label title = new Label("Kelola Akun Pengguna");
        title.getStyleClass().add("page-title");

        // Form Tambah Akun Baru
        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("card");

        Label formTitle = new Label("Tambah Akun Baru");
        formTitle.getStyleClass().add("section-title");

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Username baru");
        txtUsername.setPrefWidth(180);

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password (min. 4 karakter)");
        txtPassword.setPrefWidth(180);

        ComboBox<String> cmbRole = new ComboBox<>(FXCollections.observableArrayList("KASIR", "ADMIN"));
        cmbRole.setValue("KASIR");
        cmbRole.setPrefWidth(120);

        Button btnTambah = new Button("Tambah Akun");
        btnTambah.getStyleClass().add("btn-primary");

        HBox formRow = new HBox(10,
                new VBox(4, new Label("Username"), txtUsername),
                new VBox(4, new Label("Password"), txtPassword),
                new VBox(4, new Label("Peran"), cmbRole),
                new VBox(4, new Label(" "), btnTambah)
        );
        formCard.getChildren().addAll(formTitle, formRow);

        // Tabel Akun
        TableView<User> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<User, String> colUser = new TableColumn<>("Username");
        colUser.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));

        TableColumn<User, String> colRole = new TableColumn<>("Peran");
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));

        TableColumn<User, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAktif() ? "Aktif" : "Nonaktif"));

        table.getColumns().addAll(colUser, colRole, colStatus);

        Button btnUbahRole = new Button("Ubah Peran");
        btnUbahRole.getStyleClass().add("btn-warning");
        btnUbahRole.setDisable(true);

        Button btnResetPass = new Button("Reset Password");
        btnResetPass.getStyleClass().add("btn-secondary");
        btnResetPass.setDisable(true);

        Button btnToggleAktif = new Button("Nonaktifkan");
        btnToggleAktif.getStyleClass().add("btn-danger");
        btnToggleAktif.setDisable(true);

        HBox actionBar = new HBox(10, btnUbahRole, btnResetPass, btnToggleAktif);

        Runnable refreshTable = () -> {
            try {
                data.setAll(controller.muatSemuaAkun());
            } catch (Exception ex) {
                DialogUtil.error("Gagal Memuat Data", ex.getMessage());
            }
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean ada = newVal != null;
            btnUbahRole.setDisable(!ada);
            btnResetPass.setDisable(!ada);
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

        btnTambah.setOnAction(e -> {
            try {
                controller.tambahAkun(txtUsername.getText(), txtPassword.getText(), cmbRole.getValue());
                DialogUtil.info("Berhasil", "Akun pengguna baru berhasil dibuat.");
                txtUsername.clear();
                txtPassword.clear();
                cmbRole.setValue("KASIR");
                refreshTable.run();
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        btnUbahRole.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            String roleBaru = selected.isAdmin() ? "KASIR" : "ADMIN";
            if (!DialogUtil.konfirmasi("Konfirmasi Ubah Peran",
                    "Ubah peran '" + selected.getUsername() + "' menjadi " + roleBaru + "?")) {
                return;
            }
            try {
                controller.ubahRole(selected.getId(), roleBaru);
                DialogUtil.info("Berhasil", "Peran akun berhasil diubah menjadi " + roleBaru + ".");
                refreshTable.run();
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Tidak Dapat Diproses", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        btnResetPass.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("Reset Password");
            dialog.setHeaderText("Masukkan password baru untuk '" + selected.getUsername() + "'");

            ButtonType btnSimpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
            ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(btnSimpan, btnBatal);

            PasswordField pf = new PasswordField();
            pf.setPromptText("Minimal 4 karakter");
            VBox box = new VBox(8, new Label("Password Baru:"), pf);
            box.setPadding(new Insets(10));
            dialog.getDialogPane().setContent(box);

            dialog.setResultConverter(btn -> btn == btnSimpan ? pf.getText() : null);
            dialog.showAndWait().ifPresent(passBaru -> {
                try {
                    controller.resetPassword(selected.getId(), passBaru);
                    DialogUtil.info("Berhasil", "Password akun '" + selected.getUsername() + "' berhasil direset.");
                } catch (IllegalArgumentException | SecurityException ex) {
                    DialogUtil.peringatan("Validasi", ex.getMessage());
                } catch (Exception ex) {
                    DialogUtil.error("Kesalahan", ex.getMessage());
                }
            });
        });

        btnToggleAktif.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            boolean targetAktif = !selected.isAktif();
            String aksi = targetAktif ? "mengaktifkan kembali" : "menonaktifkan";
            if (!DialogUtil.konfirmasi("Konfirmasi",
                    "Apakah Anda yakin ingin " + aksi + " akun '" + selected.getUsername() + "'?")) {
                return;
            }
            try {
                controller.ubahStatusAktif(selected.getId(), targetAktif);
                DialogUtil.info("Berhasil", "Status akun berhasil diperbarui.");
                refreshTable.run();
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Tidak Dapat Diproses", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        VBox tableCard = new VBox(10, table, actionBar);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        root.getChildren().addAll(title, formCard, tableCard);
        refreshTable.run();
        return root;
    }
}
