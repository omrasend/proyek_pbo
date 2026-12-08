package katering.controller;

import katering.model.Pembayaran;
import katering.service.LaporanService;
import katering.util.FormatUtil;
import katering.util.PdfUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller untuk layar Laporan Pendapatan.
 */
public class LaporanPendapatanController {

    private final LaporanService laporanService = new LaporanService();

    public LaporanService.HasilLaporanPendapatan muatLaporan(LocalDate tglAwal, LocalDate tglAkhir) {
        return laporanService.hitungLaporanPendapatan(tglAwal, tglAkhir);
    }

    public File cetakPdfLaporan(
            LocalDate tglAwal,
            LocalDate tglAkhir,
            List<Pembayaran> transaksi,
            long totalPendapatan,
            File targetFile
    ) throws IOException {
        return PdfUtil.cetakLaporanPendapatan(
                FormatUtil.formatTanggalIso(tglAwal),
                FormatUtil.formatTanggalIso(tglAkhir),
                transaksi,
                totalPendapatan,
                targetFile
        );
    }
}
