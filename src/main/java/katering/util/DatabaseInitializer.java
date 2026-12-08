package katering.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Menginisialisasi skema tabel SQLite dan membuat akun admin bawaan
 * apabila tabel user masih kosong.
 */
public class DatabaseInitializer {

    private static boolean adminBawaanBaruDibuat = false;

    private DatabaseInitializer() {
    }

    public static boolean isAdminBawaanBaruDibuat() {
        return adminBawaanBaruDibuat;
    }

    /**
     * Membuat seluruh tabel jika belum ada dan melakukan seed admin awal.
     */
    public static void initialize() {
        adminBawaanBaruDibuat = false;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS user (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL CHECK (role IN ('ADMIN','KASIR')),
                    aktif INTEGER NOT NULL DEFAULT 1
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS pelanggan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama TEXT NOT NULL,
                    no_hp TEXT,
                    alamat TEXT
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bahan_baku (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama TEXT NOT NULL,
                    satuan TEXT NOT NULL,
                    aktif INTEGER NOT NULL DEFAULT 1
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS menu (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama TEXT NOT NULL,
                    harga INTEGER NOT NULL CHECK (harga > 0),
                    aktif INTEGER NOT NULL DEFAULT 1
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS resep (
                    id_menu INTEGER NOT NULL,
                    id_bahan INTEGER NOT NULL,
                    takaran_per_porsi REAL NOT NULL CHECK (takaran_per_porsi > 0),
                    PRIMARY KEY (id_menu, id_bahan),
                    FOREIGN KEY (id_menu) REFERENCES menu(id),
                    FOREIGN KEY (id_bahan) REFERENCES bahan_baku(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS pesanan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_pelanggan INTEGER NOT NULL,
                    id_user INTEGER NOT NULL,
                    tgl_pesan TEXT NOT NULL,
                    tgl_acara TEXT NOT NULL,
                    tgl_produksi TEXT NOT NULL,
                    alamat_kirim TEXT,
                    total INTEGER NOT NULL,
                    status TEXT NOT NULL CHECK (status IN ('DIKONFIRMASI','LUNAS')),
                    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id),
                    FOREIGN KEY (id_user) REFERENCES user(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS detail_pesanan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_pesanan INTEGER NOT NULL,
                    id_menu INTEGER NOT NULL,
                    jumlah INTEGER NOT NULL CHECK (jumlah > 0),
                    harga_satuan INTEGER NOT NULL,
                    subtotal INTEGER NOT NULL,
                    FOREIGN KEY (id_pesanan) REFERENCES pesanan(id),
                    FOREIGN KEY (id_menu) REFERENCES menu(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS pembayaran (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_pesanan INTEGER NOT NULL,
                    id_user INTEGER NOT NULL,
                    tanggal TEXT NOT NULL,
                    jenis TEXT NOT NULL CHECK (jenis IN ('DP','PELUNASAN')),
                    nominal INTEGER NOT NULL CHECK (nominal > 0),
                    FOREIGN KEY (id_pesanan) REFERENCES pesanan(id),
                    FOREIGN KEY (id_user) REFERENCES user(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS arsip_cetak (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_pesanan INTEGER NOT NULL,
                    id_pembayaran INTEGER,
                    jenis TEXT NOT NULL CHECK (jenis IN ('NOTA','KUITANSI')),
                    tgl_cetak TEXT NOT NULL,
                    file_path TEXT NOT NULL,
                    FOREIGN KEY (id_pesanan) REFERENCES pesanan(id),
                    FOREIGN KEY (id_pembayaran) REFERENCES pembayaran(id)
                )
            """);

            seedAdminJikaKosong(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menginisialisasi database: " + e.getMessage(), e);
        }
    }

    private static void seedAdminJikaKosong(Connection conn) throws SQLException {
        String cekSql = "SELECT COUNT(*) FROM user";
        try (PreparedStatement ps = conn.prepareStatement(cekSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO user (username, password, role, aktif) VALUES (?, ?, ?, 1)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setString(1, "admin");
                    insertPs.setString(2, PasswordUtil.hash("admin123"));
                    insertPs.setString(3, "ADMIN");
                    insertPs.executeUpdate();
                    adminBawaanBaruDibuat = true;
                }
            }
        }
    }

    /**
     * Mengisi data contoh untuk keperluan demo (--demo) hanya jika tabel master & transaksi masih kosong.
     */
    public static void seedDemoDataJikaKosong() {
        try (Connection conn = DBConnection.getConnection()) {
            if (!isTabelKosong(conn, "bahan_baku") || !isTabelKosong(conn, "menu")
                    || !isTabelKosong(conn, "pelanggan") || !isTabelKosong(conn, "pesanan")) {
                return;
            }

            conn.setAutoCommit(false);
            try {
                // Pastikan ada akun kasir untuk demo
                long idKasir = getOrCreateDemoKasir(conn);

                // 6 Bahan Baku
                long idBeras = insertBahan(conn, "Beras", "kg");
                long idAyam = insertBahan(conn, "Ayam", "kg");
                long idTempe = insertBahan(conn, "Tempe", "potong");
                long idSayur = insertBahan(conn, "Sayur", "kg");
                long idBumbu = insertBahan(conn, "Bumbu", "gram");
                long idMinyak = insertBahan(conn, "Minyak", "liter");

                // 4 Menu + Resep
                long idMenu1 = insertMenu(conn, "Nasi Box Ayam Bakar", 25000);
                insertResep(conn, idMenu1, idBeras, 0.15);
                insertResep(conn, idMenu1, idAyam, 0.15);
                insertResep(conn, idMenu1, idTempe, 1.0);
                insertResep(conn, idMenu1, idSayur, 0.05);
                insertResep(conn, idMenu1, idBumbu, 15.0);

                long idMenu2 = insertMenu(conn, "Nasi Box Ayam Goreng", 24000);
                insertResep(conn, idMenu2, idBeras, 0.15);
                insertResep(conn, idMenu2, idAyam, 0.15);
                insertResep(conn, idMenu2, idTempe, 1.0);
                insertResep(conn, idMenu2, idMinyak, 0.03);
                insertResep(conn, idMenu2, idBumbu, 12.0);

                long idMenu3 = insertMenu(conn, "Nasi Box Rendang", 32000);
                insertResep(conn, idMenu3, idBeras, 0.15);
                insertResep(conn, idMenu3, idSayur, 0.06);
                insertResep(conn, idMenu3, idBumbu, 25.0);
                insertResep(conn, idMenu3, idMinyak, 0.02);

                long idMenu4 = insertMenu(conn, "Nasi Kuning Komplit", 22000);
                insertResep(conn, idMenu4, idBeras, 0.14);
                insertResep(conn, idMenu4, idAyam, 0.10);
                insertResep(conn, idMenu4, idTempe, 1.0);
                insertResep(conn, idMenu4, idBumbu, 10.0);

                // 3 Pelanggan
                long idPel1 = insertPelanggan(conn, "Budi Santoso", "081234567890", "Jl. Merdeka No. 10, Jakarta");
                long idPel2 = insertPelanggan(conn, "Siti Aminah", "082198765432", "Jl. Sudirman No. 25, Depok");
                long idPel3 = insertPelanggan(conn, "PT Maju Jaya", "0215551234", "Kawasan Industri Blok B2");

                // 3 Pesanan dengan tanggal produksi yang sama
                String tglPesan = FormatUtil.formatTanggalIso(LocalDate.now());
                String tglProduksi = FormatUtil.formatTanggalIso(LocalDate.now().plusDays(1));
                String tglAcara = FormatUtil.formatTanggalIso(LocalDate.now().plusDays(2));

                // Pesanan 1: 100 porsi Menu 1 (2.500.000), DP 1.000.000 (DIKONFIRMASI)
                long p1 = insertPesanan(conn, idPel1, idKasir, tglPesan, tglAcara, tglProduksi,
                        "Jl. Merdeka No. 10, Jakarta", 2500000, "DIKONFIRMASI");
                insertDetail(conn, p1, idMenu1, 100, 25000, 2500000);
                insertPembayaran(conn, p1, idKasir, tglPesan, "DP", 1000000);

                // Pesanan 2: 50 porsi Menu 2 + 50 porsi Menu 4 (2.300.000), DP 2.300.000 (LUNAS)
                long p2 = insertPesanan(conn, idPel2, idKasir, tglPesan, tglAcara, tglProduksi,
                        "Jl. Sudirman No. 25, Depok", 2300000, "LUNAS");
                insertDetail(conn, p2, idMenu2, 50, 24000, 1200000);
                insertDetail(conn, p2, idMenu4, 50, 22000, 1100000);
                insertPembayaran(conn, p2, idKasir, tglPesan, "DP", 2300000);

                // Pesanan 3: 80 porsi Menu 1 + 40 porsi Menu 3 (3.280.000), DP 1.500.000 (DIKONFIRMASI)
                long p3 = insertPesanan(conn, idPel3, idKasir, tglPesan, tglAcara, tglProduksi,
                        "Kawasan Industri Blok B2", 3280000, "DIKONFIRMASI");
                insertDetail(conn, p3, idMenu1, 80, 25000, 2000000);
                insertDetail(conn, p3, idMenu3, 40, 32000, 1280000);
                insertPembayaran(conn, p3, idKasir, tglPesan, "DP", 1500000);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengisi data demo: " + e.getMessage(), e);
        }
    }

    private static boolean isTabelKosong(Connection conn, String namaTabel) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM " + namaTabel);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static long getOrCreateDemoKasir(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM user WHERE username = 'kasir'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO user (username, password, role, aktif) VALUES ('kasir', ?, 'KASIR', 1)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, PasswordUtil.hash("kasir123"));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static long insertBahan(Connection conn, String nama, String satuan) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO bahan_baku (nama, satuan, aktif) VALUES (?, ?, 1)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, satuan);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static long insertMenu(Connection conn, String nama, long harga) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO menu (nama, harga, aktif) VALUES (?, ?, 1)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setLong(2, harga);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static void insertResep(Connection conn, long idMenu, long idBahan, double takaran) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO resep (id_menu, id_bahan, takaran_per_porsi) VALUES (?, ?, ?)")) {
            ps.setLong(1, idMenu);
            ps.setLong(2, idBahan);
            ps.setDouble(3, takaran);
            ps.executeUpdate();
        }
    }

    private static long insertPelanggan(Connection conn, String nama, String noHp, String alamat) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO pelanggan (nama, no_hp, alamat) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, noHp);
            ps.setString(3, alamat);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static long insertPesanan(
            Connection conn, long idPelanggan, long idUser, String tglPesan, String tglAcara,
            String tglProduksi, String alamat, long total, String status
    ) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO pesanan (id_pelanggan, id_user, tgl_pesan, tgl_acara, tgl_produksi, alamat_kirim, total, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, idPelanggan);
            ps.setLong(2, idUser);
            ps.setString(3, tglPesan);
            ps.setString(4, tglAcara);
            ps.setString(5, tglProduksi);
            ps.setString(6, alamat);
            ps.setLong(7, total);
            ps.setString(8, status);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static void insertDetail(Connection conn, long idPesanan, long idMenu, int jumlah, long harga, long subtotal) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO detail_pesanan (id_pesanan, id_menu, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)")) {
            ps.setLong(1, idPesanan);
            ps.setLong(2, idMenu);
            ps.setInt(3, jumlah);
            ps.setLong(4, harga);
            ps.setLong(5, subtotal);
            ps.executeUpdate();
        }
    }

    private static void insertPembayaran(Connection conn, long idPesanan, long idUser, String tgl, String jenis, long nominal) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO pembayaran (id_pesanan, id_user, tanggal, jenis, nominal) VALUES (?, ?, ?, ?, ?)")) {
            ps.setLong(1, idPesanan);
            ps.setLong(2, idUser);
            ps.setString(3, tgl);
            ps.setString(4, jenis);
            ps.setLong(5, nominal);
            ps.executeUpdate();
        }
    }
}
