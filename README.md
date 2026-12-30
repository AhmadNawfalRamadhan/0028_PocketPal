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

7. Model Data
Tanggal: 30 Desember 2026

Pada tahap ini dibuat model data (data class @Serializable) yang memetakan JSON dari backend.

Model meliputi:
Pengguna dan sesi: Data pengguna, respons login, serta enum Role (USER dan ADMIN).
Hewan dan spesies: Data hewan beserta stat, level, XP, mood, dan status tidur.
Item dan inventory: Data item, kategori (FOOD, TOY, HYGIENE, SPECIAL), dan isi inventory.
Aktivitas, reward, dan laporan: Data jurnal aktivitas, reward, dan hasil klaim.
Nama field model sengaja mengikuti nama pada JSON backend agar pemetaan tidak membingungkan.

8. Penyimpanan Token Terenkripsi
Tanggal: 30 Desember 2026

Pada tahap ini dibuat penyimpanan sesi login yang aman.

ManajerEnkripsi: Mengenkripsi token dengan AES-GCM menggunakan kunci di Android Keystore.
PenyimpanToken: Menyimpan access token, refresh token, peran, dan username di DataStore dalam bentuk terenkripsi.
Token tidak disimpan sebagai teks biasa dan dihapus seluruhnya saat logout.

9. Retrofit, Interceptor, dan Authenticator
Tanggal: 30 Desember 2026

Pada tahap ini dibuat lapisan komunikasi dengan backend.

ServiceApiAuth dan ServiceApiPocketPal: Mendefinisikan endpoint REST.
PenyisipToken: Interceptor yang menambahkan header Authorization: Bearer pada setiap request.
PembaruToken: Authenticator yang memanggil refresh token satu kali saat menerima 401, lalu mengulang request.
PemetaError: Mengubah kode HTTP dan respons error menjadi pesan yang dapat dibaca pengguna.

10. Manual Dependency Injection
Tanggal: 30 Desember 2026

Pada tahap ini disiapkan dependency injection manual mengikuti struktur contoh dari dosen.

ContainerApp dan DefaultContainerApp: Menyediakan Retrofit, penyimpanan, dan repository.
AplikasiPocketPal: Class Application yang memegang container.
PenyediaViewModel: Factory yang membuat seluruh ViewModel.
Hilt dan Room tidak digunakan.

11. Repository
Tanggal: 30 Desember 2026

Pada tahap ini dibuat repository sebagai perantara ViewModel dan API.

RepositoryAuth: Register, login, logout, dan manajemen sesi.
RepositoryHewan: Adopsi, daftar hewan, detail, aktivitas, dan jurnal.
RepositoryInventori: Toko, pembelian, inventory, reward, dan pengelolaan oleh admin.

12. ViewModel dan State UI
Tanggal: 30 Desember 2026

Pada tahap ini dibuat ViewModel dengan pola MVVM.

StatusUi: Memodelkan state Loading, Success, Error, dan Empty.
SesiViewModel, AuthViewModel, DaftarHewanViewModel, AdopsiViewModel, DetailHewanViewModel: Mengelola data dan aksi tiap layar menggunakan StateFlow.
ValidasiInput: Aturan validasi form yang sama dengan aturan di backend.

13. Tema Antarmuka
Tanggal: 30 Desember 2026

Pada tahap ini dirancang tema visual bergaya Persona 4 (tanpa aset resmi).

Warna: Kuning, hitam, dan putih, dengan skema terang dan gelap.
Bentuk: Komponen berbentuk jajargenjang miring dengan bayangan keras.
Komponen: Tombol, pilihan, panel, chip, banner, kolom teks, dan bar stat yang dipakai ulang di seluruh layar.

14. Navigasi
Tanggal: 30 Desember 2026

Pada tahap ini dibuat navigasi menggunakan Navigation Compose.

