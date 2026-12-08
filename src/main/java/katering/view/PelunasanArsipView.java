package katering.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import katering.controller.PelunasanArsipController;
import katering.model.ArsipCetak;
import katering.model.Pembayaran;
import katering.model.Pesanan;
import katering.service.PembayaranService;
import katering.util.DialogUtil;
import katering.util.FormatUtil;
import katering.util.PdfUtil;

import java.io.File;
import java.io.IOException;

/**
 * Layar Pelunasan dan Arsip Cetak untuk Admin dan Kasir.
 */
public class PelunasanArsipView {

    private final PelunasanArsipController controller = new PelunasanArsipController();

    public Node createView() {
        VBox root = new VBox(12);

        Label title = new Label("Pelunasan dan Arsip Cetak");
        title.getStyleClass().add("page-title");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Tab tabPelunasan = new Tab("Pelunasan", buatTabPelunasan());
        Tab tabArsip = new Tab("Arsip Cetak", buatTabArsip());

        tabPane.getTabs().addAll(tabPelunasan, tabArsip);
        root.getChildren().addAll(title, tabPane);
        return root;
    }

    private Node buatTabPelunasan() {
        VBox container = new VBox(12);
        container.setPadding(new Insets(12, 0, 0, 0));

        ObservableList<Pesanan> pesananList = FXCollections.observableArrayList();
        ObservableList<Pembayaran> riwayatList = FXCollections.observableArrayList();

        TextField txtCari = new TextField();
        txtCari.setPromptText("Cari No. Pesanan (1 / PSN-0001) atau nama pelanggan...");
        txtCari.setPrefWidth(340);

        Button btnCari = new Button("Cari");
        btnCari.getStyleClass().add("btn-primary");

        Button btnReset = new Button("Tampilkan Semua");
        btnReset.getStyleClass().add("btn-secondary");

        HBox searchBar = new HBox(10, txtCari, btnCari, btnReset);

        HBox splitPane = new HBox(14);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        // Kiri: Daftar Pesanan Belum Lunas
        VBox leftCard = new VBox(8);
        leftCard.getStyleClass().add("card");
        leftCard.setPrefWidth(460);

        TableView<Pesanan> tblPesanan = new TableView<>(pesananList);
        tblPesanan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblPesanan.setPlaceholder(new Label("Tidak ada pesanan yang belum lunas"));
        VBox.setVgrow(tblPesanan, Priority.ALWAYS);

        TableColumn<Pesanan, String> colNo = new TableColumn<>("No. Pesanan");
        colNo.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatNomorPesanan(c.getValue().getId())));

        TableColumn<Pesanan, String> colPelanggan = new TableColumn<>("Pelanggan");
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));

        TableColumn<Pesanan, String> colAcara = new TableColumn<>("Tgl Acara");
        colAcara.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatTanggalTampil(c.getValue().getTglAcara())));

        TableColumn<Pesanan, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getTotal())));

        tblPesanan.getColumns().addAll(colNo, colPelanggan, colAcara, colTotal);
        leftCard.getChildren().addAll(new Label("Daftar Pesanan Belum Lunas"), tblPesanan);

        // Kanan: Detail & Form Pembayaran
        VBox rightCard = new VBox(10);
        rightCard.getStyleClass().add("card");
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        Label lblSelected = new Label("Pilih pesanan di sebelah kiri untuk melihat rincian.");
        lblSelected.getStyleClass().add("section-title");

        Label lblTotal = new Label("Total Tagihan: -");
        Label lblTerbayar = new Label("Total Terbayar: -");
        Label lblSisa = new Label("Sisa Tagihan: -");
        lblSisa.getStyleClass().add("total-highlight");

        TableView<Pembayaran> tblRiwayat = new TableView<>(riwayatList);
        tblRiwayat.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblRiwayat.setPlaceholder(new Label("Belum ada riwayat pembayaran"));
        VBox.setVgrow(tblRiwayat, Priority.ALWAYS);

        TableColumn<Pembayaran, String> colTgl = new TableColumn<>("Tanggal");
        colTgl.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatTanggalTampil(c.getValue().getTanggal())));

        TableColumn<Pembayaran, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenis()));

        TableColumn<Pembayaran, String> colNominal = new TableColumn<>("Nominal");
        colNominal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getNominal())));

        TableColumn<Pembayaran, String> colPetugas = new TableColumn<>("Petugas");
        colPetugas.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsernamePetugas()));

        tblRiwayat.getColumns().addAll(colTgl, colJenis, colNominal, colPetugas);

        TextField txtNominal = new TextField();
        txtNominal.setPromptText("Nominal pembayaran (Rp)");
        txtNominal.setPrefWidth(200);

        Button btnBayar = new Button("Bayar & Cetak Kuitansi");
        btnBayar.getStyleClass().add("btn-success");
        btnBayar.setDisable(true);

        HBox bayarBar = new HBox(10, txtNominal, btnBayar);

        rightCard.getChildren().addAll(
                lblSelected, lblTotal, lblTerbayar, lblSisa,
                new Label("Riwayat Pembayaran"), tblRiwayat,
                new Label("Input Pembayaran Pelunasan / Cicilan"), bayarBar
        );

        Runnable muatPesanan = () -> {
            try {
                pesananList.setAll(controller.cariPesananBelumLunas(txtCari.getText()));
            } catch (Exception ex) {
                DialogUtil.error("Gagal Memuat Data", ex.getMessage());
            }
        };

        Runnable muatDetail = () -> {
            Pesanan selected = tblPesanan.getSelectionModel().getSelectedItem();
            if (selected == null) {
                lblSelected.setText("Pilih pesanan di sebelah kiri untuk melihat rincian.");
                lblTotal.setText("Total Tagihan: -");
                lblTerbayar.setText("Total Terbayar: -");
                lblSisa.setText("Sisa Tagihan: -");
                riwayatList.clear();
                btnBayar.setDisable(true);
                return;
            }
            try {
                PembayaranService.RingkasanPembayaran ringkasan = controller.muatRingkasanPembayaran(selected.getId());
                lblSelected.setText("Pesanan " + FormatUtil.formatNomorPesanan(selected.getId())
                        + " - " + selected.getNamaPelanggan());
                lblTotal.setText("Total Tagihan: " + FormatUtil.formatRupiah(ringkasan.pesanan().getTotal()));
                lblTerbayar.setText("Total Terbayar: " + FormatUtil.formatRupiah(ringkasan.totalTerbayar()));
                lblSisa.setText("Sisa Tagihan: " + FormatUtil.formatRupiah(ringkasan.sisaTagihan()));
                riwayatList.setAll(ringkasan.riwayat());
                btnBayar.setDisable(ringkasan.sisaTagihan() <= 0);
            } catch (Exception ex) {
                DialogUtil.error("Gagal Memuat Rincian", ex.getMessage());
            }
        };

        tblPesanan.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> muatDetail.run());
        btnCari.setOnAction(e -> muatPesanan.run());
        btnReset.setOnAction(e -> {
            txtCari.clear();
            muatPesanan.run();
        });

        btnBayar.setOnAction(e -> {
            Pesanan selected = tblPesanan.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            long nominal;
            try {
                nominal = Long.parseLong(txtNominal.getText().trim());
            } catch (NumberFormatException ex) {
                DialogUtil.peringatan("Validasi", "Nominal pembayaran harus berupa angka bulat.");
                return;
            }

            try {
                Pembayaran hasilBayar = controller.prosesPelunasan(selected.getId(), nominal);
                txtNominal.clear();
                btnBayar.setDisable(true);

                Task<File> pdfTask = new Task<>() {
                    @Override
                    protected File call() {
                        ArsipCetak arsip = controller.cetakDanArsipkanKuitansi(selected.getId(), hasilBayar.getId());
                        return new File(arsip.getFilePath());
                    }
                };

                pdfTask.setOnSucceeded(ev -> {
                    File filePdf = pdfTask.getValue();
                    try {
                        PdfUtil.bukaPdf(filePdf);
                        DialogUtil.info("Pembayaran Berhasil", "Pembayaran berhasil dicatat dan kuitansi telah dibuat.");
                    } catch (IOException ioEx) {
                        DialogUtil.info("Pembayaran Berhasil",
                                "Pembayaran berhasil dicatat.\nFile PDF kuitansi tersimpan di:\n"
                                        + filePdf.getAbsolutePath());
                    }
                    muatPesanan.run();
                    muatDetail.run();
                });

                pdfTask.setOnFailed(ev -> {
                    DialogUtil.peringatan("Pembayaran Tersimpan, Cetak Gagal",
                            "Pembayaran berhasil disimpan, namun gagal membuat PDF kuitansi: "
                                    + pdfTask.getException().getMessage());
                    muatPesanan.run();
                    muatDetail.run();
                });

                Thread t = new Thread(pdfTask, "pdf-kuitansi-thread");
                t.setDaemon(true);
                t.start();

            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        });

        splitPane.getChildren().addAll(leftCard, rightCard);
        container.getChildren().addAll(searchBar, splitPane);
        muatPesanan.run();
        return container;
    }

    private Node buatTabArsip() {
        VBox container = new VBox(12);
        container.setPadding(new Insets(12, 0, 0, 0));

        ObservableList<ArsipCetak> arsipList = FXCollections.observableArrayList();

        TextField txtCari = new TextField();
        txtCari.setPromptText("No. Pesanan (1 / PSN-0001) atau nama pelanggan");
        txtCari.setPrefWidth(260);

        ComboBox<String> cmbJenis = new ComboBox<>(FXCollections.observableArrayList("SEMUA", "NOTA", "KUITANSI"));
        cmbJenis.setValue("SEMUA");

        DatePicker dpAwal = new DatePicker();
        FormatUtil.konfigurasiDatePicker(dpAwal);
        dpAwal.setPrefWidth(130);

        DatePicker dpAkhir = new DatePicker();
        FormatUtil.konfigurasiDatePicker(dpAkhir);
        dpAkhir.setPrefWidth(130);

        Button btnCari = new Button("Cari Arsip");
        btnCari.getStyleClass().add("btn-primary");

        Button btnReset = new Button("Reset");
        btnReset.getStyleClass().add("btn-secondary");

        HBox filterBar = new HBox(10,
                new VBox(4, new Label("Kata Kunci"), txtCari),
                new VBox(4, new Label("Jenis"), cmbJenis),
                new VBox(4, new Label("Dari Tanggal"), dpAwal),
                new VBox(4, new Label("Sampai Tanggal"), dpAkhir),
                new VBox(4, new Label(" "), new HBox(8, btnCari, btnReset))
        );

        TableView<ArsipCetak> tblArsip = new TableView<>(arsipList);
        tblArsip.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblArsip.setPlaceholder(new Label("Belum ada data arsip cetak"));
        VBox.setVgrow(tblArsip, Priority.ALWAYS);

        TableColumn<ArsipCetak, String> colNo = new TableColumn<>("No. Pesanan");
        colNo.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatNomorPesanan(c.getValue().getIdPesanan())));

        TableColumn<ArsipCetak, String> colPelanggan = new TableColumn<>("Pelanggan");
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));

        TableColumn<ArsipCetak, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenis()));

        TableColumn<ArsipCetak, String> colTgl = new TableColumn<>("Tanggal Cetak");
        colTgl.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatTanggalTampil(c.getValue().getTglCetak())));

        TableColumn<ArsipCetak, String> colPath = new TableColumn<>("Lokasi File");
        colPath.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFilePath()));

        tblArsip.getColumns().addAll(colNo, colPelanggan, colJenis, colTgl, colPath);

        Button btnCetakUlang = new Button("Cetak Ulang PDF");
        btnCetakUlang.getStyleClass().add("btn-success");
        btnCetakUlang.setDisable(true);

        tblArsip.getSelectionModel().selectedItemProperty().addListener((obs, o, n) ->
                btnCetakUlang.setDisable(n == null));

        Runnable muatArsip = () -> {
            try {
                arsipList.setAll(controller.cariArsip(
                        txtCari.getText(),
                        cmbJenis.getValue(),
                        dpAwal.getValue(),
                        dpAkhir.getValue()
                ));
            } catch (IllegalArgumentException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Gagal Memuat Arsip", ex.getMessage());
            }
        };

        btnCari.setOnAction(e -> muatArsip.run());
        btnReset.setOnAction(e -> {
            txtCari.clear();
            cmbJenis.setValue("SEMUA");
            dpAwal.setValue(null);
            dpAkhir.setValue(null);
            muatArsip.run();
        });

        btnCetakUlang.setOnAction(e -> {
            ArsipCetak selected = tblArsip.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            btnCetakUlang.setDisable(true);

            Task<File> task = new Task<>() {
                @Override
                protected File call() {
                    return controller.siapkanFileCetakUlang(selected.getId());
                }
            };

            task.setOnSucceeded(ev -> {
                btnCetakUlang.setDisable(false);
                File filePdf = task.getValue();
                try {
                    PdfUtil.bukaPdf(filePdf);
                } catch (IOException ioEx) {
                    DialogUtil.info("PDF Siap", "File PDF tersedia di:\n" + filePdf.getAbsolutePath());
                }
                muatArsip.run();
            });

            task.setOnFailed(ev -> {
                btnCetakUlang.setDisable(false);
                DialogUtil.error("Gagal Cetak Ulang", task.getException().getMessage());
            });

            Thread t = new Thread(task, "cetak-ulang-thread");
            t.setDaemon(true);
            t.start();
        });

        VBox tableCard = new VBox(10, tblArsip, btnCetakUlang);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        container.getChildren().addAll(filterBar, tableCard);
        muatArsip.run();
        return container;
    }
}
