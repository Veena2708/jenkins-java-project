import in.javahome.myweb.controller.Calculator;

/** Dependency-free checks for environments with Java but without Maven. */
public class CalculatorSmoke {
    private static int checks = 0;
    private static void equal(int expected, int actual) {
        if (expected != actual) throw new AssertionError("Expected " + expected + ", got " + actual);
        checks++;
    }
    private static void rejects(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (!type.isInstance(ex)) throw new AssertionError("Wrong exception", ex);
            checks++;
            return;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
    public static void main(String[] args) {
        Calculator c = new Calculator();
        equal(30, c.add(10, 20));
        equal(200, c.multiply(10, 20));
        equal(-10, c.sub(10, 20));
        equal(-6, c.calculate("-2", "3", "multiply"));
        equal(12, c.calculate(" 7 ", "5", "add"));
        rejects(IllegalArgumentException.class, () -> c.calculate(null, "5", "add"));
        rejects(IllegalArgumentException.class, () -> c.calculate("3.5", "5", "add"));
        rejects(IllegalArgumentException.class, () -> c.calculate("1", "2", "divide"));
        rejects(IllegalArgumentException.class, () -> c.calculate("2147483648", "1", "add"));
        rejects(ArithmeticException.class, () -> c.add(Integer.MAX_VALUE, 1));
        rejects(ArithmeticException.class, () -> c.sub(Integer.MIN_VALUE, 1));
        rejects(ArithmeticException.class, () -> c.multiply(Integer.MAX_VALUE, 2));
        System.out.println("Passed " + checks + " calculator smoke checks.");
    }
}
