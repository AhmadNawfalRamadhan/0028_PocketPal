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

## 4. Progress Selanjutnya

Tahapan pengembangan berikutnya:

- [ ] Membuat konfigurasi Retrofit dan OkHttp Client.
- [ ] Membuat API Service untuk menghubungkan aplikasi dengan backend.
- [ ] Mengimplementasikan DataStore Preferences.
- [ ] Mengintegrasikan data API dengan ViewModel.
- [ ] Mengimplementasikan navigasi dan antarmuka aplikasi.
