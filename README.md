# SIKAT - Sistem Informasi Katering

Aplikasi desktop **offline** berbasis **JavaFX** dan **SQLite** untuk mengelola pesanan katering/nasi kotak, pembayaran (DP dan pelunasan), arsip cetak PDF, perencanaan produksi & kebutuhan bahan baku, serta laporan pendapatan.

## 1. Teknologi yang Digunakan
- **Java 17** (kompatibel dijalankan pada JDK 17+)
- **JavaFX 21** (Programmatic Layout + CSS)
- **SQLite** (`sqlite-jdbc`) dengan `PRAGMA foreign_keys = ON`
- **BCrypt** (`jbcrypt`) untuk hashing password
- **OpenPDF** untuk pembuatan dokumen PDF (Nota, Kuitansi, Rekap Produksi, Laporan Pendapatan)
- **Maven** + `maven-shade-plugin` untuk menghasilkan runnable JAR
- **JUnit 5** untuk pengujian unit pada lapisan Service

## 2. Cara Build dan Menjalankan

### Prasyarat
- JDK 17 atau lebih baru
- Apache Maven 3.8+

### Build Proyek & Jalankan Unit Test
```bash
mvn clean package
```
Perintah ini akan mengompilasi kode, menjalankan seluruh unit test JUnit 5, dan menghasilkan fat JAR di `target/sikat-katering.jar`.

### Menjalankan Aplikasi
Mode normal:
```bash
java -jar target/sikat-katering.jar
```

Mode demo (mengisi data contoh jika tabel master & transaksi masih kosong):
```bash
java -jar target/sikat-katering.jar --demo
```

## 3. Akun Bawaan (Default)
- Saat pertama kali dijalankan dan tabel `user` masih kosong, sistem otomatis membuat akun:
  - **Username**: `admin`
  - **Password**: `admin123`
  - **Peran**: `ADMIN`
  *(Disarankan segera mengganti password melalui menu **Kelola Akun Pengguna**.)*
- Jika dijalankan dengan argumen `--demo` pada database kosong, sistem juga membuat akun kasir contoh:
  - **Username**: `kasir`
  - **Password**: `kasir123`
  - **Peran**: `KASIR`

## 4. Daftar Asumsi
1. **Gaya Antarmuka**: Menggunakan programmatic JavaFX layout dengan `styles.css` agar konsisten dan bebas kendala refleksi FXML saat dibundel menjadi fat JAR.
2. **Validasi Tanggal Pesanan**: `tgl_acara >= hari ini`, `tgl_produksi >= hari ini`, dan `tgl_produksi <= tgl_acara`.
3. **Pembulatan DP Minimum**: Batas minimum DP 30% dihitung dengan `BigDecimal` dan dibulatkan ke atas ke rupiah penuh (`RoundingMode.CEILING`).
4. **Edit & Aktivasi Kembali Master Data**:
   - Bahan baku yang sudah digunakan di resep tidak dapat diubah satuannya (kolom satuan dikunci di UI dan ditolak di Service), namun namanya tetap bisa diubah.
   - Bahan baku, menu, dan akun yang telah dinonaktifkan dapat diaktifkan kembali oleh Admin.
   - Pelanggan dapat ditambahkan maupun diubah langsung dari layar Input Pesanan melalui dialog.
5. **Pendapatan**: Dihitung berbasis uang masuk (total nominal pada tabel `pembayaran` dalam rentang tanggal yang dipilih).
6. **Pembukaan PDF**: Jika sistem tidak memiliki aplikasi pembaca PDF default, transaksi database tetap tersimpan dan pengguna diberi dialog lokasi file PDF yang berhasil dibuat.

## 5. Struktur Folder
```text
SIKAT/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/katering/
    │   │   ├── Launcher.java
    │   │   ├── Main.java
    │   │   ├── controller/
    │   │   ├── dao/
    │   │   ├── model/
    │   │   ├── service/
    │   │   ├── util/
    │   │   └── view/
    │   └── resources/
    │       └── styles.css
    └── test/
        └── java/katering/service/
            └── KateringServiceTest.java
```
*(Folder `data/katering.db` dan `arsip/` dibuat otomatis saat aplikasi dijalankan.)*
