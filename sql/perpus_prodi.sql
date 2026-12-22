-- Sistem Informasi Perpustakaan Prodi (UAS PBO) - MySQL 8, InnoDB
DROP DATABASE IF EXISTS perpus_prodi;
CREATE DATABASE perpus_prodi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE perpus_prodi;

CREATE TABLE petugas (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30)  NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,           -- SHA2-256
    nama     VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE anggota (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    jenis  ENUM('MAHASISWA','DOSEN') NOT NULL,
    nama   VARCHAR(100) NOT NULL,
    no_hp  VARCHAR(15),
    nim    VARCHAR(20) UNIQUE,                -- khusus mahasiswa
    prodi  VARCHAR(50),
    nidn   VARCHAR(20) UNIQUE,                -- khusus dosen
    unit   VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE koleksi (
    kode       VARCHAR(15) PRIMARY KEY,
    jenis      ENUM('BUKU','SKRIPSI') NOT NULL,
    judul      VARCHAR(200) NOT NULL,
    stok       INT NOT NULL DEFAULT 0,
    penerbit   VARCHAR(100),                  -- khusus buku
    pembimbing VARCHAR(100),                  -- khusus skripsi
    CONSTRAINT chk_stok CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
    no         VARCHAR(20) PRIMARY KEY,
    tanggal    DATE NOT NULL,
    id_anggota INT NOT NULL,
    id_petugas INT NOT NULL,
    status     ENUM('DIPINJAM','SELESAI') NOT NULL DEFAULT 'DIPINJAM',
    CONSTRAINT fk_pjm_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id),
    CONSTRAINT fk_pjm_petugas FOREIGN KEY (id_petugas) REFERENCES petugas(id)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    no_peminjaman VARCHAR(20) NOT NULL,
    kode_koleksi  VARCHAR(15) NOT NULL,
    jumlah        INT NOT NULL,
    tgl_kembali   DATE NULL,
    denda         INT NOT NULL DEFAULT 0,
    CONSTRAINT chk_jumlah CHECK (jumlah > 0),
    CONSTRAINT fk_det_pjm FOREIGN KEY (no_peminjaman) REFERENCES peminjaman(no) ON DELETE CASCADE,
    CONSTRAINT fk_det_kol FOREIGN KEY (kode_koleksi) REFERENCES koleksi(kode)
) ENGINE=InnoDB;

-- ===== Data contoh =====
INSERT INTO petugas (username, password, nama) VALUES
('admin',  SHA2('admin123', 256),  'Petugas Perpustakaan'),
('petugas2', SHA2('petugas123', 256), 'Petugas Dua');

INSERT INTO anggota (jenis, nama, no_hp, nim, prodi, nidn, unit) VALUES
('MAHASISWA','Muhammad Fathurrahman Husniyya','081234567890','202553093','Sistem Informasi',NULL,NULL),
('MAHASISWA','Siti Aisyah','081311112222','202553010','Sistem Informasi',NULL,NULL),
('MAHASISWA','Budi Santoso','081322223333','202553045','Sistem Informasi',NULL,NULL),
('DOSEN','Diana Laily Fitri, M.Kom','081298765432',NULL,NULL,'0612058801','Fakultas Teknik'),
('DOSEN','Dr. Eko Darmanto, S.Kom., M.Cs','081277778888',NULL,NULL,'0605067501','Fakultas Teknik');

INSERT INTO koleksi (kode, jenis, judul, stok, penerbit, pembimbing) VALUES
('BK-001','BUKU','Pemrograman Java',4,'Informatika',NULL),
('BK-002','BUKU','Basis Data MySQL',5,'Andi',NULL),
('BK-003','BUKU','Rekayasa Perangkat Lunak',3,'Erlangga',NULL),
('SK-001','SKRIPSI','Sistem Informasi Permintaan ATK',1,NULL,'Dr. Contoh'),
('SK-002','SKRIPSI','Aplikasi Penjualan Berbasis Web',2,NULL,'Dr. Contoh Dua');

INSERT INTO peminjaman (no, tanggal, id_anggota, id_petugas, status) VALUES
('PJM-20261201-001','2026-12-01',1,1,'SELESAI'),
('PJM-20261205-002','2026-12-05',4,1,'DIPINJAM'),
('PJM-20261210-003','2026-12-10',2,2,'DIPINJAM');

INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah, tgl_kembali, denda) VALUES
('PJM-20261201-001','BK-001',1,'2026-12-11',3000),   -- telat 3 hari x Rp1.000
('PJM-20261201-001','SK-001',1,'2026-12-08',0),
('PJM-20261205-002','BK-002',2,NULL,0),
('PJM-20261205-002','BK-003',1,NULL,0),
('PJM-20261210-003','BK-001',1,NULL,0);
