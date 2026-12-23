package my.ict602.billetrik;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class BillCalculatorTest {

    private static final double DELTA = 0.0001;

    @Test
    public void matchesTheSamplesInTheBrief() {
        assertEquals(25.07, BillCalculator.totalCharges(115), DELTA);
        assertEquals(60.30, BillCalculator.totalCharges(250), DELTA);
        assertEquals(163.172, BillCalculator.totalCharges(467), DELTA);
        assertEquals(206.516, BillCalculator.totalCharges(551), DELTA);
        // The brief shortens 150 * 0.218 to RM 32. The exact answer is RM 32.70.
        assertEquals(32.70, BillCalculator.totalCharges(150), DELTA);
    }

    @Test
    public void chargesTheRightRateAtEachBlockEdge() {
        assertEquals(0.218, BillCalculator.totalCharges(1), DELTA);
        assertEquals(43.60, BillCalculator.totalCharges(200), DELTA);
        assertEquals(43.934, BillCalculator.totalCharges(201), DELTA);
        assertEquals(77.00, BillCalculator.totalCharges(300), DELTA);
        assertEquals(77.516, BillCalculator.totalCharges(301), DELTA);
        assertEquals(231.80, BillCalculator.totalCharges(600), DELTA);
        assertEquals(232.346, BillCalculator.totalCharges(601), DELTA);
        assertEquals(450.20, BillCalculator.totalCharges(1000), DELTA);
    }

    @Test
    public void splitsUnitsIntoBlocks() {
        assertArrayEquals(new int[]{200, 50, 0, 0}, BillCalculator.splitIntoBlocks(250));
        assertArrayEquals(new int[]{200, 100, 300, 400}, BillCalculator.splitIntoBlocks(1000));
    }

    @Test
    public void takesTheRebateOffTheTotal() {
        assertEquals(30.40, BillCalculator.finalCost(32, 5), DELTA);
        assertEquals(32.00, BillCalculator.finalCost(32, 0), DELTA);
    }

    @Test
    public void rejectsUnitsOutsideTheLimits() {
        assertThrows(IllegalArgumentException.class, () -> BillCalculator.totalCharges(0));
        assertThrows(IllegalArgumentException.class, () -> BillCalculator.totalCharges(1001));
    }
}
