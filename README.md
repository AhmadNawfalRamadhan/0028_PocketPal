# PocketPal: Virtual Pet Simulator

Aplikasi Android simulasi memelihara hewan virtual. Pengguna mengadopsi hewan, merawatnya (memberi makan, membersihkan, tidur, bermain), berbelanja di toko, menaikkan level, dan mengklaim reward. Admin mengelola spesies, item, reward, dan pengguna.

Tampilan mengikuti gaya Persona 4 (kuning, hitam, putih, bentuk miring) tanpa memakai logo, font, atau aset resmi Persona.

## Teknologi

- **Android:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM dengan StateFlow, Retrofit + OkHttp, kotlinx.serialization, DataStore, Android Keystore (AES-GCM), dependency injection manual (`ContainerApp` dan `PenyediaViewModel`).
- **Backend:** Node.js, Express, MySQL (kueri SQL langsung dengan `mysql2`), JWT access token dan refresh token, bcryptjs.
- Hilt dan Room tidak digunakan.

## Fitur

- Autentikasi: register, login, refresh token otomatis, logout.
- Otorisasi berbasis peran: USER dan ADMIN.
- Hewan: adopsi, daftar, detail, aktivitas (makan, bersih, tidur, bermain), XP dan level.
- Toko, inventori, reward, jurnal aktivitas, laporan CSV, profil.
- Panel admin: spesies, item, reward, dan pengguna.
- Gambar hewan digambar dengan Canvas Compose, termasuk spesies baru buatan admin.
- Efek suara dengan pengaturan on/off.

## Cara Menjalankan

### Backend

```bash
cd backend
npm install
cp .env.example .env     # isi DB_*, JWT_SECRET, dan ADMIN_*
npm run db:setup
npm run dev
```

`JWT_SECRET` harus panjang dan acak. Buat dengan:

```bash
node -e "console.log(require('crypto').randomBytes(48).toString('hex'))"
```

Berkas `.env` tidak boleh di-commit.

### Android

1. Buka folder project di Android Studio dan tunggu Gradle sync selesai.
2. Letakkan berkas efek suara (WAV) di `app/src/main/res/raw/`. Berkas ini tidak disertakan karena alasan lisensi.
3. Hubungkan perangkat ke backend:
   - Emulator: `adb reverse tcp:3000 tcp:3000`
   - Ponsel fisik: `adb -s ID_PERANGKAT reverse tcp:3000 tcp:3000`
4. `BASE_URL` debug adalah `http://127.0.0.1:3000/api/`.
5. Jalankan aplikasi (Run).

## Progress Pengerjaan

### 1. Penambahan Dependencies
**Tanggal:** 1 Desember 2026

Pada tahap ini dilakukan penambahan beberapa dependencies yang dibutuhkan untuk mendukung pengembangan aplikasi, khususnya dalam pengelolaan data, komunikasi dengan backend, dan navigasi aplikasi.

Dependencies yang ditambahkan meliputi:

**Kotlin Serialization:** Digunakan untuk proses serialisasi dan deserialisasi data dari dan ke format JSON.  
**Retrofit Serialization Converter:** Menghubungkan Retrofit dengan Kotlin Serialization untuk memproses data JSON.  
**OkHttp:** Menangani komunikasi HTTP antara aplikasi Android dengan backend.  
**OkHttp Logging Interceptor:** Menampilkan informasi request dan response untuk mempermudah debugging.  
**DataStore Preferences:** Menyimpan data sederhana secara lokal dalam bentuk key-value.  
**Lifecycle ViewModel Compose:** Menghubungkan ViewModel dengan antarmuka Jetpack Compose.  
**Lifecycle Runtime Compose:** Mengelola lifecycle dan pengamatan perubahan data pada Compose.  
**Navigation Compose:** Mengatur perpindahan antarhalaman aplikasi.  
**Material Icons Extended:** Menyediakan ikon tambahan untuk kebutuhan antarmuka aplikasi.

### 2. Konfigurasi Gradle
**Tanggal:** 1 Desember 2026

Pada tahap ini dilakukan penyesuaian konfigurasi Gradle untuk mendukung kebutuhan pengembangan aplikasi.

Konfigurasi yang dilakukan:

**Kotlin Serialization Plugin:** Ditambahkan ke project.  
**Minimum SDK:** Diatur ke API Level 26.  
**BuildConfig:** Diaktifkan.  
**Jetpack Compose:** Diaktifkan.

### 3. Konfigurasi BASE_URL
**Tanggal:** 1 Desember 2026

