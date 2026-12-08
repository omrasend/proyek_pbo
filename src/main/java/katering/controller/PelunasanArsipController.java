package katering.controller;

import katering.model.ArsipCetak;
import katering.model.Pembayaran;
import katering.model.Pesanan;
import katering.service.CetakService;
import katering.service.PembayaranService;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller untuk layar Pelunasan dan Arsip Cetak.
 */
public class PelunasanArsipController {

    private final PembayaranService pembayaranService = new PembayaranService();
    private final CetakService cetakService = new CetakService();

    public List<Pesanan> cariPesananBelumLunas(String keyword) {
        return pembayaranService.cariPesananBelumLunas(keyword);
    }

    public PembayaranService.RingkasanPembayaran muatRingkasanPembayaran(long idPesanan) {
        return pembayaranService.getRingkasanPembayaran(idPesanan);
    }

    public Pembayaran prosesPelunasan(long idPesanan, long nominal) {
        return pembayaranService.prosesPelunasan(idPesanan, nominal);
    }

    public ArsipCetak cetakDanArsipkanKuitansi(long idPesanan, long idPembayaran) {
        return cetakService.cetakDanArsipkanKuitansi(idPesanan, idPembayaran);
    }

    public List<ArsipCetak> cariArsip(String keyword, String jenis, LocalDate tglAwal, LocalDate tglAkhir) {
        return cetakService.cariArsip(keyword, jenis, tglAwal, tglAkhir);
    }

    public File siapkanFileCetakUlang(long idArsip) {
        return cetakService.siapkanFileCetakUlang(idArsip);
    }
}
