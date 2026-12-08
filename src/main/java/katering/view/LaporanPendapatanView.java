package katering.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import katering.controller.LaporanPendapatanController;
import katering.model.Pembayaran;
import katering.service.LaporanService;
import katering.util.DialogUtil;
import katering.util.FormatUtil;
import katering.util.PdfUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Layar Laporan Pendapatan (berbasis uang masuk) untuk Admin.
 */
public class LaporanPendapatanView {

    private final LaporanPendapatanController controller = new LaporanPendapatanController();
    private long totalTerakhir = 0;

    public Node createView() {
        VBox root = new VBox(14);

        Label title = new Label("Laporan Pendapatan");
        title.getStyleClass().add("page-title");

        ObservableList<Pembayaran> data = FXCollections.observableArrayList();

        DatePicker dpAwal = new DatePicker(LocalDate.now().withDayOfMonth(1));
        FormatUtil.konfigurasiDatePicker(dpAwal);

        DatePicker dpAkhir = new DatePicker(LocalDate.now());
        FormatUtil.konfigurasiDatePicker(dpAkhir);

        Button btnTampilkan = new Button("Tampilkan");
        btnTampilkan.getStyleClass().add("btn-primary");

        Button btnCetak = new Button("Cetak Laporan PDF");
        btnCetak.getStyleClass().add("btn-success");
        btnCetak.setDisable(true);

        HBox filterCard = new HBox(12,
                new VBox(4, new Label("Tanggal Awal"), dpAwal),
                new VBox(4, new Label("Tanggal Akhir"), dpAkhir),
                new VBox(4, new Label(" "), new HBox(8, btnTampilkan, btnCetak))
        );
        filterCard.getStyleClass().add("card");

        Label lblTotal = new Label("Total Pendapatan: Rp 0");
        lblTotal.getStyleClass().add("total-highlight");

        Label lblJumlah = new Label("Jumlah Transaksi Pembayaran: 0");
        lblJumlah.getStyleClass().add("section-title");

        VBox summaryCard = new VBox(4, lblTotal, lblJumlah);
        summaryCard.getStyleClass().add("card");

        TableView<Pembayaran> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Tidak ada transaksi pembayaran pada rentang tanggal tersebut"));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Pembayaran, String> colTanggal = new TableColumn<>("Tanggal");
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatTanggalTampil(c.getValue().getTanggal())));

        TableColumn<Pembayaran, String> colNoPesanan = new TableColumn<>("No. Pesanan");
        colNoPesanan.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatNomorPesanan(c.getValue().getIdPesanan())));

        TableColumn<Pembayaran, String> colPelanggan = new TableColumn<>("Pelanggan");
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));

        TableColumn<Pembayaran, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenis()));

        TableColumn<Pembayaran, String> colNominal = new TableColumn<>("Nominal");
        colNominal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getNominal())));

        table.getColumns().addAll(colTanggal, colNoPesanan, colPelanggan, colJenis, colNominal);

        VBox tableCard = new VBox(10, table);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Runnable muatData = () -> {
            try {
                LaporanService.HasilLaporanPendapatan hasil = controller.muatLaporan(dpAwal.getValue(), dpAkhir.getValue());
                data.setAll(hasil.daftarTransaksi());
                totalTerakhir = hasil.totalPendapatan();
                lblTotal.setText("Total Pendapatan: " + FormatUtil.formatRupiah(totalTerakhir));
                lblJumlah.setText("Jumlah Transaksi Pembayaran: " + hasil.jumlahTransaksi());
                btnCetak.setDisable(false);
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        };

        btnTampilkan.setOnAction(e -> muatData.run());

        btnCetak.setOnAction(e -> {
            LocalDate awal = dpAwal.getValue();
            LocalDate akhir = dpAkhir.getValue();
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Simpan PDF Laporan Pendapatan");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File PDF", "*.pdf"));
            chooser.setInitialFileName("laporan_pendapatan_"
                    + FormatUtil.formatTanggalIso(awal) + "_sd_"
                    + FormatUtil.formatTanggalIso(akhir) + ".pdf");
            File target = chooser.showSaveDialog(root.getScene().getWindow());
            if (target == null) return;

            btnCetak.setDisable(true);
            Task<File> task = new Task<>() {
                @Override
                protected File call() throws Exception {
                    return controller.cetakPdfLaporan(
                            awal,
                            akhir,
                            new ArrayList<>(data),
                            totalTerakhir,
                            target
                    );
                }
            };

            task.setOnSucceeded(ev -> {
                btnCetak.setDisable(false);
                File filePdf = task.getValue();
                try {
                    PdfUtil.bukaPdf(filePdf);
                } catch (IOException ioEx) {
                    DialogUtil.info("PDF Tersimpan", "Laporan pendapatan berhasil disimpan ke:\n" + filePdf.getAbsolutePath());
                }
            });

            task.setOnFailed(ev -> {
                btnCetak.setDisable(false);
                DialogUtil.error("Gagal Cetak", task.getException().getMessage());
            });

            Thread t = new Thread(task, "pdf-laporan-thread");
            t.setDaemon(true);
            t.start();
        });

        root.getChildren().addAll(title, filterCard, summaryCard, tableCard);
        muatData.run();
        return root;
    }
}
