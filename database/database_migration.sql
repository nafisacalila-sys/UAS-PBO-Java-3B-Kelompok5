USE db_laundry;

ALTER TABLE pesanan
    MODIFY COLUMN tipe_layanan VARCHAR(20) NOT NULL,
    MODIFY COLUMN status VARCHAR(30) NOT NULL DEFAULT 'CUCI';

SET @tarif_item_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'tarif_item'
);

SET @tarif_item_sql = IF(
    @tarif_item_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN tarif_item DECIMAL(12, 2) NULL AFTER tarif',
    'SELECT 1'
);

PREPARE add_tarif_item FROM @tarif_item_sql;
EXECUTE add_tarif_item;
DEALLOCATE PREPARE add_tarif_item;

SET @nomor_pesanan_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'nomor_pesanan'
);

SET @nomor_pesanan_sql = IF(
    @nomor_pesanan_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN nomor_pesanan VARCHAR(40) NULL AFTER id_pesanan',
    'SELECT 1'
);

PREPARE add_nomor_pesanan FROM @nomor_pesanan_sql;
EXECUTE add_nomor_pesanan;
DEALLOCATE PREPARE add_nomor_pesanan;

UPDATE pesanan
SET nomor_pesanan = CONCAT('LDR-LAMA-', id_pesanan)
WHERE nomor_pesanan IS NULL OR TRIM(nomor_pesanan) = '';

ALTER TABLE pesanan
    MODIFY COLUMN nomor_pesanan VARCHAR(40) NOT NULL;

SET @nomor_pesanan_index_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND INDEX_NAME = 'uq_pesanan_nomor_pesanan'
);

SET @nomor_pesanan_index_sql = IF(
    @nomor_pesanan_index_exists = 0,
    'CREATE UNIQUE INDEX uq_pesanan_nomor_pesanan ON pesanan (nomor_pesanan)',
    'SELECT 1'
);

PREPARE add_nomor_pesanan_index FROM @nomor_pesanan_index_sql;
EXECUTE add_nomor_pesanan_index;
DEALLOCATE PREPARE add_nomor_pesanan_index;

CREATE TABLE IF NOT EXISTS detail_pakaian (
    id_detail INT NOT NULL AUTO_INCREMENT,
    id_pesanan INT NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    jumlah INT NOT NULL,
    PRIMARY KEY (id_detail),
    UNIQUE KEY uq_detail_pakaian_pesanan_kategori (id_pesanan, kategori),
    CONSTRAINT fk_detail_pakaian_pesanan
        FOREIGN KEY (id_pesanan) REFERENCES pesanan (id_pesanan)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET @metode_ambil_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'metode_ambil'
);

SET @metode_ambil_sql = IF(
    @metode_ambil_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN metode_ambil VARCHAR(20) NOT NULL DEFAULT ''AMBIL SENDIRI''',
    'SELECT 1'
);

PREPARE add_metode_ambil FROM @metode_ambil_sql;
EXECUTE add_metode_ambil;
DEALLOCATE PREPARE add_metode_ambil;

SET @alamat_pengiriman_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'alamat_pengiriman'
);

SET @alamat_pengiriman_sql = IF(
    @alamat_pengiriman_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN alamat_pengiriman VARCHAR(255) NULL',
    'SELECT 1'
);

PREPARE add_alamat_pengiriman FROM @alamat_pengiriman_sql;
EXECUTE add_alamat_pengiriman;
DEALLOCATE PREPARE add_alamat_pengiriman;

SET @metode_bayar_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'metode_bayar'
);

SET @metode_bayar_sql = IF(
    @metode_bayar_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN metode_bayar VARCHAR(20) NOT NULL DEFAULT ''TUNAI''',
    'SELECT 1'
);

PREPARE add_metode_bayar FROM @metode_bayar_sql;
EXECUTE add_metode_bayar;
DEALLOCATE PREPARE add_metode_bayar;

SET @status_bayar_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'status_bayar'
);

