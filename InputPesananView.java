package katering.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import katering.controller.InputPesananController;
import katering.model.ArsipCetak;
import katering.model.DetailPesanan;
import katering.model.Menu;
import katering.model.Pelanggan;
import katering.service.PesananService;
import katering.util.DialogUtil;
import katering.util.FormatUtil;
import katering.util.PdfUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Layar Input Pesanan dan Pembayaran DP untuk Kasir.
 */
public class InputPesananView {

    private final InputPesananController controller = new InputPesananController();
    private final ObservableList<Pelanggan> pelangganList = FXCollections.observableArrayList();
    private final ObservableList<Menu> menuAktifList = FXCollections.observableArrayList();
    private final ObservableList<DetailPesanan> itemList = FXCollections.observableArrayList();

    public Node createView() {
        VBox root = new VBox(14);

        Label title = new Label("Input Pesanan dan Pembayaran DP");
        title.getStyleClass().add("page-title");

        // Bagian 1: Data Pelanggan & Jadwal
        VBox infoCard = new VBox(10);
        infoCard.getStyleClass().add("card");

        ComboBox<Pelanggan> cmbPelanggan = new ComboBox<>(pelangganList);
        cmbPelanggan.setPromptText("Pilih pelanggan...");
        cmbPelanggan.setPrefWidth(280);

        Button btnTambahPelanggan = new Button("Tambah Pelanggan Baru");
        btnTambahPelanggan.getStyleClass().add("btn-secondary");

        Button btnUbahPelanggan = new Button("Ubah Pelanggan");
        btnUbahPelanggan.getStyleClass().add("btn-warning");
        btnUbahPelanggan.setDisable(true);

        HBox pelangganRow = new HBox(8, cmbPelanggan, btnTambahPelanggan, btnUbahPelanggan);

        DatePicker dpAcara = new DatePicker(LocalDate.now().plusDays(1));
        FormatUtil.konfigurasiDatePicker(dpAcara);

        DatePicker dpProduksi = new DatePicker(LocalDate.now());
        FormatUtil.konfigurasiDatePicker(dpProduksi);

        TextField txtAlamatKirim = new TextField();
        txtAlamatKirim.setPromptText("Alamat pengiriman pesanan");

        cmbPelanggan.valueProperty().addListener((obs, oldVal, newVal) -> {
            btnUbahPelanggan.setDisable(newVal == null);
            if (newVal != null && newVal.getAlamat() != null) {
                txtAlamatKirim.setText(newVal.getAlamat());
            }
        });

        HBox jadwalRow = new HBox(12,
                new VBox(4, new Label("Tanggal Acara"), dpAcara),
                new VBox(4, new Label("Tanggal Produksi"), dpProduksi),
                new VBox(4, new Label("Alamat Kirim"), txtAlamatKirim)
        );
        HBox.setHgrow(jadwalRow.getChildren().get(2), Priority.ALWAYS);

        infoCard.getChildren().addAll(new Label("Pelanggan"), pelangganRow, jadwalRow);

        // Bagian 2: Pilihan Menu & Tabel Item
        VBox itemCard = new VBox(10);
        itemCard.getStyleClass().add("card");
        VBox.setVgrow(itemCard, Priority.ALWAYS);

        ComboBox<Menu> cmbMenu = new ComboBox<>(menuAktifList);
        cmbMenu.setPromptText("Pilih menu aktif...");
        cmbMenu.setPrefWidth(300);

        TextField txtJumlah = new TextField();
        txtJumlah.setPromptText("Jumlah porsi");
        txtJumlah.setPrefWidth(110);

        Button btnTambahItem = new Button("Tambah Item");
        btnTambahItem.getStyleClass().add("btn-primary");

        Button btnHapusItem = new Button("Hapus Item");
        btnHapusItem.getStyleClass().add("btn-danger");
        btnHapusItem.setDisable(true);

        HBox menuRow = new HBox(10, cmbMenu, txtJumlah, btnTambahItem, btnHapusItem);

        TableView<DetailPesanan> tblItem = new TableView<>(itemList);
        tblItem.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tblItem, Priority.ALWAYS);

