SET NAMES utf8mb4;

USE quanly_daotao;

START TRANSACTION;

INSERT INTO vai_tro (id, ma, ten) VALUES
    (1, 'ADMIN', 'Admin'),
    (2, 'DAO_TAO', 'Đào tạo'),
    (3, 'GIANG_VIEN', 'Giảng viên'),
    (4, 'SINH_VIEN', 'Sinh viên');

INSERT INTO quyen (id, ma, ten) VALUES
    (1, 'TAI_KHOAN_QUAN_LY', 'Quản lý tài khoản'),
    (2, 'PHAN_QUYEN_QUAN_LY', 'Phân quyền'),
    (3, 'SINH_VIEN_QUAN_LY', 'Quản lý sinh viên'),
    (4, 'DANH_MUC_QUAN_LY', 'Quản lý danh mục'),
    (5, 'HOC_BONG_QUAN_LY', 'Quản lý học bổng'),
    (6, 'BAO_NGHI_DUYET', 'Duyệt nghỉ và dạy bù'),
    (7, 'LICH_XEM', 'Xem lịch'),
    (8, 'DIEM_NHAP', 'Nhập điểm'),
    (9, 'BAO_NGHI_GUI', 'Báo nghỉ và dạy bù'),
    (10, 'HO_SO_XEM', 'Xem hồ sơ'),
    (11, 'DANG_KY_TIN_CHI', 'Đăng ký tín chỉ'),
    (12, 'DIEM_XEM', 'Xem điểm'),
    (13, 'HOC_BONG_NOP_DON', 'Nộp đơn học bổng'),
    (14, 'NHAT_KY_XEM', 'Xem nhật ký'),
    (15, 'DIEM_DANH', 'Điểm danh'),
    (16, 'LICH_THI_QUAN_LY', 'Xếp lịch thi'),
    (17, 'LICH_THI_XEM', 'Xem lịch thi'),
    (18, 'THONG_KE_XEM', 'Xem thống kê');

INSERT INTO vai_tro_quyen (vai_tro_id, quyen_id) VALUES
    (1, 1),
    (1, 2),
    (2, 3),
    (2, 4),
    (2, 5),
    (2, 6),
    (3, 7),
    (3, 8),
    (3, 9),
    (4, 7),
    (4, 10),
    (4, 11),
    (4, 12),
    (4, 13), (1, 14), (3, 15), (2, 16), (3, 17), (4, 17), (2, 18);

-- Mật khẩu của mọi tài khoản mẫu: 123456
SET @mk = '$2a$10$1/pUQlPMcD1lfQqKPY4sluWM6V3v9BT/4nLaBalQ8JgY4QQ.c7IIG';

INSERT INTO tai_khoan (id, ten_dang_nhap, mat_khau_hash, vai_tro_id) VALUES
    (1, 'admin', @mk, 1),
    (2, 'daotao', @mk, 2),
    (3, 'gv01', @mk, 3),
    (4, 'gv02', @mk, 3),
    (5, 'gv03', @mk, 3),
    (6, 'gv04', @mk, 3),
    (7, 'sv01', @mk, 4),
    (8, 'sv02', @mk, 4),
    (9, 'sv03', @mk, 4),
    (10, 'sv04', @mk, 4),
    (11, 'sv05', @mk, 4),
    (12, 'sv06', @mk, 4),
    (13, 'sv07', @mk, 4),
    (14, 'sv08', @mk, 4),
    (15, 'sv09', @mk, 4),
    (16, 'sv10', @mk, 4);

INSERT INTO khoa (id, ma, ten) VALUES
    (1, 'CNTT', 'Công nghệ thông tin'),
    (2, 'KT', 'Kinh tế'),
    (3, 'NN', 'Ngoại ngữ');

INSERT INTO lop (id, ma, ten, khoa_id) VALUES
    (1, '25CNTT1', 'Công nghệ thông tin 1', 1),
    (2, '25CNTT2', 'Công nghệ thông tin 2', 1),
    (3, '25KT1', 'Kinh tế 1', 2);

