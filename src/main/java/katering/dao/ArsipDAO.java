package katering.dao;

import katering.model.ArsipCetak;
import katering.util.DBConnection;
import katering.util.FormatUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data tabel arsip_cetak.
 */
public class ArsipDAO {

    public long insert(ArsipCetak arsip) throws SQLException {
        String sql = """
                INSERT INTO arsip_cetak (id_pesanan, id_pembayaran, jenis, tgl_cetak, file_path)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, arsip.getIdPesanan());
            if (arsip.getIdPembayaran() != null) {
                ps.setLong(2, arsip.getIdPembayaran());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, arsip.getJenis());
            ps.setString(4, arsip.getTglCetak());
            ps.setString(5, arsip.getFilePath());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    arsip.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public ArsipCetak findById(long id) throws SQLException {
        String sql = """
                SELECT a.*, pl.nama AS nama_pelanggan
                FROM arsip_cetak a
                JOIN pesanan p ON p.id = a.id_pesanan
                JOIN pelanggan pl ON pl.id = p.id_pelanggan
                WHERE a.id = ?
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

    public List<ArsipCetak> search(String keyword, String jenis, String tglAwalIso, String tglAkhirIso) throws SQLException {
        List<ArsipCetak> list = new ArrayList<>();
        Long idCari = FormatUtil.parseNomorPesanan(keyword);
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasJenis = jenis != null && !jenis.isBlank() && !"SEMUA".equalsIgnoreCase(jenis);
        boolean hasAwal = tglAwalIso != null && !tglAwalIso.isBlank();
        boolean hasAkhir = tglAkhirIso != null && !tglAkhirIso.isBlank();

        StringBuilder sql = new StringBuilder("""
                SELECT a.*, pl.nama AS nama_pelanggan
                FROM arsip_cetak a
                JOIN pesanan p ON p.id = a.id_pesanan
                JOIN pelanggan pl ON pl.id = p.id_pelanggan
                WHERE 1=1
                """);

        if (hasKeyword) {
            if (idCari != null) {
                sql.append(" AND (a.id_pesanan = ? OR LOWER(pl.nama) LIKE ?)");
            } else {
                sql.append(" AND LOWER(pl.nama) LIKE ?");
            }
        }
        if (hasJenis) {
            sql.append(" AND a.jenis = ?");
        }
        if (hasAwal) {
            sql.append(" AND a.tgl_cetak >= ?");
        }
        if (hasAkhir) {
            sql.append(" AND a.tgl_cetak <= ?");
        }
        sql.append(" ORDER BY a.id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasKeyword) {
                String likePattern = "%" + keyword.trim().toLowerCase() + "%";
                if (idCari != null) {
                    ps.setLong(idx++, idCari);
                }
                ps.setString(idx++, likePattern);
            }
            if (hasJenis) {
                ps.setString(idx++, jenis);
            }
            if (hasAwal) {
                ps.setString(idx++, tglAwalIso);
            }
            if (hasAkhir) {
                ps.setString(idx, tglAkhirIso);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void updateFilePath(long id, String filePath) throws SQLException {
        String sql = "UPDATE arsip_cetak SET file_path = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filePath);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    private ArsipCetak mapRow(ResultSet rs) throws SQLException {
        ArsipCetak a = new ArsipCetak();
        a.setId(rs.getLong("id"));
        a.setIdPesanan(rs.getLong("id_pesanan"));
        long idPembayaran = rs.getLong("id_pembayaran");
        a.setIdPembayaran(rs.wasNull() ? null : idPembayaran);
        a.setNamaPelanggan(rs.getString("nama_pelanggan"));
        a.setJenis(rs.getString("jenis"));
        a.setTglCetak(rs.getString("tgl_cetak"));
        a.setFilePath(rs.getString("file_path"));
        return a;
    }
}
