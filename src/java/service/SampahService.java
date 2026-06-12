package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import dao.SampahDAO;
import dao.TPSUDAO;
import dao.TrukDAO;
import model.Anorganik;
import model.Organik;
import model.Sampah;
import model.TPSU;
import model.TrukSampah;
import util.DatabaseConnection;
import util.ValidationUtil;

/**
 * Business logic for waste recording and movement.
 *
 * <p>Owns the transaction boundaries for the multi-table operations required
 * by the business rules:</p>
 * <ul>
 *   <li>{@link #inputSampahKeTruk(Sampah, int)} — record waste and load it
 *       onto a truck, rejecting overloads (rules 3 &amp; 4).</li>
 *   <li>{@link #kirimTrukKeTpsu(int, int)} — deliver a truck's load to a TPSU,
 *       rejecting deliveries that would exceed capacity (rules 5 &amp; 7-8).</li>
 * </ul>
 */
public class SampahService {

    private static final Logger LOGGER = Logger.getLogger(SampahService.class.getName());

    private final SampahDAO sampahDAO;
    private final TrukDAO trukDAO;
    private final TPSUDAO tpsuDAO;

    public SampahService() {
        this(new SampahDAO(), new TrukDAO(), new TPSUDAO());
    }

    public SampahService(SampahDAO sampahDAO, TrukDAO trukDAO, TPSUDAO tpsuDAO) {
        this.sampahDAO = sampahDAO;
        this.trukDAO = trukDAO;
        this.tpsuDAO = tpsuDAO;
    }

    /**
     * Records waste without assigning it to a truck yet.
     */
    public int inputSampah(Sampah sampah) throws ServiceException {
        validate(sampah);
        try {
            return sampahDAO.insert(sampah);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to insert sampah", ex);
            throw new ServiceException("Gagal menyimpan data sampah.", ex);
        }
    }

    /**
     * Records waste and loads it onto a truck in a single transaction.
     * Rejects the operation if the truck would exceed its maximum load.
     *
     * @return the generated sampah id
     */
    public int inputSampahKeTruk(Sampah sampah, int idTruk) throws ServiceException {
        validate(sampah);

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            TrukSampah truk = trukDAO.findById(conn, idTruk);
            if (truk == null) {
                throw new ServiceException("Truk tidak ditemukan.");
            }
            if (truk.akanMelebihiBeban(sampah.getBerat())) {
                throw new ServiceException(String.format(
                        "Sampah %.2f kg melebihi sisa kapasitas truk (%.2f kg).",
                        sampah.getBerat(), truk.sisaKapasitas()));
            }

            sampah.setIdTruk(idTruk);
            int id = sampahDAO.insert(conn, sampah);
            trukDAO.tambahMuatan(conn, idTruk, sampah.getBerat());

            conn.commit();
            return id;
        } catch (ServiceException ex) {
            rollback(conn);
            throw ex;
        } catch (SQLException ex) {
            rollback(conn);
            LOGGER.log(Level.SEVERE, "Failed to load sampah onto truck", ex);
            throw new ServiceException("Gagal memasukkan sampah ke truk.", ex);
        } finally {
            close(conn);
        }
    }

    /**
     * Transfers all unassigned waste on a truck to a TPSU in one transaction,
     * updating TPSU volume and unloading the truck. Rejects the transfer if it
     * would push the TPSU beyond its maximum capacity.
     *
     * @return the resulting TPSU capacity status message
     */
    public String kirimTrukKeTpsu(int idTruk, int idTpsu) throws ServiceException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            TrukSampah truk = trukDAO.findById(conn, idTruk);
            if (truk == null) {
                throw new ServiceException("Truk tidak ditemukan.");
            }
            TPSU tpsu = tpsuDAO.findById(conn, idTpsu);
            if (tpsu == null) {
                throw new ServiceException("TPSU tidak ditemukan.");
            }

            double muatan = truk.getMuatanSekarang();
            if (muatan <= 0) {
                throw new ServiceException("Truk tidak memiliki muatan untuk dikirim.");
            }
            if (tpsu.getVolumeSekarang() + muatan > tpsu.getKapasitasMaks()) {
                throw new ServiceException(String.format(
                        "Muatan %.2f kg melebihi sisa kapasitas TPSU '%s' (%.2f kg).",
                        muatan, tpsu.getNama(), tpsu.sisaKapasitas()));
            }

            sampahDAO.pindahkanMuatanKeTpsu(conn, idTruk, idTpsu);
            tpsuDAO.tambahVolume(conn, idTpsu, muatan);
            trukDAO.tambahMuatan(conn, idTruk, -muatan); // unload the truck

            conn.commit();

            // Reflect the new volume to produce the status message.
            tpsu.setVolumeSekarang(tpsu.getVolumeSekarang() + muatan);
            return tpsu.kirimPeringatan();
        } catch (ServiceException ex) {
            rollback(conn);
            throw ex;
        } catch (SQLException ex) {
            rollback(conn);
            LOGGER.log(Level.SEVERE, "Failed to deliver truck load to TPSU", ex);
            throw new ServiceException("Gagal mengirim muatan truk ke TPSU.", ex);
        } finally {
            close(conn);
        }
    }

    public List<Sampah> getAll() throws ServiceException {
        try {
            return sampahDAO.findAll();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to list sampah", ex);
            throw new ServiceException("Gagal memuat daftar sampah.", ex);
        }
    }

    public Sampah getById(int idSampah) throws ServiceException {
        try {
            return sampahDAO.findById(idSampah);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to load sampah", ex);
            throw new ServiceException("Gagal memuat data sampah.", ex);
        }
    }

    public void hapusSampah(int idSampah) throws ServiceException {
        try {
            if (!sampahDAO.delete(idSampah)) {
                throw new ServiceException("Sampah tidak ditemukan.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to delete sampah", ex);
            throw new ServiceException("Gagal menghapus sampah.", ex);
        }
    }

    /**
     * Validates common and subtype-specific waste constraints.
     * Package-private to allow direct unit testing.
     */
    void validate(Sampah sampah) throws ServiceException {
        if (sampah == null) {
            throw new ServiceException("Data sampah kosong.");
        }
        if (!ValidationUtil.isPositive(sampah.getBerat())) {
            throw new ServiceException("Berat sampah harus lebih dari 0.");
        }
        if (ValidationUtil.isNullOrEmpty(sampah.getAsal())) {
            throw new ServiceException("Asal sampah wajib diisi.");
        }
        if (sampah instanceof Organik organik) {
            if (!ValidationUtil.isNonNegative(organik.getKadarAir())) {
                throw new ServiceException("Kadar air tidak boleh negatif.");
            }
        } else if (sampah instanceof Anorganik anorganik) {
            if (ValidationUtil.isNullOrEmpty(anorganik.getJenis())) {
                throw new ServiceException("Jenis sampah anorganik wajib diisi.");
            }
        } else {
            throw new ServiceException("Kategori sampah tidak dikenal.");
        }
    }

    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // best-effort
            }
        }
    }

    private void close(Connection conn) {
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
