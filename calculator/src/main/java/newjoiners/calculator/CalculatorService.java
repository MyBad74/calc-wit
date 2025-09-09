package newjoiners.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculatorService {

    private static BigDecimal toBigDecimal(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Input cannot be null");
        }
        try {
            return new BigDecimal(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format: " + s);
        
        }
    }

    
    public BigDecimal  add(String a, String b) { return toBigDecimal(a).add(toBigDecimal(b)); } 
   
    public BigDecimal  subtract(String a, String b) { return toBigDecimal(a).subtract(toBigDecimal(b));}
    
    public BigDecimal  multiply(String a, String b) { return toBigDecimal(a).multiply(toBigDecimal(b));}
    
    public BigDecimal  divide(String a, String b) { 
        BigDecimal divisor = toBigDecimal(b);
        if (divisor.compareTo(BigDecimal.ZERO) == 0) 
            throw new IllegalArgumentException("Division by zero");
        return toBigDecimal(a)
            .divide(divisor, 16, RoundingMode.HALF_UP)
            .stripTrailingZeros();
    }
}