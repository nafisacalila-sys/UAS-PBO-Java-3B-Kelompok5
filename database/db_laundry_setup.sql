CREATE DATABASE IF NOT EXISTS db_laundry
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

SET NAMES utf8mb4;

USE db_laundry;

CREATE TABLE IF NOT EXISTS pelanggan (
    id_pelanggan INT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(30) NULL,
    alamat VARCHAR(255) NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME NULL,
    PRIMARY KEY (id_pelanggan),
    KEY idx_pelanggan_nama (nama),
    KEY idx_pelanggan_trash (is_deleted, deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS users (
    id_user INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password CHAR(64) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    no_hp VARCHAR(30) NOT NULL DEFAULT '',
    email VARCHAR(100) NULL,
    alamat VARCHAR(255) NOT NULL DEFAULT '',
    role VARCHAR(20) NOT NULL,
    id_pelanggan INT NULL,
    foto_profil VARCHAR(255) NULL,
    status_akun ENUM('AKTIF', 'NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    PRIMARY KEY (id_user),
    UNIQUE KEY uq_users_username (username),
    UNIQUE KEY uq_users_id_pelanggan (id_pelanggan),
    CONSTRAINT fk_users_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pesanan (
    id_pesanan INT NOT NULL AUTO_INCREMENT,
    nomor_pesanan VARCHAR(40) NOT NULL,
    id_pelanggan INT NOT NULL,
    tipe_layanan VARCHAR(20) NOT NULL,
    berat DECIMAL(10, 2) NULL,
    jenis_item VARCHAR(100) NOT NULL,
    jumlah INT NULL,
    tarif DECIMAL(12, 2) NOT NULL,
    tarif_item DECIMAL(12, 2) NULL,
    total_harga DECIMAL(12, 2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'CUCI',
    tanggal_masuk DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estimasi_selesai DATETIME NULL,
    metode_ambil VARCHAR(20) NOT NULL DEFAULT 'AMBIL SENDIRI',
    alamat_pengiriman VARCHAR(255) NULL,
    metode_bayar VARCHAR(20) NOT NULL DEFAULT 'TUNAI',
    status_bayar VARCHAR(20) NOT NULL DEFAULT 'BELUM_LUNAS',
    referensi_bayar VARCHAR(255) NULL,
    tanggal_bayar DATETIME NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME NULL,
    jumlah_return INT NOT NULL DEFAULT 0,
    is_favorit TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (id_pesanan),
    UNIQUE KEY uq_pesanan_nomor_pesanan (nomor_pesanan),
    KEY idx_pesanan_pelanggan (id_pelanggan),
    KEY idx_pesanan_trash (is_deleted, deleted_at),
    KEY idx_pesanan_pembayaran (status_bayar, is_deleted),
    CONSTRAINT fk_pesanan_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Akun bootstrap: admin/admin123 dan pelanggan/pelanggan123.
INSERT INTO users (username, password, nama_lengkap, no_hp, alamat, role)
SELECT 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
       'Admin Laundry', '', '', 'ADMIN'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'admin'
);

INSERT INTO pelanggan (nama, no_hp, alamat)
SELECT 'Pelanggan Demo', '', ''
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'pelanggan'
)
AND NOT EXISTS (
    SELECT 1 FROM pelanggan WHERE nama = 'Pelanggan Demo' AND no_hp = ''
);

INSERT INTO users (username, password, nama_lengkap, no_hp, alamat, role, id_pelanggan)
SELECT 'pelanggan', 'c72b07da279dcd31547fbce04ba65815266ae8689b0fe069ad9080502c57b264',
       'Pelanggan Demo', '', '', 'PELANGGAN', p.id_pelanggan
FROM pelanggan p
WHERE p.nama = 'Pelanggan Demo'
  AND p.no_hp = ''
  AND NOT EXISTS (SELECT 1 FROM users WHERE username = 'pelanggan')
  AND NOT EXISTS (SELECT 1 FROM users WHERE id_pelanggan = p.id_pelanggan)
ORDER BY p.id_pelanggan
LIMIT 1;

-- Bersihkan hanya seed lama Sari, Budi, Citra, dan Dwi beserta transaksi demo lamanya.
DELETE FROM log_aktivitas
WHERE keterangan LIKE 'DEMO:%LDR-DEMO-00%';

DELETE FROM pesanan
WHERE nomor_pesanan IN (
    'LDR-DEMO-001', 'LDR-DEMO-002', 'LDR-DEMO-003',
    'LDR-DEMO-004', 'LDR-DEMO-005', 'LDR-DEMO-006',
    'LDR-DEMO-007', 'LDR-DEMO-008', 'LDR-DEMO-009'
);

DELETE FROM users
WHERE role = 'PELANGGAN'
  AND (
      (username = 'sari' AND no_hp = '081234567801')
      OR (username = 'budi' AND no_hp = '081234567802')
      OR (username = 'citra' AND no_hp = '081234567803')
      OR (username = 'dwi' AND no_hp = '081234567804')
  );

DELETE FROM pelanggan
WHERE (
       (nama = 'Sari Wulandari' AND no_hp = '081234567801')
   OR (nama = 'Budi Santoso' AND no_hp = '081234567802')
   OR (nama = 'Citra Maharani' AND no_hp = '081234567803')
   OR (nama = 'Dwi Pratama' AND no_hp = '081234567804')
  )
  AND NOT EXISTS (
      SELECT 1 FROM pesanan WHERE pesanan.id_pelanggan = pelanggan.id_pelanggan
  )
  AND NOT EXISTS (
      SELECT 1 FROM users WHERE users.id_pelanggan = pelanggan.id_pelanggan
  );

-- Demo account passwords are [FirstName]Demo123; hashes use AuthService SHA-256.
INSERT INTO pelanggan (nama, no_hp, alamat)
SELECT d.nama, d.no_hp, d.alamat
FROM (
    SELECT 'Max Verstappen' AS nama, '081200000001' AS no_hp, 'Alamat Demo 01, Bandung' AS alamat
    UNION ALL SELECT 'Liam Lawson', '081200000002', 'Alamat Demo 02, Bandung'
    UNION ALL SELECT 'Kimi Antonelli', '081200000003', 'Alamat Demo 03, Jakarta'
    UNION ALL SELECT 'Anya Butler', '081200000004', 'Alamat Demo 04, Bandung'
    UNION ALL SELECT 'Elise Zakaria', '081200000005', 'Alamat Demo 05, Cimahi'
    UNION ALL SELECT 'Brando Franco Windah', '081200000006', 'Alamat Demo 06, Jakarta'
    UNION ALL SELECT 'MiawAug', '081200000007', 'Alamat Demo 07, Bandung'
    UNION ALL SELECT 'Raditya Dika', '081200000008', 'Alamat Demo 08, Jakarta'
    UNION ALL SELECT 'Dokter Tirta', '081200000009', 'Alamat Demo 09, Bandung'
    UNION ALL SELECT 'Dokter Zia', '081200000010', 'Alamat Demo 10, Jakarta'
    UNION ALL SELECT 'Maudy Ayunda', '081200000011', 'Alamat Demo 11, Jakarta'
    UNION ALL SELECT 'Isyana Sarasvati', '081200000012', 'Alamat Demo 12, Bandung'
    UNION ALL SELECT 'Lyodra Ginting', '081200000013', 'Alamat Demo 13, Jakarta'
    UNION ALL SELECT 'Mahalini Raharja', '081200000014', 'Alamat Demo 14, Denpasar'
    UNION ALL SELECT 'Ahyeon', '081200000015', 'Alamat Demo 15, Jakarta'
    UNION ALL SELECT 'Jennie Kim', '081200000016', 'Alamat Demo 16, Jakarta'
    UNION ALL SELECT 'Nayeon', '081200000017', 'Alamat Demo 17, Jakarta'
    UNION ALL SELECT 'Karina', '081200000018', 'Alamat Demo 18, Bandung'
    UNION ALL SELECT 'Ryujin', '081200000019', 'Alamat Demo 19, Jakarta'
    UNION ALL SELECT 'Vlada Roslyakova', '081200000020', 'Alamat Demo 20, Bandung'
    UNION ALL SELECT 'Irina Shayk', '081200000021', 'Alamat Demo 21, Jakarta'
    UNION ALL SELECT 'Adriana Lima', '081200000022', 'Alamat Demo 22, Bandung'
    UNION ALL SELECT 'Gisele Bündchen', '081200000023', 'Alamat Demo 23, Jakarta'
    UNION ALL SELECT 'Bella Hadid', '081200000024', 'Alamat Demo 24, Bandung'
    UNION ALL SELECT 'Gigi Hadid', '081200000025', 'Alamat Demo 25, Jakarta'
    UNION ALL SELECT 'Kendall Jenner', '081200000026', 'Alamat Demo 26, Bandung'
    UNION ALL SELECT 'Shalom Harlow', '081200000027', 'Alamat Demo 27, Jakarta'
    UNION ALL SELECT 'Sean O''Pry', '081200000028', 'Alamat Demo 28, Bandung'
    UNION ALL SELECT 'David Gandy', '081200000029', 'Alamat Demo 29, Jakarta'
    UNION ALL SELECT 'Francisco Lachowski', '081200000030', 'Alamat Demo 30, Bandung'
    UNION ALL SELECT 'Jon Kortajarena', '081200000031', 'Alamat Demo 31, Jakarta'
    UNION ALL SELECT 'Lucky Blue Smith', '081200000032', 'Alamat Demo 32, Bandung'
    UNION ALL SELECT 'Robert Pattinson', '081200000033', 'Alamat Demo 33, Jakarta'
) AS d
WHERE NOT EXISTS (
    SELECT 1 FROM pelanggan p WHERE p.no_hp = d.no_hp
);

INSERT INTO users (
    username, password, nama_lengkap, no_hp, email, alamat, role, id_pelanggan
)
SELECT d.username, d.password, p.nama, p.no_hp,
       CONCAT(d.username, '@example.com'), p.alamat, 'PELANGGAN', p.id_pelanggan
FROM (
    SELECT 'max' AS username, '9ad97206e9f24d0113c1afa27312eaf61b6a35363ccfaaa2eac141ed6b74e11b' AS password, '081200000001' AS no_hp
    UNION ALL SELECT 'liam', '8b3ae8dc9854cbc421a7d6d02272352166dedc1a792eb28b7b44d892e39aae34', '081200000002'
    UNION ALL SELECT 'kimi', '565bd7322cfb3e67c45b0163e8b6b031b2e03cb31c2abb17247866d3295ac221', '081200000003'
    UNION ALL SELECT 'anya', '4d1741e9c27f37990ff9f2c3f33667dbce30ee402b5edd53ea88bcec367355e8', '081200000004'
    UNION ALL SELECT 'elise', 'bfc9ac8a23603da599ab3afa15cfba9be7c56f9c47b6fddf506f1a96dfe9ca03', '081200000005'
    UNION ALL SELECT 'brando', '6738df91255301bba87a7e077b4ef49c2fb0e8f7a1f823f6e4c5e44628354a4b', '081200000006'
    UNION ALL SELECT 'miawaug', 'e09a11ea14a028ad968f74e67a91a0cab3aea08f445c92d3c04fc8db1f69a2da', '081200000007'
    UNION ALL SELECT 'radit', '47ab3c5aabe0a1f3cb261ad3d814101a669f53da1205e93f7dae3b9e62d9e331', '081200000008'
    UNION ALL SELECT 'tirta', 'd7b2de9131d4bfb682e0fbd1e4ecf22514a48f0265df2bda34dfb1cd3844ba4c', '081200000009'
    UNION ALL SELECT 'zia', '80b932c608cc89366b927d4317642adcf36f8d377bba5ca4a200e35a6996234b', '081200000010'
    UNION ALL SELECT 'maudy', 'e01e3491f8bfbd0c1adad3269ce564d2f7c1b32e3ada68b7e7b15794f72135bc', '081200000011'
    UNION ALL SELECT 'isyana', 'db466d662eb8f9247cf915d2057f84544ec4039e6135f453197518427f90af6b', '081200000012'
    UNION ALL SELECT 'lyodra', '1f02361f8cc5c36387c865a6abdef925c78902a27c3b0dea669f7bb8dcbb291e', '081200000013'
    UNION ALL SELECT 'mahalini', 'f32b18b918b23350a8495f757c6e81dd4705d36408e284749ec37c6af9e1e51d', '081200000014'
    UNION ALL SELECT 'ahyeon', 'a88200e370748b395c01a329471e7c01fa11999066f6a74432b2a54108dc35f2', '081200000015'
    UNION ALL SELECT 'jennie', '2d0a7fa0eb35a2fd956f194b20c3c3cf00d09c9be41f8e217abf036e8175670e', '081200000016'
    UNION ALL SELECT 'nayeon', '8a23c6263a589caef4c0dc5837402b4ed73a61ad5463ba47415c6182dcf6d748', '081200000017'
    UNION ALL SELECT 'karina', '2e95bc1eee3ddcf7c9fb82baa9dd2d2e658ea2cb5cae131bf1e70e0e88e5232c', '081200000018'
    UNION ALL SELECT 'ryujin', '7503e939a0a64ac7b6c62d5f225f6bd714f639f03691de98f583c7b1c428a834', '081200000019'
    UNION ALL SELECT 'vlada', '78519d570796999cb3604ae5711266d27e0454db9dae0bc3ed8b24de6094db8b', '081200000020'
    UNION ALL SELECT 'irina', '5c4087e2312145310af66148d967dc3df91cc741a7f563ff621f4e670ab1cca7', '081200000021'
    UNION ALL SELECT 'adriana', 'e9647a07b4b43d06eacf5a40d24443795e1048f80c8b01546a4534ba87309e42', '081200000022'
    UNION ALL SELECT 'gisele', 'e1823b412c6c36137b0596cd0afcad06603666dff3a64c95ce25e303b76757a5', '081200000023'
    UNION ALL SELECT 'bella', 'eda57b29ae6ef8ce7906bad54fa692a5367e6a3d7333693186613b56394e5a75', '081200000024'
    UNION ALL SELECT 'gigi', '71702767a7c5a0105f36d261702344b54955d2e799634706c95a1a5fbfcd5571', '081200000025'
    UNION ALL SELECT 'kendall', '336d2ee28ffd28c22c484807ed4afd68032864402733ba2d8536b8c44a285d41', '081200000026'
    UNION ALL SELECT 'shalom', 'd37a649a0e37e9cc8aa58038f6615aad4aef88c0e582d96ddbeb3232b134c865', '081200000027'
    UNION ALL SELECT 'sean', 'bd8c21a3745108ab0a07b3c33a86bfd9a5e38ea1dbcba67f078294853ce18022', '081200000028'
    UNION ALL SELECT 'david', '3e3817e1762ff2a346f7450e6e8bf7f02992d7c9a4c78e31bf481ab81d96e54c', '081200000029'
    UNION ALL SELECT 'francisco', 'c7fef363b20ad069ef0f0af5f2520d422930235118ace11e4acebc2dfed40849', '081200000030'
    UNION ALL SELECT 'jon', '43d0c862fe9412ca831d7ceaf53698adb4bdaa742da8ce3bea5fba2bbbc915f9', '081200000031'
    UNION ALL SELECT 'lucky', '95b8b360ce4919d1e7245a093dfa11596c7727850e9e3fdb48a63d7bd9e60c3b', '081200000032'
    UNION ALL SELECT 'robert', 'be84ffeb5e47b68bebdf13364ebf93f7c9affa705b2fa86cedc5032532f565e3', '081200000033'
) AS d
JOIN pelanggan p ON p.no_hp = d.no_hp
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.username = d.username)
  AND NOT EXISTS (SELECT 1 FROM users u WHERE u.id_pelanggan = p.id_pelanggan);

-- Total dihitung sesuai layanan: kiloan = tarif x berat, satuan = tarif x jumlah,
-- campuran = tarif x berat + tarif_item x jumlah. Umur tanggal relatif terhadap waktu import.
INSERT INTO pesanan (
    nomor_pesanan, id_pelanggan, tipe_layanan, berat, jenis_item, jumlah,
    tarif, tarif_item, total_harga, status, tanggal_masuk, estimasi_selesai,
    metode_ambil, alamat_pengiriman, metode_bayar, status_bayar,
    referensi_bayar, tanggal_bayar, is_deleted, deleted_at, jumlah_return, is_favorit
)
SELECT d.nomor_pesanan, p.id_pelanggan, d.tipe_layanan, d.berat, d.jenis_item, d.jumlah,
       d.tarif, d.tarif_item, d.total_harga, d.status,
       DATE_SUB(NOW(), INTERVAL d.umur_hari DAY),
       DATE_ADD(DATE_SUB(NOW(), INTERVAL d.umur_hari DAY), INTERVAL d.estimasi_jam HOUR),
       d.metode_ambil, d.alamat_pengiriman, d.metode_bayar, d.status_bayar, d.referensi_bayar,
       CASE WHEN d.hari_bayar IS NULL THEN NULL ELSE DATE_SUB(NOW(), INTERVAL d.hari_bayar DAY) END,
       d.is_deleted,
       CASE WHEN d.hari_hapus IS NULL THEN NULL ELSE DATE_SUB(NOW(), INTERVAL d.hari_hapus DAY) END,
       d.jumlah_return, d.is_favorit
FROM (
    SELECT 'LDR-DEMO-2026-001' AS nomor_pesanan, '081200000001' AS no_hp, 'CAMPURAN' AS tipe_layanan,
           1.50 AS berat, 'Pakaian' AS jenis_item, 1 AS jumlah, 8000 AS tarif, 12000 AS tarif_item,
           24000 AS total_harga, 'CUCI' AS status, 1 AS umur_hari, 48 AS estimasi_jam,
           'AMBIL SENDIRI' AS metode_ambil, NULL AS alamat_pengiriman, 'TUNAI' AS metode_bayar,
           'BELUM_LUNAS' AS status_bayar, NULL AS referensi_bayar, NULL AS hari_bayar,
           0 AS is_deleted, NULL AS hari_hapus, 0 AS jumlah_return, 0 AS is_favorit
    UNION ALL SELECT 'LDR-DEMO-2026-002', '081200000002', 'KILOAN', 3.20, 'Pakaian', NULL, 9000, NULL,
           28800, 'CUCI', 2, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 1, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-003', '081200000003', 'SATUAN', NULL, 'Sepatu/Jaket/Helm', 3, 25000, NULL,
           75000, 'CUCI', 1, 24, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-004', '081200000004', 'CAMPURAN', 2.75, 'Bedcover', 1, 8000, 45000,
           67000, 'CUCI', 2, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 1, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-005', '081200000005', 'KILOAN', 3.20, 'Pakaian', NULL, 8500, NULL,
           27200, 'CUCI', 1, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-006', '081200000006', 'CAMPURAN', 2.75, 'Boneka/Selimut', 2, 8000, 15000,
           52000, 'KERING', 3, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 2, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-007', '081200000007', 'KILOAN', 1.50, 'Pakaian', NULL, 7500, NULL,
           11250, 'KERING', 2, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-008', '081200000008', 'SATUAN', NULL, 'Jas/Kemeja formal', 2, 30000, NULL,
           60000, 'KERING', 2, 24, 'AMBIL SENDIRI', NULL, 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-008', 1, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-009', '081200000009', 'CAMPURAN', 3.20, 'Jaket/Sepatu', 2, 9000, 20000,
           68800, 'KERING', 3, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-010', '081200000010', 'KILOAN', 2.75, 'Pakaian', NULL, 9000, NULL,
           24750, 'SETRIKA', 4, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 3, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-011', '081200000011', 'SATUAN', NULL, 'Blazer/Gaun/Kebaya', 3, 25000, NULL,
           75000, 'SETRIKA', 3, 24, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-012', '081200000012', 'CAMPURAN', 1.50, 'Selimut/Sprei', 2, 8000, 18000,
           48000, 'SETRIKA', 4, 48, 'AMBIL SENDIRI', NULL, 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-012', 3, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-013', '081200000013', 'SATUAN', NULL, 'Dress/Jaket', 2, 26000, NULL,
           52000, 'SETRIKA', 3, 24, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-014', '081200000014', 'CAMPURAN', 3.20, 'Bedcover', 1, 8000, 45000,
           70600, 'SIAP DIAMBIL', 4, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 3, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-015', '081200000015', 'KILOAN', 2.75, 'Pakaian + Handuk', NULL, 8000, NULL,
           22000, 'SIAP DIAMBIL', 3, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-016', '081200000016', 'SATUAN', NULL, 'Coat/Blazer/Jas', 3, 32000, NULL,
           96000, 'SIAP DIAMBIL', 3, 24, 'AMBIL SENDIRI', NULL, 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-016', 2, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-017', '081200000017', 'CAMPURAN', 1.50, 'Boneka/Selimut', 2, 8000, 15000,
           42000, 'SIAP DIAMBIL', 3, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-018', '081200000018', 'SATUAN', NULL, 'Karpet', 2, 45000, NULL,
           90000, 'DIANTAR', 3, 72, 'DIANTAR', 'Alamat Demo 18, Bandung', 'TUNAI', 'LUNAS', NULL, 2, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-019', '081200000019', 'KILOAN', 3.20, 'Pakaian', NULL, 7500, NULL,
           24000, 'DIANTAR', 2, 48, 'DIANTAR', 'Alamat Demo 19, Jakarta', 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-020', '081200000020', 'CAMPURAN', 2.75, 'Coat/Gaun', 2, 9000, 35000,
           94750, 'DIANTAR', 2, 48, 'DIANTAR', 'Alamat Demo 20, Bandung', 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-020', 1, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-021', '081200000021', 'SATUAN', NULL, 'Jas/Blazer/Bedcover', 3, 30000, NULL,
           90000, 'DIANTAR', 2, 24, 'DIANTAR', 'Alamat Demo 21, Jakarta', 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-022', '081200000022', 'CAMPURAN', 3.20, 'Bedcover/Sprei', 2, 8000, 35000,
           95600, 'SELESAI', 6, 48, 'AMBIL SENDIRI', NULL, 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-022', 5, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-023', '081200000023', 'SATUAN', NULL, 'Karpet/Gorden', 2, 45000, NULL,
           90000, 'SELESAI', 5, 72, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 4, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-024', '081200000024', 'CAMPURAN', 2.75, 'Jaket kulit/Blazer', 2, 9000, 40000,
           104750, 'SELESAI', 6, 48, 'AMBIL SENDIRI', NULL, 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-024', 5, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-025', '081200000025', 'KILOAN', 3.20, 'Pakaian', NULL, 7500, NULL,
           24000, 'SELESAI', 5, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 4, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-026', '081200000026', 'SATUAN', NULL, 'Jas/Bedcover', 2, 40000, NULL,
           80000, 'SELESAI', 7, 24, 'AMBIL SENDIRI', NULL, 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-026', 6, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-027', '081200000027', 'CAMPURAN', 2.75, 'Selimut tebal', 2, 8000, 22000,
           66000, 'SELESAI', 7, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'LUNAS', NULL, 6, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-028', '081200000028', 'KILOAN', 1.50, 'Pakaian', NULL, 7500, NULL,
           11250, 'DIBATALKAN', 3, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-029', '081200000029', 'SATUAN', NULL, 'Setelan Jas', 1, 35000, NULL,
           35000, 'DIBATALKAN', 4, 24, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-030', '081200000030', 'CAMPURAN', 3.20, 'Pakaian/Jaket', 1, 8000, 18000,
           43600, 'DIBATALKAN', 3, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 0, NULL, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-031', '081200000031', 'KILOAN', 1.50, 'Pakaian', NULL, 8000, NULL,
           12000, 'CUCI', 8, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 1, 4, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-032', '081200000032', 'SATUAN', NULL, 'Jaket/Bedcover', 2, 35000, NULL,
           70000, 'SELESAI', 8, 24, 'AMBIL SENDIRI', NULL, 'QRIS/TRANSFER', 'LUNAS', 'DEMO-TRF-032', 7, 1, 4, 0, 0
    UNION ALL SELECT 'LDR-DEMO-2026-033', '081200000033', 'CAMPURAN', 2.75, 'Mantel', 1, 9000, 35000,
           59750, 'CUCI', 8, 48, 'AMBIL SENDIRI', NULL, 'TUNAI', 'BELUM_LUNAS', NULL, NULL, 1, 4, 0, 0
) AS d
JOIN pelanggan p ON p.no_hp = d.no_hp
WHERE NOT EXISTS (
    SELECT 1 FROM pesanan existing WHERE existing.nomor_pesanan = d.nomor_pesanan
);

INSERT INTO detail_pakaian (id_pesanan, kategori, jumlah)
SELECT p.id_pesanan, d.kategori, d.jumlah
FROM (
    SELECT 'LDR-DEMO-2026-001' AS nomor_pesanan, 'Jaket' AS kategori, 1 AS jumlah
    UNION ALL SELECT 'LDR-DEMO-2026-002', 'Kaos', 5
    UNION ALL SELECT 'LDR-DEMO-2026-002', 'Kemeja', 3
    UNION ALL SELECT 'LDR-DEMO-2026-003', 'Sepatu', 1
    UNION ALL SELECT 'LDR-DEMO-2026-003', 'Jaket', 1
    UNION ALL SELECT 'LDR-DEMO-2026-003', 'Helm', 1
    UNION ALL SELECT 'LDR-DEMO-2026-004', 'Bed cover', 1
    UNION ALL SELECT 'LDR-DEMO-2026-005', 'Kemeja', 5
    UNION ALL SELECT 'LDR-DEMO-2026-005', 'Celana panjang', 3
    UNION ALL SELECT 'LDR-DEMO-2026-006', 'Boneka', 1
    UNION ALL SELECT 'LDR-DEMO-2026-006', 'Selimut', 1
    UNION ALL SELECT 'LDR-DEMO-2026-007', 'Kaos', 4
    UNION ALL SELECT 'LDR-DEMO-2026-007', 'Celana pendek', 3
    UNION ALL SELECT 'LDR-DEMO-2026-008', 'Jas', 1
    UNION ALL SELECT 'LDR-DEMO-2026-008', 'Kemeja', 1
    UNION ALL SELECT 'LDR-DEMO-2026-009', 'Jaket', 1
    UNION ALL SELECT 'LDR-DEMO-2026-009', 'Sepatu', 1
    UNION ALL SELECT 'LDR-DEMO-2026-010', 'Kemeja', 5
    UNION ALL SELECT 'LDR-DEMO-2026-010', 'Celana panjang', 3
    UNION ALL SELECT 'LDR-DEMO-2026-011', 'Blazer', 1
    UNION ALL SELECT 'LDR-DEMO-2026-011', 'Gaun', 1
    UNION ALL SELECT 'LDR-DEMO-2026-011', 'Kebaya', 1
    UNION ALL SELECT 'LDR-DEMO-2026-012', 'Selimut', 1
    UNION ALL SELECT 'LDR-DEMO-2026-012', 'Sprei', 1
    UNION ALL SELECT 'LDR-DEMO-2026-013', 'Dress', 1
    UNION ALL SELECT 'LDR-DEMO-2026-013', 'Jaket', 1
    UNION ALL SELECT 'LDR-DEMO-2026-014', 'Bed cover', 1
    UNION ALL SELECT 'LDR-DEMO-2026-015', 'Kaos', 5
    UNION ALL SELECT 'LDR-DEMO-2026-015', 'Sweater', 3
    UNION ALL SELECT 'LDR-DEMO-2026-016', 'Coat', 1
    UNION ALL SELECT 'LDR-DEMO-2026-016', 'Blazer', 1
    UNION ALL SELECT 'LDR-DEMO-2026-016', 'Jas', 1
    UNION ALL SELECT 'LDR-DEMO-2026-017', 'Boneka', 1
    UNION ALL SELECT 'LDR-DEMO-2026-017', 'Selimut', 1
    UNION ALL SELECT 'LDR-DEMO-2026-018', 'Karpet', 1
    UNION ALL SELECT 'LDR-DEMO-2026-018', 'Bed cover', 1
    UNION ALL SELECT 'LDR-DEMO-2026-019', 'Kaos', 5
    UNION ALL SELECT 'LDR-DEMO-2026-019', 'Celana panjang', 3
    UNION ALL SELECT 'LDR-DEMO-2026-020', 'Coat', 1
    UNION ALL SELECT 'LDR-DEMO-2026-020', 'Gaun', 1
    UNION ALL SELECT 'LDR-DEMO-2026-021', 'Jas', 1
    UNION ALL SELECT 'LDR-DEMO-2026-021', 'Blazer', 1
    UNION ALL SELECT 'LDR-DEMO-2026-021', 'Bed cover', 1
    UNION ALL SELECT 'LDR-DEMO-2026-022', 'Bed cover', 1
    UNION ALL SELECT 'LDR-DEMO-2026-022', 'Sprei', 1
    UNION ALL SELECT 'LDR-DEMO-2026-023', 'Karpet', 1
    UNION ALL SELECT 'LDR-DEMO-2026-023', 'Gorden', 1
    UNION ALL SELECT 'LDR-DEMO-2026-024', 'Jaket kulit', 1
    UNION ALL SELECT 'LDR-DEMO-2026-024', 'Blazer', 1
    UNION ALL SELECT 'LDR-DEMO-2026-025', 'Kaos', 5
    UNION ALL SELECT 'LDR-DEMO-2026-025', 'Celana panjang', 4
    UNION ALL SELECT 'LDR-DEMO-2026-026', 'Jas', 1
    UNION ALL SELECT 'LDR-DEMO-2026-026', 'Bed cover', 1
    UNION ALL SELECT 'LDR-DEMO-2026-027', 'Selimut', 2
    UNION ALL SELECT 'LDR-DEMO-2026-028', 'Kaos', 4
    UNION ALL SELECT 'LDR-DEMO-2026-028', 'Celana pendek', 2
    UNION ALL SELECT 'LDR-DEMO-2026-029', 'Jas', 1
    UNION ALL SELECT 'LDR-DEMO-2026-030', 'Jaket', 1
    UNION ALL SELECT 'LDR-DEMO-2026-031', 'Kaos', 3
    UNION ALL SELECT 'LDR-DEMO-2026-031', 'Celana panjang', 2
    UNION ALL SELECT 'LDR-DEMO-2026-032', 'Jaket', 1
    UNION ALL SELECT 'LDR-DEMO-2026-032', 'Bed cover', 1
    UNION ALL SELECT 'LDR-DEMO-2026-033', 'Mantel', 1
) AS d
JOIN pesanan p ON p.nomor_pesanan = d.nomor_pesanan
WHERE NOT EXISTS (
    SELECT 1 FROM detail_pakaian existing
    WHERE existing.id_pesanan = p.id_pesanan AND existing.kategori = d.kategori
);

-- Catat pembuatan setiap pesanan oleh akun pelanggan.
INSERT INTO log_aktivitas (id_user, username, role, aksi, keterangan, waktu_log)
SELECT u.id_user, u.username, u.role, 'BUAT_PESANAN',
       CONCAT('DEMO: Pesanan ', p.nomor_pesanan, ' dibuat oleh pelanggan.'),
       p.tanggal_masuk
FROM pesanan p
JOIN users u ON u.id_pelanggan = p.id_pelanggan
WHERE p.nomor_pesanan LIKE 'LDR-DEMO-2026-%'
  AND NOT EXISTS (
      SELECT 1 FROM log_aktivitas existing
      WHERE existing.username = u.username
        AND existing.aksi = 'BUAT_PESANAN'
        AND existing.keterangan = CONCAT('DEMO: Pesanan ', p.nomor_pesanan, ' dibuat oleh pelanggan.')
  );

-- Catat status terkini yang sudah melewati tahap CUCI.
INSERT INTO log_aktivitas (id_user, username, role, aksi, keterangan, waktu_log)
SELECT admin.id_user, admin.username, admin.role, 'UBAH_STATUS',
       CONCAT('DEMO: Status pesanan ', p.nomor_pesanan, ' diperbarui menjadi ', p.status, '.'),
       DATE_ADD(p.tanggal_masuk, INTERVAL 12 HOUR)
FROM pesanan p
JOIN users admin ON admin.username = 'admin'
WHERE p.nomor_pesanan LIKE 'LDR-DEMO-2026-%'
  AND (p.status <> 'CUCI' OR p.is_deleted = 1)
  AND NOT EXISTS (
      SELECT 1 FROM log_aktivitas existing
      WHERE existing.username = admin.username
        AND existing.aksi = 'UBAH_STATUS'
        AND existing.keterangan = CONCAT('DEMO: Status pesanan ', p.nomor_pesanan,
                                         ' diperbarui menjadi ', p.status, '.')
  );

-- Pembayaran tunai diverifikasi admin; pembayaran QRIS/transfer dicatat oleh pelanggan.
INSERT INTO log_aktivitas (id_user, username, role, aksi, keterangan, waktu_log)
SELECT CASE WHEN p.metode_bayar = 'TUNAI' THEN admin.id_user ELSE customer.id_user END,
       CASE WHEN p.metode_bayar = 'TUNAI' THEN admin.username ELSE customer.username END,
       CASE WHEN p.metode_bayar = 'TUNAI' THEN admin.role ELSE customer.role END,
       'PELUNASAN',
       CONCAT('DEMO: Pembayaran pesanan ', p.nomor_pesanan,
              ' sebesar Rp ', FORMAT(p.total_harga, 0), ' dicatat LUNAS via ', p.metode_bayar, '.'),
       p.tanggal_bayar
FROM pesanan p
JOIN users customer ON customer.id_pelanggan = p.id_pelanggan
JOIN users admin ON admin.username = 'admin'
WHERE p.nomor_pesanan LIKE 'LDR-DEMO-2026-%'
  AND p.status_bayar = 'LUNAS'
  AND p.tanggal_bayar IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM log_aktivitas existing
      WHERE existing.aksi = 'PELUNASAN'
        AND existing.keterangan = CONCAT('DEMO: Pembayaran pesanan ', p.nomor_pesanan,
                                         ' sebesar Rp ', FORMAT(p.total_harga, 0),
                                         ' dicatat LUNAS via ', p.metode_bayar, '.')
  );

-- Catat pesanan yang dipindahkan ke sampah.
INSERT INTO log_aktivitas (id_user, username, role, aksi, keterangan, waktu_log)
SELECT admin.id_user, admin.username, admin.role, 'HAPUS_PESANAN',
       CONCAT('DEMO: Pesanan ', p.nomor_pesanan, ' dipindahkan ke sampah.'),
       p.deleted_at
FROM pesanan p
JOIN users admin ON admin.username = 'admin'
WHERE p.nomor_pesanan LIKE 'LDR-DEMO-2026-%'
  AND p.is_deleted = 1
  AND NOT EXISTS (
      SELECT 1 FROM log_aktivitas existing
      WHERE existing.username = admin.username
        AND existing.aksi = 'HAPUS_PESANAN'
        AND existing.keterangan = CONCAT('DEMO: Pesanan ', p.nomor_pesanan,
                                         ' dipindahkan ke sampah.')
  );
