package katering.dao;

import katering.model.KebutuhanBahanItem;
import katering.model.Pembayaran;
import katering.model.RekapProduksiItem;
import katering.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk kueri rekap produksi, kebutuhan bahan baku, dan laporan pendapatan.
 */
public class LaporanDAO {

    public List<RekapProduksiItem> findRekapProduksiByTanggal(String tglProduksiIso) throws SQLException {
        List<RekapProduksiItem> list = new ArrayList<>();
        String sql = """
                SELECT m.id, m.nama, SUM(d.jumlah) AS total_porsi
                FROM detail_pesanan d
                JOIN pesanan p ON p.id = d.id_pesanan
                JOIN menu m    ON m.id = d.id_menu
                WHERE p.tgl_produksi = ?
                GROUP BY m.id
                ORDER BY m.nama ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tglProduksiIso);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RekapProduksiItem(
                            rs.getLong("id"),
                            rs.getString("nama"),
                            rs.getInt("total_porsi")
                    ));
                }
            }
        }
        return list;
    }

    public List<KebutuhanBahanItem> findKebutuhanBahanByTanggal(String tglProduksiIso) throws SQLException {
        List<KebutuhanBahanItem> list = new ArrayList<>();
        String sql = """
                SELECT b.id, b.nama, b.satuan, SUM(d.jumlah * r.takaran_per_porsi) AS total_kebutuhan
                FROM detail_pesanan d
                JOIN pesanan p    ON p.id = d.id_pesanan
                JOIN resep r      ON r.id_menu = d.id_menu
                JOIN bahan_baku b ON b.id = r.id_bahan
                WHERE p.tgl_produksi = ?
                GROUP BY b.id
                ORDER BY b.nama ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tglProduksiIso);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KebutuhanBahanItem(
                            rs.getLong("id"),
                            rs.getString("nama"),
                            rs.getString("satuan"),
                            rs.getDouble("total_kebutuhan")
                    ));
                }
            }
        }
        return list;
    }

    public List<Pembayaran> findPembayaranByRentangTanggal(String tglAwalIso, String tglAkhirIso) throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = """
                SELECT pb.*, u.username AS username_petugas, pl.nama AS nama_pelanggan
                FROM pembayaran pb
                JOIN user u ON u.id = pb.id_user
                JOIN pesanan p ON p.id = pb.id_pesanan
                JOIN pelanggan pl ON pl.id = p.id_pelanggan
                WHERE pb.tanggal >= ? AND pb.tanggal <= ?
                ORDER BY pb.tanggal ASC, pb.id ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tglAwalIso);
            ps.setString(2, tglAkhirIso);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pembayaran p = new Pembayaran();
                    p.setId(rs.getLong("id"));
                    p.setIdPesanan(rs.getLong("id_pesanan"));
                    p.setIdUser(rs.getLong("id_user"));
                    p.setUsernamePetugas(rs.getString("username_petugas"));
                    p.setNamaPelanggan(rs.getString("nama_pelanggan"));
                    p.setTanggal(rs.getString("tanggal"));
                    p.setJenis(rs.getString("jenis"));
                    p.setNominal(rs.getLong("nominal"));
                    list.add(p);
                }
            }
        }
        return list;
    }
}
