package config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import dao.PenggunaDAO;
import model.Admin;
import model.Pengguna;
import model.Petugas;
import service.AuthService;

/**
 * Application bootstrap. Publishes app metadata to the servlet context so
 * views can display it consistently, and seeds default accounts on first run.
 */
@WebListener
public class AppConfig implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(AppConfig.class.getName());

    public static final String APP_NAME = "SmartWaste";
    public static final String APP_VERSION = "1.0.0";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute("appName", APP_NAME);
        ctx.setAttribute("appVersion", APP_VERSION);
        LOGGER.info(() -> APP_NAME + " v" + APP_VERSION + " started.");

        seedDefaultUsers();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info(() -> APP_NAME + " stopped.");
    }

    /**
     * Creates default accounts the first time the app starts against an empty
     * {@code pengguna} table, so an administrator can log in immediately.
     *
     * <p>Best-effort: any failure (e.g. database not yet available) is logged
     * and never prevents application startup. Default credentials should be
     * changed after first login.</p>
     */
    private void seedDefaultUsers() {
        try {
            PenggunaDAO penggunaDAO = new PenggunaDAO();
            List<Pengguna> existing = penggunaDAO.findAll();
            if (!existing.isEmpty()) {
                return;
            }

            AuthService authService = new AuthService(penggunaDAO);
            authService.register(new Admin(0, "admin", null, "Administrator", "FULL"),
                    "admin123");
            authService.register(new Petugas(0, "petugas", null, "Petugas Lapangan", "Zona 1"),
                    "petugas123");

            LOGGER.warning("Seeded default users (admin/admin123, petugas/petugas123). "
                    + "Change these passwords after first login.");
        } catch (Throwable ex) {
            // Never block startup; the DB driver or connection may be unavailable.
            // (A missing JDBC driver surfaces as an ExceptionInInitializerError.)
            LOGGER.log(Level.WARNING, "Skipped default user seeding: " + ex.getMessage());
        }
    }
}
