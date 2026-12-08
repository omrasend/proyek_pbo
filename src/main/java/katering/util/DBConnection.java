package katering.util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Pengelola koneksi database SQLite.
 * Mengaktifkan PRAGMA foreign_keys = ON pada setiap koneksi yang dibuat.
 */
public class DBConnection {

    private static String databasePath = "data" + File.separator + "katering.db";

    private DBConnection() {
    }

    /**
     * Mengubah lokasi file database (digunakan terutama untuk pengujian unit).
     */
    public static void setDatabasePath(String path) {
        databasePath = path;
    }

    public static String getDatabasePath() {
        return databasePath;
    }

    /**
     * Membuka koneksi baru ke SQLite dan memastikan folder database tersedia.
     */
    public static Connection getConnection() throws SQLException {
        File dbFile = new File(databasePath);
        File parentDir = dbFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        String url = "jdbc:sqlite:" + dbFile.getPath();
        Connection conn = DriverManager.getConnection(url);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            stmt.execute("PRAGMA busy_timeout = 5000");
        }
        return conn;
    }
}
