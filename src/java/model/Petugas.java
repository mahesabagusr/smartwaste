package model;

import util.Constants;

/**
 * Waste collection officer. Can input waste and check TPSU capacity.
 */
public class Petugas extends Pengguna {

    private String lokasi;

    public Petugas() {
        setRole(Constants.ROLE_PETUGAS);
    }

    public Petugas(int idUser, String username, String password, String nama,
                   String lokasi) {
        super(idUser, username, password, nama, Constants.ROLE_PETUGAS);
        this.lokasi = lokasi;
    }

    @Override
    public String getDeskripsiPeran() {
        return "Petugas Kebersihan (lokasi: " + lokasi + ")";
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }
}
