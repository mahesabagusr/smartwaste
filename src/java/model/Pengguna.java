package model;

import java.time.LocalDateTime;

/**
 * Abstract base user entity.
 *
 * <p>Concrete subtypes {@link Admin} and {@link Petugas} share identity,
 * credentials, and naming, but differ in role-specific behavior exposed
 * through {@link #getDeskripsiPeran()} (polymorphism).</p>
 */
public abstract class Pengguna {

    private int idUser;
    private String username;
    private String password;   // stored as salted hash, never plain text
    private String nama;
    private String role;
    private LocalDateTime createdAt;

    protected Pengguna() {
    }

    protected Pengguna(int idUser, String username, String password,
                       String nama, String role) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.nama = nama;
        this.role = role;
    }

    /**
     * @return a human-readable description of this user's role/permissions.
     *         Implemented differently by each subtype (polymorphism).
     */
    public abstract String getDeskripsiPeran();

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
