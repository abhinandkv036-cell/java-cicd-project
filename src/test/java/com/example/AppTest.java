package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppTest {

    @Test
    void shouldAddTwoNumbers() {
        assertEquals(15.0, App.add(10.0, 5.0));
    }

    @Test
    void shouldSubtractTwoNumbers() {
        assertEquals(5.0, App.subtract(10.0, 5.0));
    }

    @Test
    void shouldMultiplyTwoNumbers() {
        assertEquals(50.0, App.multiply(10.0, 5.0));
    }

    @Test
    void shouldDivideTwoNumbers() {
        assertEquals(2.0, App.divide(10.0, 5.0));
    }

    @Test
    void shouldRejectDivisionByZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> App.divide(10.0, 0.0)
        );
    }
}
