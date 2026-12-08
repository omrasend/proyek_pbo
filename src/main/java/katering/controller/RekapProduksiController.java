package katering.controller;

import katering.model.KebutuhanBahanItem;
import katering.model.RekapProduksiItem;
import katering.service.ProduksiService;
import katering.util.FormatUtil;
import katering.util.PdfUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller untuk layar Rekap Produksi dan Kebutuhan Bahan.
 */
public class RekapProduksiController {

    private final ProduksiService produksiService = new ProduksiService();

    public ProduksiService.HasilRekapProduksi muatRekap(LocalDate tglProduksi) {
        return produksiService.hitungRekapProduksi(tglProduksi);
    }

    public File cetakPdfRekap(
            LocalDate tglProduksi,
            List<RekapProduksiItem> rekapMenu,
            List<KebutuhanBahanItem> kebutuhanBahan,
            File targetFile
    ) throws IOException {
        return PdfUtil.cetakRekapProduksi(
                FormatUtil.formatTanggalIso(tglProduksi),
                rekapMenu,
                kebutuhanBahan,
                targetFile
        );
    }
}
