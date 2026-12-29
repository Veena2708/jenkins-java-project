package in.javahome.myweb.controller;

/** Integer arithmetic with explicit overflow handling. */
public class Calculator {
    public int add(int i, int j) {
        return Math.addExact(i, j);
    }

    public int multiply(int i, int j) {
        return Math.multiplyExact(i, j);
    }

    public int sub(int i, int j) {
        return Math.subtractExact(i, j);
    }

    /** Validate untrusted form parameters without reflecting them into errors. */
    public int calculate(String first, String second, String operation) {
        int left = readOperand(first);
        int right = readOperand(second);
        if (operation == null) {
            throw new IllegalArgumentException("Select an operation.");
        }
        return switch (operation) {
            case "add" -> add(left, right);
            case "subtract" -> sub(left, right);
            case "multiply" -> multiply(left, right);
            default -> throw new IllegalArgumentException("Select a valid operation.");
        };
    }

    private static int readOperand(String value) {
        if (value == null || value.isBlank() || value.length() > 12) {
            throw new IllegalArgumentException("Enter two whole numbers within the signed 32-bit range.");
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter two whole numbers within the signed 32-bit range.");
        }
    }
}
