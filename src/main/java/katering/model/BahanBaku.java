package katering.model;

/**
 * Merepresentasikan master data bahan baku beserta satuan ukurnya.
 */
public class BahanBaku {
    private long id;
    private String nama;
    private String satuan;
    private boolean aktif;

    public BahanBaku() {
    }

    public BahanBaku(long id, String nama, String satuan, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.satuan = satuan;
        this.aktif = aktif;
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

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return nama + " (" + satuan + ")";
    }
}