Dua graf: AUTH (splash, onboarding, login, register) dan UTAMA (fitur utama).
Bilah bawah: Menu tab yang berbeda untuk User dan Admin.
Rute Admin hanya ada pada tampilan peran ADMIN.
Saat sesi berakhir, aplikasi otomatis kembali ke halaman login.

15. Halaman Autentikasi dan Onboarding
Tanggal: 30 Desember 2026

Pada tahap ini dibuat halaman Splash, Onboarding tiga halaman, Login, dan Register.

Onboarding hanya tampil pada pembukaan pertama (flag disimpan di DataStore terpisah).
Login dan Register memakai validasi per kolom, indikator loading, dan logo aplikasi.
Auto-login berjalan bila refresh token masih tersimpan.

16. Fitur Hewan
Tanggal: 30 Desember 2026

Pada tahap ini dibuat halaman Home, Daftar Hewan, Adopsi, dan Detail Hewan.

Home: Ringkasan akun dan hewan.
Daftar Hewan: Pencarian dan kartu hewan.
Adopsi: Pilih spesies, beri nama, lalu adopsi.
Detail Hewan: Bar stat, XP, mood, serta aksi memberi makan, membersihkan, tidur, dan bermain.
Dialog Level Up ditampilkan saat hewan naik level.

17. Toko, Inventori, Reward, Jurnal, Laporan, Profil, dan Admin
Tanggal: 30 Desember 2026

Pada tahap ini dibuat fitur pendukung.

Toko dan Inventori: Pencarian, filter kategori, pembelian, dan membuang item.
Reward: Progres syarat dan klaim satu kali per reward.
Jurnal: Riwayat aktivitas, ubah catatan, dan hapus entri.
Laporan: Ekspor jurnal ke CSV.
Profil: Ubah data, ganti password, logout, dan hapus akun.
Admin: CRUD spesies, item, reward, dan pengelolaan pengguna.

18. Gambar Hewan Otomatis
Tanggal: 30 Desember 2026

Pada tahap ini hewan digambar langsung dengan Canvas Compose.

Empat hewan bawaan (kucing, anjing, kelinci, hamster) dan kuda memiliki bentuk khusus.
Spesies baru buatan admin digambar otomatis dari namanya.
Ekspresi berubah sesuai mood dan status tidur, dengan animasi napas dan kedip.

19. Efek Suara
Tanggal: 30 Desember 2026

Pada tahap ini ditambahkan efek suara menggunakan SoundPool.

Suara diputar untuk klik, navigasi, dialog, jual beli, aktivitas, dan level up.
Pengguna dapat mematikannya di Profil dan pilihan itu disimpan lokal.

20. Ikon Aplikasi
Tanggal: 30 Desember 2026

Pada tahap ini dibuat adaptive icon vektor beserta varian monochrome.

21. Backend (ringkas)
Tanggal: 30 Desember 2026

Backend dibuat dengan Node.js, Express, dan MySQL.

Autentikasi JWT access token (15 menit) dan refresh token (7 hari, dirotasi).
Otorisasi berbasis peran USER dan ADMIN.
Endpoint untuk hewan, aktivitas, toko, inventory, reward, spesies, dan pengguna.
Data awal berisi 4 spesies, 12 item, dan 6 reward.

22. Penyesuaian Aplikasi dengan Backend
Tanggal: 30 Desember 2026

Pada tahap ini aplikasi disesuaikan dengan backend yang sebenarnya.

Pesan error memakai field message dari server.
Setelah ganti password, aplikasi logout karena semua sesi dicabut.
Akun admin tidak dapat dihapus dari aplikasi.
Pada pengujian, BASE_URL debug dialihkan ke 127.0.0.1 dengan adb reverse agar emulator dan ponsel fisik dapat terhubung.

Yang belum dikerjakan
Foto hewan lokal beserta layar Ubah Hewan, memuat gambar item dari URL, layar Tentang, serta pembatasan cleartext hanya untuk build debug.