SET @status_bayar_sql = IF(
    @status_bayar_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN status_bayar VARCHAR(20) NOT NULL DEFAULT ''BELUM_LUNAS''',
    'SELECT 1'
);

PREPARE add_status_bayar FROM @status_bayar_sql;
EXECUTE add_status_bayar;
DEALLOCATE PREPARE add_status_bayar;

SET @referensi_bayar_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'referensi_bayar'
);

SET @referensi_bayar_sql = IF(
    @referensi_bayar_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN referensi_bayar VARCHAR(255) NULL',
    'SELECT 1'
);

PREPARE add_referensi_bayar FROM @referensi_bayar_sql;
EXECUTE add_referensi_bayar;
DEALLOCATE PREPARE add_referensi_bayar;

CREATE TABLE IF NOT EXISTS users (
    id_user INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password CHAR(64) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    no_hp VARCHAR(30) NOT NULL DEFAULT '',
    alamat VARCHAR(255) NOT NULL DEFAULT '',
    role VARCHAR(20) NOT NULL,
    id_pelanggan INT NULL,
    PRIMARY KEY (id_user),
    UNIQUE KEY uq_users_username (username),
    UNIQUE KEY uq_users_id_pelanggan (id_pelanggan),
    CONSTRAINT fk_users_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO users (username, password, nama_lengkap, no_hp, alamat, role)
SELECT 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
       'Admin Laundry', '', '', 'ADMIN'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'admin'
);

SET @pesanan_is_deleted_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'is_deleted'
);

SET @pesanan_is_deleted_sql = IF(
    @pesanan_is_deleted_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN is_deleted TINYINT(1) NOT NULL DEFAULT 0',
    'SELECT 1'
);

PREPARE add_pesanan_is_deleted FROM @pesanan_is_deleted_sql;
EXECUTE add_pesanan_is_deleted;
DEALLOCATE PREPARE add_pesanan_is_deleted;

SET @pesanan_deleted_at_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'deleted_at'
);

SET @pesanan_deleted_at_sql = IF(
    @pesanan_deleted_at_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN deleted_at DATETIME NULL',
    'SELECT 1'
);

PREPARE add_pesanan_deleted_at FROM @pesanan_deleted_at_sql;
EXECUTE add_pesanan_deleted_at;
DEALLOCATE PREPARE add_pesanan_deleted_at;

SET @jumlah_return_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'jumlah_return'
);

SET @jumlah_return_sql = IF(
    @jumlah_return_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN jumlah_return INT NOT NULL DEFAULT 0',
    'SELECT 1'
);

PREPARE add_jumlah_return FROM @jumlah_return_sql;
EXECUTE add_jumlah_return;
DEALLOCATE PREPARE add_jumlah_return;

SET @pelanggan_is_deleted_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pelanggan'
      AND COLUMN_NAME = 'is_deleted'
);

SET @pelanggan_is_deleted_sql = IF(
    @pelanggan_is_deleted_exists = 0,
    'ALTER TABLE pelanggan ADD COLUMN is_deleted TINYINT(1) NOT NULL DEFAULT 0',
    'SELECT 1'
);

PREPARE add_pelanggan_is_deleted FROM @pelanggan_is_deleted_sql;
EXECUTE add_pelanggan_is_deleted;
DEALLOCATE PREPARE add_pelanggan_is_deleted;

SET @pelanggan_deleted_at_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pelanggan'
      AND COLUMN_NAME = 'deleted_at'
);

SET @pelanggan_deleted_at_sql = IF(
    @pelanggan_deleted_at_exists = 0,
    'ALTER TABLE pelanggan ADD COLUMN deleted_at DATETIME NULL',
    'SELECT 1'
);

PREPARE add_pelanggan_deleted_at FROM @pelanggan_deleted_at_sql;
EXECUTE add_pelanggan_deleted_at;
DEALLOCATE PREPARE add_pelanggan_deleted_at;

SET @pesanan_trash_index_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND INDEX_NAME = 'idx_pesanan_trash'
);

SET @pesanan_trash_index_sql = IF(
    @pesanan_trash_index_exists = 0,
    'CREATE INDEX idx_pesanan_trash ON pesanan (is_deleted, deleted_at)',
    'SELECT 1'
);

PREPARE add_pesanan_trash_index FROM @pesanan_trash_index_sql;
EXECUTE add_pesanan_trash_index;
DEALLOCATE PREPARE add_pesanan_trash_index;

SET @pelanggan_trash_index_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pelanggan'
      AND INDEX_NAME = 'idx_pelanggan_trash'
);

SET @pelanggan_trash_index_sql = IF(
    @pelanggan_trash_index_exists = 0,
    'CREATE INDEX idx_pelanggan_trash ON pelanggan (is_deleted, deleted_at)',
    'SELECT 1'
);

PREPARE add_pelanggan_trash_index FROM @pelanggan_trash_index_sql;
EXECUTE add_pelanggan_trash_index;
DEALLOCATE PREPARE add_pelanggan_trash_index;

SET @uq_nama_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pelanggan'
      AND INDEX_NAME = 'uq_nama'
      AND NON_UNIQUE = 0
);

SET @drop_uq_nama_sql = IF(
    @uq_nama_exists > 0,
    'ALTER TABLE pelanggan DROP INDEX uq_nama',
    'SELECT 1'
);

PREPARE drop_uq_nama FROM @drop_uq_nama_sql;
EXECUTE drop_uq_nama;
DEALLOCATE PREPARE drop_uq_nama;

SET @is_favorit_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'is_favorit'
);

SET @is_favorit_sql = IF(
    @is_favorit_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN is_favorit TINYINT(1) NOT NULL DEFAULT 0',
    'SELECT 1'
);

PREPARE add_is_favorit FROM @is_favorit_sql;
EXECUTE add_is_favorit;
DEALLOCATE PREPARE add_is_favorit;

SET @email_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'email'
);

SET @email_sql = IF(
    @email_exists = 0,
    'ALTER TABLE users ADD COLUMN email VARCHAR(100) NULL',
    'SELECT 1'
);

PREPARE add_email FROM @email_sql;
EXECUTE add_email;
DEALLOCATE PREPARE add_email;

SET @foto_profil_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'foto_profil'
);

SET @foto_profil_sql = IF(
    @foto_profil_exists = 0,
    'ALTER TABLE users ADD COLUMN foto_profil VARCHAR(255) NULL',
    'SELECT 1'
);

PREPARE add_foto_profil FROM @foto_profil_sql;
EXECUTE add_foto_profil;
DEALLOCATE PREPARE add_foto_profil;

SET @status_akun_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'status_akun'
);

SET @status_akun_sql = IF(
    @status_akun_exists = 0,
    'ALTER TABLE users ADD COLUMN status_akun ENUM(''AKTIF'',''NONAKTIF'') NOT NULL DEFAULT ''AKTIF''',
    'SELECT 1'
);

