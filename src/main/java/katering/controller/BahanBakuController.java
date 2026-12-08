package katering.controller;

import katering.model.BahanBaku;
import katering.service.MasterService;

import java.util.List;

/**
 * Controller untuk layar Kelola Bahan Baku.
 */
public class BahanBakuController {

    private final MasterService masterService = new MasterService();

    public List<BahanBaku> muatSemuaBahan() {
        return masterService.getAllBahanBaku();
    }

    public boolean cekDipakaiDiResep(long idBahan) {
        return masterService.isBahanDipakaiDiResep(idBahan);
    }

    public BahanBaku tambahBahan(String nama, String satuan) {
        return masterService.tambahBahanBaku(nama, satuan);
    }

    public void ubahBahan(long id, String nama, String satuan) {
        masterService.ubahBahanBaku(id, nama, satuan);
    }

    public void ubahStatusAktif(long id, boolean aktif) {
        masterService.setBahanBakuAktif(id, aktif);
    }
}
