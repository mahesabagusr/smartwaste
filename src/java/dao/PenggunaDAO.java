package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.Admin;
import model.Pengguna;
import model.Petugas;
import util.Constants;
import util.DatabaseConnection;

/**
 * Data access for {@link Pengguna} and its subtypes using joined-table
 * inheritance across {@code pengguna}, {@code admin}, and {@code petugas}.
 *
 * <p>No business logic lives here — only persistence operations.</p>
 */
public class PenggunaDAO {

    private static final String SELECT_BASE =
            "SELECT p.id_user, p.username, p.password, p.nama, p.role, p.created_at, "
            + "a.level_akses, pt.lokasi "
            + "FROM pengguna p "
            + "LEFT JOIN admin a ON p.id_user = a.id_user "
            + "LEFT JOIN petugas pt ON p.id_user = pt.id_user ";

    /**
     * Finds a user by username, materializing the correct subtype.
     *
     * @return the user, or {@code null} if not found
     */
    public Pengguna findByUsername(String username) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Pengguna findById(int idUser) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Pengguna> findAll() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY p.id_user";
        List<Pengguna> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM pengguna WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserts a user across the base and subtype tables in a single
     * transaction. Rolls back if any step fails.
     *
     * @param pengguna an {@link Admin} or {@link Petugas} instance
     * @return the generated user id
     */
    public int insert(Pengguna pengguna) throws SQLException {
        String insertBase =
                "INSERT INTO pengguna (username, password, nama, role) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int generatedId;
            try (PreparedStatement ps = conn.prepareStatement(
                    insertBase, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, pengguna.getUsername());
                ps.setString(2, pengguna.getPassword());
                ps.setString(3, pengguna.getNama());
                ps.setString(4, pengguna.getRole());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to obtain generated user id.");
                    }
                    generatedId = keys.getInt(1);
                }
            }

            if (pengguna instanceof Admin admin) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO admin (id_user, level_akses) VALUES (?, ?)")) {
                    ps.setInt(1, generatedId);
                    ps.setString(2, admin.getLevelAkses());
                    ps.executeUpdate();
                }
            } else if (pengguna instanceof Petugas petugas) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO petugas (id_user, lokasi) VALUES (?, ?)")) {
                    ps.setInt(1, generatedId);
                    ps.setString(2, petugas.getLokasi());
                    ps.executeUpdate();
                }
            } else {
                throw new SQLException("Unknown Pengguna subtype: "
                        + pengguna.getClass().getName());
            }

            conn.commit();
            pengguna.setIdUser(generatedId);
            return generatedId;
        } catch (SQLException ex) {
            rollbackQuietly(conn);
            throw ex;
        } finally {
            restoreAndClose(conn);
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        Pengguna pengguna;
        if (Constants.ROLE_ADMIN.equalsIgnoreCase(role)) {
            Admin admin = new Admin();
            admin.setLevelAkses(rs.getString("level_akses"));
            pengguna = admin;
        } else {
            Petugas petugas = new Petugas();
            petugas.setLokasi(rs.getString("lokasi"));
            pengguna = petugas;
        }
        pengguna.setIdUser(rs.getInt("id_user"));
        pengguna.setUsername(rs.getString("username"));
        pengguna.setPassword(rs.getString("password"));
        pengguna.setNama(rs.getString("nama"));
        pengguna.setRole(role);
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            pengguna.setCreatedAt(created.toLocalDateTime());
        }
        return pengguna;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // best-effort rollback
            }
        }
    }

    private void restoreAndClose(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
                // ignore
            }
            try {
                conn.close();
            } catch (SQLException ignored) {
                // ignore
            }
        }
    }
}
