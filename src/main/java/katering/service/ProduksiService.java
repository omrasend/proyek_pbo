package katering.service;

import katering.dao.LaporanDAO;
import katering.dao.PesananDAO;
import katering.model.KebutuhanBahanItem;
import katering.model.RekapProduksiItem;
import katering.util.FormatUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Service untuk menghitung rekap produksi dan kebutuhan bahan baku per tanggal produksi.
 */
public class ProduksiService {

    private final PesananDAO pesananDAO = new PesananDAO();
    private final LaporanDAO laporanDAO = new LaporanDAO();

    public record HasilRekapProduksi(
            int jumlahPesanan,
            List<RekapProduksiItem> rekapMenu,
            List<KebutuhanBahanItem> kebutuhanBahan
    ) {
    }

    public HasilRekapProduksi hitungRekapProduksi(LocalDate tglProduksi) {
        AuthService.requireKasir();
        if (tglProduksi == null) {
            throw new IllegalArgumentException("Tanggal produksi wajib dipilih.");
        }
        String tglIso = FormatUtil.formatTanggalIso(tglProduksi);
        try {
            int jumlahPesanan = pesananDAO.countByTanggalProduksi(tglIso);
            if (jumlahPesanan == 0) {
                return new HasilRekapProduksi(0, Collections.emptyList(), Collections.emptyList());
            }
            List<RekapProduksiItem> rekapMenu = laporanDAO.findRekapProduksiByTanggal(tglIso);
            List<KebutuhanBahanItem> kebutuhanBahan = laporanDAO.findKebutuhanBahanByTanggal(tglIso);
            return new HasilRekapProduksi(jumlahPesanan, rekapMenu, kebutuhanBahan);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung rekap produksi: " + e.getMessage(), e);
        }
    }
}
