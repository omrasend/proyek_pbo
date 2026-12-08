package katering.service;

import katering.dao.PesananDAO;
import katering.model.ArsipCetak;
import katering.model.BahanBaku;
import katering.model.DetailPesanan;
import katering.model.KebutuhanBahanItem;
import katering.model.Menu;
import katering.model.Pelanggan;
import katering.model.Pembayaran;
import katering.model.Pesanan;
import katering.model.ResepItem;
import katering.model.User;
import katering.util.DBConnection;
import katering.util.DatabaseInitializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian unit untuk lapisan Service berdasarkan skenario penerimaan.
 */
class KateringServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;
    private MasterService masterService;
    private PesananService pesananService;
    private PembayaranService pembayaranService;
    private ProduksiService produksiService;
    private LaporanService laporanService;
    private CetakService cetakService;

    @BeforeEach
    void setUp() {
        DBConnection.setDatabasePath(tempDir.resolve("test_katering.db").toString());
        DatabaseInitializer.initialize();

        authService = new AuthService();
        masterService = new MasterService();
        pesananService = new PesananService();
        pembayaranService = new PembayaranService();
        produksiService = new ProduksiService();
        laporanService = new LaporanService();
        cetakService = new CetakService();
    }

    @AfterEach
    void tearDown() {
        AuthService.logout();
    }

    private User buatDanLoginKasir() {
        authService.login("admin", "admin123");
        authService.tambahAkun("kasir1", "kasir123", "KASIR");
        AuthService.logout();
        return authService.login("kasir1", "kasir123");
    }

    private Menu siapkanMenuSample(String namaMenu, long harga) {
        authService.login("admin", "admin123");
        BahanBaku beras = masterService.tambahBahanBaku("Beras", "kg");
        BahanBaku ayam = masterService.tambahBahanBaku("Ayam", "kg");

        Menu menu = new Menu(0, namaMenu, harga, true);
        List<ResepItem> resep = List.of(
                new ResepItem(0, beras.getId(), beras.getNama(), beras.getSatuan(), 0.15),
                new ResepItem(0, ayam.getId(), ayam.getNama(), ayam.getSatuan(), 0.10)
        );
        return masterService.simpanMenuDanResep(menu, resep);
    }

    @Test
    void skenario01_loginPasswordSalahDitolakDenganPesanUmum() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.login("admin", "salah123"));
        assertEquals("Username atau password salah", ex.getMessage());
        assertNull(AuthService.getCurrentUser());
    }

    @Test
    void skenario02_kasirMemanggilFungsiAdminDitolak() {
        buatDanLoginKasir();
        assertThrows(SecurityException.class, () -> authService.tambahAkun("baru", "1234", "ADMIN"));
        assertThrows(SecurityException.class, () -> masterService.tambahBahanBaku("Gula", "kg"));
        assertThrows(SecurityException.class, () -> laporanService.hitungLaporanPendapatan(LocalDate.now(), LocalDate.now()));
    }

    @Test
    void skenario03_04_05_06_07_validasiDpDanStatusPesanan() {
        Menu menu = siapkanMenuSample("Nasi Box Ayam", 25000);
        AuthService.logout();
        buatDanLoginKasir();

        Pelanggan pel = masterService.tambahPelanggan("Budi", "08123", "Jakarta");
        LocalDate besok = LocalDate.now().plusDays(1);
        LocalDate lusa = LocalDate.now().plusDays(2);
        List<DetailPesanan> items = List.of(new DetailPesanan(menu.getId(), menu.getNama(), 200, menu.getHarga()));

        long total = 200L * 25000L;
        assertEquals(5_000_000L, total);
        assertEquals(1_500_000L, pesananService.hitungDpMinimum(total));

        // Skenario 4: DP 1.499.999 ditolak
        assertThrows(IllegalArgumentException.class,
                () -> pesananService.simpanPesananBaru(pel.getId(), lusa, besok, "Jakarta", items, 1_499_999L));

        // Skenario 5: DP 5.000.001 ditolak
        assertThrows(IllegalArgumentException.class,
                () -> pesananService.simpanPesananBaru(pel.getId(), lusa, besok, "Jakarta", items, 5_000_001L));

        // Skenario 6: DP 2.000.000 -> DIKONFIRMASI, sisa 3.000.000
        var hasil1 = pesananService.simpanPesananBaru(pel.getId(), lusa, besok, "Jakarta", items, 2_000_000L);
        assertEquals("DIKONFIRMASI", hasil1.pesanan().getStatus());
        var ringkasan1 = pembayaranService.getRingkasanPembayaran(hasil1.pesanan().getId());
        assertEquals(3_000_000L, ringkasan1.sisaTagihan());

        // Skenario 7: DP 5.000.000 -> LUNAS
        var hasil2 = pesananService.simpanPesananBaru(pel.getId(), lusa, besok, "Jakarta", items, 5_000_000L);
        assertEquals("LUNAS", hasil2.pesanan().getStatus());
    }

    @Test
    void skenario08_09_validasiPelunasanBertahapDanLunas() {
        Menu menu = siapkanMenuSample("Nasi Box Ayam", 25000);
        AuthService.logout();
        buatDanLoginKasir();

        Pelanggan pel = masterService.tambahPelanggan("Siti", "08124", "Depok");
        LocalDate besok = LocalDate.now().plusDays(1);
        LocalDate lusa = LocalDate.now().plusDays(2);
        List<DetailPesanan> items = List.of(new DetailPesanan(menu.getId(), menu.getNama(), 200, menu.getHarga()));

        var hasil = pesananService.simpanPesananBaru(pel.getId(), lusa, besok, "Depok", items, 2_000_000L);
        long idPesanan = hasil.pesanan().getId();

        // Skenario 8: Pelunasan 3.000.001 pada sisa 3.000.000 ditolak
        assertThrows(IllegalArgumentException.class,
                () -> pembayaranService.prosesPelunasan(idPesanan, 3_000_001L));

        // Skenario 9: Pelunasan 1.000.000 lalu 2.000.000 -> LUNAS setelah pembayaran kedua
        pembayaranService.prosesPelunasan(idPesanan, 1_000_000L);
        var ringkasanTengah = pembayaranService.getRingkasanPembayaran(idPesanan);
        assertEquals("DIKONFIRMASI", ringkasanTengah.pesanan().getStatus());
        assertEquals(2_000_000L, ringkasanTengah.sisaTagihan());

        pembayaranService.prosesPelunasan(idPesanan, 2_000_000L);
        var ringkasanAkhir = pembayaranService.getRingkasanPembayaran(idPesanan);
        assertEquals("LUNAS", ringkasanAkhir.pesanan().getStatus());
        assertEquals(0L, ringkasanAkhir.sisaTagihan());
    }

    @Test
    void skenario10_11_12_rekapProduksiDanAkumulasiKebutuhanBahan() {
        Menu menu = siapkanMenuSample("Nasi Box Ayam", 25000); // beras 0.15 kg, ayam 0.10 kg
        AuthService.logout();
        buatDanLoginKasir();

        Pelanggan pel = masterService.tambahPelanggan("Andi", "08125", "Bogor");
        LocalDate tglProd1 = LocalDate.now().plusDays(1);
        LocalDate tglProd2 = LocalDate.now().plusDays(3);
        LocalDate tglAcara = LocalDate.now().plusDays(5);

        // Pesanan 1: 120 porsi di tglProd1
        pesananService.simpanPesananBaru(pel.getId(), tglAcara, tglProd1, "Bogor",
                List.of(new DetailPesanan(menu.getId(), menu.getNama(), 120, menu.getHarga())), 1_000_000L);

        // Pesanan 2: 80 porsi di tglProd1 (total tglProd1 = 200 porsi)
        pesananService.simpanPesananBaru(pel.getId(), tglAcara, tglProd1, "Bogor",
                List.of(new DetailPesanan(menu.getId(), menu.getNama(), 80, menu.getHarga())), 1_000_000L);

        // Pesanan 3: 50 porsi di tglProd2 (tidak boleh ikut di rekap tglProd1)
        pesananService.simpanPesananBaru(pel.getId(), tglAcara, tglProd2, "Bogor",
                List.of(new DetailPesanan(menu.getId(), menu.getNama(), 50, menu.getHarga())), 500_000L);

        var rekap1 = produksiService.hitungRekapProduksi(tglProd1);
        assertEquals(2, rekap1.jumlahPesanan());
        assertEquals(200, rekap1.rekapMenu().get(0).getTotalPorsi());

        double kebutuhanAyam = rekap1.kebutuhanBahan().stream()
                .filter(b -> b.getNamaBahan().equals("Ayam"))
                .findFirst().map(KebutuhanBahanItem::getTotalKebutuhan).orElse(0.0);
        double kebutuhanBeras = rekap1.kebutuhanBahan().stream()
                .filter(b -> b.getNamaBahan().equals("Beras"))
                .findFirst().map(KebutuhanBahanItem::getTotalKebutuhan).orElse(0.0);

        assertEquals(20.0, kebutuhanAyam, 0.0001);
        assertEquals(30.0, kebutuhanBeras, 0.0001);

        var rekap2 = produksiService.hitungRekapProduksi(tglProd2);
        assertEquals(1, rekap2.jumlahPesanan());
        assertEquals(50, rekap2.rekapMenu().get(0).getTotalPorsi());
    }

    @Test
    void skenario13_nonaktifkanMenuPesananLamaTetapUtuh() throws Exception {
        Menu menu = siapkanMenuSample("Nasi Liwet", 30000);
        AuthService.logout();
        buatDanLoginKasir();

        Pelanggan pel = masterService.tambahPelanggan("Dewi", "08126", "Bekasi");
        var hasil = pesananService.simpanPesananBaru(pel.getId(), LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(1), "Bekasi",
                List.of(new DetailPesanan(menu.getId(), menu.getNama(), 10, menu.getHarga())), 100_000L);

        AuthService.logout();
        authService.login("admin", "admin123");
        masterService.setMenuAktif(menu.getId(), false);

        assertTrue(masterService.getMenuAktif().isEmpty());
        PesananDAO pDao = new PesananDAO();
        Pesanan tersimpan = pDao.findById(hasil.pesanan().getId());
        assertNotNull(tersimpan);
        assertEquals(300_000L, tersimpan.getTotal());
        assertEquals(1, pDao.findDetailByPesananId(tersimpan.getId()).size());
    }

    @Test
    void skenario14_adminTidakBisaNonaktifkanDiriSendiriAtauAdminTerakhir() {
        User admin = authService.login("admin", "admin123");
        assertThrows(IllegalArgumentException.class,
                () -> authService.setStatusAktif(admin.getId(), false));
    }

    @Test
    void skenario15_rollbackSaatSimpanPesananGagalDiTengah() {
        Menu menu = siapkanMenuSample("Nasi Gudeg", 20000);
        AuthService.logout();
        buatDanLoginKasir();

        Pelanggan pel = masterService.tambahPelanggan("Eko", "08127", "Tangerang");
        List<DetailPesanan> items = List.of(new DetailPesanan(menu.getId(), menu.getNama(), 10, menu.getHarga()));

        assertThrows(RuntimeException.class, () ->
                pesananService.simpanPesananBaru(
                        pel.getId(),
                        LocalDate.now().plusDays(2),
                        LocalDate.now().plusDays(1),
                        "Tangerang",
                        items,
                        100_000L,
                        () -> {
                            throw new RuntimeException("Simulasi error di tengah transaksi");
                        }
                )
        );

        assertTrue(pembayaranService.cariPesananBelumLunas("").isEmpty());
    }

    @Test
    void skenario16_cetakUlangKuitansiRegenerasiJikaFileHilang() {
        Menu menu = siapkanMenuSample("Nasi Kuning", 22000);
        AuthService.logout();
        buatDanLoginKasir();

        Pelanggan pel = masterService.tambahPelanggan("Rina", "08128", "Jakarta");
        var hasil = pesananService.simpanPesananBaru(
                pel.getId(), LocalDate.now().plusDays(2), LocalDate.now().plusDays(1),
                "Jakarta", List.of(new DetailPesanan(menu.getId(), menu.getNama(), 10, menu.getHarga())), 100_000L);

        Pembayaran pelunasan = pembayaranService.prosesPelunasan(hasil.pesanan().getId(), 120_000L);
        ArsipCetak arsip = cetakService.cetakDanArsipkanKuitansi(hasil.pesanan().getId(), pelunasan.getId());

        File fileAsli = new File(arsip.getFilePath());
        assertTrue(fileAsli.exists());
        assertTrue(fileAsli.delete());
        assertFalse(fileAsli.exists());

        File fileHasil = cetakService.siapkanFileCetakUlang(arsip.getId());
        assertTrue(fileHasil.exists());
        fileHasil.delete();
    }

    @Test
    void skenario17_laporanPendapatanRentangTanggal() {
        Menu menu = siapkanMenuSample("Nasi Uduk", 20000);
        AuthService.logout();
        buatDanLoginKasir();

        Pelanggan pel = masterService.tambahPelanggan("Fajar", "08129", "Jakarta");
        var hasil = pesananService.simpanPesananBaru(
                pel.getId(), LocalDate.now().plusDays(2), LocalDate.now().plusDays(1),
                "Jakarta", List.of(new DetailPesanan(menu.getId(), menu.getNama(), 20, menu.getHarga())), 150_000L);
        pembayaranService.prosesPelunasan(hasil.pesanan().getId(), 250_000L);

        AuthService.logout();
        authService.login("admin", "admin123");

        var laporan = laporanService.hitungLaporanPendapatan(LocalDate.now(), LocalDate.now());
        assertEquals(2, laporan.jumlahTransaksi());
        assertEquals(400_000L, laporan.totalPendapatan());
    }

    @Test
    void ubahBahanBakuSatuanDitolakJikaSudahDipakaiDiResep() {
        Menu menu = siapkanMenuSample("Nasi Padang", 30000);
        assertNotNull(menu);
        List<BahanBaku> semua = masterService.getAllBahanBaku();
        BahanBaku beras = semua.stream().filter(b -> b.getNama().equals("Beras")).findFirst().orElseThrow();

        // Nama boleh diubah jika satuan tetap sama
        masterService.ubahBahanBaku(beras.getId(), "Beras Pandan Wangi", "kg");

        // Satuan ditolak jika diubah
        assertThrows(IllegalArgumentException.class,
                () -> masterService.ubahBahanBaku(beras.getId(), "Beras Pandan Wangi", "gram"));
    }
}
