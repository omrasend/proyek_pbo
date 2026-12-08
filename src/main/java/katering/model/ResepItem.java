package katering.model;

/**
 * Merepresentasikan satu item bahan baku dalam resep suatu menu.
 */
public class ResepItem {
    private long idMenu;
    private long idBahan;
    private String namaBahan;
    private String satuanBahan;
    private double takaranPerPorsi;

    public ResepItem() {
    }

    public ResepItem(long idMenu, long idBahan, String namaBahan, String satuanBahan, double takaranPerPorsi) {
        this.idMenu = idMenu;
        this.idBahan = idBahan;
        this.namaBahan = namaBahan;
        this.satuanBahan = satuanBahan;
        this.takaranPerPorsi = takaranPerPorsi;
    }

    public long getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(long idMenu) {
        this.idMenu = idMenu;
    }

    public long getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(long idBahan) {
        this.idBahan = idBahan;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public String getSatuanBahan() {
        return satuanBahan;
    }

    public void setSatuanBahan(String satuanBahan) {
        this.satuanBahan = satuanBahan;
    }

    public double getTakaranPerPorsi() {
        return takaranPerPorsi;
    }

    public void setTakaranPerPorsi(double takaranPerPorsi) {
        this.takaranPerPorsi = takaranPerPorsi;
    }
}
