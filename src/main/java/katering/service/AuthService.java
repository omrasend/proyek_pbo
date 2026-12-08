package katering.service;

import katering.dao.UserDAO;
import katering.model.User;
import katering.util.PasswordUtil;

import java.sql.SQLException;
import java.util.List;

/**
 * Service untuk autentikasi, manajemen sesi, dan pengelolaan akun pengguna.
 */
public class AuthService {

    private static User currentUser;
    private final UserDAO userDAO = new UserDAO();

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    /**
     * Memastikan pengguna sudah login. Melempar SecurityException jika belum.
     */
    public static User requireLogin() {
        if (currentUser == null || !currentUser.isAktif()) {
            throw new SecurityException("Sesi tidak valid. Silakan login terlebih dahulu.");
        }
        return currentUser;
    }

    /**
     * Memastikan pengguna aktif memiliki peran ADMIN.
     */
    public static User requireAdmin() {
        User user = requireLogin();
        if (!user.isAdmin()) {
            throw new SecurityException("Akses ditolak: fitur ini hanya untuk Admin.");
        }
        return user;
    }

    /**
     * Memastikan pengguna aktif memiliki peran KASIR.
     */
    public static User requireKasir() {
        User user = requireLogin();
        if (!user.isKasir()) {
            throw new SecurityException("Akses ditolak: fitur ini hanya untuk Kasir.");
        }
        return user;
    }

    /**
     * Memastikan pengguna aktif memiliki peran ADMIN atau KASIR.
     */
    public static User requireAdminOrKasir() {
        User user = requireLogin();
        if (!user.isAdmin() && !user.isKasir()) {
            throw new SecurityException("Akses ditolak.");
        }
        return user;
    }

    /**
     * Melakukan login dan menyimpan user aktif di sesi.
     */
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username atau password salah");
        }
        try {
            User user = userDAO.findByUsername(username.trim());
            if (user == null || !user.isAktif() || !PasswordUtil.verify(password, user.getPassword())) {
                throw new IllegalArgumentException("Username atau password salah");
            }
            currentUser = user;
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengakses data pengguna: " + e.getMessage(), e);
        }
    }

    public List<User> getAllUsers() {
        requireAdmin();
        try {
            return userDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar akun: " + e.getMessage(), e);
        }
    }

    public User tambahAkun(String username, String password, String role) {
        requireAdmin();
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password minimal 4 karakter.");
        }
        if (!"ADMIN".equals(role) && !"KASIR".equals(role)) {
            throw new IllegalArgumentException("Peran harus ADMIN atau KASIR.");
        }
        String cleanUsername = username.trim();
        try {
            if (userDAO.findByUsername(cleanUsername) != null) {
                throw new IllegalArgumentException("Username '" + cleanUsername + "' sudah digunakan.");
            }
            User user = new User();
            user.setUsername(cleanUsername);
            user.setPassword(PasswordUtil.hash(password));
            user.setRole(role);
            user.setAktif(true);
            userDAO.insert(user);
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah akun: " + e.getMessage(), e);
        }
    }

    public void ubahRole(long userId, String roleBaru) {
        User admin = requireAdmin();
        if (!"ADMIN".equals(roleBaru) && !"KASIR".equals(roleBaru)) {
            throw new IllegalArgumentException("Peran harus ADMIN atau KASIR.");
        }
        try {
            User target = userDAO.findById(userId);
            if (target == null) {
                throw new IllegalArgumentException("Akun tidak ditemukan.");
            }
            if (target.isAdmin() && !"ADMIN".equals(roleBaru) && target.isAktif()) {
                if (userDAO.countActiveAdmins() <= 1) {
                    throw new IllegalArgumentException("Tidak dapat mengubah peran Admin aktif terakhir.");
                }
                if (target.getId() == admin.getId()) {
                    throw new IllegalArgumentException("Anda tidak dapat mengubah peran akun sendiri menjadi KASIR.");
                }
            }
            userDAO.updateRole(userId, roleBaru);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah peran akun: " + e.getMessage(), e);
        }
    }

    public void resetPassword(long userId, String passwordBaru) {
        requireAdmin();
        if (passwordBaru == null || passwordBaru.length() < 4) {
            throw new IllegalArgumentException("Password baru minimal 4 karakter.");
        }
        try {
            User target = userDAO.findById(userId);
            if (target == null) {
                throw new IllegalArgumentException("Akun tidak ditemukan.");
            }
            userDAO.updatePassword(userId, PasswordUtil.hash(passwordBaru));
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mereset password: " + e.getMessage(), e);
        }
    }

    public void setStatusAktif(long userId, boolean aktif) {
        User admin = requireAdmin();
        try {
            User target = userDAO.findById(userId);
            if (target == null) {
                throw new IllegalArgumentException("Akun tidak ditemukan.");
            }
            if (!aktif) {
                if (target.getId() == admin.getId()) {
                    throw new IllegalArgumentException("Tidak dapat menonaktifkan akun yang sedang Anda gunakan.");
                }
                if (target.isAdmin() && target.isAktif() && userDAO.countActiveAdmins() <= 1) {
                    throw new IllegalArgumentException("Tidak dapat menonaktifkan Admin aktif terakhir.");
                }
            }
            userDAO.setAktif(userId, aktif);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah status akun: " + e.getMessage(), e);
        }
    }
}