INSERT INTO giang_vien (id, tai_khoan_id, ma_gv, ho_ten, email, khoa_id) VALUES
    (1, 3, 'GV001', 'Trần Văn Bình', 'gv01@example.com', 1),
    (2, 4, 'GV002', 'Lê Thị Cúc', 'gv02@example.com', 1),
    (3, 5, 'GV003', 'Phạm Quốc Dũng', 'gv03@example.com', 2),
    (4, 6, 'GV004', 'Hoàng Thu Hà', 'gv04@example.com', 3);

INSERT INTO sinh_vien (id, tai_khoan_id, ma_sv, ho_ten, ngay_sinh, gioi_tinh, email, sdt, lop_id, trang_thai) VALUES
    (1, 7, 'SV001', 'Nguyễn Văn An', '2007-03-12', 'NAM', 'sv01@example.com', '0900000001', 1, 'DANG_HOC'),
    (2, 8, 'SV002', 'Trần Thị Bảo', '2007-07-25', 'NU', 'sv02@example.com', '0900000002', 1, 'DANG_HOC'),
    (3, 9, 'SV003', 'Lê Minh Châu', '2007-01-08', 'NU', 'sv03@example.com', '0900000003', 1, 'DANG_HOC'),
    (4, 10, 'SV004', 'Phạm Đức Duy', '2007-11-30', 'NAM', 'sv04@example.com', '0900000004', 1, 'DANG_HOC'),
    (5, 11, 'SV005', 'Võ Hoàng Giang', '2007-05-17', 'NAM', 'sv05@example.com', '0900000005', 2, 'DANG_HOC'),
    (6, 12, 'SV006', 'Đặng Gia Huy', '2007-09-02', 'NAM', 'sv06@example.com', '0900000006', 2, 'DANG_HOC'),
    (7, 13, 'SV007', 'Bùi Khánh Linh', '2007-12-21', 'NU', 'sv07@example.com', '0900000007', 2, 'DANG_HOC'),
    (8, 14, 'SV008', 'Đỗ Ngọc Mai', '2007-04-14', 'NU', 'sv08@example.com', '0900000008', 3, 'DANG_HOC'),
    (9, 15, 'SV009', 'Hồ Thanh Nam', '2007-08-19', 'NAM', 'sv09@example.com', '0900000009', 3, 'DANG_HOC'),
    (10, 16, 'SV010', 'Ngô Yến Nhi', '2007-02-27', 'NU', 'sv10@example.com', '0900000010', 3, 'BAO_LUU');

INSERT INTO hoc_ky (id, ten, ngay_bat_dau, ngay_ket_thuc, dk_mo_luc, dk_dong_luc, tin_chi_toi_da) VALUES
    (1, 'HK2 2025-2026', '2026-02-23', '2026-06-28', '2026-01-05 08:00:00', '2026-01-31 23:59:59', 24),
    (2, 'HK1 2026-2027', '2026-08-17', '2027-01-24', '2026-07-20 08:00:00', '2026-08-10 23:59:59', 24),
    (3, 'HK2 2026-2027', '2027-02-22', '2027-06-27', '2026-12-01 08:00:00', '2027-01-31 23:59:59', 8);

INSERT INTO hoc_phan (id, ma, ten, so_tin_chi, khoa_id, hoc_phan_truoc_id) VALUES
    (1, 'LTCB', 'Lập trình cơ bản', 3, 1, NULL),
    (2, 'CTDL', 'Cấu trúc dữ liệu', 3, 1, 1),
    (3, 'CSDL', 'Cơ sở dữ liệu', 3, 1, 1),
    (4, 'WEB', 'Công nghệ Web', 3, 1, 1),
    (5, 'TRR', 'Toán rời rạc', 3, 1, NULL),
    (6, 'MANG', 'Mạng máy tính', 3, 1, NULL),
    (7, 'HDH', 'Hệ điều hành', 3, 1, 2),
    (8, 'KTVM', 'Kinh tế vi mô', 3, 2, NULL),
    (9, 'MKT', 'Marketing căn bản', 3, 2, 8),
    (10, 'TA', 'Tiếng Anh', 2, 3, NULL);

INSERT INTO phong_hoc (id, ma, suc_chua) VALUES
    (1, 'A101', 60),
    (2, 'A102', 60),
    (3, 'B201', 40),
    (4, 'LAB1', 30);

