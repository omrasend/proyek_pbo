package katering.controller;

import katering.model.User;
import katering.service.AuthService;

import java.util.List;

/**
 * Controller untuk layar Kelola Akun Pengguna.
 */
public class KelolaAkunController {

    private final AuthService authService = new AuthService();

    public List<User> muatSemuaAkun() {
        return authService.getAllUsers();
    }

    public User tambahAkun(String username, String password, String role) {
        return authService.tambahAkun(username, password, role);
    }

    public void ubahRole(long userId, String roleBaru) {
        authService.ubahRole(userId, roleBaru);
    }

    public void resetPassword(long userId, String passwordBaru) {
        authService.resetPassword(userId, passwordBaru);
    }

    public void ubahStatusAktif(long userId, boolean aktif) {
        authService.setStatusAktif(userId, aktif);
    }
}
