package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import model.BuoiThi;
import model.TietHoc;

public class LichThiDao {
    private static final String LOP = """
            FROM lop_hoc_phan lp JOIN hoc_phan hp ON hp.id=lp.hoc_phan_id
            LEFT JOIN lich_thi lt ON lt.lop_hoc_phan_id=lp.id LEFT JOIN phong_hoc p ON p.id=lt.phong_id
            """;
    private static final String COT = """
            SELECT lp.id, lp.ma, hp.ten, lt.ngay_thi, p.ma, lt.tiet_bat_dau, lt.tiet_ket_thuc,
            """;
    private static final String THU_TU = " ORDER BY lt.ngay_thi IS NULL, lt.ngay_thi, lt.tiet_bat_dau, lp.ma";
    private static final Sql.DocDong<BuoiThi> DOC = rs -> new BuoiThi(rs.getLong(1), rs.getString(2), rs.getString(3),
            rs.getObject(4, LocalDate.class), rs.getString(5), rs.getObject(6, Integer.class),
            rs.getObject(7, Integer.class), rs.getObject(8) == null ? null : rs.getInt(8), rs.getInt(9));

    public List<BuoiThi> quanLy(Connection conn) throws SQLException {
        return Sql.danhSach(conn, COT + " NULL, 0 " + LOP + THU_TU, DOC);
    }

    public List<BuoiThi> cuaToi(Connection conn, long taiKhoanId) throws SQLException {
        var sinhVien = Sql.mot(conn, "SELECT id FROM sinh_vien WHERE tai_khoan_id=?", rs -> rs.getLong(1), taiKhoanId);
        if (sinhVien.isEmpty()) {
            return Sql.danhSach(conn, COT + " NULL, 0 " + LOP + """
                    JOIN giang_vien gv ON gv.id=lp.giang_vien_id WHERE gv.tai_khoan_id=? AND lt.id IS NOT NULL
                    """ + THU_TU, DOC, taiKhoanId);
        }
        return Sql.danhSach(conn, COT + """
                (SELECT COALESCE(SUM(b.tiet_ket_thuc-b.tiet_bat_dau+1),0) FROM diem_danh dd
                 JOIN buoi_diem_danh b ON b.id=dd.buoi_diem_danh_id WHERE dd.dang_ky_id=dk.id AND dd.trang_thai='VANG'),
                (SELECT COALESCE(SUM((lh.tiet_ket_thuc-lh.tiet_bat_dau+1) *
                    ((DATEDIFF(hk.ngay_ket_thuc,hk.ngay_bat_dau)+7
                      -MOD(lh.thu-WEEKDAY(hk.ngay_bat_dau)-2+7,7)) DIV 7)),0)
                 FROM lich_hoc lh WHERE lh.lop_hoc_phan_id=lp.id)
                """ + LOP + """
                JOIN hoc_ky hk ON hk.id=lp.hoc_ky_id JOIN dang_ky dk ON dk.lop_hoc_phan_id=lp.id
                JOIN sinh_vien sv ON sv.id=dk.sinh_vien_id WHERE sv.tai_khoan_id=?
                """ + THU_TU, DOC, taiKhoanId);
    }

    public void khoaNguoiThi(Connection conn, long taiKhoanId) throws SQLException {
        Sql.mot(conn, "SELECT id FROM tai_khoan WHERE id=? FOR UPDATE", rs -> rs.getLong(1), taiKhoanId)
                .orElseThrow(util.KhongTimThayException::new);
    }

    public boolean daXep(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.dem(conn, "SELECT COUNT(*) FROM lich_thi WHERE lop_hoc_phan_id=?", lopHocPhanId) > 0;
    }

    public boolean trungKhiDangKy(Connection conn, long lopHocPhanId, long sinhVienId) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*) FROM lich_thi moi JOIN lich_thi cu ON cu.ngay_thi=moi.ngay_thi
                  AND cu.tiet_bat_dau<=moi.tiet_ket_thuc AND cu.tiet_ket_thuc>=moi.tiet_bat_dau
                JOIN dang_ky dk ON dk.lop_hoc_phan_id=cu.lop_hoc_phan_id
                WHERE moi.lop_hoc_phan_id=? AND dk.sinh_vien_id=?
                """, lopHocPhanId, sinhVienId) > 0;
    }

    public boolean hetChoThi(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*) FROM lich_thi lt JOIN phong_hoc p ON p.id=lt.phong_id
                WHERE lt.lop_hoc_phan_id=? AND p.suc_chua <=
                    (SELECT COUNT(*) FROM dang_ky dk WHERE dk.lop_hoc_phan_id=lt.lop_hoc_phan_id)
                """, lopHocPhanId) > 0;
    }

    public int trungSinhVien(Connection conn, long lopHocPhanId, LocalDate ngay, TietHoc tiet) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(DISTINCT a.sinh_vien_id) FROM dang_ky a JOIN dang_ky b ON b.sinh_vien_id=a.sinh_vien_id
                JOIN lich_thi lt ON lt.lop_hoc_phan_id=b.lop_hoc_phan_id
                WHERE a.lop_hoc_phan_id=? AND b.lop_hoc_phan_id<>a.lop_hoc_phan_id AND lt.ngay_thi=?
                AND lt.tiet_bat_dau<=? AND lt.tiet_ket_thuc>=?
                """, lopHocPhanId, ngay, tiet.ketThuc(), tiet.batDau());
    }

    public long luu(Connection conn, long lopHocPhanId, long phongId, LocalDate ngay, TietHoc tiet) throws SQLException {
        var cu = Sql.mot(conn, "SELECT id FROM lich_thi WHERE lop_hoc_phan_id=?", rs -> rs.getLong(1), lopHocPhanId);
        if (cu.isEmpty()) return Sql.them(conn, """
                INSERT INTO lich_thi(lop_hoc_phan_id,phong_id,ngay_thi,tiet_bat_dau,tiet_ket_thuc) VALUES (?,?,?,?,?)
                """, lopHocPhanId, phongId, ngay, tiet.batDau(), tiet.ketThuc());
        util.KiemTra.motDong(Sql.ghi(conn, "UPDATE lich_thi SET phong_id=?,ngay_thi=?,tiet_bat_dau=?,tiet_ket_thuc=? WHERE id=?",
                phongId, ngay, tiet.batDau(), tiet.ketThuc(), cu.get()));
        return cu.get();
    }

    public long taiKhoanGiangVien(Connection conn, long giangVienId) throws SQLException {
        return Sql.mot(conn, "SELECT tai_khoan_id FROM giang_vien WHERE id=?", rs -> rs.getLong(1), giangVienId)
                .orElseThrow(util.KhongTimThayException::new);
    }
}
