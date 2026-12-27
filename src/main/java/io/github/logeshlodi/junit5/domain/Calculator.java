package io.github.logeshlodi.junit5.domain;

/** Small arithmetic class used by the basics, assertions and parameterized examples. */
public class Calculator {

    public int add(int first, int second) {
        return Math.addExact(first, second);
    }

    public int subtract(int first, int second) {
        return Math.subtractExact(first, second);
    }

    public int multiply(int first, int second) {
        return Math.multiplyExact(first, second);
    }

    /**
     * Divides two numbers.
     *
     * @throws ArithmeticException when {@code divisor} is zero
     */
    public double divide(double dividend, double divisor) {
        if (divisor == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        return dividend / divisor;
    }

    public boolean isEven(int number) {
        return number % 2 == 0;
    }
}
