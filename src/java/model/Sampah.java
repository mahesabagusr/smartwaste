package model;

import java.time.LocalDateTime;

/**
 * Abstract base waste entity.
 *
 * <p>Concrete subtypes {@link Organik} and {@link Anorganik} share weight,
 * origin, and routing (truck/TPSU) but expose their specific nature through
 * {@link #tampilkanJenis()} (polymorphism).</p>
 */
public abstract class Sampah {

    private int idSampah;
    private String kategori;
    private double berat;        // kg
    private String asal;
    private LocalDateTime tanggal;
    private Integer idTruk;      // nullable: not yet loaded onto a truck
    private Integer idTpsu;      // nullable: not yet delivered to a TPSU

    protected Sampah() {
    }

    protected Sampah(int idSampah, String kategori, double berat, String asal) {
        this.idSampah = idSampah;
        this.kategori = kategori;
        this.berat = berat;
        this.asal = asal;
    }

    /**
     * @return a human-readable description of the specific waste type.
     *         Implemented differently by each subtype (polymorphism).
     */
    public abstract String tampilkanJenis();

    public int getIdSampah() {
        return idSampah;
    }

    public void setIdSampah(int idSampah) {
        this.idSampah = idSampah;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public double getBerat() {
        return berat;
    }

    public void setBerat(double berat) {
        this.berat = berat;
    }

    public String getAsal() {
        return asal;
    }

    public void setAsal(String asal) {
        this.asal = asal;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public Integer getIdTruk() {
        return idTruk;
    }

    public void setIdTruk(Integer idTruk) {
        this.idTruk = idTruk;
    }

    public Integer getIdTpsu() {
        return idTpsu;
    }

    public void setIdTpsu(Integer idTpsu) {
        this.idTpsu = idTpsu;
    }
}
