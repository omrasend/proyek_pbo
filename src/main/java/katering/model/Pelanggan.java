package katering.model;

/**
 * Merepresentasikan data pelanggan katering.
 */
public class Pelanggan {
    private long id;
    private String nama;
    private String noHp;
    private String alamat;

    public Pelanggan() {
    }

    public Pelanggan(long id, String nama, String noHp, String alamat) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String toString() {
        if (noHp != null && !noHp.isBlank()) {
            return nama + " (" + noHp + ")";
        }
        return nama;
    }
}
