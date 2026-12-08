package katering.controller;

import katering.model.User;
import katering.service.AuthService;

/**
 * Controller untuk layar login.
 */
public class LoginController {

    private final AuthService authService = new AuthService();

    public User prosesLogin(String username, String password) {
        return authService.login(username, password);
    }

    public void prosesLogout() {
        AuthService.logout();
    }
}
