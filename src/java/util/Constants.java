package util;

/**
 * Application-wide constants for SmartWaste.
 *
 * <p>All values use UPPER_SNAKE_CASE per project naming conventions.
 * This class is non-instantiable.</p>
 */
public final class Constants {

    private Constants() {
        // Prevent instantiation.
    }

    // --- TPSU capacity thresholds (percentage of kapasitasMaks) ---
    public static final double WARNING_CAPACITY_PERCENTAGE = 80.0;
    public static final double MAX_CAPACITY_PERCENTAGE = 100.0;

    // --- Session attribute keys ---
    public static final String SESSION_USER = "loggedInUser";
    public static final String SESSION_ROLE = "userRole";

    // --- Roles ---
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PETUGAS = "PETUGAS";

    // --- Waste categories ---
    public static final String CATEGORY_ORGANIK = "ORGANIK";
    public static final String CATEGORY_ANORGANIK = "ANORGANIK";

    // --- View paths (relative to context root) ---
    public static final String VIEW_LOGIN = "/views/login.jsp";
    public static final String VIEW_DASHBOARD = "/views/dashboard.jsp";
    public static final String VIEW_ERROR = "/views/error.jsp";

    // --- Request/flash message keys ---
    public static final String ATTR_ERROR = "errorMessage";
    public static final String ATTR_SUCCESS = "successMessage";
}
