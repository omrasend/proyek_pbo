package katering.controller;

import katering.model.ArsipCetak;
import katering.model.DetailPesanan;
import katering.model.Menu;
import katering.model.Pelanggan;
import katering.service.CetakService;
import katering.service.MasterService;
import katering.service.PesananService;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller untuk layar Input Pesanan dan Pembayaran DP.
 */
public class InputPesananController {

    private final MasterService masterService = new MasterService();
    private final PesananService pesananService = new PesananService();
    private final CetakService cetakService = new CetakService();

    public List<Pelanggan> muatPelanggan() {
        return masterService.getAllPelanggan();
    }

    public List<Menu> muatMenuAktif() {
        return masterService.getMenuAktif();
    }

    public Pelanggan tambahPelanggan(String nama, String noHp, String alamat) {
        return masterService.tambahPelanggan(nama, noHp, alamat);
    }

    public void ubahPelanggan(long id, String nama, String noHp, String alamat) {
        masterService.ubahPelanggan(id, nama, noHp, alamat);
    }

    public long hitungDpMinimum(long total) {
        return pesananService.hitungDpMinimum(total);
    }

    public PesananService.HasilSimpanPesanan simpanPesanan(
            long idPelanggan,
            LocalDate tglAcara,
            LocalDate tglProduksi,
            String alamatKirim,
            List<DetailPesanan> items,
            long nominalDp
    ) {
        return pesananService.simpanPesananBaru(idPelanggan, tglAcara, tglProduksi, alamatKirim, items, nominalDp);
    }

    public ArsipCetak cetakDanArsipkanNota(long idPesanan, long idPembayaranDp) {
        return cetakService.cetakDanArsipkanNota(idPesanan, idPembayaranDp);
    }
}
