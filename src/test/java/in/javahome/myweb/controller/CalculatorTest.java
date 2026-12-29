package in.javahome.myweb.controller;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class CalculatorTest {
    private final Calculator calculator = new Calculator();

    @Test public void adds() { assertEquals(30, calculator.add(10, 20)); }
    @Test public void multiplies() { assertEquals(200, calculator.multiply(10, 20)); }
    @Test public void subtracts() { assertEquals(-10, calculator.sub(10, 20)); }
    @Test public void acceptsSignedOperands() { assertEquals(-6, calculator.calculate("-2", "3", "multiply")); }
    @Test public void trimsInput() { assertEquals(12, calculator.calculate(" 7 ", "5", "add")); }
    @Test public void rejectsMissingInput() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(null, "5", "add"));
    }
    @Test public void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("3.5", "5", "add"));
    }
    @Test public void rejectsInvalidOperation() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("1", "2", "divide"));
    }
    @Test public void rejectsOutOfRangeInput() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("2147483648", "1", "add"));
    }
    @Test public void rejectsOverflow() {
        assertThrows(ArithmeticException.class, () -> calculator.add(Integer.MAX_VALUE, 1));
        assertThrows(ArithmeticException.class, () -> calculator.sub(Integer.MIN_VALUE, 1));
        assertThrows(ArithmeticException.class, () -> calculator.multiply(Integer.MAX_VALUE, 2));
    }
}
