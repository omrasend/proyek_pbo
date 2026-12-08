package katering.dao;

import katering.model.BahanBaku;
import katering.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data tabel bahan_baku.
 */
public class BahanBakuDAO {

    public List<BahanBaku> findAll() throws SQLException {
        List<BahanBaku> list = new ArrayList<>();
        String sql = "SELECT id, nama, satuan, aktif FROM bahan_baku ORDER BY aktif DESC, nama ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<BahanBaku> findAktif() throws SQLException {
        List<BahanBaku> list = new ArrayList<>();
        String sql = "SELECT id, nama, satuan, aktif FROM bahan_baku WHERE aktif = 1 ORDER BY nama ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public BahanBaku findById(long id) throws SQLException {
        String sql = "SELECT id, nama, satuan, aktif FROM bahan_baku WHERE id = ?";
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

    public long insert(BahanBaku bahan) throws SQLException {
        String sql = "INSERT INTO bahan_baku (nama, satuan, aktif) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, bahan.getNama());
            ps.setString(2, bahan.getSatuan());
            ps.setInt(3, bahan.isAktif() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    bahan.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void update(BahanBaku bahan) throws SQLException {
        String sql = "UPDATE bahan_baku SET nama = ?, satuan = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bahan.getNama());
            ps.setString(2, bahan.getSatuan());
            ps.setLong(3, bahan.getId());
            ps.executeUpdate();
        }
    }

    public void setAktif(long id, boolean aktif) throws SQLException {
        String sql = "UPDATE bahan_baku SET aktif = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, aktif ? 1 : 0);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public boolean isDipakaiDiResep(long idBahan) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resep WHERE id_bahan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idBahan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<String> findMenuAktifPemakaiBahan(long idBahan) throws SQLException {
        List<String> menus = new ArrayList<>();
        String sql = """
                SELECT m.nama
                FROM resep r
                JOIN menu m ON m.id = r.id_menu
                WHERE r.id_bahan = ? AND m.aktif = 1
                ORDER BY m.nama ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idBahan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    menus.add(rs.getString("nama"));
                }
            }
        }
        return menus;
    }

    private BahanBaku mapRow(ResultSet rs) throws SQLException {
        return new BahanBaku(
                rs.getLong("id"),
                rs.getString("nama"),
                rs.getString("satuan"),
                rs.getInt("aktif") == 1
        );
    }
}
