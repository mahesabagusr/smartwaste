package model;

import util.Constants;

/**
 * Organic waste. Carries moisture content and can estimate compost potential.
 */
public class Organik extends Sampah {

    private double kadarAir;   // moisture percentage (0..100)

    public Organik() {
        setKategori(Constants.CATEGORY_ORGANIK);
    }

    public Organik(int idSampah, double berat, String asal, double kadarAir) {
        super(idSampah, Constants.CATEGORY_ORGANIK, berat, asal);
        this.kadarAir = kadarAir;
    }

    @Override
    public String tampilkanJenis() {
        return "Organik (kadar air " + kadarAir + "%)";
    }

    /**
     * Estimates compostable dry mass: the portion of weight that is not water.
     *
     * @return potential compost mass in kg
     */
    public double hitungPotensiKompos() {
        double fraksiKering = Math.max(0.0, 1.0 - (kadarAir / 100.0));
        return getBerat() * fraksiKering;
    }

    public double getKadarAir() {
        return kadarAir;
    }

    public void setKadarAir(double kadarAir) {
        this.kadarAir = kadarAir;
    }
}
