package katering.dao;

import katering.model.Menu;
import katering.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data tabel menu.
 */
public class MenuDAO {

    public List<Menu> findAll() throws SQLException {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT id, nama, harga, aktif FROM menu ORDER BY aktif DESC, nama ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Menu> findAktif() throws SQLException {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT id, nama, harga, aktif FROM menu WHERE aktif = 1 ORDER BY nama ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Menu findById(long id) throws SQLException {
        String sql = "SELECT id, nama, harga, aktif FROM menu WHERE id = ?";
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

    public long insert(Connection conn, Menu menu) throws SQLException {
        String sql = "INSERT INTO menu (nama, harga, aktif) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, menu.getNama());
            ps.setLong(2, menu.getHarga());
            ps.setInt(3, menu.isAktif() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    menu.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void update(Connection conn, Menu menu) throws SQLException {
        String sql = "UPDATE menu SET nama = ?, harga = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, menu.getNama());
            ps.setLong(2, menu.getHarga());
            ps.setLong(3, menu.getId());
            ps.executeUpdate();
        }
    }

    public void setAktif(long id, boolean aktif) throws SQLException {
        String sql = "UPDATE menu SET aktif = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, aktif ? 1 : 0);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    private Menu mapRow(ResultSet rs) throws SQLException {
        return new Menu(
                rs.getLong("id"),
                rs.getString("nama"),
                rs.getLong("harga"),
                rs.getInt("aktif") == 1
        );
    }
}