        TableColumn<DetailPesanan, String> colMenu = new TableColumn<>("Menu");
        colMenu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaMenu()));

        TableColumn<DetailPesanan, String> colHarga = new TableColumn<>("Harga Satuan");
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getHargaSatuan())));

        TableColumn<DetailPesanan, String> colJumlah = new TableColumn<>("Jumlah Porsi");
        colJumlah.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getJumlah())));

        TableColumn<DetailPesanan, String> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getSubtotal())));

        tblItem.getColumns().addAll(colMenu, colHarga, colJumlah, colSubtotal);
        tblItem.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> btnHapusItem.setDisable(n == null));

        itemCard.getChildren().addAll(new Label("Daftar Item Pesanan"), menuRow, tblItem);

        // Bagian 3: Total & Pembayaran DP
        VBox bayarCard = new VBox(10);
        bayarCard.getStyleClass().add("card");

        Label lblTotal = new Label("Total Tagihan: Rp 0");
        lblTotal.getStyleClass().add("total-highlight");

        Label lblMinDp = new Label("Minimal DP (30%): Rp 0");
        lblMinDp.getStyleClass().add("section-title");

        TextField txtDp = new TextField();
        txtDp.setPromptText("Nominal DP (rupiah penuh)");
        txtDp.setPrefWidth(200);

        Button btnSimpan = new Button("Simpan Pesanan & Cetak Nota");
        btnSimpan.getStyleClass().add("btn-success");

        HBox bayarRow = new HBox(16,
                new VBox(4, lblTotal, lblMinDp),
                new VBox(4, new Label("Nominal DP (Rp)"), txtDp),
                new VBox(4, new Label(" "), btnSimpan)
        );
        HBox.setHgrow(bayarRow.getChildren().get(0), Priority.ALWAYS);
        bayarCard.getChildren().add(bayarRow);

        Runnable updateTotal = () -> {
            long total = itemList.stream().mapToLong(DetailPesanan::getSubtotal).sum();
            long minDp = controller.hitungDpMinimum(total);
            lblTotal.setText("Total Tagihan: " + FormatUtil.formatRupiah(total));
            lblMinDp.setText("Minimal DP (30%): " + FormatUtil.formatRupiah(minDp));
        };

        Runnable refreshMaster = () -> {
            try {
                pelangganList.setAll(controller.muatPelanggan());
                menuAktifList.setAll(controller.muatMenuAktif());
            } catch (Exception ex) {
                DialogUtil.error("Gagal Memuat Data", ex.getMessage());
            }
        };

        btnTambahPelanggan.setOnAction(e -> tampilkanDialogPelanggan(null, cmbPelanggan));
        btnUbahPelanggan.setOnAction(e -> {
            Pelanggan selected = cmbPelanggan.getValue();
            if (selected != null) {
                tampilkanDialogPelanggan(selected, cmbPelanggan);
            }
        });

        btnTambahItem.setOnAction(e -> {
            Menu menu = cmbMenu.getValue();
            if (menu == null) {
                DialogUtil.peringatan("Validasi", "Pilih menu terlebih dahulu.");
                return;
            }
            int jumlah;
            try {
                jumlah = Integer.parseInt(txtJumlah.getText().trim());
            } catch (NumberFormatException ex) {
                DialogUtil.peringatan("Validasi", "Jumlah porsi harus berupa bilangan bulat.");
                return;
            }
            if (jumlah <= 0) {
                DialogUtil.peringatan("Validasi", "Jumlah porsi harus lebih dari 0.");
                return;
            }

            // Gabungkan jika menu yang sama sudah ada di tabel
            DetailPesanan existing = null;
            for (DetailPesanan d : itemList) {
                if (d.getIdMenu() == menu.getId()) {
                    existing = d;
                    break;
                }
            }
            if (existing != null) {
                existing.setJumlah(existing.getJumlah() + jumlah);
                tblItem.refresh();
            } else {
                itemList.add(new DetailPesanan(menu.getId(), menu.getNama(), jumlah, menu.getHarga()));
            }
            cmbMenu.getSelectionModel().clearSelection();
            txtJumlah.clear();
            updateTotal.run();
        });

        btnHapusItem.setOnAction(e -> {
            DetailPesanan selected = tblItem.getSelectionModel().getSelectedItem();
            if (selected != null) {
                itemList.remove(selected);
                updateTotal.run();
            }
        });

        btnSimpan.setOnAction(e -> {
            Pelanggan pelanggan = cmbPelanggan.getValue();
            if (pelanggan == null) {
                DialogUtil.peringatan("Validasi", "Pilih pelanggan terlebih dahulu.");
                return;
            }
            long nominalDp;
            try {
                nominalDp = Long.parseLong(txtDp.getText().trim());
            } catch (NumberFormatException ex) {
                DialogUtil.peringatan("Validasi", "Nominal DP harus berupa angka bulat (rupiah).");
                return;
            }

            try {
                PesananService.HasilSimpanPesanan hasil = controller.simpanPesanan(
                        pelanggan.getId(),
                        dpAcara.getValue(),
                        dpProduksi.getValue(),
                        txtAlamatKirim.getText(),
                        new ArrayList<>(itemList),
                        nominalDp
                );

                btnSimpan.setDisable(true);
                Task<File> pdfTask = new Task<>() {
                    @Override
                    protected File call() {
                        ArsipCetak arsip = controller.cetakDanArsipkanNota(
                                hasil.pesanan().getId(),
                                hasil.pembayaranDp().getId()
                        );
                        return new File(arsip.getFilePath());
                    }
                };

                pdfTask.setOnSucceeded(ev -> {
                    btnSimpan.setDisable(false);
                    File filePdf = pdfTask.getValue();
                    String nomor = FormatUtil.formatNomorPesanan(hasil.pesanan().getId());
                    try {
                        PdfUtil.bukaPdf(filePdf);
                        DialogUtil.info("Pesanan Tersimpan",
                                "Pesanan " + nomor + " berhasil disimpan dengan status "
                                        + hasil.pesanan().getStatus() + ".");
                    } catch (IOException ioEx) {
                        DialogUtil.info("Pesanan Tersimpan",
                                "Pesanan " + nomor + " berhasil disimpan (status: " + hasil.pesanan().getStatus()
                                        + ").\nFile PDF nota tersimpan di:\n" + filePdf.getAbsolutePath());
                    }

                    // Reset form
                    cmbPelanggan.getSelectionModel().clearSelection();
                    txtAlamatKirim.clear();
                    dpAcara.setValue(LocalDate.now().plusDays(1));
                    dpProduksi.setValue(LocalDate.now());
                    itemList.clear();
                    txtDp.clear();
                    updateTotal.run();
                });

                pdfTask.setOnFailed(ev -> {
                    btnSimpan.setDisable(false);
                    DialogUtil.peringatan("Pesanan Tersimpan, Cetak Gagal",
                            "Pesanan berhasil disimpan ke database, namun gagal membuat PDF nota: "
                                    + pdfTask.getException().getMessage());
                });

                Thread t = new Thread(pdfTask, "pdf-nota-thread");
                t.setDaemon(true);
                t.start();

            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        root.getChildren().addAll(title, infoCard, itemCard, bayarCard);
        refreshMaster.run();
        return root;
    }

    private void tampilkanDialogPelanggan(Pelanggan existing, ComboBox<Pelanggan> cmbPelanggan) {
        Dialog<Pelanggan> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Tambah Pelanggan Baru" : "Ubah Data Pelanggan");
        dialog.setHeaderText(null);

        ButtonType btnSimpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSimpan, btnBatal);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));

        TextField txtNama = new TextField(existing != null ? existing.getNama() : "");
        txtNama.setPromptText("Nama lengkap pelanggan (wajib)");
        TextField txtNoHp = new TextField(existing != null && existing.getNoHp() != null ? existing.getNoHp() : "");
        txtNoHp.setPromptText("Nomor HP / WhatsApp");
        TextArea txtAlamat = new TextArea(existing != null && existing.getAlamat() != null ? existing.getAlamat() : "");
        txtAlamat.setPromptText("Alamat lengkap");
        txtAlamat.setPrefRowCount(3);
        txtAlamat.setPrefWidth(260);

        grid.add(new Label("Nama Pelanggan*"), 0, 0);
        grid.add(txtNama, 1, 0);
        grid.add(new Label("No. HP"), 0, 1);
        grid.add(txtNoHp, 1, 1);
        grid.add(new Label("Alamat"), 0, 2);
        grid.add(txtAlamat, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnSimpan) {
                try {
                    if (existing == null) {
                        return controller.tambahPelanggan(txtNama.getText(), txtNoHp.getText(), txtAlamat.getText());
                    } else {
                        controller.ubahPelanggan(existing.getId(), txtNama.getText(), txtNoHp.getText(), txtAlamat.getText());
                        existing.setNama(txtNama.getText().trim());
                        existing.setNoHp(txtNoHp.getText().trim());
                        existing.setAlamat(txtAlamat.getText().trim());
                        return existing;
                    }
                } catch (IllegalArgumentException ex) {
                    DialogUtil.peringatan("Validasi", ex.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(hasil -> {
            pelangganList.setAll(controller.muatPelanggan());
            for (Pelanggan p : pelangganList) {
                if (p.getId() == hasil.getId()) {
                    cmbPelanggan.setValue(p);
                    break;
                }
            }
        });
    }
}
