# TernakKU — Aplikasi Mobile Manajemen Peternakan 🐄

Aplikasi Android (Kotlin + Jetpack Compose) untuk mengelola katalog hewan ternak. Aplikasi terhubung ke RESTful API Node.js/Express dan seluruh operasi data dilindungi oleh JSON Web Token (JWT). Setiap pengguna memiliki data hewan yang terisolasi dan aman.

- **Repositori**: [https://github.com/05derek/UCP2PAM_0018.git](https://github.com/05derek/UCP2PAM_0018.git)
- **Branch `main`**: Source code Android (Frontend)
- **Branch `backend`**: Source code REST API (Backend)

---

## 1. Fitur Utama
| No | Fitur | Keterangan |
|---|---|---|
| 1 | **Autentikasi (Login & Register)** | Validasi form lokal dan terintegrasi dengan API. Menyimpan JWT Token di `SharedPreferences`. |
| 2 | **Isolasi Data (Data Isolation)** | Setiap user hanya dapat melihat, menambah, mengedit, dan menghapus data hewan miliknya sendiri (berdasarkan `AccountId`). |
| 3 | **Daftar Hewan** | Menampilkan list hewan milik user yang sedang login. |
| 4 | **Tambah & Edit Hewan** | Form untuk menambahkan atau mengubah data ternak (nama, jenis, tanggal lahir, harga, status). |
| 5 | **Hapus Hewan** | Menghapus data ternak dengan konfirmasi. |
| 6 | **Error Handling (Clean Code)** | Menampilkan pesan error asli dari backend (misal: validasi password) menggunakan `ErrorParser`. |
| 7 | **Session Expired Handling** | Jika token kedaluwarsa (401/403), aplikasi otomatis mengarahkan pengguna kembali ke halaman Login. |

---

## 2. Arsitektur
Aplikasi ini menggunakan pola **MVVM (Model-View-ViewModel)** dengan **Jetpack Compose**.

```text
com.example.ternakku
├── MainActivity.kt                 # Entry point (Tema + NavHost)
├── data
│   ├── api                         # ApiService, RetrofitClient (Interceptor JWT)
│   └── model                       # DTO Request/Response API
├── utils
│   ├── ErrorParser.kt              # Ekstraksi pesan error dari backend
│   ├── TokenManager.kt             # Manajemen JWT di SharedPreferences
│   └── Validator.kt                # Validasi form lokal
├── viewmodel
│   ├── AuthViewModel.kt            # Logika Login & Register (StateFlow)
│   └── HewanViewModel.kt           # Logika CRUD Hewan (StateFlow)
├── navigation
│   └── AppNavGraph.kt              # Routing antar layar Compose
└── screens
    ├── LoginScreen.kt
    ├── RegisterScreen.kt
    ├── HomeScreen.kt               # List Hewan
    └── HewanFormScreen.kt          # Form Tambah/Edit

```

## 3. Cara Menjalankan Proyek
### 3.1 Menjalankan Backend (Node.js)

1. Buka terminal, pastikan berada di folder backend.
2. Install dependencies: npm install
3. Buat file .env dan sesuaikan konfigurasi database:

PORT=3000
DB_NAME=nama_database_anda
DB_USER=root
DB_PASS=password_database
JWT_SECRET=rahasia_super_aman

4. Jalankan server: npm start
5. Server akan berjalan di http://localhost:3000 (Cek /health untuk memastikan database terhubung).

### 3.2 Menjalankan Android App
1. Buka folder TernakKU ini di Android Studio.
2. Pastikan emulator sudah menyala.
3. PENTING (Koneksi 127.0.0.1): Karena aplikasi menggunakan BASE_URL = "http://127.0.0.1:3000/", buka terminal di Android Studio dan jalankan perintah port-forwarding agar emulator bisa terhubung ke server lokal:

```bash
adb reverse tcp:3000 tcp:3000

```
4. Klik Run (Play Hijau) di Android Studio untuk menginstal aplikasi.

---


## 4. Endpoint API yang Digunakan
| Method | Endpoint | Auth | Fungsi |
|---|---|---|---|
| POST | `/api/v1/auth/register` | – | Membuat akun baru |
| POST | `/api/v1/auth/login` | – | Login, mengembalikan JWT token |
| GET | `/api/v1/hewan` | Bearer | Mendapatkan daftar ternak milik user |
| POST | `/api/v1/hewan` | Bearer | Menambah data ternak baru |
| PUT | `/api/v1/hewan/{id}` | Bearer | Mengubah data ternak |
| DELETE | `/api/v1/hewan/{id}` | Bearer | Menghapus data ternak |

---

## 5. Batasan yang Diketahui
1. BASE_URL masih menggunakan 127.0.0.1 untuk keperluan development di emulator (memerlukan adb reverse). Untuk deploy ke HP fisik, ganti IP ke IP WiFi komputer.
2. Belum ada fitur refresh token (token JWT berlaku selama batas waktu yang ditentukan backend).
3. Belum ada fitur upload foto hewan karena skema di backend belum menyediakannya.
