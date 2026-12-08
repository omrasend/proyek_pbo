package katering.model;

/**
 * Merepresentasikan data pesanan katering.
 */
public class Pesanan {
    private long id;
    private long idPelanggan;
    private String namaPelanggan;
    private String noHpPelanggan;
    private long idUser;
    private String usernameKasir;
    private String tglPesan;
    private String tglAcara;
    private String tglProduksi;
    private String alamatKirim;
    private long total;
    private String status;

    public Pesanan() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(long idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNoHpPelanggan() {
        return noHpPelanggan;
    }

    public void setNoHpPelanggan(String noHpPelanggan) {
        this.noHpPelanggan = noHpPelanggan;
    }

    public long getIdUser() {
        return idUser;
    }

    public void setIdUser(long idUser) {
        this.idUser = idUser;
    }

    public String getUsernameKasir() {
        return usernameKasir;
    }

    public void setUsernameKasir(String usernameKasir) {
        this.usernameKasir = usernameKasir;
    }

    public String getTglPesan() {
        return tglPesan;
    }

    public void setTglPesan(String tglPesan) {
        this.tglPesan = tglPesan;
    }

    public String getTglAcara() {
        return tglAcara;
    }

    public void setTglAcara(String tglAcara) {
        this.tglAcara = tglAcara;
    }

    public String getTglProduksi() {
        return tglProduksi;
    }

    public void setTglProduksi(String tglProduksi) {
        this.tglProduksi = tglProduksi;
    }

    public String getAlamatKirim() {
        return alamatKirim;
    }

    public void setAlamatKirim(String alamatKirim) {
        this.alamatKirim = alamatKirim;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
