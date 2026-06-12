-- =====================================================================
-- SmartWaste — MySQL schema
-- Engine: InnoDB (required for foreign keys + transactions)
-- Charset: utf8mb4
--
-- Usage:
--   mysql -u root -p < db/smartwaste_schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS smartwaste
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smartwaste;

-- Drop in dependency order (children first) for clean re-creation.
DROP TABLE IF EXISTS organik;
DROP TABLE IF EXISTS anorganik;
DROP TABLE IF EXISTS sampah;
DROP TABLE IF EXISTS truk_sampah;
DROP TABLE IF EXISTS tpsu;
DROP TABLE IF EXISTS admin;
DROP TABLE IF EXISTS petugas;
DROP TABLE IF EXISTS pengguna;

-- ---------------------------------------------------------------------
-- Pengguna (base user) — joined-table inheritance with admin / petugas
-- ---------------------------------------------------------------------
CREATE TABLE pengguna (
    id_user    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL,
    password   VARCHAR(255) NOT NULL,          -- stored as salt:hash, never plain text
    nama       VARCHAR(100) NOT NULL,
    role       VARCHAR(20)  NOT NULL,          -- 'ADMIN' or 'PETUGAS'
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_pengguna_username UNIQUE (username)
) ENGINE=InnoDB;

CREATE TABLE admin (
    id_user        INT PRIMARY KEY,
    level_akses    VARCHAR(30) NOT NULL DEFAULT 'FULL',
    CONSTRAINT fk_admin_pengguna FOREIGN KEY (id_user)
        REFERENCES pengguna (id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE petugas (
    id_user   INT PRIMARY KEY,
    lokasi    VARCHAR(100) NOT NULL,           -- assigned working area
    CONSTRAINT fk_petugas_pengguna FOREIGN KEY (id_user)
        REFERENCES pengguna (id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- TPSU — temporary disposal site (receives waste, monitors capacity)
-- ---------------------------------------------------------------------
CREATE TABLE tpsu (
    id_tpsu          INT AUTO_INCREMENT PRIMARY KEY,
    nama             VARCHAR(100)   NOT NULL,
    lokasi           VARCHAR(150)   NOT NULL,
    kapasitas_maks   DECIMAL(12,2)  NOT NULL,   -- in kg; must be > 0
    volume_sekarang  DECIMAL(12,2)  NOT NULL DEFAULT 0,
    CONSTRAINT chk_tpsu_kapasitas CHECK (kapasitas_maks > 0),
    CONSTRAINT chk_tpsu_volume    CHECK (volume_sekarang >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- TrukSampah — waste truck (carries waste to a TPSU)
-- ---------------------------------------------------------------------
CREATE TABLE truk_sampah (
    id_truk          INT AUTO_INCREMENT PRIMARY KEY,
    plat_nomor       VARCHAR(20)   NOT NULL,
    beban_maks       DECIMAL(12,2) NOT NULL,    -- in kg; must be > 0
    muatan_sekarang  DECIMAL(12,2) NOT NULL DEFAULT 0,
    id_tpsu          INT NULL,                  -- destination TPSU (optional)
    CONSTRAINT uq_truk_plat UNIQUE (plat_nomor),
    CONSTRAINT chk_truk_beban   CHECK (beban_maks > 0),
    CONSTRAINT chk_truk_muatan  CHECK (muatan_sekarang >= 0),
    CONSTRAINT fk_truk_tpsu FOREIGN KEY (id_tpsu)
        REFERENCES tpsu (id_tpsu) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Sampah (base waste) — joined-table inheritance with organik / anorganik
-- ---------------------------------------------------------------------
CREATE TABLE sampah (
    id_sampah   INT AUTO_INCREMENT PRIMARY KEY,
    kategori    VARCHAR(20)   NOT NULL,         -- 'ORGANIK' or 'ANORGANIK'
    berat       DECIMAL(12,2) NOT NULL,         -- in kg; must be > 0
    asal        VARCHAR(150)  NOT NULL,
    tanggal     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_truk     INT NULL,
    id_tpsu     INT NULL,
    CONSTRAINT chk_sampah_berat CHECK (berat > 0),
    CONSTRAINT fk_sampah_truk FOREIGN KEY (id_truk)
        REFERENCES truk_sampah (id_truk) ON DELETE SET NULL,
    CONSTRAINT fk_sampah_tpsu FOREIGN KEY (id_tpsu)
        REFERENCES tpsu (id_tpsu) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE organik (
    id_sampah  INT PRIMARY KEY,
    kadar_air  DECIMAL(6,2) NOT NULL DEFAULT 0,  -- percentage; must be >= 0
    CONSTRAINT chk_organik_kadar_air CHECK (kadar_air >= 0),
    CONSTRAINT fk_organik_sampah FOREIGN KEY (id_sampah)
        REFERENCES sampah (id_sampah) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE anorganik (
    id_sampah  INT PRIMARY KEY,
    jenis      VARCHAR(50) NOT NULL,             -- e.g. plastik, logam, kaca
    CONSTRAINT fk_anorganik_sampah FOREIGN KEY (id_sampah)
        REFERENCES sampah (id_sampah) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Helpful indexes for dashboard aggregation / lookups
CREATE INDEX idx_sampah_kategori ON sampah (kategori);
CREATE INDEX idx_sampah_tpsu     ON sampah (id_tpsu);
CREATE INDEX idx_sampah_truk     ON sampah (id_truk);

-- User accounts are NOT seeded here. Because passwords are stored as
-- per-user salted hashes generated by the application, default accounts
-- (admin/admin123 and petugas/petugas123) are created automatically on first
-- startup by config.AppConfig when the pengguna table is empty.
-- Change these passwords after the first login.
