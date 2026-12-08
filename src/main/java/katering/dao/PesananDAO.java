package katering.dao;

import katering.model.DetailPesanan;
import katering.model.Pesanan;
import katering.util.DBConnection;
import katering.util.FormatUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data tabel pesanan dan detail_pesanan.
 */
public class PesananDAO {

    public long insert(Connection conn, Pesanan pesanan) throws SQLException {
        String sql = """
                INSERT INTO pesanan (id_pelanggan, id_user, tgl_pesan, tgl_acara, tgl_produksi, alamat_kirim, total, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, pesanan.getIdPelanggan());
            ps.setLong(2, pesanan.getIdUser());
            ps.setString(3, pesanan.getTglPesan());
            ps.setString(4, pesanan.getTglAcara());
            ps.setString(5, pesanan.getTglProduksi());
            ps.setString(6, pesanan.getAlamatKirim());
            ps.setLong(7, pesanan.getTotal());
            ps.setString(8, pesanan.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    pesanan.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void insertDetailBatch(Connection conn, long idPesanan, List<DetailPesanan> details) throws SQLException {
        String sql = """
                INSERT INTO detail_pesanan (id_pesanan, id_menu, jumlah, harga_satuan, subtotal)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (DetailPesanan d : details) {
                ps.setLong(1, idPesanan);
                ps.setLong(2, d.getIdMenu());
                ps.setInt(3, d.getJumlah());
                ps.setLong(4, d.getHargaSatuan());
                ps.setLong(5, d.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public Pesanan findById(long id) throws SQLException {
        String sql = """
                SELECT p.*, pl.nama AS nama_pelanggan, pl.no_hp AS no_hp_pelanggan, u.username AS username_kasir
                FROM pesanan p
                JOIN pelanggan pl ON pl.id = p.id_pelanggan
                JOIN user u ON u.id = p.id_user
                WHERE p.id = ?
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

    public List<DetailPesanan> findDetailByPesananId(long idPesanan) throws SQLException {
        List<DetailPesanan> list = new ArrayList<>();
        String sql = """
                SELECT d.id, d.id_pesanan, d.id_menu, m.nama AS nama_menu, d.jumlah, d.harga_satuan, d.subtotal
                FROM detail_pesanan d
                JOIN menu m ON m.id = d.id_menu
                WHERE d.id_pesanan = ?
                ORDER BY d.id ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailPesanan d = new DetailPesanan();
                    d.setId(rs.getLong("id"));
                    d.setIdPesanan(rs.getLong("id_pesanan"));
                    d.setIdMenu(rs.getLong("id_menu"));
                    d.setNamaMenu(rs.getString("nama_menu"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setHargaSatuan(rs.getLong("harga_satuan"));
                    d.setSubtotal(rs.getLong("subtotal"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    public List<Pesanan> findBelumLunas(String keyword) throws SQLException {
        List<Pesanan> list = new ArrayList<>();
        Long idCari = FormatUtil.parseNomorPesanan(keyword);

        StringBuilder sql = new StringBuilder("""
                SELECT p.*, pl.nama AS nama_pelanggan, pl.no_hp AS no_hp_pelanggan, u.username AS username_kasir
                FROM pesanan p
                JOIN pelanggan pl ON pl.id = p.id_pelanggan
                JOIN user u ON u.id = p.id_user
                WHERE p.status = 'DIKONFIRMASI'
                """);

        boolean hasKeyword = keyword != null && !keyword.isBlank();
        if (hasKeyword) {
            if (idCari != null) {
                sql.append(" AND (p.id = ? OR LOWER(pl.nama) LIKE ?)");
            } else {
                sql.append(" AND LOWER(pl.nama) LIKE ?");
            }
        }
        sql.append(" ORDER BY p.tgl_acara ASC, p.id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasKeyword) {
                String likePattern = "%" + keyword.trim().toLowerCase() + "%";
                if (idCari != null) {
                    ps.setLong(idx++, idCari);
                }
                ps.setString(idx, likePattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void updateStatus(Connection conn, long idPesanan, String status) throws SQLException {
        String sql = "UPDATE pesanan SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, idPesanan);
            ps.executeUpdate();
        }
    }

    public int countByTanggalProduksi(String tglProduksiIso) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pesanan WHERE tgl_produksi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tglProduksiIso);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Pesanan mapRow(ResultSet rs) throws SQLException {
        Pesanan p = new Pesanan();
        p.setId(rs.getLong("id"));
        p.setIdPelanggan(rs.getLong("id_pelanggan"));
        p.setNamaPelanggan(rs.getString("nama_pelanggan"));
        p.setNoHpPelanggan(rs.getString("no_hp_pelanggan"));
        p.setIdUser(rs.getLong("id_user"));
        p.setUsernameKasir(rs.getString("username_kasir"));
        p.setTglPesan(rs.getString("tgl_pesan"));
        p.setTglAcara(rs.getString("tgl_acara"));
        p.setTglProduksi(rs.getString("tgl_produksi"));
        p.setAlamatKirim(rs.getString("alamat_kirim"));
        p.setTotal(rs.getLong("total"));
        p.setStatus(rs.getString("status"));
        return p;
    }
}
