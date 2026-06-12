package util;

/**
 * Centralized input/value validation helpers for SmartWaste.
 *
 * <p>Keeping validation here avoids duplicating rules across the service
 * layer (DRY). Methods are pure and side-effect free.</p>
 */
public final class ValidationUtil {

    private ValidationUtil() {
        // Prevent instantiation.
    }

    /**
     * @return {@code true} if the value is null or blank (whitespace-only).
     */
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * @return {@code true} if the value is non-null and not blank.
     */
    public static boolean isNotEmpty(String value) {
        return !isNullOrEmpty(value);
    }

    /**
     * @return {@code true} if {@code value} is strictly greater than zero.
     */
    public static boolean isPositive(double value) {
        return value > 0;
    }

    /**
     * @return {@code true} if {@code value} is zero or greater.
     */
    public static boolean isNonNegative(double value) {
        return value >= 0;
    }

    /**
     * Validates that a String represents a parseable positive double.
     */
    public static boolean isPositiveNumber(String value) {
        if (isNullOrEmpty(value)) {
            return false;
        }
        try {
            return Double.parseDouble(value.trim()) > 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    /**
     * Throws {@link IllegalArgumentException} when {@code condition} is false.
     *
     * @param condition the requirement that must hold
     * @param message   the message describing the failed requirement
     */
    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
