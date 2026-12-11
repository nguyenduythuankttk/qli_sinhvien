SET NAMES utf8mb4;
USE quanly_daotao;

CREATE TABLE IF NOT EXISTS buoi_diem_danh (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lop_hoc_phan_id BIGINT NOT NULL,
    ngay DATE NOT NULL,
    tiet_bat_dau INT NOT NULL,
    tiet_ket_thuc INT NOT NULL,
    UNIQUE (lop_hoc_phan_id, ngay, tiet_bat_dau),
    CHECK (tiet_bat_dau BETWEEN 1 AND tiet_ket_thuc AND tiet_ket_thuc <= 12),
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS diem_danh (
    buoi_diem_danh_id BIGINT NOT NULL,
    dang_ky_id BIGINT NOT NULL,
    trang_thai ENUM('CO_MAT','VANG','CO_PHEP') NOT NULL,
    PRIMARY KEY (buoi_diem_danh_id, dang_ky_id),
    FOREIGN KEY (buoi_diem_danh_id) REFERENCES buoi_diem_danh(id),
    FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lich_thi (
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

START TRANSACTION;

INSERT INTO quyen (ma, ten) VALUES
    ('NHAT_KY_XEM', 'Xem nhật ký'), ('DIEM_DANH', 'Điểm danh'),
    ('LICH_THI_QUAN_LY', 'Xếp lịch thi'), ('LICH_THI_XEM', 'Xem lịch thi'),
    ('THONG_KE_XEM', 'Xem thống kê')
ON DUPLICATE KEY UPDATE ma = VALUES(ma);

INSERT INTO vai_tro_quyen(vai_tro_id, quyen_id)
SELECT v.id, q.id FROM vai_tro v JOIN quyen q ON
    (v.ma='ADMIN' AND q.ma='NHAT_KY_XEM') OR
    (v.ma='GIANG_VIEN' AND q.ma IN ('DIEM_DANH','LICH_THI_XEM')) OR
    (v.ma='DAO_TAO' AND q.ma IN ('LICH_THI_QUAN_LY','THONG_KE_XEM')) OR
    (v.ma='SINH_VIEN' AND q.ma='LICH_THI_XEM')
WHERE NOT EXISTS (SELECT 1 FROM vai_tro_quyen vq WHERE vq.vai_tro_id=v.id AND vq.quyen_id=q.id);

COMMIT;
