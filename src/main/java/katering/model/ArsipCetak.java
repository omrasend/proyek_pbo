package katering.model;

/**
 * Merepresentasikan catatan arsip dokumen PDF (NOTA atau KUITANSI).
 */
public class ArsipCetak {
    private long id;
    private long idPesanan;
    private Long idPembayaran;
    private String namaPelanggan;
    private String jenis;
    private String tglCetak;
    private String filePath;

    public ArsipCetak() {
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

    public Long getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(Long idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getTglCetak() {
        return tglCetak;
    }

    public void setTglCetak(String tglCetak) {
        this.tglCetak = tglCetak;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
