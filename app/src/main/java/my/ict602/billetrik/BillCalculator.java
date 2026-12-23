package my.ict602.billetrik;

/** Works out the electricity charges. It has no Android code, so it can be unit tested. */
public final class BillCalculator {

    public static final int MIN_UNITS = 1;
    public static final int MAX_UNITS = 1000;

    /** Size of each block in kWh. The last block covers 601 to 1000 kWh. */
    static final int[] BLOCK_SIZES = {200, 100, 300, 400};

    /** Rate of each block in RM per kWh (21.8, 33.4, 51.6 and 54.6 sen). */
    static final double[] BLOCK_RATES = {0.218, 0.334, 0.516, 0.546};

    private BillCalculator() {
    }

    /** Splits the units into the four blocks, for example 250 becomes {200, 50, 0, 0}. */
    public static int[] splitIntoBlocks(int units) {
        int[] used = new int[BLOCK_SIZES.length];
        int remaining = units;
        for (int i = 0; i < BLOCK_SIZES.length; i++) {
            used[i] = Math.min(remaining, BLOCK_SIZES[i]);
            remaining -= used[i];
        }
        return used;
    }

    public static double totalCharges(int units) {
        if (units < MIN_UNITS || units > MAX_UNITS) {
            throw new IllegalArgumentException("Units must be from 1 to 1000");
        }
        int[] used = splitIntoBlocks(units);
        double total = 0;
        for (int i = 0; i < used.length; i++) {
            total += used[i] * BLOCK_RATES[i];
        }
        return total;
    }

    /** Final cost = total charges - (total charges * rebate %). */
    public static double finalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * rebatePercent / 100);
    }
}
