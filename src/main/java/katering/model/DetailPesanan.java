package katering.model;

/**
 * Merepresentasikan rincian item menu pada sebuah pesanan.
 */
public class DetailPesanan {
    private long id;
    private long idPesanan;
    private long idMenu;
    private String namaMenu;
    private int jumlah;
    private long hargaSatuan;
    private long subtotal;

    public DetailPesanan() {
    }

    public DetailPesanan(long idMenu, String namaMenu, int jumlah, long hargaSatuan) {
        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = hargaSatuan * jumlah;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(long idPesanan) {
        this.idPesanan = idPesanan;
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

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
        this.subtotal = this.hargaSatuan * jumlah;
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(long hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
        this.subtotal = hargaSatuan * this.jumlah;
    }

    public long getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(long subtotal) {
        this.subtotal = subtotal;
    }
}