Pada tahap ini ditambahkan konfigurasi BASE_URL untuk menentukan alamat backend API yang digunakan oleh aplikasi.

Terdapat dua konfigurasi URL berdasarkan jenis build:

**Debug:** Menggunakan http://10.0.2.2:3000/api/. Alamat 10.0.2.2 digunakan Android Emulator untuk mengakses localhost pada komputer.  
**Release:** Menggunakan alamat server backend yang nantinya diganti dengan domain sebenarnya sebelum aplikasi dirilis.

Pemisahan URL bertujuan agar aplikasi dapat menggunakan server lokal selama pengembangan dan server produksi ketika aplikasi dirilis.

### 4. Konfigurasi AndroidManifest.xml
**Tanggal:** 1 Desember 2026

Pada tahap ini dilakukan konfigurasi AndroidManifest.xml untuk mengatur kebutuhan dasar aplikasi PocketPal.

Konfigurasi meliputi:

**INTERNET Permission:** Mengizinkan aplikasi mengakses internet untuk terhubung dengan backend API.  
**Application Class:** Menghubungkan aplikasi dengan AplikasiPocketPal untuk inisialisasi kebutuhan aplikasi.  
**Network Security Config:** Mengatur keamanan koneksi jaringan aplikasi.  
**Application Theme dan Icon:** Mengatur tema dan ikon aplikasi.  
**MainActivity:** Menentukan halaman utama yang dijalankan saat aplikasi dibuka.  
**WindowSoftInputMode:** Menyesuaikan tampilan ketika keyboard muncul.

Konfigurasi ini bertujuan mempersiapkan aplikasi agar dapat berjalan dengan baik dan mendukung komunikasi dengan backend.

### 5. Konfigurasi Network Security
**Tanggal:** 1 Desember 2026

Pada tahap ini dibuat file network_security_config.xml untuk mengatur keamanan koneksi jaringan aplikasi.

Konfigurasi meliputi:

**base-config:** Menonaktifkan koneksi HTTP yang tidak terenkripsi secara default.  
**domain-config:** Mengizinkan koneksi HTTP khusus ke 10.0.2.2 untuk mengakses backend lokal melalui Android Emulator.  
**includeSubdomains:** Mengatur apakah izin berlaku untuk subdomain atau tidak.

Konfigurasi ini bertujuan membatasi penggunaan koneksi HTTP hanya pada alamat backend lokal selama proses pengembangan.

### 6. Penambahan String Resources
**Tanggal:** 1 Desember 2026

Pada tahap ini ditambahkan berbagai teks pada strings.xml untuk kebutuhan tampilan aplikasi PocketPal.

String resources mencakup:

**Formulir:** Username, email, password, dan konfirmasi password.  
**Login dan Register:** Judul halaman, tombol, serta pesan keberhasilan pendaftaran.  
**Validasi:** Pesan kesalahan untuk username, email, password, dan konfirmasi password.  
**Home dan Navigasi:** Sambutan pengguna, informasi peran, serta menu navigasi.  
**Judul Layar:** Nama halaman adopsi, hewan, jurnal, reward, laporan, dan admin.  
**Pesan Umum dan Error:** Tombol kembali, pencarian, data kosong, serta pesan kesalahan server dan jaringan.

Penggunaan strings.xml bertujuan memusatkan teks aplikasi agar lebih mudah dikelola dan digunakan kembali pada antarmuka Jetpack Compose.

### 7. Model Data
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat model data berbentuk data class @Serializable untuk memetakan JSON dari backend.

Model yang dibuat meliputi:

**Pengguna dan Sesi:** Data pengguna, respons login, dan enum Role (USER dan ADMIN).  
**Hewan dan Spesies:** Data hewan beserta stat, level, XP, mood, dan status tidur.  
**Item dan Inventory:** Data item, kategori (FOOD, TOY, HYGIENE, SPECIAL), dan isi inventory.  
**Aktivitas dan Reward:** Data jurnal aktivitas, reward, dan hasil klaim.

Nama field pada model mengikuti nama pada JSON backend agar pemetaan data tidak membingungkan.

### 8. Penyimpanan Token Terenkripsi
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat penyimpanan sesi login yang aman di perangkat.

Komponen yang dibuat meliputi:

**ManajerEnkripsi:** Mengenkripsi token dengan AES-GCM menggunakan kunci di Android Keystore.  
**PenyimpanToken:** Menyimpan access token, refresh token, peran, dan username di DataStore dalam bentuk terenkripsi.

