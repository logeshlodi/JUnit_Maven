package com.lodi.junit.domain;

/** Small arithmetic class used by the basics, assertions and parameterized examples. */
public class Calculator {

    public int add(int a, int b) {
        return Math.addExact(a, b);
    }

    public int subtract(int a, int b) {
        return Math.subtractExact(a, b);
    }

    public int multiply(int a, int b) {
        return Math.multiplyExact(a, b);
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