INSERT INTO lop_hoc_phan (id, ma, hoc_phan_id, hoc_ky_id, giang_vien_id, si_so_toi_da, da_chot_diem) VALUES
    (1, 'LTCB.252.01', 1, 1, 1, 40, 1),
    (2, 'TRR.252.01', 5, 1, 2, 40, 1),
    (3, 'TA.252.01', 10, 1, 4, 40, 1),
    (4, 'KTVM.252.01', 8, 1, 3, 40, 1),
    (5, 'CTDL.261.01', 2, 2, 1, 40, 0),
    (6, 'CSDL.261.01', 3, 2, 2, 40, 0),
    (7, 'MANG.261.01', 6, 2, 2, 40, 0),
    (8, 'MKT.261.01', 9, 2, 3, 40, 0),
    (9, 'WEB.262.01', 4, 3, 1, 2, 0),
    (10, 'WEB.262.02', 4, 3, 2, 40, 0),
    (11, 'HDH.262.01', 7, 3, 2, 40, 0),
    (12, 'LTCB.262.01', 1, 3, 1, 40, 0),
    (13, 'TA.262.01', 10, 3, 4, 40, 0),
    (14, 'TRR.262.01', 5, 3, 2, 40, 0);

INSERT INTO lich_hoc (id, lop_hoc_phan_id, phong_id, thu, tiet_bat_dau, tiet_ket_thuc) VALUES
    (1, 1, 1, 2, 1, 3),
    (2, 2, 2, 3, 1, 3),
    (3, 3, 3, 4, 1, 2),
    (4, 4, 2, 5, 1, 3),
    (5, 5, 1, 2, 1, 3),
    (6, 6, 2, 3, 1, 3),
    (7, 7, 1, 5, 7, 9),
    (8, 8, 3, 4, 1, 3),
    (9, 5, 4, 6, 7, 9),
    (10, 9, 1, 2, 1, 3),
    (11, 10, 2, 4, 1, 3),
    (12, 11, 3, 2, 2, 4),
    (13, 12, 1, 3, 1, 3),
    (14, 13, 3, 5, 1, 2),
    (15, 14, 2, 6, 1, 3);

INSERT INTO dang_ky (id, sinh_vien_id, lop_hoc_phan_id, dang_ky_luc) VALUES
    (1, 1, 1, '2026-01-10 09:00:00'),
    (2, 1, 2, '2026-01-10 09:00:00'),
    (3, 1, 3, '2026-01-10 09:00:00'),
    (4, 2, 1, '2026-01-10 09:00:00'),
    (5, 2, 2, '2026-01-10 09:00:00'),
    (6, 2, 3, '2026-01-10 09:00:00'),
    (7, 3, 1, '2026-01-10 09:00:00'),
    (8, 3, 2, '2026-01-10 09:00:00'),
    (9, 3, 3, '2026-01-10 09:00:00'),
    (10, 4, 1, '2026-01-10 09:00:00'),
    (11, 4, 2, '2026-01-10 09:00:00'),
    (12, 4, 3, '2026-01-10 09:00:00'),
    (13, 5, 1, '2026-01-10 09:00:00'),
    (14, 5, 2, '2026-01-10 09:00:00'),
    (15, 5, 3, '2026-01-10 09:00:00'),
    (16, 6, 1, '2026-01-10 09:00:00'),
    (17, 6, 2, '2026-01-10 09:00:00'),
    (18, 6, 3, '2026-01-10 09:00:00'),
    (19, 7, 1, '2026-01-10 09:00:00'),
    (20, 7, 2, '2026-01-10 09:00:00'),
    (21, 7, 3, '2026-01-10 09:00:00'),
    (22, 8, 2, '2026-01-10 09:00:00'),
    (23, 8, 3, '2026-01-10 09:00:00'),
    (24, 8, 4, '2026-01-10 09:00:00'),
    (25, 9, 2, '2026-01-10 09:00:00'),
    (26, 9, 3, '2026-01-10 09:00:00'),
    (27, 9, 4, '2026-01-10 09:00:00'),
    (28, 10, 3, '2026-01-10 09:00:00'),
    (29, 10, 4, '2026-01-10 09:00:00'),
    (30, 1, 5, '2026-07-25 09:00:00'),
    (31, 1, 6, '2026-07-25 09:00:00'),
    (32, 1, 7, '2026-07-25 09:00:00'),
    (33, 2, 5, '2026-07-25 09:00:00'),
    (34, 2, 6, '2026-07-25 09:00:00'),
    (35, 2, 7, '2026-07-25 09:00:00'),
    (36, 3, 5, '2026-07-25 09:00:00'),
    (37, 3, 6, '2026-07-25 09:00:00'),
    (38, 3, 7, '2026-07-25 09:00:00'),
    (39, 4, 5, '2026-07-25 09:00:00'),
    (40, 4, 6, '2026-07-25 09:00:00'),
    (41, 4, 7, '2026-07-25 09:00:00'),
    (42, 5, 5, '2026-07-25 09:00:00'),
    (43, 5, 6, '2026-07-25 09:00:00'),
    (44, 5, 7, '2026-07-25 09:00:00'),
    (45, 7, 5, '2026-07-25 09:00:00'),
    (46, 7, 6, '2026-07-25 09:00:00'),
    (47, 7, 7, '2026-07-25 09:00:00'),
    (48, 6, 7, '2026-07-25 09:00:00'),
    (49, 8, 8, '2026-07-25 09:00:00'),
    (50, 9, 8, '2026-07-25 09:00:00'),
    (51, 7, 9, '2026-12-02 09:00:00');

