package service;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import dao.PenggunaDAO;
import model.Pengguna;
import util.PasswordUtil;
import util.ValidationUtil;

/**
 * Authentication and user-account business logic.
 *
 * <p>Keeps credential handling out of the controller layer (controllers must
 * not touch DAOs directly) and ensures passwords are only ever stored as
 * salted hashes.</p>
 */
public class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());

    private final PenggunaDAO penggunaDAO;

    public AuthService() {
        this(new PenggunaDAO());
    }

    public AuthService(PenggunaDAO penggunaDAO) {
        this.penggunaDAO = penggunaDAO;
    }

    /**
     * Authenticates a user.
     *
     * @return the authenticated {@link Pengguna}
     * @throws ServiceException if credentials are missing or invalid
     */
    public Pengguna login(String username, String password) throws ServiceException {
        if (ValidationUtil.isNullOrEmpty(username) || ValidationUtil.isNullOrEmpty(password)) {
            throw new ServiceException("Username dan password wajib diisi.");
        }
        try {
            Pengguna pengguna = penggunaDAO.findByUsername(username.trim());
            if (pengguna == null || !PasswordUtil.verify(password, pengguna.getPassword())) {
                // Same message for both cases to avoid user enumeration.
                throw new ServiceException("Username atau password salah.");
            }
            return pengguna;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Login failed due to a data error", ex);
            throw new ServiceException("Terjadi kesalahan saat login.", ex);
        }
    }

    /**
     * Registers a new user, hashing the provided plain-text password.
     *
     * @param pengguna      the user (Admin or Petugas) with a plain password set
     * @param plainPassword the plain-text password to hash and store
     * @return the generated user id
     */
    public int register(Pengguna pengguna, String plainPassword) throws ServiceException {
        if (pengguna == null || ValidationUtil.isNullOrEmpty(pengguna.getUsername())) {
            throw new ServiceException("Username wajib diisi.");
        }
        if (ValidationUtil.isNullOrEmpty(pengguna.getNama())) {
            throw new ServiceException("Nama wajib diisi.");
        }
        if (ValidationUtil.isNullOrEmpty(plainPassword)) {
            throw new ServiceException("Password tidak boleh kosong.");
        }
        try {
            if (penggunaDAO.existsByUsername(pengguna.getUsername().trim())) {
                throw new ServiceException("Username '" + pengguna.getUsername()
                        + "' sudah digunakan.");
            }
            pengguna.setUsername(pengguna.getUsername().trim());
            pengguna.setPassword(PasswordUtil.hash(plainPassword));
            return penggunaDAO.insert(pengguna);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Registration failed", ex);
            throw new ServiceException("Gagal mendaftarkan pengguna.", ex);
        }
    }
}
