package service;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import dao.TPSUDAO;
import model.TPSU;
import util.ValidationUtil;

/**
 * Business logic for TPSU management. Validation lives here; persistence is
 * delegated to {@link TPSUDAO}.
 */
public class TPSUService {

    private static final Logger LOGGER = Logger.getLogger(TPSUService.class.getName());

    private final TPSUDAO tpsuDAO;

    public TPSUService() {
        this(new TPSUDAO());
    }

    /** Constructor injection to ease unit testing. */
    public TPSUService(TPSUDAO tpsuDAO) {
        this.tpsuDAO = tpsuDAO;
    }

    public int tambahTPSU(TPSU tpsu) throws ServiceException {
        validate(tpsu);
        try {
            return tpsuDAO.insert(tpsu);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to insert TPSU", ex);
            throw new ServiceException("Gagal menyimpan TPSU. Silakan coba lagi.", ex);
        }
    }

    public void updateTPSU(TPSU tpsu) throws ServiceException {
        if (tpsu.getIdTpsu() <= 0) {
            throw new ServiceException("ID TPSU tidak valid.");
        }
        validate(tpsu);
        try {
            if (!tpsuDAO.update(tpsu)) {
                throw new ServiceException("TPSU tidak ditemukan.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to update TPSU", ex);
            throw new ServiceException("Gagal memperbarui TPSU.", ex);
        }
    }

    public void hapusTPSU(int idTpsu) throws ServiceException {
        try {
            if (!tpsuDAO.delete(idTpsu)) {
                throw new ServiceException("TPSU tidak ditemukan.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to delete TPSU", ex);
            throw new ServiceException("Gagal menghapus TPSU.", ex);
        }
    }

    public TPSU getById(int idTpsu) throws ServiceException {
        try {
            return tpsuDAO.findById(idTpsu);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to load TPSU", ex);
            throw new ServiceException("Gagal memuat data TPSU.", ex);
        }
    }

    public List<TPSU> getAll() throws ServiceException {
        try {
            return tpsuDAO.findAll();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to list TPSU", ex);
            throw new ServiceException("Gagal memuat daftar TPSU.", ex);
        }
    }

    private void validate(TPSU tpsu) throws ServiceException {
        if (tpsu == null) {
            throw new ServiceException("Data TPSU kosong.");
        }
        if (ValidationUtil.isNullOrEmpty(tpsu.getNama())) {
            throw new ServiceException("Nama TPSU wajib diisi.");
        }
        if (ValidationUtil.isNullOrEmpty(tpsu.getLokasi())) {
            throw new ServiceException("Lokasi TPSU wajib diisi.");
        }
        if (!ValidationUtil.isPositive(tpsu.getKapasitasMaks())) {
            throw new ServiceException("Kapasitas maksimum harus lebih dari 0.");
        }
        if (!ValidationUtil.isNonNegative(tpsu.getVolumeSekarang())) {
            throw new ServiceException("Volume sekarang tidak boleh negatif.");
        }
    }
}
