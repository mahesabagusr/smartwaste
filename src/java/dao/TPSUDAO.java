package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.TPSU;
import util.DatabaseConnection;

/**
 * Data access for {@link TPSU}.
 *
 * <p>Methods that accept a {@link Connection} are intended for use inside a
 * service-managed transaction; the self-managed overloads open and close
 * their own connection.</p>
 */
public class TPSUDAO {

    public int insert(TPSU tpsu) throws SQLException {
        String sql = "INSERT INTO tpsu (nama, lokasi, kapasitas_maks, volume_sekarang) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tpsu.getNama());
            ps.setString(2, tpsu.getLokasi());
            ps.setDouble(3, tpsu.getKapasitasMaks());
            ps.setDouble(4, tpsu.getVolumeSekarang());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    tpsu.setIdTpsu(id);
                    return id;
                }
                throw new SQLException("Failed to obtain generated TPSU id.");
            }
        }
    }

    public boolean update(TPSU tpsu) throws SQLException {
        String sql = "UPDATE tpsu SET nama = ?, lokasi = ?, kapasitas_maks = ?, "
                + "volume_sekarang = ? WHERE id_tpsu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tpsu.getNama());
            ps.setString(2, tpsu.getLokasi());
            ps.setDouble(3, tpsu.getKapasitasMaks());
            ps.setDouble(4, tpsu.getVolumeSekarang());
            ps.setInt(5, tpsu.getIdTpsu());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idTpsu) throws SQLException {
        String sql = "DELETE FROM tpsu WHERE id_tpsu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTpsu);
            return ps.executeUpdate() > 0;
        }
    }

    public TPSU findById(int idTpsu) throws SQLException {
        String sql = "SELECT * FROM tpsu WHERE id_tpsu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTpsu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Variant for use within an existing transaction (e.g. locking the row). */
    public TPSU findById(Connection conn, int idTpsu) throws SQLException {
        String sql = "SELECT * FROM tpsu WHERE id_tpsu = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTpsu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<TPSU> findAll() throws SQLException {
        String sql = "SELECT * FROM tpsu ORDER BY id_tpsu";
        List<TPSU> result = new ArrayList<>();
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
     * Adjusts the stored volume by {@code delta} kg within an existing
     * transaction. Use a negative delta to subtract.
     */
    public void tambahVolume(Connection conn, int idTpsu, double delta) throws SQLException {
        String sql = "UPDATE tpsu SET volume_sekarang = volume_sekarang + ? WHERE id_tpsu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, delta);
            ps.setInt(2, idTpsu);
            ps.executeUpdate();
        }
    }

    private TPSU mapRow(ResultSet rs) throws SQLException {
        return new TPSU(
                rs.getInt("id_tpsu"),
                rs.getString("nama"),
                rs.getString("lokasi"),
                rs.getDouble("kapasitas_maks"),
                rs.getDouble("volume_sekarang"));
    }
}