Penyimpanan ini bertujuan agar token tidak tersimpan sebagai teks biasa dan seluruh data sesi dapat dihapus saat logout.

### 9. Retrofit, Interceptor, dan Authenticator
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat lapisan komunikasi antara aplikasi dan backend.

Komponen yang dibuat meliputi:

**ServiceApiAuth dan ServiceApiPocketPal:** Mendefinisikan endpoint REST yang digunakan aplikasi.  
**PenyisipToken:** Interceptor yang menambahkan header Authorization: Bearer pada setiap request.  
**PembaruToken:** Authenticator yang memanggil refresh token satu kali saat menerima respons 401, lalu mengulang request.  
**PemetaError:** Mengubah kode HTTP dan respons error menjadi pesan yang mudah dipahami pengguna.

Lapisan ini bertujuan menjaga sesi pengguna tetap aktif tanpa harus login ulang secara manual.

### 10. Manual Dependency Injection
**Tanggal:** 30 Desember 2026

Pada tahap ini disiapkan dependency injection manual mengikuti struktur contoh dari dosen.

Komponen yang dibuat meliputi:

**ContainerApp dan DefaultContainerApp:** Menyediakan Retrofit, penyimpanan, dan repository.  
**AplikasiPocketPal:** Class Application yang menyimpan container.  
**PenyediaViewModel:** Factory yang membuat seluruh ViewModel.

Hilt dan Room tidak digunakan sesuai ketentuan tugas.

### 11. Repository
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat repository sebagai perantara antara ViewModel dan API.

Repository yang dibuat meliputi:

**RepositoryAuth:** Register, login, logout, dan pengelolaan sesi.  
**RepositoryHewan:** Adopsi, daftar hewan, detail hewan, aktivitas, dan jurnal.  
**RepositoryInventori:** Toko, pembelian, inventory, reward, dan pengelolaan data oleh admin.

Repository bertujuan memisahkan logika pengambilan data dari tampilan.

### 12. ViewModel dan State UI
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat ViewModel dengan pola MVVM untuk mengelola data tiap layar.

Komponen yang dibuat meliputi:

**StatusUi:** Memodelkan state Loading, Success, Error, dan Empty.  
**SesiViewModel, AuthViewModel, DaftarHewanViewModel, AdopsiViewModel, DetailHewanViewModel:** Mengelola data dan aksi tiap layar menggunakan StateFlow.  
**ValidasiInput:** Aturan validasi form yang sama dengan aturan di backend.

ViewModel bertujuan menjaga state tetap aman saat layar berputar dan memisahkan logika dari tampilan.

### 13. Tema Antarmuka
**Tanggal:** 30 Desember 2026

Pada tahap ini dirancang tema visual bergaya Persona 4 tanpa memakai aset resmi.

Rancangan tema meliputi:

**Warna:** Kuning, hitam, dan putih dengan skema terang dan gelap.  
**Bentuk:** Komponen berbentuk jajargenjang miring dengan bayangan keras.  
**Komponen:** Tombol, pilihan, panel, chip, banner, kolom teks, dan bar stat yang digunakan ulang di seluruh layar.

Tema ini bertujuan memberi tampilan yang konsisten dan khas pada seluruh aplikasi.

### 14. Navigasi
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat navigasi aplikasi menggunakan Navigation Compose.

Konfigurasi navigasi meliputi:

**Graf AUTH:** Splash, onboarding, login, dan register.  
**Graf UTAMA:** Home, hewan, toko, inventori, reward, jurnal, laporan, profil, dan admin.  
**Bilah Bawah:** Menu tab yang berbeda untuk User dan Admin.  
**Sesi Berakhir:** Aplikasi otomatis kembali ke halaman login.

Pemisahan graf bertujuan agar pengguna yang belum login tidak dapat membuka layar yang terproteksi.

### 15. Halaman Autentikasi dan Onboarding
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat halaman Splash, Onboarding, Login, dan Register.

Fitur yang dibuat meliputi:

**Splash:** Memeriksa sesi dan menentukan tujuan awal aplikasi.  
**Onboarding:** Tiga halaman perkenalan yang hanya tampil pada pembukaan pertama, dengan flag di DataStore terpisah.  
**Login dan Register:** Validasi per kolom, indikator loading, dan logo aplikasi.  
**Auto-login:** Aplikasi langsung membuka Home bila refresh token masih tersimpan.

Halaman ini bertujuan memandu pengguna baru dan mempercepat akses bagi pengguna lama.

