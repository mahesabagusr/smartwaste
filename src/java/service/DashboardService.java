package service;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import dao.DashboardDAO;
import dao.TPSUDAO;
import model.TPSU;
import util.Constants;

/**
 * Business logic for assembling dashboard statistics. Aggregation is performed
 * via SQL in the DAO layer; this service composes the result.
 */
public class DashboardService {

    private static final Logger LOGGER = Logger.getLogger(DashboardService.class.getName());

    private final DashboardDAO dashboardDAO;
    private final TPSUDAO tpsuDAO;
    private final NotifikasiService notifikasiService;

    public DashboardService() {
        this(new DashboardDAO(), new TPSUDAO(), new NotifikasiService());
    }

    public DashboardService(DashboardDAO dashboardDAO, TPSUDAO tpsuDAO,
                            NotifikasiService notifikasiService) {
        this.dashboardDAO = dashboardDAO;
        this.tpsuDAO = tpsuDAO;
        this.notifikasiService = notifikasiService;
    }

    public DashboardStats getStatistik() throws ServiceException {
        try {
            List<TPSU> semuaTpsu = tpsuDAO.findAll();
            List<TPSU> bermasalah = notifikasiService.daftarTpsuBermasalah(semuaTpsu);

            return new DashboardStats(
                    dashboardDAO.totalBeratKeseluruhan(),
                    dashboardDAO.totalBeratPerKategori(),
                    dashboardDAO.countPerKategori(),
                    dashboardDAO.totalSampahCount(),
                    dashboardDAO.totalTpsuCount(),
                    dashboardDAO.totalTrukCount(),
                    dashboardDAO.countTpsuAtauDiAtas(Constants.WARNING_CAPACITY_PERCENTAGE),
                    dashboardDAO.countTpsuAtauDiAtas(Constants.MAX_CAPACITY_PERCENTAGE),
                    bermasalah);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Failed to build dashboard statistics", ex);
            throw new ServiceException("Gagal memuat statistik dashboard.", ex);
        }
    }
}