PREPARE add_status_akun FROM @status_akun_sql;
EXECUTE add_status_akun;
DEALLOCATE PREPARE add_status_akun;

SET @tanggal_bayar_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pesanan'
      AND COLUMN_NAME = 'tanggal_bayar'
);

SET @tanggal_bayar_sql = IF(
    @tanggal_bayar_exists = 0,
    'ALTER TABLE pesanan ADD COLUMN tanggal_bayar DATETIME NULL',
    'SELECT 1'
);

PREPARE add_tanggal_bayar FROM @tanggal_bayar_sql;
EXECUTE add_tanggal_bayar;
DEALLOCATE PREPARE add_tanggal_bayar;

UPDATE pesanan
SET tanggal_bayar = COALESCE(tanggal_masuk, CURRENT_TIMESTAMP)
WHERE status_bayar = 'LUNAS' AND tanggal_bayar IS NULL;

ALTER TABLE pelanggan
    MODIFY COLUMN no_hp VARCHAR(30) NULL,
    MODIFY COLUMN alamat VARCHAR(255) NULL;

CREATE TABLE IF NOT EXISTS log_aktivitas (
    id_log BIGINT NOT NULL AUTO_INCREMENT,
    id_user INT NULL,
    username VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    aksi VARCHAR(50) NOT NULL,
    keterangan VARCHAR(1000) NOT NULL DEFAULT '',
    waktu_log DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_log),
    KEY idx_log_aktivitas_waktu (waktu_log),
    KEY idx_log_aktivitas_user (id_user),
    CONSTRAINT fk_log_aktivitas_user
        FOREIGN KEY (id_user) REFERENCES users (id_user)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
