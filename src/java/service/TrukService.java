package service;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import dao.TrukDAO;
import model.TrukSampah;
import util.ValidationUtil;

/**
 * Business logic for waste-truck management.
 */
public class TrukService {

    private static final Logger LOGGER = Logger.getLogger(TrukService.class.getName());

    private final TrukDAO trukDAO;

    public TrukService() {
        this(new TrukDAO());
    }

    public TrukService(TrukDAO trukDAO) {
        this.trukDAO = trukDAO;
    }

    public int tambahTruk(TrukSampah truk) throws ServiceException {
        validate(truk);
        try {
            if (trukDAO.existsByPlat(truk.getPlatNomor())) {
                throw new ServiceException("Plat nomor '" + truk.getPlatNomor()
                        + "' sudah terdaftar.");
            }
            return trukDAO.insert(truk);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to insert truck", ex);
            throw new ServiceException("Gagal menyimpan truk.", ex);
        }
    }

    public void updateTruk(TrukSampah truk) throws ServiceException {
        if (truk.getIdTruk() <= 0) {
            throw new ServiceException("ID truk tidak valid.");
        }
        validate(truk);
        try {
            if (!trukDAO.update(truk)) {
                throw new ServiceException("Truk tidak ditemukan.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to update truck", ex);
            throw new ServiceException("Gagal memperbarui truk.", ex);
        }
    }

    public void hapusTruk(int idTruk) throws ServiceException {
        try {
            if (!trukDAO.delete(idTruk)) {
                throw new ServiceException("Truk tidak ditemukan.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to delete truck", ex);
            throw new ServiceException("Gagal menghapus truk.", ex);
        }
    }

    public TrukSampah getById(int idTruk) throws ServiceException {
        try {
            return trukDAO.findById(idTruk);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to load truck", ex);
            throw new ServiceException("Gagal memuat data truk.", ex);
        }
    }

    public List<TrukSampah> getAll() throws ServiceException {
        try {
            return trukDAO.findAll();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to list trucks", ex);
            throw new ServiceException("Gagal memuat daftar truk.", ex);
        }
    }

    private void validate(TrukSampah truk) throws ServiceException {
        if (truk == null) {
            throw new ServiceException("Data truk kosong.");
        }
        if (ValidationUtil.isNullOrEmpty(truk.getPlatNomor())) {
            throw new ServiceException("Plat nomor wajib diisi.");
        }
        if (!ValidationUtil.isPositive(truk.getBebanMaks())) {
            throw new ServiceException("Beban maksimum harus lebih dari 0.");
        }
        if (!ValidationUtil.isNonNegative(truk.getMuatanSekarang())) {
            throw new ServiceException("Muatan sekarang tidak boleh negatif.");
        }
        if (truk.getMuatanSekarang() > truk.getBebanMaks()) {
            throw new ServiceException("Muatan tidak boleh melebihi beban maksimum.");
        }
    }
}
