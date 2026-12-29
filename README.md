## 1. Deskripsi Proyek
KoperasiKu adalah aplikasi manajemen simpan pinjam koperasi berskala kecil berbasis arsitektur **MVVM** menggunakan **Jetpack Compose (Material 3)**, **Navigation Compose**, **Retrofit + OkHttp (JWT Access & Refresh Token)**, **DataStore**, serta penyimpanan berkas lokal (foto bukti dan ekspor CSV). Backend dibangun menggunakan **Node.js + Express** dengan basis data **MySQL 8.x** (`InnoDB`, `utf8mb4`, zona waktu `Asia/Jakarta`).

Repositori proyek:
* **Mobile:** `0196_KoperasiKu`
* **API:** `0196_API_KoperasiKu`

---

## 2. Tabel Status Fitur
Perbarui kolom status hanya bila fitur benar-benar sudah dijalankan dan diuji.

| Kode | Fitur | Kebutuhan SRS | Status | Keterangan |
| :--- | :--- | :--- | :---: | :--- |
| F-01 | Autentikasi dan Otorisasi | AUTH-01 s.d. AUTH-09 | Selesai | Register, login, JWT + refresh rotation, logout, RBAC UI dan API |
| F-02 | Manajemen Anggota | MBR-01 s.d. MBR-07 | Selesai | CRUDS, nomor `KP-0001`, unik email/NIK, aktivasi, blokir hapus bertransaksi |
| F-03 | Manajemen Jenis Simpanan | JNS-01 s.d. JNS-06 | Selesai | CRUDS, aturan penarikan dan status aktif/nonaktif |
| F-04 | Manajemen Simpanan | SMP-01 s.d. SMP-08 | Selesai | Setor/tarik, saldo otomatis, kompresi bukti <= 2 MB, akses per role |
| F-05 | Manajemen Pinjaman | PNJ-01 s.d. PNJ-12 | Selesai | Plafon, tenor 1-36 bulan, bunga flat dan jadwal atomik, status `lunas` otomatis |
| F-06 | Manajemen Angsuran | ANG-01 s.d. ANG-08 | Selesai | Jadwal otomatis, bukti <= 2 MB, verifikasi, tunai, hapus pembayaran salah |
| F-07 | Dashboard dan Laporan | LAP-01 s.d. LAP-05 | Selesai | Dashboard Pengurus dan Anggota, ekspor CSV ke `Documents/KoperasiKu`, kelola berkas |
| F-08 | Profil Pengguna | PRF-01 s.d. PRF-03 | Selesai | Lihat/ubah profil, ganti kata sandi dan cabut token |

---

## 3. Cara Menjalankan
1. Jalankan MySQL 8.x dan import skema serta data awal Pengurus.
2. Pada repositori `0196_API_KoperasiKu`: salin `.env.example` menjadi `.env`, isi kredensial DB dan JWT secret, lalu jalankan `npm install` dan `npm run dev` (atau `npm start`).
3. Pada repositori `0196_KoperasiKu`: sesuaikan `API_BASE_URL` di `app/build.gradle.kts`, lakukan *sync* Gradle, lalu jalankan di perangkat Android (API 26+). Pilihan alamat:
   * Emulator: `http://10.0.2.2:3000/api/`
   * HP fisik di jaringan yang sama: `http://IP-LAPTOP:3000/api/`
   * HP fisik lewat kabel USB dengan alamat `127.0.0.1`: jalankan `adb reverse tcp:3000 tcp:3000`.

---

## 4. Progress Mingguan (Weekly Progress)
Linimasa berikut dibuat dari riwayat git commit (total 64 commit pada repositori ini). Tanggal adalah tanggal commit sebenarnya.
Pesan commit memakai format `(Nama Fitur)add file content ...` untuk berkas baru dan `(Nama Fitur)update file content ...` untuk berkas yang diperbarui.

### 📅 Minggu 1 (7 Desember 2026 - 13 Desember 2026)

* **Inisialisasi & Setup Proyek** (`4c6de03`, `3e0b2fc`): Initial commit dan penyusunan struktur proyek Android (Jetpack Compose) serta konfigurasi dasar Gradle.
  * *Tanggal commit:* 7 Desember 2026

### 📅 Minggu 2 (14 Desember 2026 - 20 Desember 2026)

