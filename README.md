# Trailend — Sistem Manajemen Peminjaman Barang Outdoor

Aplikasi desktop berbasis **Java Swing**, **JDBC**, dan **MySQL** untuk mengelola inventaris perlengkapan outdoor, data peminjam, transaksi peminjaman multi-item, pengembalian beserta kondisi barang & denda keterlambatan, serta laporan operasional.

## Struktur Package

- `trailend`: Entry point (`trailend.java`), frame utama, panel UI, dan utilitas tema.
- `trailend.Entity`: Model data / JavaBean (`Admin`, `Kategori`, `Barang`, `Peminjam`, `Peminjaman`, `DetailPeminjaman`, `Pengembalian`).
- `trailend.Interface`: Kontrak operasi DAO/service.
- `trailend.Imple`: Implementasi JDBC dengan `PreparedStatement` dan transaksi database.
- `trailend.Koneksi`: Utilitas koneksi MySQL (`DatabaseConnection`).

## Persiapan & Menjalankan

1. Jalankan MySQL Server dan impor skema database dari `database/trailend_db.sql`.
2. Salin `config/db.properties.example` menjadi `config/db.properties` dan sesuaikan kredensial MySQL lokal Anda.
3. Buka project di **Apache NetBeans** atau build menggunakan Apache Ant:
   ```bash
   ant compile
   ant run
   ```
