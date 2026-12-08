package katering.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitas hashing dan verifikasi password menggunakan BCrypt.
 */
public class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * Menghasilkan hash BCrypt dari password teks asli.
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
    }

    /**
     * Memeriksa kecocokan password teks asli dengan hash BCrypt tersimpan.
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null || hashedPassword.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