* **Pengajuan & Validasi Plafon Pinjaman** (`d4d4838`, `d2eb28e`, `1a4b849`, `487e230`): Pengajuan pinjaman oleh Anggota aktif dengan tenor 1-36 bulan, validasi plafon maksimal (3x total saldo simpanan), maksimal 1 pinjaman berstatus diajukan atau disetujui per anggota, nomor pinjaman otomatis PJ-YYYYMM-NNNN, serta ubah/batalkan pengajuan yang masih diajukan.
  * *Berkas baru:* `PinjamanModels.kt`, `FinanceCalculator.kt`, `AjukanPinjamanScreen.kt`, `PinjamanViewModel.kt`; *Tanggal commit:* 20 Desember 2026
* **Persetujuan Atomik, Bunga Flat & Penolakan** (`06a1dfc`, `4e3692c`, `b689cc5`, `a22635c`): Penetapan bunga flat (% per bulan) oleh Pengurus, perhitungan angsuran pokok, bunga, dan cicilan per bulan dengan pembulatan selisih pada angsuran terakhir, jadwal angsuran dibuat dalam satu transaksi basis data atomik, penolakan dengan catatan wajib, pelunasan otomatis, dan pembatasan hapus pada pinjaman ditolak atau diajukan.
  * *Berkas baru:* `PinjamanListScreen.kt`, `PinjamanDetailScreen.kt`, `ProsesPinjamanScreen.kt`, `KoperasiRepository.kt`; *Tanggal commit:* 20 Desember 2026

### 📅 Minggu 3 (21 Desember 2026 - 27 Desember 2026)

* **Manajemen Angsuran & Verifikasi Pembayaran** (`295b631`, `92a6f37`, `5dc6af6`, `339d3af`): Daftar dan detail jadwal angsuran beserta status (belum_bayar, menunggu_verifikasi, lunas), penanda terlambat, penyimpanan foto bukti ke berkas lokal, pratinjau lokal, lalu unggah ke server (JPG/PNG, maksimal 2 MB).
  * *Berkas baru:* `AngsuranModels.kt`, `ProofFileManager.kt`, `BayarAngsuranScreen.kt`, `AngsuranViewModel.kt`; *Tanggal commit:* 24 Desember 2026 s.d. 25 Desember 2026
* **Verifikasi Bukti, Pembayaran Tunai & Hapus Pembayaran Salah** (`a7b674f`, `1e553be`, `fa271a1`): Alur verifikasi Pengurus (terima menjadi lunas dengan catatan tanggal bayar dan pemverifikasi, tolak dengan catatan wajib), pencatatan pembayaran tunai, serta penghapusan catatan pembayaran yang salah.
  * *Berkas baru:* `VerifikasiAngsuranScreen.kt`; *Berkas diperbarui:* `PinjamanDetailScreen.kt`, `AngsuranViewModel.kt`; *Tanggal commit:* 25 Desember 2026 s.d. 26 Desember 2026
* **Dashboard Berbasis Role** (`28652a8`, `184ff56`, `84a64b2`, `6e91300`): Ringkasan Pengurus (anggota aktif, total saldo simpanan, pinjaman berjalan, angsuran menunggu verifikasi dan terlambat) serta ringkasan Anggota (total saldo, pinjaman aktif beserta sisa tagihan, angsuran berikutnya).
  * *Berkas baru:* `DashboardLaporanModels.kt`, `PengurusDashboardScreen.kt`, `AnggotaDashboardScreen.kt`, `DashboardViewModel.kt`; *Tanggal commit:* 26 Desember 2026
* **Ekspor CSV & Kelola Berkas Tersimpan** (`bb20bc9`, `1f73c28`, `b246820`, `eb0aad3`): Pengambilan data laporan simpanan dan pinjaman sesuai role dan periode, penyusunan berkas CSV ke folder Documents/KoperasiKu, serta layar Berkas Tersimpan untuk membaca, membagikan, dan menghapus berkas.
  * *Berkas baru:* `ReportFileManager.kt`, `LaporanScreen.kt`, `BerkasTersimpanScreen.kt`, `LaporanViewModel.kt`; *Tanggal commit:* 26 Desember 2026
* **Lapisan Jaringan & Token** (`9b8e5e7`, `73e6095`, `85e59e9`, `f5537e0`, `c8247c6`): Model respons API, layanan Retrofit, interceptor Authorization Bearer, TokenAuthenticator untuk refresh token otomatis, dan penyimpanan token di DataStore.
  * *Berkas baru:* `ApiResponse.kt`, `KoperasiApiService.kt`, `AuthInterceptor.kt`, `TokenAuthenticator.kt`, `TokenDataStore.kt`; *Tanggal commit:* 27 Desember 2026
