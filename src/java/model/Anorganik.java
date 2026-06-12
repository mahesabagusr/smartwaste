package model;

import util.Constants;

/**
 * Inorganic waste. Carries a material type (e.g. plastik, logam, kaca).
 */
public class Anorganik extends Sampah {

    private String jenis;

    public Anorganik() {
        setKategori(Constants.CATEGORY_ANORGANIK);
    }

    public Anorganik(int idSampah, double berat, String asal, String jenis) {
        super(idSampah, Constants.CATEGORY_ANORGANIK, berat, asal);
        this.jenis = jenis;
    }

    @Override
    public String tampilkanJenis() {
        return "Anorganik - " + jenis;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }
}
