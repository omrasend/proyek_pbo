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
import katering.controller.RekapProduksiController;
import katering.model.KebutuhanBahanItem;
import katering.model.RekapProduksiItem;
import katering.service.ProduksiService;
import katering.util.DialogUtil;
import katering.util.FormatUtil;
import katering.util.PdfUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Layar Rekap Produksi dan Kebutuhan Bahan untuk Kasir.
 */
public class RekapProduksiView {

    private final RekapProduksiController controller = new RekapProduksiController();

    public Node createView() {
        VBox root = new VBox(14);

        Label title = new Label("Rekap Produksi dan Kebutuhan Bahan");
        title.getStyleClass().add("page-title");

        ObservableList<RekapProduksiItem> rekapMenuList = FXCollections.observableArrayList();
        ObservableList<KebutuhanBahanItem> kebutuhanBahanList = FXCollections.observableArrayList();

        DatePicker dpProduksi = new DatePicker(LocalDate.now());
        FormatUtil.konfigurasiDatePicker(dpProduksi);

        Button btnTampilkan = new Button("Tampilkan Rekap");
        btnTampilkan.getStyleClass().add("btn-primary");

        Button btnCetak = new Button("Cetak PDF");
        btnCetak.getStyleClass().add("btn-success");
        btnCetak.setDisable(true);

        Label lblInfo = new Label();
        lblInfo.getStyleClass().add("section-title");

        HBox filterCard = new HBox(12,
                new VBox(4, new Label("Tanggal Produksi"), dpProduksi),
                new VBox(4, new Label(" "), new HBox(8, btnTampilkan, btnCetak))
        );
        filterCard.getStyleClass().add("card");

        HBox tablesSplit = new HBox(14);
        VBox.setVgrow(tablesSplit, Priority.ALWAYS);

        // Tabel 1: Rekap Produksi per Menu
        VBox cardMenu = new VBox(8);
        cardMenu.getStyleClass().add("card");
        HBox.setHgrow(cardMenu, Priority.ALWAYS);

        Label lblTabel1 = new Label("Rekap Produksi per Menu");
        lblTabel1.getStyleClass().add("section-title");

        TableView<RekapProduksiItem> tblMenu = new TableView<>(rekapMenuList);
        tblMenu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblMenu.setPlaceholder(new Label("Tidak ada pesanan pada tanggal tersebut"));
        VBox.setVgrow(tblMenu, Priority.ALWAYS);

        TableColumn<RekapProduksiItem, String> colMenu = new TableColumn<>("Nama Menu");
        colMenu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaMenu()));

        TableColumn<RekapProduksiItem, String> colPorsi = new TableColumn<>("Total Porsi");
        colPorsi.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTotalPorsi())));

        tblMenu.getColumns().addAll(colMenu, colPorsi);
        cardMenu.getChildren().addAll(lblTabel1, tblMenu);

        // Tabel 2: Daftar Kebutuhan Bahan Baku
        VBox cardBahan = new VBox(8);
        cardBahan.getStyleClass().add("card");
        HBox.setHgrow(cardBahan, Priority.ALWAYS);

        Label lblTabel2 = new Label("Daftar Kebutuhan Bahan Baku");
        lblTabel2.getStyleClass().add("section-title");

        TableView<KebutuhanBahanItem> tblBahan = new TableView<>(kebutuhanBahanList);
        tblBahan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblBahan.setPlaceholder(new Label("Tidak ada kebutuhan bahan pada tanggal tersebut"));
        VBox.setVgrow(tblBahan, Priority.ALWAYS);

        TableColumn<KebutuhanBahanItem, String> colBahan = new TableColumn<>("Nama Bahan");
        colBahan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaBahan()));

        TableColumn<KebutuhanBahanItem, String> colKebutuhan = new TableColumn<>("Total Kebutuhan");
        colKebutuhan.setCellValueFactory(c -> new SimpleStringProperty(
                FormatUtil.formatDesimal(c.getValue().getTotalKebutuhan())
        ));

        TableColumn<KebutuhanBahanItem, String> colSatuan = new TableColumn<>("Satuan");
        colSatuan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSatuan()));

        tblBahan.getColumns().addAll(colBahan, colKebutuhan, colSatuan);
        cardBahan.getChildren().addAll(lblTabel2, tblBahan);

        tablesSplit.getChildren().addAll(cardMenu, cardBahan);

        Runnable muatData = () -> {
            try {
                ProduksiService.HasilRekapProduksi hasil = controller.muatRekap(dpProduksi.getValue());
                rekapMenuList.setAll(hasil.rekapMenu());
                kebutuhanBahanList.setAll(hasil.kebutuhanBahan());
                if (hasil.jumlahPesanan() == 0) {
                    lblInfo.setText("Tidak ada pesanan pada tanggal tersebut.");
                    btnCetak.setDisable(true);
                } else {
                    lblInfo.setText("Ditemukan " + hasil.jumlahPesanan() + " pesanan untuk tanggal produksi "
                            + FormatUtil.formatTanggalTampil(dpProduksi.getValue()) + ".");
                    btnCetak.setDisable(false);
                }
            } catch (IllegalArgumentException | SecurityException ex) {
                DialogUtil.peringatan("Validasi", ex.getMessage());
            } catch (Exception ex) {
                DialogUtil.error("Kesalahan", ex.getMessage());
            }
        };

        btnTampilkan.setOnAction(e -> muatData.run());

        btnCetak.setOnAction(e -> {
            LocalDate tgl = dpProduksi.getValue();
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Simpan PDF Rekap Produksi");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File PDF", "*.pdf"));
            chooser.setInitialFileName("rekap_produksi_" + FormatUtil.formatTanggalIso(tgl) + ".pdf");
            File target = chooser.showSaveDialog(root.getScene().getWindow());
            if (target == null) return;

            btnCetak.setDisable(true);
            Task<File> task = new Task<>() {
                @Override
                protected File call() throws Exception {
                    return controller.cetakPdfRekap(
                            tgl,
                            new ArrayList<>(rekapMenuList),
                            new ArrayList<>(kebutuhanBahanList),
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
                    DialogUtil.info("PDF Tersimpan", "Rekap produksi berhasil disimpan ke:\n" + filePdf.getAbsolutePath());
                }
            });

            task.setOnFailed(ev -> {
                btnCetak.setDisable(false);
                DialogUtil.error("Gagal Cetak", task.getException().getMessage());
            });

            Thread t = new Thread(task, "pdf-rekap-thread");
            t.setDaemon(true);
            t.start();
        });

        root.getChildren().addAll(title, filterCard, lblInfo, tablesSplit);
        muatData.run();
        return root;
    }
}
