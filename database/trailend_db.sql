-- Trailend — Sistem Manajemen Peminjaman Barang Outdoor
-- Skema Database MySQL 8.x

CREATE DATABASE IF NOT EXISTS trailend_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE trailend_db;

CREATE TABLE IF NOT EXISTS admin (
    id_admin INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    status ENUM('AKTIF', 'NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kategori (
    id_kategori INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(80) NOT NULL UNIQUE,
    deskripsi VARCHAR(255) NULL,
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS barang (
    id_barang INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    kode_barang VARCHAR(30) NOT NULL UNIQUE,
    id_kategori INT UNSIGNED NOT NULL,
    nama_barang VARCHAR(120) NOT NULL,
    deskripsi TEXT NULL,
    satuan VARCHAR(20) NOT NULL DEFAULT 'unit',
    stok_total INT UNSIGNED NOT NULL DEFAULT 0,
    stok_tersedia INT UNSIGNED NOT NULL DEFAULT 0,
    stok_perbaikan INT UNSIGNED NOT NULL DEFAULT 0,
    status ENUM('AKTIF', 'NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_barang_kategori
        FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_barang_nama (nama_barang),
    INDEX idx_barang_kategori (id_kategori)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjam (
    id_peminjam INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    kode_peminjam VARCHAR(30) NULL UNIQUE,
    nama_lengkap VARCHAR(120) NOT NULL,
    nik VARCHAR(25) NULL UNIQUE,
    no_telepon VARCHAR(25) NOT NULL,
    alamat TEXT NULL,
    status ENUM('AKTIF', 'NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_peminjam_nama (nama_lengkap)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjaman (
    id_peminjaman BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    kode_peminjaman VARCHAR(40) NOT NULL UNIQUE,
    id_peminjam INT UNSIGNED NOT NULL,
    id_admin INT UNSIGNED NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    status ENUM('DIPINJAM', 'SELESAI', 'DIBATALKAN') NOT NULL DEFAULT 'DIPINJAM',
    catatan VARCHAR(500) NULL,
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_peminjaman_peminjam
        FOREIGN KEY (id_peminjam) REFERENCES peminjam(id_peminjam)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_peminjaman_admin
        FOREIGN KEY (id_admin) REFERENCES admin(id_admin)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_peminjaman_tanggal (tanggal_pinjam),
    INDEX idx_peminjaman_tempo_status (tanggal_jatuh_tempo, status),
    INDEX idx_peminjaman_peminjam (id_peminjam)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detail_peminjaman (
    id_detail BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman BIGINT UNSIGNED NOT NULL,
    id_barang INT UNSIGNED NOT NULL,
    jumlah_pinjam INT UNSIGNED NOT NULL,
    jumlah_baik INT UNSIGNED NOT NULL DEFAULT 0,
    jumlah_rusak INT UNSIGNED NOT NULL DEFAULT 0,
    jumlah_hilang INT UNSIGNED NOT NULL DEFAULT 0,
    CONSTRAINT fk_detail_peminjaman
        FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_detail_barang
        FOREIGN KEY (id_barang) REFERENCES barang(id_barang)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT uq_detail_barang_per_transaksi UNIQUE (id_peminjaman, id_barang),
    INDEX idx_detail_barang (id_barang)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pengembalian (
    id_pengembalian BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman BIGINT UNSIGNED NOT NULL UNIQUE,
    id_admin INT UNSIGNED NOT NULL,
    tanggal_kembali DATE NOT NULL,
    hari_terlambat INT UNSIGNED NOT NULL DEFAULT 0,
    denda_per_hari DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_denda DECIMAL(12,2) NOT NULL DEFAULT 0,
    catatan VARCHAR(500) NULL,
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pengembalian_peminjaman
        FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_pengembalian_admin
        FOREIGN KEY (id_admin) REFERENCES admin(id_admin)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Data kategori awal
INSERT IGNORE INTO kategori (nama_kategori, deskripsi) VALUES
('Tenda dan Shelter', 'Tenda, flysheet, dan perlengkapan shelter'),
('Tas dan Carrier', 'Carrier dan daypack'),
('Perlengkapan Tidur', 'Sleeping bag dan matras'),
('Peralatan Memasak', 'Kompor, nesting, dan perlengkapan memasak'),
('Penerangan', 'Headlamp dan lampu tenda'),
('Aksesori Pendakian', 'Trekking pole dan aksesori lainnya');
