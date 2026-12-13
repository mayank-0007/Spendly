package com.spendly;

import org.junit.Test;
import static org.junit.Assert.*;

public class CurrencyUtilsTest {

    @Test
    public void formatPaise_handlesWholeRupeesAndIndianGrouping() {
        assertEquals("₹0", CurrencyUtils.formatPaise(0));
        assertEquals("₹500", CurrencyUtils.formatPaise(50000));
        assertEquals("₹1,250", CurrencyUtils.formatPaise(125000));
        assertEquals("₹1,25,000", CurrencyUtils.formatPaise(12500000));
    }

    @Test
    public void formatPaise_handlesPaiseAndNegatives() {
        assertEquals("₹49.95", CurrencyUtils.formatPaise(4995));
        assertEquals("₹1,250.05", CurrencyUtils.formatPaise(125005));
        assertEquals("-₹500", CurrencyUtils.formatPaise(-50000));
        assertEquals("-₹49.50", CurrencyUtils.formatPaise(-4950));
    }

    @Test
    public void parseRupeesToPaise_parsesValidInputs() {
        assertEquals(50000L, CurrencyUtils.parseRupeesToPaise("500"));
        assertEquals(125050L, CurrencyUtils.parseRupeesToPaise("1,250.50"));
        assertEquals(99999L, CurrencyUtils.parseRupeesToPaise("₹999.99"));
        assertEquals(0L, CurrencyUtils.parseRupeesToPaise("0"));
    }

    @Test
    public void parseRupeesToPaise_rejectsInvalidInputs() {
        assertThrows(NumberFormatException.class, () -> CurrencyUtils.parseRupeesToPaise(""));
        assertThrows(NumberFormatException.class, () -> CurrencyUtils.parseRupeesToPaise(null));
        assertThrows(NumberFormatException.class, () -> CurrencyUtils.parseRupeesToPaise("abc"));
        assertThrows(NumberFormatException.class, () -> CurrencyUtils.parseRupeesToPaise("-10"));
    }
}
