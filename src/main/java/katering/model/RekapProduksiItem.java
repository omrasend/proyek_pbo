package katering.model;

/**
 * Item rekap produksi per menu pada tanggal produksi tertentu.
 */
public class RekapProduksiItem {
    private long idMenu;
    private String namaMenu;
    private int totalPorsi;

    public RekapProduksiItem() {
    }

    public RekapProduksiItem(long idMenu, String namaMenu, int totalPorsi) {
        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.totalPorsi = totalPorsi;
    }

    public long getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(long idMenu) {
        this.idMenu = idMenu;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public int getTotalPorsi() {
        return totalPorsi;
    }

    public void setTotalPorsi(int totalPorsi) {
        this.totalPorsi = totalPorsi;
    }
}
