package katering.service;

import katering.dao.ArsipDAO;
import katering.dao.PembayaranDAO;
import katering.dao.PesananDAO;
import katering.model.ArsipCetak;
import katering.model.DetailPesanan;
import katering.model.Pembayaran;
import katering.model.Pesanan;
import katering.util.FormatUtil;
import katering.util.PdfUtil;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service untuk pembuatan PDF nota/kuitansi, pencatatan arsip, dan cetak ulang.
 */
public class CetakService {

    private final ArsipDAO arsipDAO = new ArsipDAO();
    private final PesananDAO pesananDAO = new PesananDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    public ArsipCetak cetakDanArsipkanNota(long idPesanan, Long idPembayaranDp) {
        AuthService.requireAdminOrKasir();
        try {
            Pesanan pesanan = pesananDAO.findById(idPesanan);
            if (pesanan == null) {
                throw new IllegalArgumentException("Pesanan tidak ditemukan.");
            }
            List<DetailPesanan> details = pesananDAO.findDetailByPesananId(idPesanan);
            Pembayaran dp = idPembayaranDp != null ? pembayaranDAO.findById(idPembayaranDp) : null;

            File pdfFile = PdfUtil.cetakNota(pesanan, details, dp);

            ArsipCetak arsip = new ArsipCetak();
            arsip.setIdPesanan(idPesanan);
            arsip.setIdPembayaran(idPembayaranDp);
            arsip.setJenis("NOTA");
            arsip.setTglCetak(FormatUtil.formatTanggalIso(LocalDate.now()));
            arsip.setFilePath(pdfFile.getPath());
            arsipDAO.insert(arsip);
            return arsip;
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Gagal mencetak nota PDF: " + e.getMessage(), e);
        }
    }

    public ArsipCetak cetakDanArsipkanKuitansi(long idPesanan, long idPembayaran) {
        AuthService.requireAdminOrKasir();
        try {
            Pesanan pesanan = pesananDAO.findById(idPesanan);
            Pembayaran pembayaran = pembayaranDAO.findById(idPembayaran);
            if (pesanan == null || pembayaran == null) {
                throw new IllegalArgumentException("Data pesanan atau pembayaran tidak ditemukan.");
            }
            long totalTerbayar = pembayaranDAO.getTotalTerbayar(idPesanan);
            long sisa = pesanan.getTotal() - totalTerbayar;

            File pdfFile = PdfUtil.cetakKuitansi(pesanan, pembayaran, totalTerbayar, sisa);

            ArsipCetak arsip = new ArsipCetak();
            arsip.setIdPesanan(idPesanan);
            arsip.setIdPembayaran(idPembayaran);
            arsip.setJenis("KUITANSI");
            arsip.setTglCetak(FormatUtil.formatTanggalIso(LocalDate.now()));
            arsip.setFilePath(pdfFile.getPath());
            arsipDAO.insert(arsip);
            return arsip;
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Gagal mencetak kuitansi PDF: " + e.getMessage(), e);
        }
    }

    public List<ArsipCetak> cariArsip(String keyword, String jenis, LocalDate tglAwal, LocalDate tglAkhir) {
        AuthService.requireAdminOrKasir();
        if (tglAwal != null && tglAkhir != null && tglAwal.isAfter(tglAkhir)) {
            throw new IllegalArgumentException("Tanggal awal cetak tidak boleh melebihi tanggal akhir.");
        }
        try {
            return arsipDAO.search(
                    keyword,
                    jenis,
                    FormatUtil.formatTanggalIso(tglAwal),
                    FormatUtil.formatTanggalIso(tglAkhir)
            );
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari arsip cetak: " + e.getMessage(), e);
        }
    }

    /**
     * Memastikan file PDF arsip tersedia di disk. Jika file hilang, buat ulang dari database
     * dan perbarui file_path di arsip_cetak.
     */
    public File siapkanFileCetakUlang(long idArsip) {
        AuthService.requireAdminOrKasir();
        try {
            ArsipCetak arsip = arsipDAO.findById(idArsip);
            if (arsip == null) {
                throw new IllegalArgumentException("Data arsip tidak ditemukan.");
            }
            File file = new File(arsip.getFilePath());
            if (file.exists() && file.isFile()) {
                return file;
            }

            // File hilang -> buat ulang dari database
            Pesanan pesanan = pesananDAO.findById(arsip.getIdPesanan());
            if (pesanan == null) {
                throw new IllegalStateException("Data pesanan untuk arsip ini tidak ditemukan.");
            }

            File regenerated;
            if ("NOTA".equalsIgnoreCase(arsip.getJenis())) {
                List<DetailPesanan> details = pesananDAO.findDetailByPesananId(arsip.getIdPesanan());
                Pembayaran dp = null;
                if (arsip.getIdPembayaran() != null) {
                    dp = pembayaranDAO.findById(arsip.getIdPembayaran());
                } else {
                    List<Pembayaran> listBayar = pembayaranDAO.findByPesananId(arsip.getIdPesanan());
                    if (!listBayar.isEmpty()) {
                        dp = listBayar.get(0);
                    }
                }
                regenerated = PdfUtil.cetakNota(pesanan, details, dp);
            } else {
                if (arsip.getIdPembayaran() == null) {
                    throw new IllegalStateException("Referensi pembayaran untuk kuitansi tidak ditemukan.");
                }
                Pembayaran pembayaran = pembayaranDAO.findById(arsip.getIdPembayaran());
                if (pembayaran == null) {
                    throw new IllegalStateException("Data pembayaran tidak ditemukan.");
                }
                long totalTerbayar = pembayaranDAO.getTotalTerbayar(arsip.getIdPesanan());
                long sisa = pesanan.getTotal() - totalTerbayar;
                regenerated = PdfUtil.cetakKuitansi(pesanan, pembayaran, totalTerbayar, sisa);
            }

            arsipDAO.updateFilePath(arsip.getId(), regenerated.getPath());
            return regenerated;
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Gagal menyiapkan file cetak ulang: " + e.getMessage(), e);
        }
    }
}
