package katering.service;

import katering.dao.LaporanDAO;
import katering.model.Pembayaran;
import katering.util.FormatUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service untuk perhitungan laporan pendapatan berbasis uang masuk (tabel pembayaran).
 */
public class LaporanService {

    private final LaporanDAO laporanDAO = new LaporanDAO();

    public record HasilLaporanPendapatan(
            List<Pembayaran> daftarTransaksi,
            long totalPendapatan,
            int jumlahTransaksi
    ) {
    }

    public HasilLaporanPendapatan hitungLaporanPendapatan(LocalDate tglAwal, LocalDate tglAkhir) {
        AuthService.requireAdmin();
        if (tglAwal == null || tglAkhir == null) {
            throw new IllegalArgumentException("Tanggal awal dan tanggal akhir wajib diisi.");
        }
        if (tglAwal.isAfter(tglAkhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh melebihi tanggal akhir.");
        }
        try {
            List<Pembayaran> transaksi = laporanDAO.findPembayaranByRentangTanggal(
                    FormatUtil.formatTanggalIso(tglAwal),
                    FormatUtil.formatTanggalIso(tglAkhir)
            );
            long total = transaksi.stream().mapToLong(Pembayaran::getNominal).sum();
            return new HasilLaporanPendapatan(transaksi, total, transaksi.size());
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat laporan pendapatan: " + e.getMessage(), e);
        }
    }
}
