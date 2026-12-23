package com.tajer.data

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DecimalValidationTest {
    @Test
    fun acceptsNonNegativeDecimalTextWithoutFloatingPointConversion() {
        assertTrue(isNonNegativeDecimal("0"))
        assertTrue(isNonNegativeDecimal("125"))
        assertTrue(isNonNegativeDecimal("125.3400"))
    }

    @Test
    fun rejectsNegativeMalformedAndOverPrecisionAmounts() {
        assertFalse(isNonNegativeDecimal("-1"))
        assertFalse(isNonNegativeDecimal("1,000"))
        assertFalse(isNonNegativeDecimal("1.00001"))
        assertFalse(isNonNegativeDecimal("1."))
        assertFalse(isNonNegativeDecimal(".5"))
        assertFalse(isNonNegativeDecimal(""))
    }
}
