package katering.dao;

import katering.model.ResepItem;
import katering.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data tabel resep.
 */
public class ResepDAO {

    public List<ResepItem> findByMenuId(long idMenu) throws SQLException {
        List<ResepItem> list = new ArrayList<>();
        String sql = """
                SELECT r.id_menu, r.id_bahan, b.nama AS nama_bahan, b.satuan AS satuan_bahan, r.takaran_per_porsi
                FROM resep r
                JOIN bahan_baku b ON b.id = r.id_bahan
                WHERE r.id_menu = ?
                ORDER BY b.nama ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idMenu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ResepItem(
                            rs.getLong("id_menu"),
                            rs.getLong("id_bahan"),
                            rs.getString("nama_bahan"),
                            rs.getString("satuan_bahan"),
                            rs.getDouble("takaran_per_porsi")
                    ));
                }
            }
        }
        return list;
    }

    public void deleteByMenuId(Connection conn, long idMenu) throws SQLException {
        String sql = "DELETE FROM resep WHERE id_menu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idMenu);
            ps.executeUpdate();
        }
    }

    public void insertBatch(Connection conn, long idMenu, List<ResepItem> items) throws SQLException {
        String sql = "INSERT INTO resep (id_menu, id_bahan, takaran_per_porsi) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (ResepItem item : items) {
                ps.setLong(1, idMenu);
                ps.setLong(2, item.getIdBahan());
                ps.setDouble(3, item.getTakaranPerPorsi());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
