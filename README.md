# TernakKU — UCP 2 PAM 2026

TernakKU merupakan aplikasi manajemen katalog hewan ternak berbasis Android yang terintegrasi dengan RESTful API. Aplikasi ini dikembangkan untuk memenuhi penugasan UCP 2 mata kuliah Pengembangan Aplikasi Mobile.

## Identitas Mahasiswa

| Keterangan | Informasi |
|---|---|
| Nama | Sukma Hawa Iza Ghazali |
| NIM | 20240140148 |
| Kelas | E |
| Mata Kuliah | Pengembangan Aplikasi Mobile |
| Penugasan | UCP 2 |

## Fitur Aplikasi

- **Authentication:** Login menggunakan email dan password.
- **Authorization:** Pengamanan akses API menggunakan JWT Bearer Token.
- **Create:** Menambahkan data hewan ternak.
- **Read:** Menampilkan daftar dan detail hewan ternak.
- **Update:** Mengubah informasi hewan ternak.
- **Delete:** Menghapus data hewan dengan dialog konfirmasi.
- **Search:** Mencari data hewan melalui RESTful API.
- **Logout:** Mengakhiri sesi pengguna.
- **Error Handling:** Menampilkan kondisi loading, error, dan empty state.

## Teknologi yang Digunakan

### Mobile Application

- Kotlin
- Jetpack Compose
- Material Design 3
- MVVM Architecture
- Navigation Compose
- Retrofit
- OkHttp
- Kotlin Serialization
- Kotlin Coroutines

### Backend

- Node.js
- Express.js
- MySQL
- Sequelize ORM
- JSON Web Token (JWT)
- Bcrypt

## Arsitektur Aplikasi

Aplikasi menggunakan arsitektur Model-View-ViewModel (MVVM) untuk memisahkan antarmuka pengguna, pengelolaan state, logika aplikasi, dan akses data.

```
View (Jetpack Compose)
          ↓
      ViewModel
          ↓
      Repository
          ↓
  Retrofit API Service
          ↓
    RESTful Backend
          ↓
     MySQL Database
```

## Struktur Package

```
com.example.ternakku/
├── apiservice/
├── modeldata/
├── repositori/
├── uicontroller/
│   ├── route/
│   ├── view/
│   └── viewmodel/
├── ui/
│   └── theme/
├── AplikasiTernak.kt
└── MainActivity.kt
```

## Struktur Branch

| Branch | Keterangan |
|---|---|
| [main](https://github.com/iizaghz/UCP2PAM_0148/tree/main) | Source code aplikasi Android menggunakan Kotlin |
| [backend](https://github.com/iizaghz/UCP2PAM_0148/tree/backend) | Source code RESTful API menggunakan Node.js dan Express |

## Cara Menjalankan Aplikasi

1. Jalankan database MySQL.
2. Jalankan RESTful API yang tersedia pada branch `backend`.
3. Buka project menggunakan Android Studio.
4. Lakukan Gradle Sync.
5. Sesuaikan Base URL pada `ContainerApp.kt`.
6. Jalankan aplikasi menggunakan Android Emulator atau perangkat Android.
7. Login menggunakan akun yang terdaftar pada database.

### Base URL Android Emulator

```
http://10.0.2.2:3000/api/v1/
```

## Akun Demonstrasi Lokal

| Keterangan | Nilai |
|---|---|
| Email | admin@ternakku.com |
| Password | Admin123 |

## Referensi

- Materi Praktikum PAM Pertemuan 11.
- Ketentuan UCP 2 PAM 2026.
- Backend awal: https://github.com/PascalPPshaa/ternak-be

---
