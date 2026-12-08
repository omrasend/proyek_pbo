package katering.dao;

import katering.model.Pembayaran;
import katering.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data tabel pembayaran.
 */
public class PembayaranDAO {

    public long insert(Connection conn, Pembayaran pembayaran) throws SQLException {
        String sql = """
                INSERT INTO pembayaran (id_pesanan, id_user, tanggal, jenis, nominal)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, pembayaran.getIdPesanan());
            ps.setLong(2, pembayaran.getIdUser());
            ps.setString(3, pembayaran.getTanggal());
            ps.setString(4, pembayaran.getJenis());
            ps.setLong(5, pembayaran.getNominal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    pembayaran.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public Pembayaran findById(long id) throws SQLException {
        String sql = """
                SELECT pb.*, u.username AS username_petugas, pl.nama AS nama_pelanggan
                FROM pembayaran pb
                JOIN user u ON u.id = pb.id_user
                JOIN pesanan p ON p.id = pb.id_pesanan
                JOIN pelanggan pl ON pl.id = p.id_pelanggan
                WHERE pb.id = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Pembayaran> findByPesananId(long idPesanan) throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = """
                SELECT pb.*, u.username AS username_petugas, pl.nama AS nama_pelanggan
                FROM pembayaran pb
                JOIN user u ON u.id = pb.id_user
                JOIN pesanan p ON p.id = pb.id_pesanan
                JOIN pelanggan pl ON pl.id = p.id_pelanggan
                WHERE pb.id_pesanan = ?
                ORDER BY pb.id ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public long getTotalTerbayar(long idPesanan) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return getTotalTerbayar(conn, idPesanan);
        }
    }

    public long getTotalTerbayar(Connection conn, long idPesanan) throws SQLException {
        String sql = "SELECT COALESCE(SUM(nominal), 0) FROM pembayaran WHERE id_pesanan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return 0;
    }

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran();
        p.setId(rs.getLong("id"));
        p.setIdPesanan(rs.getLong("id_pesanan"));
        p.setIdUser(rs.getLong("id_user"));
        p.setUsernamePetugas(rs.getString("username_petugas"));
        p.setNamaPelanggan(rs.getString("nama_pelanggan"));
        p.setTanggal(rs.getString("tanggal"));
        p.setJenis(rs.getString("jenis"));
        p.setNominal(rs.getLong("nominal"));
        return p;
    }
}
