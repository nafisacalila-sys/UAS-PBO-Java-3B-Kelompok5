# Cuciin Aja — Sistem Pengelolaan Laundry Kiloan & Satuan

Proyek Ujian Akhir Semester (UAS) Mata Kuliah **Pemrograman Berorientasi Objek (SYS61516)**
Program Studi Sistem Informasi — Fakultas Ilmu Komputer
Universitas Singaperbangsa Karawang (UNSIKA)

---

## 👥 Identitas Kelompok 5 (Kelas 3B)

| No | Nama Lengkap | NPM |
| :--- | :--- | :--- |
| 1 | Al-Faridzh Maleo Pradayuda | 2510631250008 |
| 2 | Calila Nafisa | 2510631250056 |
| 3 | Mahilda Trijayanti | 2510631250068 |

---

## 📝 Deskripsi Singkat Aplikasi
**Cuciin Aja** adalah aplikasi desktop berbasis Java Swing untuk mengelola operasional transaksi laundry kiloan, satuan, dan campuran yang terintegrasi dengan basis data MySQL. Aplikasi ini mendukung pembagian hak akses (*role* Admin dan Pelanggan), pelacakan tahapan proses laundry, pencatatan pembayaran, retur pesanan, fitur sampah/pemulihan data, notifikasi suara, serta cetak struk transaksi.

### Penerapan Konsep PBO & Fitur Utama
* **Encapsulation:** Penerapan hak akses `private` pada atribut kelas model beserta metode *getter* dan *setter* (seperti pada `LayananLaundry`, `LaundryKiloan`, `LaundrySatuan`, `LaundryCampuran`, dan `UserSession`).
* **Inheritance & Abstraction:** Pewarisan atribut dan perilaku dari *superclass* abstrak `LayananLaundry` ke kelas turunannya (`LaundryKiloan`, `LaundrySatuan`, `LaundryCampuran`).
* **Polymorphism:** Penerapan *method overriding* pada perhitungan biaya dan rincian layanan sesuai jenis paket laundry.
* **CRUD Basis Data (JDBC):** Tambah pesanan (*Create*), tampil & filter status pada tabel (*Read*), update tahapan/timbang/pembayaran/retur (*Update*), serta hapus & pemulihan data (*Delete*).

---

## ⚙️ Kebutuhan Sistem (*System Requirements*)
* **Java Development Kit (JDK):** JDK 17 atau versi lebih baru
* **Database Management System (DBMS):** MySQL / MariaDB (via XAMPP)
* **Library Pendukung:** `mysql-connector-j` (Driver JDBC) dan `flatlaf` (UI Look & Feel)

---

## 📂 Struktur Repositori
* `/src` : Kode sumber proyek Java lengkap (`Main.java`, kelas model PBO, layanan autentikasi, koneksi JDBC, dan antarmuka GUI).
* `/database` : File skrip SQL (`.sql`) berisi struktur tabel dan data awal (*dummy data*).
* `/docs` : Dokumen laporan akhir (`.pdf`) beserta gambar *Class Diagram* (UML).
* `/release` : File aplikasi siap jalan (`CuciinAja.jar`) beserta *library* pendukungnya.

---

## 🚀 Langkah-Langkah Menjalankan Program
1. **Persiapan Basis Data:**
   * Nyalakan layanan Apache dan MySQL melalui XAMPP.
   * Buat basis data baru di phpMyAdmin sesuai nama pada file SQL.
   * Impor file `.sql` yang tersedia di dalam folder `/database`.
2. **Menjalankan Aplikasi (via Executable JAR):**
   * Buka terminal/CMD dan arahkan ke folder `/release`.
   * Jalankan perintah:
     ```bash
     java -jar CuciinAja.jar
     ```
