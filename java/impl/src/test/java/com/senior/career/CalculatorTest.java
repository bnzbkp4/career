package com.senior.career;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CalculatorTest {

    private final Calculator calculator = new Calculator();

    @Test
    void sumAddsTwoNumbers() {
        assertEquals(5, calculator.sum(2, 3));
    }

    @Test
    void subtractSubtractsTwoNumbers() {
        assertEquals(1, calculator.subtract(3, 2));
    }

    @Test
    void isPositiveReturnsTrueForPositiveValues() {
        assertTrue(calculator.isPositive(1));
    }

    @Test
    void isPositiveReturnsFalseForNonPositiveValues() {
        assertFalse(calculator.isPositive(0));
        assertFalse(calculator.isPositive(-1));
    }

    @Test
    void maxReturnsTheLargerValue() {
        assertEquals(5, calculator.max(5, 3));
        assertEquals(5, calculator.max(3, 5));
        assertEquals(5, calculator.max(5, 5));
    }

    @Test
    void multiplyMultipliesTwoNumbers() {
        assertEquals(6, calculator.multiply(2, 3));
    }
}
