package service;

import java.util.List;
import java.util.Map;

import model.TPSU;

/**
 * Immutable holder for the aggregated dashboard statistics shown in the view.
 */
public class DashboardStats {

    private final double totalBerat;
    private final Map<String, Double> beratPerKategori;
    private final Map<String, Long> countPerKategori;
    private final long totalSampah;
    private final long totalTpsu;
    private final long totalTruk;
    private final long tpsuPeringatan;
    private final long tpsuPenuh;
    private final List<TPSU> tpsuBermasalah;

    public DashboardStats(double totalBerat,
                          Map<String, Double> beratPerKategori,
                          Map<String, Long> countPerKategori,
                          long totalSampah,
                          long totalTpsu,
                          long totalTruk,
                          long tpsuPeringatan,
                          long tpsuPenuh,
                          List<TPSU> tpsuBermasalah) {
        this.totalBerat = totalBerat;
        this.beratPerKategori = beratPerKategori;
        this.countPerKategori = countPerKategori;
        this.totalSampah = totalSampah;
        this.totalTpsu = totalTpsu;
        this.totalTruk = totalTruk;
        this.tpsuPeringatan = tpsuPeringatan;
        this.tpsuPenuh = tpsuPenuh;
        this.tpsuBermasalah = tpsuBermasalah;
    }

    public double getTotalBerat() {
        return totalBerat;
    }

    public Map<String, Double> getBeratPerKategori() {
        return beratPerKategori;
    }

    public Map<String, Long> getCountPerKategori() {
        return countPerKategori;
    }

    public long getTotalSampah() {
        return totalSampah;
    }

    public long getTotalTpsu() {
        return totalTpsu;
    }

    public long getTotalTruk() {
        return totalTruk;
    }

    public long getTpsuPeringatan() {
        return tpsuPeringatan;
    }

    public long getTpsuPenuh() {
        return tpsuPenuh;
    }

    public List<TPSU> getTpsuBermasalah() {
        return tpsuBermasalah;
    }
}
