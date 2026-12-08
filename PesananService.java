package katering.service;

import katering.dao.MenuDAO;
import katering.dao.PelangganDAO;
import katering.dao.PembayaranDAO;
import katering.dao.PesananDAO;
import katering.model.DetailPesanan;
import katering.model.Menu;
import katering.model.Pelanggan;
import katering.model.Pembayaran;
import katering.model.Pesanan;
import katering.model.User;
import katering.util.DBConnection;
import katering.util.FormatUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service untuk pembuatan pesanan baru dan pembayaran DP dalam satu transaksi.
 */
public class PesananService {

    private final PesananDAO pesananDAO = new PesananDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final MenuDAO menuDAO = new MenuDAO();

    /**
     * Hasil penyimpanan pesanan baru beserta data pembayaran DP yang tercatat.
     */
    public record HasilSimpanPesanan(Pesanan pesanan, List<DetailPesanan> details, Pembayaran pembayaranDp) {
    }

    /**
     * Menghitung batas minimum DP sebesar 30% dari total, dibulatkan ke atas ke rupiah penuh.
     */
    public long hitungDpMinimum(long total) {
        if (total <= 0) {
            return 0;
        }
        return BigDecimal.valueOf(total)
                .multiply(new BigDecimal("0.30"))
                .setScale(0, RoundingMode.CEILING)
                .longValueExact();
    }

    public HasilSimpanPesanan simpanPesananBaru(
            long idPelanggan,
            LocalDate tglAcara,
            LocalDate tglProduksi,
            String alamatKirim,
            List<DetailPesanan> items,
            long nominalDp
    ) {
        return simpanPesananBaru(idPelanggan, tglAcara, tglProduksi, alamatKirim, items, nominalDp, null);
    }

    /**
     * Menyimpan pesanan, detail_pesanan, dan pembayaran DP dalam satu transaksi atomik.
     * Parameter hookOpsional digunakan untuk simulasi kegagalan di tengah transaksi pada pengujian.
     */
    public HasilSimpanPesanan simpanPesananBaru(
            long idPelanggan,
            LocalDate tglAcara,
            LocalDate tglProduksi,
            String alamatKirim,
            List<DetailPesanan> items,
            long nominalDp,
            Runnable hookSimulasiError
    ) {
        User kasir = AuthService.requireKasir();

        if (idPelanggan <= 0) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        LocalDate hariIni = LocalDate.now();
        if (tglAcara == null) {
            throw new IllegalArgumentException("Tanggal acara wajib diisi.");
        }
        if (tglProduksi == null) {
            throw new IllegalArgumentException("Tanggal produksi wajib diisi.");
        }
        if (tglAcara.isBefore(hariIni)) {
            throw new IllegalArgumentException("Tanggal acara tidak boleh sebelum hari ini.");
        }
        if (tglProduksi.isBefore(hariIni)) {
            throw new IllegalArgumentException("Tanggal produksi tidak boleh sebelum hari ini.");
        }
        if (tglProduksi.isAfter(tglAcara)) {
            throw new IllegalArgumentException("Tanggal produksi tidak boleh melebihi tanggal acara.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pesanan minimal harus memiliki 1 item menu.");
        }

        Connection conn = null;
        try {
            Pelanggan pelanggan = pelangganDAO.findById(idPelanggan);
            if (pelanggan == null) {
                throw new IllegalArgumentException("Data pelanggan tidak ditemukan.");
            }

            Set<Long> seenMenu = new HashSet<>();
            List<DetailPesanan> detailValid = new ArrayList<>();
            long total = 0;

            for (DetailPesanan item : items) {
                if (item.getJumlah() <= 0) {
                    throw new IllegalArgumentException("Jumlah porsi setiap menu harus lebih dari 0.");
                }
                if (!seenMenu.add(item.getIdMenu())) {
                    throw new IllegalArgumentException("Menu tidak boleh duplikat dalam satu pesanan.");
                }
                Menu menu = menuDAO.findById(item.getIdMenu());
                if (menu == null || !menu.isAktif()) {
                    throw new IllegalArgumentException("Menu tidak ditemukan atau sudah dinonaktifkan.");
                }
                DetailPesanan d = new DetailPesanan(menu.getId(), menu.getNama(), item.getJumlah(), menu.getHarga());
                total += d.getSubtotal();
                detailValid.add(d);
            }

            long dpMin = hitungDpMinimum(total);
            if (nominalDp < dpMin) {
                throw new IllegalArgumentException(
                        "Nominal DP minimal 30% dari total (" + FormatUtil.formatRupiah(dpMin) + ")."
                );
            }
            if (nominalDp > total) {
                throw new IllegalArgumentException(
                        "Nominal DP tidak boleh melebihi total tagihan (" + FormatUtil.formatRupiah(total) + ")."
                );
            }

            String status = (nominalDp == total) ? "LUNAS" : "DIKONFIRMASI";
            String tglSekarangIso = FormatUtil.formatTanggalIso(hariIni);

            Pesanan pesanan = new Pesanan();
            pesanan.setIdPelanggan(pelanggan.getId());
            pesanan.setNamaPelanggan(pelanggan.getNama());
            pesanan.setNoHpPelanggan(pelanggan.getNoHp());
            pesanan.setIdUser(kasir.getId());
            pesanan.setUsernameKasir(kasir.getUsername());
            pesanan.setTglPesan(tglSekarangIso);
            pesanan.setTglAcara(FormatUtil.formatTanggalIso(tglAcara));
            pesanan.setTglProduksi(FormatUtil.formatTanggalIso(tglProduksi));
            pesanan.setAlamatKirim(alamatKirim != null ? alamatKirim.trim() : "");
            pesanan.setTotal(total);
            pesanan.setStatus(status);

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            long idPesanan = pesananDAO.insert(conn, pesanan);
            pesananDAO.insertDetailBatch(conn, idPesanan, detailValid);

            if (hookSimulasiError != null) {
                hookSimulasiError.run();
            }

            Pembayaran dp = new Pembayaran();
            dp.setIdPesanan(idPesanan);
            dp.setIdUser(kasir.getId());
            dp.setUsernamePetugas(kasir.getUsername());
            dp.setNamaPelanggan(pelanggan.getNama());
            dp.setTanggal(tglSekarangIso);
            dp.setJenis("DP");
            dp.setNominal(nominalDp);
            pembayaranDAO.insert(conn, dp);

            conn.commit();
            return new HasilSimpanPesanan(pesanan, detailValid, dp);
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new RuntimeException("Gagal menyimpan pesanan: " + e.getMessage(), e);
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