INSERT INTO diem (dang_ky_id, diem_qt, diem_thi) VALUES
    (1, 9.0, 9.0),
    (2, 8.5, 9.0),
    (3, 9.0, 8.5),
    (4, 8.5, 8.5),
    (5, 9.0, 8.5),
    (6, 8.0, 8.8),
    (7, 8.0, 8.7),
    (8, 7.0, 7.5),
    (9, 8.0, 8.0),
    (10, 7.0, 6.0),
    (11, 9.0, 9.0),
    (12, 7.0, 7.0),
    (13, 6.0, 5.0),
    (14, 5.0, 5.0),
    (15, 6.0, 6.0),
    (16, 3.0, 3.0),
    (17, 5.0, 4.0),
    (18, 5.0, 5.0),
    (19, 7.0, 8.0),
    (20, 6.0, 7.0),
    (21, 8.0, 9.0),
    (22, 7.0, 8.0),
    (23, 8.0, 9.0),
    (24, 9.0, 9.0),
    (25, 5.0, 6.0),
    (26, 7.0, 7.0),
    (27, 6.0, 7.0),
    (28, 5.0, 5.0),
    (29, 5.0, 5.0);

INSERT INTO hoc_bong (id, ten, hoc_ky_id, so_tien, so_suat, gpa4_toi_thieu, tin_chi_toi_thieu, han_nop) VALUES
    (1, 'Khuyến khích học tập', 1, 5000000, 2, 3.00, 8, '2027-01-31 23:59:59'),
    (2, 'Tài năng', 1, 10000000, 1, 3.60, 8, '2027-01-31 23:59:59');

INSERT INTO don_hoc_bong (id, hoc_bong_id, sinh_vien_id, gpa4_luc_nop, gpa10_luc_nop) VALUES
    (1, 1, 4, 3.00, 7.53),
    (2, 1, 2, 4.00, 8.58),
    (3, 1, 3, 3.00, 7.89),
    (4, 1, 1, 4.00, 8.85);

INSERT INTO bao_nghi (id, lich_hoc_id, ngay_nghi, ly_do, trang_thai, nguoi_duyet_id) VALUES
    (1, 5, '2027-01-18', 'Công tác', 'DA_DUYET', 2),
    (2, 6, '2027-01-19', 'Hội thảo', 'CHO_DUYET', NULL);

INSERT INTO day_bu (id, bao_nghi_id, phong_id, ngay_bu, tiet_bat_dau, tiet_ket_thuc) VALUES
    (1, 1, 1, '2027-01-23', 1, 3);

INSERT INTO thong_bao (id, tieu_de, noi_dung, lien_ket, tao_luc) VALUES
    (1, 'Nghỉ học', 'CTDL.261.01 nghỉ ngày 18/01/2027', '/lich', '2026-12-10 10:00:00');

INSERT INTO thong_bao_nhan (thong_bao_id, tai_khoan_id) VALUES
    (1, 7),
    (1, 8),
    (1, 9),
    (1, 10),
    (1, 11),
    (1, 13);

COMMIT;