* **Autentikasi & Otorisasi** (`89cf4b6`, `686f1a3`, `50d85b2`, `edca656`, `d7fa699`): Layar splash, login, registrasi, dan ViewModel autentikasi dengan sesi tersimpan serta arahan beranda sesuai role.
  * *Berkas baru:* `AuthModels.kt`, `AuthViewModels.kt`, `SplashScreen.kt`, `RegisterScreen.kt`, `LoginScreen.kt`; *Tanggal commit:* 27 Desember 2026
* **Komponen Umum & Validasi** (`6910c80`, `3667611`, `0065efa`): Komponen UI yang dapat dipakai ulang (CommonComponents, DatePickerField) dan validator input formulir.
  * *Berkas baru:* `CommonComponents.kt`, `DatePickerField.kt`, `InputValidators.kt`; *Tanggal commit:* 27 Desember 2026
* **Navigasi & Role-Based UI** (`29874bc`, `3526f44`, `f571cfc`, `7f8abf7`): Rute aplikasi, NavGraph Navigation Compose, MainActivity, dan menu yang berbeda untuk Pengurus dan Anggota.
  * *Berkas baru:* `AppRoute.kt`, `KoperasiNavGraph.kt`, `LainnyaPengurusScreen.kt`, `MainActivity.kt`; *Tanggal commit:* 27 Desember 2026
* **Manajemen Anggota** (`cb46d33`, `d01adf6`, `6b56262`, `4ef859f`, `a5c4e13`): CRUDS anggota: daftar dengan pencarian, formulir tambah dan ubah, detail, aktivasi atau ubah status akun, dan aturan hapus.
  * *Berkas baru:* `AnggotaModels.kt`, `AnggotaViewModel.kt`, `AnggotaListScreen.kt`, `AnggotaFormScreen.kt`, `AnggotaDetailScreen.kt`; *Tanggal commit:* 27 Desember 2026

### 📅 Minggu 4 (28 Desember 2026 - 3 Januari 2027)

* **Manajemen Jenis Simpanan** (`f490e15`, `851bcad`, `f1f94a8`, `8861b20`): CRUDS jenis simpanan dengan aturan dapat ditarik dan status aktif atau nonaktif.
  * *Berkas baru:* `JenisSimpananModels.kt`, `JenisSimpananViewModel.kt`, `JenisSimpananListScreen.kt`, `JenisSimpananFormScreen.kt`; *Tanggal commit:* 28 Desember 2026
* **Manajemen Simpanan** (`d63cca4`, `07865bc`, `3a0eb26`, `4919354`): Transaksi setor dan tarik dengan saldo otomatis, foto bukti lokal terkompresi (maksimal 2 MB), serta riwayat sesuai role.
  * *Berkas baru:* `SimpananModels.kt`, `SimpananViewModel.kt`, `AnggotaSimpananScreen.kt`, `PengurusSimpananScreen.kt`; *Tanggal commit:* 28 Desember 2026
* **Profil Pengguna** (`cbd56ed`, `8f60557`, `7e67d7d`): Lihat dan ubah profil serta ganti kata sandi.
  * *Berkas baru:* `ProfilModels.kt`, `ProfilViewModel.kt`, `ProfilScreen.kt`; *Tanggal commit:* 28 Desember 2026
* **Penyempurnaan Pinjaman & Angsuran** (`27bac05`, `a6dfc0d`, `84339ca`, `66cfc1d`, `c11827e`, `ed7ba5d`): Penyempurnaan layar dan ViewModel pinjaman serta angsuran (pengajuan, daftar, proses persetujuan, pembayaran, verifikasi) setelah pengujian alur.
  * *Berkas diperbarui:* `AjukanPinjamanScreen.kt`, `PinjamanViewModel.kt`, `PinjamanListScreen.kt`, `ProsesPinjamanScreen.kt`, `VerifikasiAngsuranScreen.kt`, `BayarAngsuranScreen.kt`; *Tanggal commit:* 28 Desember 2026
* **Setup Proyek, Jaringan & Finalisasi** (`bb3334c`, `69e20ba`, `7188fff`, `d5510a8`, `437fa6a`, `18338da`): Konfigurasi dependensi dan API_BASE_URL, keamanan jaringan lokal, akses berkas FileProvider untuk bukti simpanan, modul jaringan/token, serta pengujian akhir untuk menopang modul simpanan, pinjaman/angsuran, dan profil.
  * *Berkas baru:* `libs.versions.toml`, `build.gradle.kts`, `network_security_config.xml`, `file_paths.xml`, `AndroidManifest.xml`, `NetworkModule.kt`, `ExampleUnitTest.kt`; *Tanggal commit:* 29 Desember 2026
