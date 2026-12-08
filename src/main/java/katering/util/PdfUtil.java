package katering.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import katering.model.DetailPesanan;
import katering.model.KebutuhanBahanItem;
import katering.model.Pembayaran;
import katering.model.Pesanan;
import katering.model.RekapProduksiItem;

import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Utilitas pembuatan dokumen PDF (Nota, Kuitansi, Rekap Produksi, Laporan Pendapatan)
 * menggunakan OpenPDF dan pembukaan file melalui aplikasi pembaca PDF bawaan sistem.
 */
public class PdfUtil {

    private static final Font FONT_JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(30, 58, 95));
    private static final Font FONT_SUBJUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
    private static final Font FONT_HEADER_TABEL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font FONT_ISI = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
    private static final Font FONT_TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
    private static final Color WARNA_HEADER = new Color(30, 41, 59);
    private static final Color WARNA_BELANG = new Color(248, 250, 252);

    private PdfUtil() {
    }

    public static File cetakNota(Pesanan pesanan, List<DetailPesanan> details, Pembayaran pembayaranDp) throws IOException {
        File dir = new File("arsip" + File.separator + "nota");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String nomor = FormatUtil.formatNomorPesanan(pesanan.getId());
        File file = new File(dir, "nota_" + nomor + ".pdf");

        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            tambahKop(doc, "NOTA PESANAN KATERING");

            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100);
            info.setSpacingAfter(12);
            tambahBarisInfo(info, "Nomor Pesanan", nomor);
            tambahBarisInfo(info, "Tanggal Pesan", FormatUtil.formatTanggalTampil(pesanan.getTglPesan()));
            tambahBarisInfo(info, "Pelanggan", pesanan.getNamaPelanggan()
                    + (pesanan.getNoHpPelanggan() != null && !pesanan.getNoHpPelanggan().isBlank()
                    ? " (" + pesanan.getNoHpPelanggan() + ")" : ""));
            tambahBarisInfo(info, "Tanggal Acara", FormatUtil.formatTanggalTampil(pesanan.getTglAcara()));
            tambahBarisInfo(info, "Tanggal Produksi", FormatUtil.formatTanggalTampil(pesanan.getTglProduksi()));
            tambahBarisInfo(info, "Alamat Kirim", pesanan.getAlamatKirim() != null ? pesanan.getAlamatKirim() : "-");
            tambahBarisInfo(info, "Status Pesanan", pesanan.getStatus());
            tambahBarisInfo(info, "Kasir", pesanan.getUsernameKasir());
            doc.add(info);

            PdfPTable tabel = new PdfPTable(new float[]{1, 4, 2.5f, 1.5f, 2.5f});
            tabel.setWidthPercentage(100);
            tabel.setSpacingAfter(12);
            tambahHeaderTabel(tabel, "No", "Menu", "Harga Satuan", "Jumlah", "Subtotal");

            int no = 1;
            for (DetailPesanan d : details) {
                Color bg = (no % 2 == 0) ? WARNA_BELANG : Color.WHITE;
                tambahSel(tabel, String.valueOf(no++), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tabel, d.getNamaMenu(), Element.ALIGN_LEFT, bg, FONT_ISI);
                tambahSel(tabel, FormatUtil.formatRupiah(d.getHargaSatuan()), Element.ALIGN_RIGHT, bg, FONT_ISI);
                tambahSel(tabel, String.valueOf(d.getJumlah()), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tabel, FormatUtil.formatRupiah(d.getSubtotal()), Element.ALIGN_RIGHT, bg, FONT_ISI);
            }
            doc.add(tabel);

            long nominalDp = pembayaranDp != null ? pembayaranDp.getNominal() : 0;
            long sisa = pesanan.getTotal() - nominalDp;

            PdfPTable ringkasan = new PdfPTable(2);
            ringkasan.setWidthPercentage(55);
            ringkasan.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tambahBarisInfo(ringkasan, "Total Tagihan", FormatUtil.formatRupiah(pesanan.getTotal()));
            tambahBarisInfo(ringkasan, "Pembayaran DP", FormatUtil.formatRupiah(nominalDp));
            tambahBarisInfo(ringkasan, "Sisa Tagihan", FormatUtil.formatRupiah(sisa));
            doc.add(ringkasan);
            doc.close();

        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF nota: " + e.getMessage(), e);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
        }
        return file;
    }

    public static File cetakKuitansi(Pesanan pesanan, Pembayaran pembayaran, long totalTerbayar, long sisaTagihan) throws IOException {
        File dir = new File("arsip" + File.separator + "kuitansi");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String nomor = FormatUtil.formatNomorPesanan(pesanan.getId());
        File file = new File(dir, "kuitansi_" + nomor + "_PMB-" + pembayaran.getId() + ".pdf");

        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            tambahKop(doc, "KUITANSI PEMBAYARAN");

            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100);
            info.setSpacingAfter(16);
            tambahBarisInfo(info, "Nomor Pesanan", nomor);
            tambahBarisInfo(info, "No. Transaksi Bayar", "PMB-" + String.format("%04d", pembayaran.getId()));
            tambahBarisInfo(info, "Tanggal Pembayaran", FormatUtil.formatTanggalTampil(pembayaran.getTanggal()));
            tambahBarisInfo(info, "Pelanggan", pesanan.getNamaPelanggan());
            tambahBarisInfo(info, "Jenis Pembayaran", pembayaran.getJenis());
            tambahBarisInfo(info, "Nominal Dibayar", FormatUtil.formatRupiah(pembayaran.getNominal()));
            tambahBarisInfo(info, "Total Tagihan Pesanan", FormatUtil.formatRupiah(pesanan.getTotal()));
            tambahBarisInfo(info, "Total Sudah Dibayar", FormatUtil.formatRupiah(totalTerbayar));
            tambahBarisInfo(info, "Sisa Tagihan", FormatUtil.formatRupiah(sisaTagihan));
            tambahBarisInfo(info, "Status Pesanan", pesanan.getStatus());
            tambahBarisInfo(info, "Petugas", pembayaran.getUsernamePetugas());
            doc.add(info);

            Paragraph catatan = new Paragraph("Terima kasih atas pembayaran Anda.", FONT_ISI);
            catatan.setSpacingBefore(10);
            doc.add(catatan);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF kuitansi: " + e.getMessage(), e);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
        }
        return file;
    }

    public static File cetakRekapProduksi(
            String tglProduksiIso,
            List<RekapProduksiItem> rekapMenu,
            List<KebutuhanBahanItem> kebutuhanBahan,
            File targetFile
    ) throws IOException {
        if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            tambahKop(doc, "REKAP PRODUKSI & KEBUTUHAN BAHAN");
            Paragraph pTgl = new Paragraph("Tanggal Produksi: " + FormatUtil.formatTanggalTampil(tglProduksiIso), FONT_TEBAL);
            pTgl.setSpacingAfter(12);
            doc.add(pTgl);

            Paragraph sub1 = new Paragraph("1. Rekap Produksi per Menu", FONT_SUBJUDUL);
            sub1.setSpacingAfter(6);
            doc.add(sub1);

            PdfPTable tMenu = new PdfPTable(new float[]{1, 6, 2});
            tMenu.setWidthPercentage(100);
            tMenu.setSpacingAfter(16);
            tambahHeaderTabel(tMenu, "No", "Nama Menu", "Total Porsi");
            int no = 1;
            for (RekapProduksiItem item : rekapMenu) {
                Color bg = (no % 2 == 0) ? WARNA_BELANG : Color.WHITE;
                tambahSel(tMenu, String.valueOf(no++), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tMenu, item.getNamaMenu(), Element.ALIGN_LEFT, bg, FONT_ISI);
                tambahSel(tMenu, String.valueOf(item.getTotalPorsi()), Element.ALIGN_RIGHT, bg, FONT_ISI);
            }
            doc.add(tMenu);

            Paragraph sub2 = new Paragraph("2. Daftar Kebutuhan Bahan Baku", FONT_SUBJUDUL);
            sub2.setSpacingAfter(6);
            doc.add(sub2);

            PdfPTable tBahan = new PdfPTable(new float[]{1, 5, 2.5f, 2});
            tBahan.setWidthPercentage(100);
            tambahHeaderTabel(tBahan, "No", "Nama Bahan Baku", "Total Kebutuhan", "Satuan");
            no = 1;
            for (KebutuhanBahanItem item : kebutuhanBahan) {
                Color bg = (no % 2 == 0) ? WARNA_BELANG : Color.WHITE;
                tambahSel(tBahan, String.valueOf(no++), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tBahan, item.getNamaBahan(), Element.ALIGN_LEFT, bg, FONT_ISI);
                tambahSel(tBahan, FormatUtil.formatDesimal(item.getTotalKebutuhan()), Element.ALIGN_RIGHT, bg, FONT_ISI);
                tambahSel(tBahan, item.getSatuan(), Element.ALIGN_CENTER, bg, FONT_ISI);
            }
            doc.add(tBahan);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF rekap produksi: " + e.getMessage(), e);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
        }
        return targetFile;
    }

    public static File cetakLaporanPendapatan(
            String tglAwalIso,
            String tglAkhirIso,
            List<Pembayaran> transaksi,
            long totalPendapatan,
            File targetFile
    ) throws IOException {
        if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            tambahKop(doc, "LAPORAN PENDAPATAN (UANG MASUK)");
            Paragraph pPeriode = new Paragraph(
                    "Periode: " + FormatUtil.formatTanggalTampil(tglAwalIso)
                            + " s/d " + FormatUtil.formatTanggalTampil(tglAkhirIso),
                    FONT_TEBAL
            );
            pPeriode.setSpacingAfter(4);
            doc.add(pPeriode);

            Paragraph pSummary = new Paragraph(
                    "Jumlah Transaksi: " + transaksi.size()
                            + "   |   Total Pendapatan: " + FormatUtil.formatRupiah(totalPendapatan),
                    FONT_TEBAL
            );
            pSummary.setSpacingAfter(12);
            doc.add(pSummary);

            PdfPTable tabel = new PdfPTable(new float[]{1, 2.2f, 2.2f, 3.5f, 2, 2.5f});
            tabel.setWidthPercentage(100);
            tambahHeaderTabel(tabel, "No", "Tanggal", "No. Pesanan", "Pelanggan", "Jenis", "Nominal");

            int no = 1;
            for (Pembayaran pb : transaksi) {
                Color bg = (no % 2 == 0) ? WARNA_BELANG : Color.WHITE;
                tambahSel(tabel, String.valueOf(no++), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tabel, FormatUtil.formatTanggalTampil(pb.getTanggal()), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tabel, FormatUtil.formatNomorPesanan(pb.getIdPesanan()), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tabel, pb.getNamaPelanggan(), Element.ALIGN_LEFT, bg, FONT_ISI);
                tambahSel(tabel, pb.getJenis(), Element.ALIGN_CENTER, bg, FONT_ISI);
                tambahSel(tabel, FormatUtil.formatRupiah(pb.getNominal()), Element.ALIGN_RIGHT, bg, FONT_ISI);
            }
            doc.add(tabel);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF laporan pendapatan: " + e.getMessage(), e);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
        }
        return targetFile;
    }

    /**
     * Membuka file PDF menggunakan aplikasi pembaca PDF default sistem.
     */
    public static void bukaPdf(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new IOException("File PDF tidak ditemukan.");
        }
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            throw new IOException("Sistem tidak mendukung pembukaan file otomatis.");
        }
        Desktop.getDesktop().open(file);
    }

    private static void tambahKop(Document doc, String judulDokumen) throws DocumentException {
        Paragraph brand = new Paragraph("SIKAT - Sistem Informasi Katering", FONT_JUDUL);
        brand.setAlignment(Element.ALIGN_CENTER);
        doc.add(brand);

        Paragraph sub = new Paragraph(judulDokumen, FONT_SUBJUDUL);
        sub.setAlignment(Element.ALIGN_CENTER);
        sub.setSpacingAfter(14);
        doc.add(sub);
    }

    private static void tambahBarisInfo(PdfPTable table, String label, String nilai) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, FONT_TEBAL));
        c1.setPadding(5);
        c1.setBorderColor(new Color(226, 232, 240));
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(nilai != null ? nilai : "-", FONT_ISI));
        c2.setPadding(5);
        c2.setBorderColor(new Color(226, 232, 240));
        table.addCell(c2);
    }

    private static void tambahHeaderTabel(PdfPTable table, String... headers) {
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FONT_HEADER_TABEL));
            cell.setBackgroundColor(WARNA_HEADER);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            table.addCell(cell);
        }
    }

    private static void tambahSel(PdfPTable table, String teks, int align, Color bg, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(teks != null ? teks : "-", font));
        cell.setHorizontalAlignment(align);
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        cell.setBorderColor(new Color(226, 232, 240));
        table.addCell(cell);
    }
}
