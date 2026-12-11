SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS quanly_daotao
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE quanly_daotao;

CREATE TABLE vai_tro (
    id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma  VARCHAR(30)  NOT NULL UNIQUE,
    ten VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE quyen (
    id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma  VARCHAR(50)  NOT NULL UNIQUE,
    ten VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE vai_tro_quyen (
    vai_tro_id BIGINT NOT NULL,
    quyen_id   BIGINT NOT NULL,
    PRIMARY KEY (vai_tro_id, quyen_id),
    FOREIGN KEY (vai_tro_id) REFERENCES vai_tro (id),
    FOREIGN KEY (quyen_id)   REFERENCES quyen (id)
) ENGINE=InnoDB;

CREATE TABLE tai_khoan (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE,
    mat_khau_hash CHAR(60)    NOT NULL,
    vai_tro_id    BIGINT      NOT NULL,
    trang_thai    ENUM ('HOAT_DONG', 'KHOA') NOT NULL DEFAULT 'HOAT_DONG',
    FOREIGN KEY (vai_tro_id) REFERENCES vai_tro (id)
) ENGINE=InnoDB;

CREATE TABLE nhat_ky (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id BIGINT      NOT NULL,
    hanh_dong    VARCHAR(50) NOT NULL,
    ten_bang     VARCHAR(50) NOT NULL,
    doi_tuong_id BIGINT      NOT NULL,
    luc          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX (ten_bang, doi_tuong_id),
    FOREIGN KEY (tai_khoan_id) REFERENCES tai_khoan (id)
) ENGINE=InnoDB;

CREATE TABLE khoa (
    id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma  VARCHAR(20)  NOT NULL UNIQUE,
    ten VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE lop (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma      VARCHAR(20)  NOT NULL UNIQUE,
    ten     VARCHAR(100) NOT NULL,
    khoa_id BIGINT       NOT NULL,
    FOREIGN KEY (khoa_id) REFERENCES khoa (id)
) ENGINE=InnoDB;

CREATE TABLE sinh_vien (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id BIGINT       NOT NULL UNIQUE,
    ma_sv        VARCHAR(20)  NOT NULL UNIQUE,
    ho_ten       VARCHAR(100) NOT NULL,
    ngay_sinh    DATE         NOT NULL,
    gioi_tinh    ENUM ('NAM', 'NU', 'KHAC') NOT NULL,
    email        VARCHAR(100) NULL,
    sdt          VARCHAR(15)  NULL,
    lop_id       BIGINT       NOT NULL,
    trang_thai   ENUM ('DANG_HOC', 'BAO_LUU', 'THOI_HOC', 'TOT_NGHIEP') NOT NULL DEFAULT 'DANG_HOC',
    FOREIGN KEY (tai_khoan_id) REFERENCES tai_khoan (id),
    FOREIGN KEY (lop_id)       REFERENCES lop (id)
) ENGINE=InnoDB;

CREATE TABLE giang_vien (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tai_khoan_id BIGINT       NOT NULL UNIQUE,
    ma_gv        VARCHAR(20)  NOT NULL UNIQUE,
    ho_ten       VARCHAR(100) NOT NULL,
    email        VARCHAR(100) NULL,
    khoa_id      BIGINT       NOT NULL,
    FOREIGN KEY (tai_khoan_id) REFERENCES tai_khoan (id),
    FOREIGN KEY (khoa_id)      REFERENCES khoa (id)
) ENGINE=InnoDB;

CREATE TABLE hoc_ky (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    ten            VARCHAR(50) NOT NULL UNIQUE,
    ngay_bat_dau   DATE        NOT NULL,
    ngay_ket_thuc  DATE        NOT NULL,
    dk_mo_luc      DATETIME    NOT NULL,
    dk_dong_luc    DATETIME    NOT NULL,
    tin_chi_toi_da INT         NOT NULL,
    CHECK (ngay_bat_dau < ngay_ket_thuc),
    CHECK (dk_mo_luc < dk_dong_luc),
    CHECK (tin_chi_toi_da > 0)
) ENGINE=InnoDB;

CREATE TABLE hoc_phan (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma                VARCHAR(20)  NOT NULL UNIQUE,
    ten               VARCHAR(100) NOT NULL,
    so_tin_chi        INT          NOT NULL,
    khoa_id           BIGINT       NOT NULL,
    hoc_phan_truoc_id BIGINT       NULL,
    CHECK (so_tin_chi > 0),
    FOREIGN KEY (khoa_id)           REFERENCES khoa (id),
    FOREIGN KEY (hoc_phan_truoc_id) REFERENCES hoc_phan (id)
) ENGINE=InnoDB;

CREATE TABLE phong_hoc (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma       VARCHAR(20) NOT NULL UNIQUE,
    suc_chua INT         NOT NULL,
    CHECK (suc_chua > 0)
) ENGINE=InnoDB;

CREATE TABLE lop_hoc_phan (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma            VARCHAR(30) NOT NULL UNIQUE,
    hoc_phan_id   BIGINT      NOT NULL,
    hoc_ky_id     BIGINT      NOT NULL,
    giang_vien_id BIGINT      NOT NULL,
    si_so_toi_da  INT         NOT NULL,
    da_chot_diem  BOOLEAN     NOT NULL DEFAULT FALSE,
    CHECK (si_so_toi_da > 0),
    FOREIGN KEY (hoc_phan_id)   REFERENCES hoc_phan (id),
    FOREIGN KEY (hoc_ky_id)     REFERENCES hoc_ky (id),
    FOREIGN KEY (giang_vien_id) REFERENCES giang_vien (id)
) ENGINE=InnoDB;

-- thu: 2 = thứ Hai ... 8 = Chủ nhật
CREATE TABLE lich_hoc (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    lop_hoc_phan_id BIGINT  NOT NULL,
    phong_id        BIGINT  NOT NULL,
    thu             TINYINT NOT NULL,
    tiet_bat_dau    TINYINT NOT NULL,
    tiet_ket_thuc   TINYINT NOT NULL,
    CHECK (thu BETWEEN 2 AND 8),
    CHECK (tiet_bat_dau >= 1 AND tiet_bat_dau <= tiet_ket_thuc AND tiet_ket_thuc <= 12),
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan (id),
    FOREIGN KEY (phong_id)        REFERENCES phong_hoc (id)
) ENGINE=InnoDB;

CREATE TABLE dang_ky (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    sinh_vien_id    BIGINT   NOT NULL,
    lop_hoc_phan_id BIGINT   NOT NULL,
    dang_ky_luc     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (sinh_vien_id, lop_hoc_phan_id),
    FOREIGN KEY (sinh_vien_id)    REFERENCES sinh_vien (id),
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan (id)
) ENGINE=InnoDB;

CREATE TABLE diem (
    dang_ky_id BIGINT        NOT NULL PRIMARY KEY,
    diem_qt    DECIMAL(3, 1) NULL,
    diem_thi   DECIMAL(3, 1) NULL,
    CHECK (diem_qt BETWEEN 0 AND 10),
    CHECK (diem_thi BETWEEN 0 AND 10),
    FOREIGN KEY (dang_ky_id) REFERENCES dang_ky (id)
) ENGINE=InnoDB;

CREATE TABLE hoc_bong (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    ten               VARCHAR(100)  NOT NULL,
    hoc_ky_id         BIGINT        NOT NULL,
    so_tien           DECIMAL(12, 0) NOT NULL,
    so_suat           INT           NOT NULL,
    gpa4_toi_thieu    DECIMAL(3, 2) NOT NULL,
    tin_chi_toi_thieu INT           NOT NULL,
    han_nop           DATETIME      NOT NULL,
    CHECK (so_tien > 0),
    CHECK (so_suat > 0),
    CHECK (gpa4_toi_thieu BETWEEN 0 AND 4),
    CHECK (tin_chi_toi_thieu >= 0),
    FOREIGN KEY (hoc_ky_id) REFERENCES hoc_ky (id)
) ENGINE=InnoDB;

CREATE TABLE don_hoc_bong (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    hoc_bong_id    BIGINT        NOT NULL,
    sinh_vien_id   BIGINT        NOT NULL,
    gpa4_luc_nop   DECIMAL(3, 2) NOT NULL,
    gpa10_luc_nop  DECIMAL(4, 2) NOT NULL,
    trang_thai     ENUM ('CHO_DUYET', 'DAT', 'KHONG_DAT') NOT NULL DEFAULT 'CHO_DUYET',
    nguoi_duyet_id BIGINT        NULL,
    duyet_luc      DATETIME      NULL,
    UNIQUE (hoc_bong_id, sinh_vien_id),
    FOREIGN KEY (hoc_bong_id)    REFERENCES hoc_bong (id),
    FOREIGN KEY (sinh_vien_id)   REFERENCES sinh_vien (id),
    FOREIGN KEY (nguoi_duyet_id) REFERENCES tai_khoan (id)
) ENGINE=InnoDB;

CREATE TABLE bao_nghi (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    lich_hoc_id    BIGINT       NOT NULL,
    ngay_nghi      DATE         NOT NULL,
    ly_do          VARCHAR(255) NOT NULL,
    trang_thai     ENUM ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DA_HUY') NOT NULL DEFAULT 'CHO_DUYET',
    nguoi_duyet_id BIGINT       NULL,
    UNIQUE (lich_hoc_id, ngay_nghi),
    FOREIGN KEY (lich_hoc_id)    REFERENCES lich_hoc (id),
    FOREIGN KEY (nguoi_duyet_id) REFERENCES tai_khoan (id)
) ENGINE=InnoDB;

CREATE TABLE day_bu (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    bao_nghi_id    BIGINT  NOT NULL UNIQUE,
    phong_id       BIGINT  NOT NULL,
    ngay_bu        DATE    NOT NULL,
    tiet_bat_dau   TINYINT NOT NULL,
    tiet_ket_thuc  TINYINT NOT NULL,
    trang_thai     ENUM ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'CHO_DUYET',
    nguoi_duyet_id BIGINT  NULL,
    CHECK (tiet_bat_dau >= 1 AND tiet_bat_dau <= tiet_ket_thuc AND tiet_ket_thuc <= 12),
    FOREIGN KEY (bao_nghi_id)    REFERENCES bao_nghi (id),
    FOREIGN KEY (phong_id)       REFERENCES phong_hoc (id),
    FOREIGN KEY (nguoi_duyet_id) REFERENCES tai_khoan (id)
) ENGINE=InnoDB;

CREATE TABLE thong_bao (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    tieu_de  VARCHAR(100) NOT NULL,
    noi_dung VARCHAR(500) NOT NULL,
    lien_ket VARCHAR(255) NULL,
    tao_luc  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE thong_bao_nhan (
    thong_bao_id BIGINT   NOT NULL,
    tai_khoan_id BIGINT   NOT NULL,
    doc_luc      DATETIME NULL,
    PRIMARY KEY (thong_bao_id, tai_khoan_id),
    FOREIGN KEY (thong_bao_id) REFERENCES thong_bao (id),
    FOREIGN KEY (tai_khoan_id) REFERENCES tai_khoan (id)
) ENGINE=InnoDB;

CREATE TABLE buoi_diem_danh (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lop_hoc_phan_id BIGINT NOT NULL,
    ngay DATE NOT NULL,
    tiet_bat_dau INT NOT NULL,
    tiet_ket_thuc INT NOT NULL,
    UNIQUE (lop_hoc_phan_id, ngay, tiet_bat_dau),
    CHECK (tiet_bat_dau BETWEEN 1 AND tiet_ket_thuc AND tiet_ket_thuc <= 12),
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan(id)
) ENGINE=InnoDB;

CREATE TABLE diem_danh (
    buoi_diem_danh_id BIGINT NOT NULL,
    dang_ky_id BIGINT NOT NULL,
    trang_thai ENUM('CO_MAT','VANG','CO_PHEP') NOT NULL,
    PRIMARY KEY (buoi_diem_danh_id, dang_ky_id),
    FOREIGN KEY (buoi_diem_danh_id) REFERENCES buoi_diem_danh(id),
    FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB;

CREATE TABLE lich_thi (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lop_hoc_phan_id BIGINT NOT NULL UNIQUE,
    phong_id BIGINT NOT NULL,
    ngay_thi DATE NOT NULL,
    tiet_bat_dau INT NOT NULL,
    tiet_ket_thuc INT NOT NULL,
    CHECK (tiet_bat_dau BETWEEN 1 AND tiet_ket_thuc AND tiet_ket_thuc <= 12),
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan(id),
    FOREIGN KEY (phong_id) REFERENCES phong_hoc(id)
) ENGINE=InnoDB;
