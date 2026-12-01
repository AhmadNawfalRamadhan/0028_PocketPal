# Progress Pengerjaan

## 1. Penambahan Dependencies
**Tanggal: 1 Desember 2026**

Pada tahap ini dilakukan penambahan beberapa dependencies yang dibutuhkan untuk mendukung pengembangan aplikasi, khususnya dalam pengelolaan data, komunikasi dengan backend, dan navigasi aplikasi.

Dependencies yang ditambahkan meliputi:

- **Kotlin Serialization**: Digunakan untuk proses serialisasi dan deserialisasi data dari dan ke format JSON.
- **Retrofit Serialization Converter**: Menghubungkan Retrofit dengan Kotlin Serialization untuk memproses data JSON.
- **OkHttp**: Menangani komunikasi HTTP antara aplikasi Android dengan backend.
- **OkHttp Logging Interceptor**: Menampilkan informasi request dan response untuk mempermudah debugging.
- **DataStore Preferences**: Menyimpan data sederhana secara lokal dalam bentuk key-value.
- **Lifecycle ViewModel Compose**: Menghubungkan ViewModel dengan antarmuka Jetpack Compose.
- **Lifecycle Runtime Compose**: Mengelola lifecycle dan pengamatan perubahan data pada Compose.
- **Navigation Compose**: Mengatur perpindahan antarhalaman aplikasi.
- **Material Icons Extended**: Menyediakan ikon tambahan untuk kebutuhan antarmuka aplikasi.

## 2. Konfigurasi Gradle
**Tanggal: 1 Desember 2026**

Pada tahap ini dilakukan penyesuaian konfigurasi Gradle untuk mendukung kebutuhan pengembangan aplikasi.

Konfigurasi yang dilakukan:

- Menambahkan Kotlin Serialization Plugin.
- Mengatur Minimum SDK ke API Level 26.
- Mengaktifkan fitur BuildConfig.
- Mengaktifkan Jetpack Compose.

## 3. Konfigurasi BASE_URL
**Tanggal: 1 Desember 2026**

Pada tahap ini ditambahkan konfigurasi `BASE_URL` untuk menentukan alamat backend API yang digunakan oleh aplikasi.

Terdapat dua konfigurasi URL berdasarkan jenis build:

- **Debug**: Menggunakan `http://10.0.2.2:3000/api/`. Alamat `10.0.2.2` digunakan Android Emulator untuk mengakses localhost pada komputer.
- **Release**: Menggunakan alamat server backend yang nantinya diganti dengan domain sebenarnya sebelum aplikasi dirilis.

Pemisahan URL bertujuan agar aplikasi dapat menggunakan server lokal selama pengembangan dan server produksi ketika aplikasi dirilis.

## 4. Konfigurasi AndroidManifest.xml

Tanggal: 1 Desember 2026

Pada tahap ini dilakukan konfigurasi AndroidManifest.xml untuk mengatur kebutuhan dasar aplikasi PocketPal.

Konfigurasi meliputi:

- INTERNET Permission: Mengizinkan aplikasi mengakses internet untuk terhubung dengan backend API.

- Application Class: Menghubungkan aplikasi dengan AplikasiPocketPal untuk inisialisasi kebutuhan aplikasi.

- Network Security Config: Mengatur keamanan koneksi jaringan aplikasi.

- Application Theme dan Icon: Mengatur tema dan ikon aplikasi.

- MainActivity: Menentukan halaman utama yang dijalankan saat aplikasi dibuka.

- WindowSoftInputMode: Menyesuaikan tampilan ketika keyboard muncul.

- Konfigurasi ini bertujuan mempersiapkan aplikasi agar dapat berjalan dengan baik dan mendukung komunikasi dengan backend.

## 5. Konfigurasi Network Security
**Tanggal: 1 Desember 2026**

Pada tahap ini dibuat file `network_security_config.xml` untuk mengatur keamanan koneksi jaringan aplikasi.

Konfigurasi meliputi:

- **base-config**: Menonaktifkan koneksi HTTP yang tidak terenkripsi secara default.
- **domain-config**: Mengizinkan koneksi HTTP khusus ke `10.0.2.2` untuk mengakses backend lokal melalui Android Emulator.
- **includeSubdomains**: Mengatur apakah izin berlaku untuk subdomain atau tidak.

Konfigurasi ini bertujuan membatasi penggunaan koneksi HTTP hanya pada alamat backend lokal selama proses pengembangan.

## 6. Penambahan String Resources
**Tanggal: 1 Desember 2026**

Pada tahap ini ditambahkan berbagai teks pada `strings.xml` untuk kebutuhan tampilan aplikasi PocketPal.

String resources mencakup:
- **Formulir**: Username, email, password, dan konfirmasi password.
- **Login dan Register**: Judul halaman, tombol, serta pesan keberhasilan pendaftaran.
- **Validasi**: Pesan kesalahan untuk username, email, password, dan konfirmasi password.
- **Home dan Navigasi**: Sambutan pengguna, informasi peran, serta menu navigasi.
- **Judul Layar**: Nama halaman adopsi, hewan, jurnal, reward, laporan, dan admin.
- **Pesan Umum dan Error**: Tombol kembali, pencarian, data kosong, serta pesan kesalahan server dan jaringan.

Penggunaan `strings.xml` bertujuan memusatkan teks aplikasi agar lebih mudah dikelola dan digunakan kembali pada antarmuka Jetpack Compose.
