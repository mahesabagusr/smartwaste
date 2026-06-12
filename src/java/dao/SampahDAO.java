package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.Anorganik;
import model.Organik;
import model.Sampah;
import util.Constants;
import util.DatabaseConnection;

/**
 * Data access for {@link Sampah} using joined-table inheritance across
 * {@code sampah}, {@code organik}, and {@code anorganik}.
 */
public class SampahDAO {

    private static final String SELECT_BASE =
            "SELECT s.id_sampah, s.kategori, s.berat, s.asal, s.tanggal, "
            + "s.id_truk, s.id_tpsu, o.kadar_air, an.jenis "
            + "FROM sampah s "
            + "LEFT JOIN organik o ON s.id_sampah = o.id_sampah "
            + "LEFT JOIN anorganik an ON s.id_sampah = an.id_sampah ";

    /** Self-managed transactional insert. */
    public int insert(Sampah sampah) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            int id = insert(conn, sampah);
            conn.commit();
            return id;
        } catch (SQLException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) { }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) { }
                try { conn.close(); } catch (SQLException ignored) { }
            }
        }
    }

    /**
     * Inserts waste (base row + subtype row) using the supplied connection,
     * so it can participate in a larger service-managed transaction.
     *
     * @return the generated sampah id
     */
    public int insert(Connection conn, Sampah sampah) throws SQLException {
        String insertBase = "INSERT INTO sampah (kategori, berat, asal, id_truk, id_tpsu) "
                + "VALUES (?, ?, ?, ?, ?)";
        int generatedId;
        try (PreparedStatement ps = conn.prepareStatement(
                insertBase, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sampah.getKategori());
            ps.setDouble(2, sampah.getBerat());
            ps.setString(3, sampah.getAsal());
            setNullableInt(ps, 4, sampah.getIdTruk());
            setNullableInt(ps, 5, sampah.getIdTpsu());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Failed to obtain generated sampah id.");
                }
                generatedId = keys.getInt(1);
            }
        }

        if (sampah instanceof Organik organik) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO organik (id_sampah, kadar_air) VALUES (?, ?)")) {
                ps.setInt(1, generatedId);
                ps.setDouble(2, organik.getKadarAir());
                ps.executeUpdate();
            }
        } else if (sampah instanceof Anorganik anorganik) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO anorganik (id_sampah, jenis) VALUES (?, ?)")) {
                ps.setInt(1, generatedId);
                ps.setString(2, anorganik.getJenis());
                ps.executeUpdate();
            }
        } else {
            throw new SQLException("Unknown Sampah subtype: " + sampah.getClass().getName());
        }

        sampah.setIdSampah(generatedId);
        return generatedId;
    }

    public Sampah findById(int idSampah) throws SQLException {
        String sql = SELECT_BASE + "WHERE s.id_sampah = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSampah);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Sampah> findAll() throws SQLException {
        return queryList(SELECT_BASE + "ORDER BY s.tanggal DESC", null);
    }

    public List<Sampah> findByTpsu(int idTpsu) throws SQLException {
        return queryList(SELECT_BASE + "WHERE s.id_tpsu = ? ORDER BY s.tanggal DESC", idTpsu);
    }

    public List<Sampah> findByTruk(int idTruk) throws SQLException {
        return queryList(SELECT_BASE + "WHERE s.id_truk = ? ORDER BY s.tanggal DESC", idTruk);
    }

    /** Reassigns the destination TPSU of all waste currently on a truck. */
    public void pindahkanMuatanKeTpsu(Connection conn, int idTruk, int idTpsu)
            throws SQLException {
        String sql = "UPDATE sampah SET id_tpsu = ? WHERE id_truk = ? AND id_tpsu IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTpsu);
            ps.setInt(2, idTruk);
            ps.executeUpdate();
        }
    }

    public boolean delete(int idSampah) throws SQLException {
        // organik/anorganik rows are removed via ON DELETE CASCADE
        String sql = "DELETE FROM sampah WHERE id_sampah = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSampah);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Sampah> queryList(String sql, Integer param) throws SQLException {
        List<Sampah> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    private Sampah mapRow(ResultSet rs) throws SQLException {
        String kategori = rs.getString("kategori");
        Sampah sampah;
        if (Constants.CATEGORY_ORGANIK.equalsIgnoreCase(kategori)) {
            Organik organik = new Organik();
            organik.setKadarAir(rs.getDouble("kadar_air"));
            sampah = organik;
        } else {
            Anorganik anorganik = new Anorganik();
            anorganik.setJenis(rs.getString("jenis"));
            sampah = anorganik;
        }
        sampah.setIdSampah(rs.getInt("id_sampah"));
        sampah.setKategori(kategori);
        sampah.setBerat(rs.getDouble("berat"));
        sampah.setAsal(rs.getString("asal"));
        Timestamp tanggal = rs.getTimestamp("tanggal");
        if (tanggal != null) {
            sampah.setTanggal(tanggal.toLocalDateTime());
        }
        int idTruk = rs.getInt("id_truk");
        sampah.setIdTruk(rs.wasNull() ? null : idTruk);
        int idTpsu = rs.getInt("id_tpsu");
        sampah.setIdTpsu(rs.wasNull() ? null : idTpsu);
        return sampah;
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
