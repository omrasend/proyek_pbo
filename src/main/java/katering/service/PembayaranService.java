package katering.service;

import katering.dao.PembayaranDAO;
import katering.dao.PesananDAO;
import katering.model.Pembayaran;
import katering.model.Pesanan;
import katering.model.User;
import katering.util.DBConnection;
import katering.util.FormatUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service untuk pengelolaan pelunasan / cicilan pembayaran pesanan.
 */
public class PembayaranService {

    private final PesananDAO pesananDAO = new PesananDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    public record RingkasanPembayaran(
            Pesanan pesanan,
            List<Pembayaran> riwayat,
            long totalTerbayar,
            long sisaTagihan
    ) {
    }

    public List<Pesanan> cariPesananBelumLunas(String keyword) {
        AuthService.requireAdminOrKasir();
        try {
            return pesananDAO.findBelumLunas(keyword);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar pesanan belum lunas: " + e.getMessage(), e);
        }
    }

    public RingkasanPembayaran getRingkasanPembayaran(long idPesanan) {
        AuthService.requireAdminOrKasir();
        try {
            Pesanan pesanan = pesananDAO.findById(idPesanan);
            if (pesanan == null) {
                throw new IllegalArgumentException("Pesanan tidak ditemukan.");
            }
            List<Pembayaran> riwayat = pembayaranDAO.findByPesananId(idPesanan);
            long totalTerbayar = riwayat.stream().mapToLong(Pembayaran::getNominal).sum();
            long sisa = pesanan.getTotal() - totalTerbayar;
            return new RingkasanPembayaran(pesanan, riwayat, totalTerbayar, sisa);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat rincian pembayaran: " + e.getMessage(), e);
        }
    }

    /**
     * Menyimpan pembayaran pelunasan/cicilan dan mengubah status pesanan menjadi LUNAS
     * apabila sisa tagihan mencapai 0, dalam satu transaksi atomik.
     */
    public Pembayaran prosesPelunasan(long idPesanan, long nominal) {
        User petugas = AuthService.requireAdminOrKasir();
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal pembayaran harus lebih dari 0.");
        }

        Connection conn = null;
        try {
            Pesanan pesanan = pesananDAO.findById(idPesanan);
            if (pesanan == null) {
                throw new IllegalArgumentException("Pesanan tidak ditemukan.");
            }
            if ("LUNAS".equalsIgnoreCase(pesanan.getStatus())) {
                throw new IllegalArgumentException("Pesanan ini sudah lunas.");
            }

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            long totalTerbayar = pembayaranDAO.getTotalTerbayar(conn, idPesanan);
            long sisa = pesanan.getTotal() - totalTerbayar;
            if (sisa <= 0) {
                throw new IllegalArgumentException("Tagihan pesanan ini sudah lunas.");
            }
            if (nominal > sisa) {
                throw new IllegalArgumentException(
                        "Nominal pembayaran melebihi sisa tagihan (" + FormatUtil.formatRupiah(sisa) + ")."
                );
            }

            Pembayaran pembayaran = new Pembayaran();
            pembayaran.setIdPesanan(idPesanan);
            pembayaran.setIdUser(petugas.getId());
            pembayaran.setUsernamePetugas(petugas.getUsername());
            pembayaran.setNamaPelanggan(pesanan.getNamaPelanggan());
            pembayaran.setTanggal(FormatUtil.formatTanggalIso(LocalDate.now()));
            pembayaran.setJenis("PELUNASAN");
            pembayaran.setNominal(nominal);
            pembayaranDAO.insert(conn, pembayaran);

            if (nominal == sisa) {
                pesananDAO.updateStatus(conn, idPesanan, "LUNAS");
            }

            conn.commit();
            return pembayaran;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new RuntimeException("Gagal memproses pelunasan: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
