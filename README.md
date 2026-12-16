# TEMUin Java

Implementasi ulang aplikasi TEMUin menggunakan Java Core, Java Swing, Maven, JDBC, dan PostgreSQL.

## Teknologi
- Java 24
- Java Swing
- Apache Maven 3.10.3
- PostgreSQL 18
- PostgreSQL JDBC Driver

## Modul

| Package | Tanggung jawab |
|---|---|
| `module.team` | Pembentukan dan Manajemen Tim |
| `module.recruitment` | Rekrutmen dan Lamaran Anggota |
| `module.supervision` | Pengajuan dan Persetujuan Dosen Pembimbing |
| `module.competition` | Publikasi dan Manajemen Informasi Lomba |

## Arsitektur

Setiap modul menggunakan pembagian:
- `model`: representasi objek dan data.
- `repository`: akses dan manipulasi database.
- `service`: business logic dan validasi.
- `ui`: tampilan dan interaksi pengguna.

Package `shared` digunakan untuk model dan kontrak yang benar-benar dipakai bersama.

## Aturan pengembangan

1. Kerjakan fitur di package modul masing-masing.
2. Jangan mengubah struktur database tanpa koordinasi.
3. Gunakan interface untuk kontrak antarkomponen jika diperlukan.
4. Pisahkan business logic dari UI dan database.
5. Gunakan constructor injection untuk dependency.
6. Jangan memasukkan password database atau konfigurasi lokal ke Git.
7. Jalankan `mvn clean compile` sebelum melakukan commit dan push.

## Menjalankan project

```bash
mvn clean compile
```

Jalankan `com.temuin.Main` dari VS Code.

## Database

Database menggunakan PostgreSQL. Setiap anggota perlu menyiapkan koneksi lokal sesuai konfigurasi yang telah disepakati kelompok.