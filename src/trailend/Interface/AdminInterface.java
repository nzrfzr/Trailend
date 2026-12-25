package trailend.Interface;

import java.sql.SQLException;
import trailend.Entity.Admin;

/**
 * Kontrak operasi autentikasi dan manajemen akun admin/petugas.
 */
public interface AdminInterface {
    Admin authenticate(String username, String password) throws SQLException;
    boolean hasAnyAdmin() throws SQLException;
    boolean createInitialAdmin(String username, String password, String namaLengkap) throws SQLException;
    Admin getOrCreateDefaultAdmin() throws SQLException;
}
