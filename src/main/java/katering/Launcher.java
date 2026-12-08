package katering;

/**
 * Entry point terpisah untuk fat JAR agar dapat menjalankan JavaFX
 * tanpa error "JavaFX runtime components are missing".
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
