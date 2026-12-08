package katering.model;

/**
 * Item kebutuhan bahan baku hasil akumulasi resep pesanan pada tanggal produksi tertentu.
 */
public class KebutuhanBahanItem {
    private long idBahan;
    private String namaBahan;
    private String satuan;
    private double totalKebutuhan;

    public KebutuhanBahanItem() {
    }

    public KebutuhanBahanItem(long idBahan, String namaBahan, String satuan, double totalKebutuhan) {
        this.idBahan = idBahan;
        this.namaBahan = namaBahan;
        this.satuan = satuan;
        this.totalKebutuhan = totalKebutuhan;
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

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public double getTotalKebutuhan() {
        return totalKebutuhan;
    }

    public void setTotalKebutuhan(double totalKebutuhan) {
        this.totalKebutuhan = totalKebutuhan;
    }
}
