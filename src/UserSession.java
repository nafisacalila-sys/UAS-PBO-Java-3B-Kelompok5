public final class UserSession {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PELANGGAN = "PELANGGAN";

    private final int idUser;
    private final String username;
    private String namaLengkap;
    private String noHp;
    private String email;
    private String alamat;
    private final String role;
    private final Integer idPelanggan;
    private String fotoProfil;
    private String statusAkun;

    public UserSession(int idUser, String username, String namaLengkap, String noHp,
            String alamat, String role, Integer idPelanggan) {
        this(idUser, username, namaLengkap, noHp, null, alamat, role, idPelanggan, null, "AKTIF");
    }

    public UserSession(int idUser, String username, String namaLengkap, String noHp,
            String email, String alamat, String role, Integer idPelanggan,
            String fotoProfil, String statusAkun) {
        this.idUser = idUser;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.noHp = noHp;
        this.email = email;
        this.alamat = alamat;
        this.role = role;
        this.idPelanggan = idPelanggan;
        this.fotoProfil = fotoProfil;
        this.statusAkun = statusAkun;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getEmail() {
        return email;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getRole() {
        return role;
    }

    public Integer getIdPelanggan() {
        return idPelanggan;
    }

    public String getFotoProfil() {
        return fotoProfil;
    }

    public String getStatusAkun() {
        return statusAkun;
    }

    public void updateProfile(String namaLengkap, String noHp, String email,
            String alamat, String fotoProfil) {
        this.namaLengkap = namaLengkap;
        this.noHp = noHp;
        this.email = email;
        this.alamat = alamat;
        this.fotoProfil = fotoProfil;
    }

    public void updateStatusAkun(String statusAkun) {
        this.statusAkun = statusAkun;
    }
}
