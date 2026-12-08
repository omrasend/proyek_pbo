package katering.controller;

import katering.model.BahanBaku;
import katering.model.Menu;
import katering.model.ResepItem;
import katering.service.MasterService;

import java.util.List;

/**
 * Controller untuk layar Kelola Menu dan Resep.
 */
public class MenuResepController {

    private final MasterService masterService = new MasterService();

    public List<Menu> muatSemuaMenu() {
        return masterService.getAllMenu();
    }

    public List<BahanBaku> muatBahanAktif() {
        return masterService.getBahanBakuAktif();
    }

    public List<ResepItem> muatResepMenu(long idMenu) {
        return masterService.getResepByMenu(idMenu);
    }

    public Menu simpanMenuDanResep(Menu menu, List<ResepItem> items) {
        return masterService.simpanMenuDanResep(menu, items);
    }

    public void ubahStatusAktif(long idMenu, boolean aktif) {
        masterService.setMenuAktif(idMenu, aktif);
    }
}
