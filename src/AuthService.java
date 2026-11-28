import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class AuthService {
    private AuthService() {
    }

    public static UserSession login(String username, char[] password) throws SQLException {
        String sql = "SELECT id_user, username, password, nama_lengkap, no_hp, email, alamat, role, "
                + "id_pelanggan, foto_profil, status_akun FROM users WHERE username=?";
        try (Connection connection = KoneksiDatabase.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next())
                    return null;

                byte[] expected = result.getString("password").getBytes(StandardCharsets.US_ASCII);
                byte[] actual = hashPassword(password).getBytes(StandardCharsets.US_ASCII);
                if (!MessageDigest.isEqual(expected, actual))
                    return null;

                String role = result.getString("role");
                if (!UserSession.ROLE_ADMIN.equals(role)
                        && !UserSession.ROLE_PELANGGAN.equals(role))
                    throw new SQLException("Role akun tidak valid: " + role);
                int customerIdValue = result.getInt("id_pelanggan");
                Integer customerId = result.wasNull() ? null : customerIdValue;
                if (UserSession.ROLE_PELANGGAN.equals(role) && customerId == null)
                    throw new SQLException("Akun pelanggan belum terhubung ke data pelanggan.");

                String status = result.getString("status_akun");
                int userId = result.getInt("id_user");
                String accountUsername = result.getString("username");
                if (!"AKTIF".equals(status)) {
                    try (PreparedStatement activate = connection.prepareStatement(
                            "UPDATE users SET status_akun='AKTIF' WHERE id_user=?")) {
                        activate.setInt(1, userId);
                        if (activate.executeUpdate() != 1)
                            throw new SQLException("Akun tidak dapat diaktifkan kembali.");
                    }
                    catatLog(connection, userId, accountUsername, role,
                            "STATUS_AKUN", "Akun otomatis diaktifkan saat login.");
                    status = "AKTIF";
                }

                return new UserSession(userId, accountUsername,
                        result.getString("nama_lengkap"), result.getString("no_hp"),
                        result.getString("email"), result.getString("alamat"), role,
                        customerId, result.getString("foto_profil"), status);
            }
        }
    }

    public static void register(String username, char[] password, String namaLengkap,
            String noHp, String alamat) throws SQLException {
        String normalizedUsername = username.trim();
        String name = namaLengkap.trim();
        String phone = noHp.trim();
        String address = alamat.trim();
        if (normalizedUsername.isEmpty() || normalizedUsername.length() > 50)
            throw new IllegalArgumentException("Username wajib diisi (maksimal 50 karakter).");
        if (password.length < 8)
            throw new IllegalArgumentException("Password minimal 8 karakter.");
        if (name.isEmpty() || name.length() > 100)
            throw new IllegalArgumentException("Nama lengkap wajib diisi (maksimal 100 karakter).");
        if (phone.length() > 30 || address.length() > 255)
            throw new IllegalArgumentException("Nomor HP maksimal 30 dan alamat maksimal 255 karakter.");

        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Integer customerId = null;
                try (PreparedStatement existing = connection.prepareStatement(
                        "SELECT p.id_pelanggan FROM pelanggan p "
                                + "LEFT JOIN users u ON u.id_pelanggan=p.id_pelanggan "
                                + "WHERE p.nama=? AND p.is_deleted=0 AND u.id_user IS NULL "
                                + "ORDER BY p.id_pelanggan LIMIT 1")) {
                    existing.setString(1, name);
                    try (ResultSet result = existing.executeQuery()) {
                        if (result.next())
                            customerId = result.getInt(1);
                    }
                }

                if (customerId == null) {
                    try (PreparedStatement customer = connection.prepareStatement(
                            "INSERT INTO pelanggan (nama, no_hp, alamat) VALUES (?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        customer.setString(1, name);
                        customer.setString(2, phone);
                        customer.setString(3, address);
                        if (customer.executeUpdate() != 1)
                            throw new SQLException("Data pelanggan tidak berhasil dibuat.");
                        try (ResultSet keys = customer.getGeneratedKeys()) {
                            if (!keys.next())
                                throw new SQLException("ID pelanggan baru tidak ditemukan.");
                            customerId = keys.getInt(1);
                        }
                    }
                }

                try (PreparedStatement user = connection.prepareStatement(
                        "INSERT INTO users (username, password, nama_lengkap, no_hp, alamat, role, id_pelanggan) "
                                + "VALUES (?, ?, ?, ?, ?, 'PELANGGAN', ?)")) {
                    user.setString(1, normalizedUsername);
                    user.setString(2, hashPassword(password));
                    user.setString(3, name);
                    user.setString(4, phone);
                    user.setString(5, address);
                    user.setInt(6, customerId);
                    user.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
    }

    public static boolean resetPassword(String username, String identitas, char[] passwordBaru)
            throws SQLException {
        String normalizedUsername = username.trim();
        String normalizedIdentity = identitas.trim();
        if (normalizedUsername.isEmpty() || normalizedIdentity.isEmpty())
            return false;
        if (passwordBaru.length < 8)
            throw new IllegalArgumentException("Password baru minimal 8 karakter.");

        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int idUser;
                String name;
                String phone;
                String role;
                try (PreparedStatement find = connection.prepareStatement(
                        "SELECT id_user, nama_lengkap, no_hp, role FROM users WHERE username=?")) {
                    find.setString(1, normalizedUsername);
                    try (ResultSet result = find.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                        idUser = result.getInt("id_user");
                        name = result.getString("nama_lengkap");
                        phone = result.getString("no_hp");
                        role = result.getString("role");
                    }
                }
                if (!normalizedIdentity.equalsIgnoreCase(name.trim())
                        && !normalizedIdentity.equals(phone == null ? "" : phone.trim())) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET password=? WHERE id_user=?")) {
                    update.setString(1, hashPassword(passwordBaru));
                    update.setInt(2, idUser);
                    if (update.executeUpdate() != 1)
                        throw new SQLException("Password tidak berhasil diperbarui.");
                }
                catatLog(connection, idUser, normalizedUsername, role,
                        "PEMULIHAN_PASSWORD", "Password dipulihkan melalui verifikasi identitas.");
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
    }

    public static void updateProfile(UserSession session, String namaLengkap, String noHp,
            String email, String alamat, String fotoProfil) throws SQLException {
        String name = namaLengkap.trim();
        String phone = noHp.trim();
        String normalizedEmail = email.trim();
        String address = alamat.trim();
        String photo = fotoProfil == null || fotoProfil.trim().isEmpty() ? null : fotoProfil.trim();
        if (name.isEmpty() || name.length() > 100)
            throw new IllegalArgumentException("Nama lengkap wajib diisi (maksimal 100 karakter).");
        if (phone.length() > 30 || normalizedEmail.length() > 100
                || address.length() > 255 || (photo != null && photo.length() > 255))
            throw new IllegalArgumentException("Nomor HP, email, alamat, atau foto melebihi batas karakter.");
        if (!normalizedEmail.isEmpty()
                && !normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Format email tidak valid.");

        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET nama_lengkap=?, no_hp=?, email=?, alamat=?, foto_profil=? "
                                + "WHERE id_user=?")) {
                    update.setString(1, name);
                    update.setString(2, phone);
                    if (normalizedEmail.isEmpty())
                        update.setNull(3, java.sql.Types.VARCHAR);
                    else
                        update.setString(3, normalizedEmail);
                    update.setString(4, address);
                    if (photo == null)
                        update.setNull(5, java.sql.Types.VARCHAR);
                    else
                        update.setString(5, photo);
                    update.setInt(6, session.getIdUser());
                    if (update.executeUpdate() != 1)
                        throw new SQLException("Profil akun tidak ditemukan.");
                }
                if (session.getIdPelanggan() != null) {
                    try (PreparedStatement customer = connection.prepareStatement(
                            "UPDATE pelanggan SET nama=?, no_hp=?, alamat=? WHERE id_pelanggan=?")) {
                        customer.setString(1, name);
                        customer.setString(2, phone);
                        customer.setString(3, address);
                        customer.setInt(4, session.getIdPelanggan());
                        if (customer.executeUpdate() != 1)
                            throw new SQLException("Data pelanggan yang tertaut tidak ditemukan.");
                    }
                }
                catatLog(connection, session, "UBAH_PROFIL", "Biodata profil diperbarui.");
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
        session.updateProfile(name, phone, normalizedEmail.isEmpty() ? null : normalizedEmail,
                address, photo);
    }

    public static void changePassword(UserSession session, char[] passwordLama, char[] passwordBaru)
            throws SQLException {
        if (passwordBaru.length < 8)
            throw new IllegalArgumentException("Password baru minimal 8 karakter.");
        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!passwordMatches(connection, session.getIdUser(), passwordLama))
                    throw new IllegalArgumentException("Password lama tidak cocok.");
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET password=? WHERE id_user=?")) {
                    update.setString(1, hashPassword(passwordBaru));
                    update.setInt(2, session.getIdUser());
                    if (update.executeUpdate() != 1)
                        throw new SQLException("Password tidak berhasil diperbarui.");
                }
                catatLog(connection, session, "GANTI_PASSWORD", "Password akun diperbarui.");
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
    }

    public static void setAccountStatus(UserSession session, String status) throws SQLException {
        if (!"AKTIF".equals(status) && !"NONAKTIF".equals(status))
            throw new IllegalArgumentException("Status akun tidak valid.");
        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if ("NONAKTIF".equals(status)
                        && UserSession.ROLE_ADMIN.equals(session.getRole())
                        && !hasOtherActiveAdmin(connection, session.getIdUser()))
                    throw new IllegalArgumentException("Akun admin terakhir tidak dapat dinonaktifkan.");
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET status_akun=? WHERE id_user=?")) {
                    update.setString(1, status);
                    update.setInt(2, session.getIdUser());
                    if (update.executeUpdate() != 1)
                        throw new SQLException("Akun tidak ditemukan.");
                }
                catatLog(connection, session, "STATUS_AKUN", "Status akun diubah menjadi " + status + ".");
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
        session.updateStatusAkun(status);
    }

    public static void activateAccount(UserSession admin, int idUser) throws SQLException {
        if (!UserSession.ROLE_ADMIN.equals(admin.getRole()))
            throw new IllegalArgumentException("Hanya admin yang dapat mengaktifkan akun.");
        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET status_akun='AKTIF' WHERE id_user=? AND status_akun='NONAKTIF'")) {
                    update.setInt(1, idUser);
                    if (update.executeUpdate() != 1)
                        throw new SQLException("Akun tidak ditemukan atau sudah aktif.");
                }
                catatLog(connection, admin, "STATUS_AKUN", "Admin mengaktifkan akun ID " + idUser + ".");
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
    }

    public static void deleteAccount(UserSession session, char[] password) throws SQLException {
        try (Connection connection = KoneksiDatabase.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!passwordMatches(connection, session.getIdUser(), password))
                    throw new IllegalArgumentException("Password tidak cocok.");
                if (UserSession.ROLE_ADMIN.equals(session.getRole())
                        && !hasOtherActiveAdmin(connection, session.getIdUser()))
                    throw new IllegalArgumentException("Akun admin terakhir tidak dapat dihapus.");
                catatLog(connection, session, "HAPUS_AKUN",
                        "Akun dihapus permanen; data pelanggan dan riwayat pesanan dipertahankan.");
                try (PreparedStatement delete = connection.prepareStatement(
                        "DELETE FROM users WHERE id_user=?")) {
                    delete.setInt(1, session.getIdUser());
                    if (delete.executeUpdate() != 1)
                        throw new SQLException("Akun tidak ditemukan.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
    }

    static void catatLog(Connection connection, UserSession session,
            String aksi, String keterangan) throws SQLException {
        catatLog(connection, session.getIdUser(), session.getUsername(),
                session.getRole(), aksi, keterangan);
    }

    private static void catatLog(Connection connection, int idUser, String username,
            String role, String aksi, String keterangan) throws SQLException {
        try (PreparedStatement log = connection.prepareStatement(
                "INSERT INTO log_aktivitas (id_user, username, role, aksi, keterangan) "
                        + "VALUES (?, ?, ?, ?, ?)")) {
            log.setInt(1, idUser);
            log.setString(2, username);
            log.setString(3, role);
            log.setString(4, aksi);
            log.setString(5, keterangan);
            log.executeUpdate();
        }
    }

    private static boolean hasOtherActiveAdmin(Connection connection, int userId) throws SQLException {
        try (PreparedStatement count = connection.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE role='ADMIN' AND status_akun='AKTIF' AND id_user<>?")) {
            count.setInt(1, userId);
            try (ResultSet result = count.executeQuery()) {
                result.next();
                return result.getInt(1) > 0;
            }
        }
    }

    private static boolean passwordMatches(Connection connection, int idUser, char[] password)
            throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT password FROM users WHERE id_user=?")) {
            query.setInt(1, idUser);
            try (ResultSet result = query.executeQuery()) {
                if (!result.next())
                    return false;
                byte[] expected = result.getString(1).getBytes(StandardCharsets.US_ASCII);
                byte[] actual = hashPassword(password).getBytes(StandardCharsets.US_ASCII);
                return MessageDigest.isEqual(expected, actual);
            }
        }
    }

    private static void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }

    private static String hashPassword(char[] password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(new String(password).getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(digest.length * 2);
            for (byte value : digest)
                result.append(String.format(java.util.Locale.ROOT, "%02x", value & 0xff));
            return result.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 tidak tersedia pada JDK.", ex);
        }
    }
}
