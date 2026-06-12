package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.TrukSampah;
import util.DatabaseConnection;

/**
 * Data access for {@link TrukSampah}.
 */
public class TrukDAO {

    public int insert(TrukSampah truk) throws SQLException {
        String sql = "INSERT INTO truk_sampah (plat_nomor, beban_maks, muatan_sekarang, id_tpsu) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, truk.getPlatNomor());
            ps.setDouble(2, truk.getBebanMaks());
            ps.setDouble(3, truk.getMuatanSekarang());
            setNullableInt(ps, 4, truk.getIdTpsu());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    truk.setIdTruk(id);
                    return id;
                }
                throw new SQLException("Failed to obtain generated truck id.");
            }
        }
    }

    public boolean update(TrukSampah truk) throws SQLException {
        String sql = "UPDATE truk_sampah SET plat_nomor = ?, beban_maks = ?, "
                + "muatan_sekarang = ?, id_tpsu = ? WHERE id_truk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, truk.getPlatNomor());
            ps.setDouble(2, truk.getBebanMaks());
            ps.setDouble(3, truk.getMuatanSekarang());
            setNullableInt(ps, 4, truk.getIdTpsu());
            ps.setInt(5, truk.getIdTruk());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idTruk) throws SQLException {
        String sql = "DELETE FROM truk_sampah WHERE id_truk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTruk);
            return ps.executeUpdate() > 0;
        }
    }

    public TrukSampah findById(int idTruk) throws SQLException {
        String sql = "SELECT * FROM truk_sampah WHERE id_truk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTruk);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Variant for use within an existing transaction (locks the row). */
    public TrukSampah findById(Connection conn, int idTruk) throws SQLException {
        String sql = "SELECT * FROM truk_sampah WHERE id_truk = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTruk);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean existsByPlat(String platNomor) throws SQLException {
        String sql = "SELECT 1 FROM truk_sampah WHERE plat_nomor = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, platNomor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<TrukSampah> findAll() throws SQLException {
        String sql = "SELECT * FROM truk_sampah ORDER BY id_truk";
        List<TrukSampah> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    /**
     * Adjusts the truck's current load by {@code delta} kg within an existing
     * transaction. Use a negative delta to unload.
     */
    public void tambahMuatan(Connection conn, int idTruk, double delta) throws SQLException {
        String sql = "UPDATE truk_sampah SET muatan_sekarang = muatan_sekarang + ? WHERE id_truk = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, delta);
            ps.setInt(2, idTruk);
            ps.executeUpdate();
        }
    }

    private TrukSampah mapRow(ResultSet rs) throws SQLException {
        int idTpsu = rs.getInt("id_tpsu");
        Integer tpsu = rs.wasNull() ? null : idTpsu;
        return new TrukSampah(
                rs.getInt("id_truk"),
                rs.getString("plat_nomor"),
                rs.getDouble("beban_maks"),
                rs.getDouble("muatan_sekarang"),
                tpsu);
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value)
            throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }
}
