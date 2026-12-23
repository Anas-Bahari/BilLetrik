package my.ict602.billetrik;

/** One saved electricity bill. */
public class Bill {

    public static final long NOT_SAVED = -1;

    public final long id;
    /** 0 = January ... 11 = December. */
    public final int month;
    public final int units;
    public final double rebate;
    public final double totalCharges;
    public final double finalCost;

    public Bill(long id, int month, int units, double rebate,
                double totalCharges, double finalCost) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    /** Creates a bill from the user's inputs and calculates both outputs. */
    public static Bill calculate(long id, int month, int units, double rebate) {
        double total = BillCalculator.totalCharges(units);
        return new Bill(id, month, units, rebate, total,
                BillCalculator.finalCost(total, rebate));
    }
}
