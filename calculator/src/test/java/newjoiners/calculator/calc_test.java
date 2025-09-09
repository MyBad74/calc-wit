package newjoiners.calculator;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class calc_test{
    final CalculatorService svc = new CalculatorService ();

    @Test void sum() { assertEquals(new BigDecimal("5"), svc.add("2", "3")); }

    @Test void subtract() { assertEquals(new BigDecimal("1"), svc.subtract("3", "2")); }

    @Test void multiply() { assertEquals(new BigDecimal("6"), svc.multiply("2", "3")); }

    @Test void divide() { assertEquals(new BigDecimal("2"), svc.divide("6", "3")); }

    @Test void divideByZero() { assertThrows(IllegalArgumentException.class, () -> svc.divide("5", "0")); }

    @Test void divideRounding() { assertEquals(new BigDecimal("3.3333333333333333"), svc.divide("10", "3")); }   
}