### 16. Fitur Hewan
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat halaman yang berkaitan dengan hewan peliharaan.

Halaman yang dibuat meliputi:

**Home:** Ringkasan akun dan hewan.  
**Daftar Hewan:** Pencarian dan kartu hewan.  
**Adopsi:** Memilih spesies, memberi nama, lalu mengadopsi hewan.  
**Detail Hewan:** Bar stat, XP, mood, serta aksi memberi makan, membersihkan, tidur, dan bermain.  
**Dialog Level Up:** Ditampilkan saat hewan naik level.

Fitur ini merupakan inti permainan PocketPal.

### 17. Toko, Inventori, Reward, Jurnal, Laporan, Profil, dan Admin
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat fitur pendukung permainan.

Fitur yang dibuat meliputi:

**Toko dan Inventori:** Pencarian, filter kategori, pembelian, dan membuang item.  
**Reward:** Progres syarat dan klaim satu kali per reward.  
**Jurnal:** Riwayat aktivitas, ubah catatan, dan hapus entri.  
**Laporan:** Ekspor jurnal ke berkas CSV.  
**Profil:** Ubah data, ganti password, logout, dan hapus akun.  
**Admin:** Pengelolaan spesies, item, reward, dan pengguna.

Fitur-fitur ini melengkapi kebutuhan CRUD dan pengelolaan data pada aplikasi.

### 18. Gambar Hewan Otomatis
**Tanggal:** 30 Desember 2026

Pada tahap ini hewan digambar langsung menggunakan Canvas Compose.

Fitur gambar hewan meliputi:

**Hewan Bawaan:** Kucing, anjing, kelinci, hamster, dan kuda memiliki bentuk khusus.  
**Spesies Baru:** Spesies buatan admin digambar otomatis berdasarkan namanya.  
**Ekspresi dan Animasi:** Ekspresi berubah sesuai mood dan status tidur, dengan animasi napas dan kedip.

Penggambaran lewat kode bertujuan agar spesies baru langsung memiliki tampilan tanpa berkas gambar.

### 19. Efek Suara
**Tanggal:** 30 Desember 2026

Pada tahap ini ditambahkan efek suara menggunakan SoundPool.

Konfigurasi efek suara meliputi:

**Pemutaran:** Suara diputar untuk klik, navigasi, dialog, jual beli, aktivitas, dan level up.  
**Pengaturan:** Pengguna dapat mematikan suara di halaman Profil dan pilihannya disimpan secara lokal.

Efek suara bertujuan memberi umpan balik interaktif kepada pengguna.

### 20. Ikon Aplikasi
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat ikon aplikasi berupa adaptive icon vektor.

Ikon yang dibuat meliputi:

**Latar dan Gambar Depan:** Latar kuning bergaris dan panel hitam dengan cakar kuning.  
**Varian Monochrome:** Versi satu warna untuk ikon bertema pada Android terbaru.

Ikon ini bertujuan memberi identitas visual yang sesuai dengan tema aplikasi.

### 21. Backend (Ringkas)
**Tanggal:** 30 Desember 2026

Pada tahap ini dibuat backend sebagai sumber data aplikasi menggunakan Node.js, Express, dan MySQL.

Fitur backend meliputi:

**Autentikasi:** JWT access token 15 menit dan refresh token 7 hari yang dirotasi.  
**Otorisasi:** Pembatasan akses berdasarkan peran USER dan ADMIN.  
**Endpoint:** Hewan, aktivitas, toko, inventory, reward, spesies, dan pengguna.  
**Data Awal:** 4 spesies, 12 item, dan 6 reward.

Backend bertujuan menyediakan REST API yang dipakai aplikasi Android.

### 22. Penyesuaian Aplikasi dengan Backend
**Tanggal:** 30 Desember 2026

Pada tahap ini aplikasi disesuaikan dengan backend yang sebenarnya.

Penyesuaian yang dilakukan meliputi:

**Pesan Error:** Memakai field message dari respons server.  
**Ganti Password:** Aplikasi melakukan logout karena semua sesi dicabut oleh server.  
**Akun Admin:** Tombol hapus akun disembunyikan untuk admin.  
**Koneksi Pengujian:** BASE_URL debug diarahkan ke 127.0.0.1 dengan adb reverse, dan network_security_config diperluas agar emulator dan ponsel fisik dapat terhubung.

Penyesuaian ini bertujuan agar aplikasi berjalan sesuai perilaku backend.
