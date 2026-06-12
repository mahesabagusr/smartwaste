package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import util.DatabaseConnection;

/**
 * Read-only aggregate queries for the dashboard. Aggregation is pushed to
 * SQL (per performance rules) rather than recomputed in Java.
 */
public class DashboardDAO {

    /** @return total weight (kg) of all recorded waste. */
    public double totalBeratKeseluruhan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(berat), 0) AS total FROM sampah";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("total") : 0.0;
        }
    }

    /** @return map of kategori -> total weight (kg). */
    public Map<String, Double> totalBeratPerKategori() throws SQLException {
        String sql = "SELECT kategori, COALESCE(SUM(berat), 0) AS total "
                + "FROM sampah GROUP BY kategori";
        Map<String, Double> result = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("kategori"), rs.getDouble("total"));
            }
        }
        return result;
    }

    /** @return map of kategori -> record count. */
    public Map<String, Long> countPerKategori() throws SQLException {
        String sql = "SELECT kategori, COUNT(*) AS jml FROM sampah GROUP BY kategori";
        Map<String, Long> result = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("kategori"), rs.getLong("jml"));
            }
        }
        return result;
    }

    public long totalSampahCount() throws SQLException {
        return countTable("sampah");
    }

    public long totalTpsuCount() throws SQLException {
        return countTable("tpsu");
    }

    public long totalTrukCount() throws SQLException {
        return countTable("truk_sampah");
    }

    /** @return number of TPSU at or above the given fill percentage. */
    public long countTpsuAtauDiAtas(double persentase) throws SQLException {
        String sql = "SELECT COUNT(*) AS jml FROM tpsu "
                + "WHERE kapasitas_maks > 0 "
                + "AND (volume_sekarang / kapasitas_maks) * 100 >= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, persentase);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("jml") : 0L;
            }
        }
    }

    private long countTable(String table) throws SQLException {
        // table name is a fixed internal literal, never user input
        String sql = "SELECT COUNT(*) AS jml FROM " + table;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong("jml") : 0L;
        }
    }
}
