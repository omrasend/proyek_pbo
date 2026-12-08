package katering.model;

import katering.util.FormatUtil;

/**
 * Merepresentasikan master data menu katering beserta harga per porsi.
 */
public class Menu {
    private long id;
    private String nama;
    private long harga;
    private boolean aktif;

    public Menu() {
    }

    public Menu(long id, String nama, long harga, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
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

    public long getHarga() {
        return harga;
    }

    public void setHarga(long harga) {
        this.harga = harga;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return nama + " - " + FormatUtil.formatRupiah(harga);
    }
}
