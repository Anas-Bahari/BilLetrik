package my.ict602.billetrik;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formats money and percentages the same way on every screen. */
public final class Formats {

    private Formats() {
    }

    public static String money(double amount) {
        return String.format(Locale.US, "RM %.2f", amount);
    }

    /** Shows 5 as "5%" and 2.5 as "2.5%". */
    public static String percent(double value) {
        return new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.US))
                .format(value) + "%";
    }
}
