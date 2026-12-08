package katering.model;

/**
 * Merepresentasikan riwayat transaksi pembayaran (DP maupun PELUNASAN).
 */
public class Pembayaran {
    private long id;
    private long idPesanan;
    private long idUser;
    private String usernamePetugas;
    private String namaPelanggan;
    private String tanggal;
    private String jenis;
    private long nominal;

    public Pembayaran() {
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

    public long getIdUser() {
        return idUser;
    }

    public void setIdUser(long idUser) {
        this.idUser = idUser;
    }

    public String getUsernamePetugas() {
        return usernamePetugas;
    }

    public void setUsernamePetugas(String usernamePetugas) {
        this.usernamePetugas = usernamePetugas;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public long getNominal() {
        return nominal;
    }

    public void setNominal(long nominal) {
        this.nominal = nominal;
    }
}
