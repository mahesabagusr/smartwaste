package model;

import util.Constants;

/**
 * Administrator user. Can manage TPSU and trucks and view the dashboard.
 */
public class Admin extends Pengguna {

    private String levelAkses;

    public Admin() {
        setRole(Constants.ROLE_ADMIN);
    }

    public Admin(int idUser, String username, String password, String nama,
                 String levelAkses) {
        super(idUser, username, password, nama, Constants.ROLE_ADMIN);
        this.levelAkses = levelAkses;
    }

    @Override
    public String getDeskripsiPeran() {
        return "Administrator (level akses: " + levelAkses + ")";
    }

    public String getLevelAkses() {
        return levelAkses;
    }

    public void setLevelAkses(String levelAkses) {
        this.levelAkses = levelAkses;
    }
}
