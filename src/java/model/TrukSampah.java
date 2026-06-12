package model;

/**
 * Waste truck. Carries waste up to a maximum load and delivers it to a TPSU.
 */
public class TrukSampah {

    private int idTruk;
    private String platNomor;
    private double bebanMaks;          // kg
    private double muatanSekarang;     // kg
    private Integer idTpsu;            // nullable: destination TPSU

    public TrukSampah() {
    }

    public TrukSampah(int idTruk, String platNomor, double bebanMaks,
                      double muatanSekarang, Integer idTpsu) {
        this.idTruk = idTruk;
        this.platNomor = platNomor;
        this.bebanMaks = bebanMaks;
        this.muatanSekarang = muatanSekarang;
        this.idTpsu = idTpsu;
    }

    /**
     * @return remaining load capacity in kg (never negative).
     */
    public double sisaKapasitas() {
        return Math.max(0.0, bebanMaks - muatanSekarang);
    }

    /**
     * @return current load as a percentage of the maximum load.
     */
    public double getPersentaseMuatan() {
        if (bebanMaks <= 0) {
            return 0.0;
        }
        return (muatanSekarang / bebanMaks) * 100.0;
    }

    /**
     * Checks whether adding {@code tambahanBerat} kg would exceed the load limit.
     *
     * @param tambahanBerat additional weight in kg
     * @return {@code true} if the addition would overload the truck
     */
    public boolean akanMelebihiBeban(double tambahanBerat) {
        return (muatanSekarang + tambahanBerat) > bebanMaks;
    }

    public int getIdTruk() {
        return idTruk;
    }

    public void setIdTruk(int idTruk) {
        this.idTruk = idTruk;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public void setPlatNomor(String platNomor) {
        this.platNomor = platNomor;
    }

    public double getBebanMaks() {
        return bebanMaks;
    }

    public void setBebanMaks(double bebanMaks) {
        this.bebanMaks = bebanMaks;
    }

    public double getMuatanSekarang() {
        return muatanSekarang;
    }

    public void setMuatanSekarang(double muatanSekarang) {
        this.muatanSekarang = muatanSekarang;
    }

    public Integer getIdTpsu() {
        return idTpsu;
    }

    public void setIdTpsu(Integer idTpsu) {
        this.idTpsu = idTpsu;
    }
}
