package katering.service;

import katering.dao.BahanBakuDAO;
import katering.dao.MenuDAO;
import katering.dao.PelangganDAO;
import katering.dao.ResepDAO;
import katering.model.BahanBaku;
import katering.model.Menu;
import katering.model.Pelanggan;
import katering.model.ResepItem;
import katering.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service untuk mengelola master data: Bahan Baku, Menu & Resep, serta Pelanggan.
 */
public class MasterService {

    private final BahanBakuDAO bahanBakuDAO = new BahanBakuDAO();
    private final MenuDAO menuDAO = new MenuDAO();
    private final ResepDAO resepDAO = new ResepDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();

    // ==================== BAHAN BAKU ====================

    public List<BahanBaku> getAllBahanBaku() {
        AuthService.requireAdmin();
        try {
            return bahanBakuDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar bahan baku: " + e.getMessage(), e);
        }
    }

    public List<BahanBaku> getBahanBakuAktif() {
        AuthService.requireAdmin();
        try {
            return bahanBakuDAO.findAktif();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat bahan baku aktif: " + e.getMessage(), e);
        }
    }

    public boolean isBahanDipakaiDiResep(long idBahan) {
        AuthService.requireAdmin();
        try {
            return bahanBakuDAO.isDipakaiDiResep(idBahan);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa penggunaan bahan baku: " + e.getMessage(), e);
        }
    }

    public BahanBaku tambahBahanBaku(String nama, String satuan) {
        AuthService.requireAdmin();
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama bahan baku wajib diisi.");
        }
        if (satuan == null || satuan.isBlank()) {
            throw new IllegalArgumentException("Satuan ukur wajib diisi.");
        }
        try {
            BahanBaku bahan = new BahanBaku(0, nama.trim(), satuan.trim(), true);
            bahanBakuDAO.insert(bahan);
            return bahan;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah bahan baku: " + e.getMessage(), e);
        }
    }

    public void ubahBahanBaku(long id, String nama, String satuanBaru) {
        AuthService.requireAdmin();
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama bahan baku wajib diisi.");
        }
        if (satuanBaru == null || satuanBaru.isBlank()) {
            throw new IllegalArgumentException("Satuan ukur wajib diisi.");
        }
        try {
            BahanBaku existing = bahanBakuDAO.findById(id);
            if (existing == null) {
                throw new IllegalArgumentException("Bahan baku tidak ditemukan.");
            }
            String cleanSatuan = satuanBaru.trim();
            if (!existing.getSatuan().equals(cleanSatuan) && bahanBakuDAO.isDipakaiDiResep(id)) {
                throw new IllegalArgumentException(
                        "Satuan ukur tidak dapat diubah karena bahan baku sudah digunakan di resep menu."
                );
            }
            existing.setNama(nama.trim());
            existing.setSatuan(cleanSatuan);
            bahanBakuDAO.update(existing);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah bahan baku: " + e.getMessage(), e);
        }
    }

    public void setBahanBakuAktif(long id, boolean aktif) {
        AuthService.requireAdmin();
        try {
            BahanBaku existing = bahanBakuDAO.findById(id);
            if (existing == null) {
                throw new IllegalArgumentException("Bahan baku tidak ditemukan.");
            }
            if (!aktif) {
                List<String> menuPemakai = bahanBakuDAO.findMenuAktifPemakaiBahan(id);
                if (!menuPemakai.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Bahan baku tidak dapat dinonaktifkan karena masih dipakai pada resep menu aktif: "
                                    + String.join(", ", menuPemakai)
                    );
                }
            }
            bahanBakuDAO.setAktif(id, aktif);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah status bahan baku: " + e.getMessage(), e);
        }
    }

    // ==================== MENU & RESEP ====================

    public List<Menu> getAllMenu() {
        AuthService.requireAdmin();
        try {
            return menuDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar menu: " + e.getMessage(), e);
        }
    }

    public List<Menu> getMenuAktif() {
        AuthService.requireAdminOrKasir();
        try {
            return menuDAO.findAktif();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat menu aktif: " + e.getMessage(), e);
        }
    }

    public List<ResepItem> getResepByMenu(long idMenu) {
        AuthService.requireAdmin();
        try {
            return resepDAO.findByMenuId(idMenu);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat resep menu: " + e.getMessage(), e);
        }
    }

    public Menu simpanMenuDanResep(Menu menu, List<ResepItem> items) {
        AuthService.requireAdmin();
        if (menu == null || menu.getNama() == null || menu.getNama().isBlank()) {
            throw new IllegalArgumentException("Nama menu wajib diisi.");
        }
        if (menu.getHarga() <= 0) {
            throw new IllegalArgumentException("Harga menu harus lebih dari 0.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Resep menu minimal harus memiliki 1 bahan baku.");
        }

        Set<Long> seenBahan = new HashSet<>();
        for (ResepItem item : items) {
            if (item.getTakaranPerPorsi() <= 0) {
                throw new IllegalArgumentException("Takaran per porsi harus lebih dari 0.");
            }
            if (!seenBahan.add(item.getIdBahan())) {
                throw new IllegalArgumentException("Bahan baku tidak boleh duplikat dalam satu resep.");
            }
        }

        menu.setNama(menu.getNama().trim());
        Connection conn = null;
        try {
            for (ResepItem item : items) {
                BahanBaku bahan = bahanBakuDAO.findById(item.getIdBahan());
                if (bahan == null || !bahan.isAktif()) {
                    throw new IllegalArgumentException("Hanya bahan baku aktif yang dapat dipilih untuk resep.");
                }
            }

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (menu.getId() <= 0) {
                menu.setAktif(true);
                menuDAO.insert(conn, menu);
            } else {
                menuDAO.update(conn, menu);
                resepDAO.deleteByMenuId(conn, menu.getId());
            }
            resepDAO.insertBatch(conn, menu.getId(), items);

            conn.commit();
            return menu;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new RuntimeException("Gagal menyimpan menu dan resep: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void setMenuAktif(long id, boolean aktif) {
        AuthService.requireAdmin();
        try {
            Menu existing = menuDAO.findById(id);
            if (existing == null) {
                throw new IllegalArgumentException("Menu tidak ditemukan.");
            }
            menuDAO.setAktif(id, aktif);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah status menu: " + e.getMessage(), e);
        }
    }

    // ==================== PELANGGAN ====================

    public List<Pelanggan> getAllPelanggan() {
        AuthService.requireAdminOrKasir();
        try {
            return pelangganDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar pelanggan: " + e.getMessage(), e);
        }
    }

    public Pelanggan tambahPelanggan(String nama, String noHp, String alamat) {
        AuthService.requireAdminOrKasir();
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        try {
            Pelanggan p = new Pelanggan(
                    0,
                    nama.trim(),
                    noHp != null ? noHp.trim() : "",
                    alamat != null ? alamat.trim() : ""
            );
            pelangganDAO.insert(p);
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah pelanggan: " + e.getMessage(), e);
        }
    }

    public void ubahPelanggan(long id, String nama, String noHp, String alamat) {
        AuthService.requireAdminOrKasir();
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        try {
            Pelanggan existing = pelangganDAO.findById(id);
            if (existing == null) {
                throw new IllegalArgumentException("Pelanggan tidak ditemukan.");
            }
            existing.setNama(nama.trim());
            existing.setNoHp(noHp != null ? noHp.trim() : "");
            existing.setAlamat(alamat != null ? alamat.trim() : "");
            pelangganDAO.update(existing);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah pelanggan: " + e.getMessage(), e);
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
