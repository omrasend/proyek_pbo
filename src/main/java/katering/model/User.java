package katering.model;

/**
 * Merepresentasikan akun pengguna aplikasi (ADMIN atau KASIR).
 */
public class User {
    private long id;
    private String username;
    private String password;
    private String role;
    private boolean aktif;

    public User() {
    }

    public User(long id, String username, String password, String role, boolean aktif) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.aktif = aktif;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public boolean isKasir() {
        return "KASIR".equalsIgnoreCase(role);
    }
}
