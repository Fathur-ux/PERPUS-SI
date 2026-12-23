package util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Format tampilan yang dipakai ulang (hasil refactoring Q3). */
public final class Format {
    private static final DecimalFormatSymbols SIMBOL = new DecimalFormatSymbols();

    static {
        SIMBOL.setGroupingSeparator('.');
        SIMBOL.setDecimalSeparator(',');
    }

    private Format() {
    }

    /** 15000 -> "Rp15.000" (tidak bergantung pengaturan bahasa komputer). */
    public static String rupiah(int nilai) {
        return "Rp" + new DecimalFormat("#,##0", SIMBOL).format(nilai);
    }
}
