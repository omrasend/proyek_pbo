package katering.util;

import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang rupiah, tanggal, nomor pesanan, dan angka.
 */
public class FormatUtil {

    public static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final DateTimeFormatter FORMAT_TAMPIL = DateTimeFormatter.ofPattern("dd-MM-yyyy", LOCALE_ID);
    private static final DateTimeFormatter FORMAT_ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private FormatUtil() {
    }

    /**
     * Memformat nilai rupiah menjadi string seperti "Rp 1.500.000".
     */
    public static String formatRupiah(long nominal) {
        NumberFormat nf = NumberFormat.getIntegerInstance(LOCALE_ID);
        return "Rp " + nf.format(nominal);
    }

    /**
     * Memformat ID pesanan menjadi nomor pesanan "PSN-0001".
     */
    public static String formatNomorPesanan(long idPesanan) {
        return String.format("PSN-%04d", idPesanan);
    }

    /**
     * Mengurai input pencarian nomor pesanan baik berupa "1" maupun "PSN-0001".
     * Mengembalikan null jika input bukan format nomor pesanan.
     */
    public static Long parseNomorPesanan(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String bersih = input.trim().toUpperCase(LOCALE_ID);
        if (bersih.startsWith("PSN-")) {
            bersih = bersih.substring(4);
        }
        if (bersih.matches("\\d+")) {
            try {
                return Long.parseLong(bersih);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Mengubah tanggal ISO (yyyy-MM-dd) ke format tampilan (dd-MM-yyyy).
     */
    public static String formatTanggalTampil(String isoDate) {
        if (isoDate == null || isoDate.isBlank()) {
            return "-";
        }
        try {
            LocalDate date = LocalDate.parse(isoDate, FORMAT_ISO);
            return date.format(FORMAT_TAMPIL);
        } catch (DateTimeParseException e) {
            return isoDate;
        }
    }

    /**
     * Mengubah LocalDate ke format tampilan (dd-MM-yyyy).
     */
    public static String formatTanggalTampil(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.format(FORMAT_TAMPIL);
    }

    /**
     * Mengubah LocalDate ke format ISO (yyyy-MM-dd) untuk disimpan ke database.
     */
    public static String formatTanggalIso(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(FORMAT_ISO);
    }

    /**
     * Mengurai string tanggal ISO (yyyy-MM-dd) menjadi LocalDate.
     */
    public static LocalDate parseTanggalIso(String isoDate) {
        if (isoDate == null || isoDate.isBlank()) {
            return null;
        }
        return LocalDate.parse(isoDate, FORMAT_ISO);
    }

    /**
     * Memformat angka desimal takaran bahan secara ringkas (maksimal 3 angka di belakang koma).
     */
    public static String formatDesimal(double nilai) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_ID);
        DecimalFormat df = new DecimalFormat("#,##0.###", symbols);
        return df.format(nilai);
    }

    /**
     * Mengatur DatePicker agar menampilkan dan menerima format tanggal dd-MM-yyyy.
     */
    public static void konfigurasiDatePicker(DatePicker datePicker) {
        datePicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? FORMAT_TAMPIL.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                if (string == null || string.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(string.trim(), FORMAT_TAMPIL);
                } catch (DateTimeParseException e) {
                    return datePicker.getValue();
                }
            }
        });
        datePicker.setPromptText("dd-MM-yyyy");
    }
}
