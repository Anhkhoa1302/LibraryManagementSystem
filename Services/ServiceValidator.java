package Services;

public final class ServiceValidator {
    private ServiceValidator() {
    }

    public static void requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank.");
        }
    }

    public static void requireEmail(String value, String field) {
        requireText(value, field);
        if (!value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(field + " must be a valid email address.");
        }
    }

    public static void requireNonNegative(int value, String field) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " must not be negative.");
        }
    }
}
