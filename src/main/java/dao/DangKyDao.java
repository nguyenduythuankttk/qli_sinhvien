package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.LopDangKy;

public class DangKyDao {
    public record SinhVienDangKy(long id, boolean dangHoc) {
    }

    public record DieuKien(long hocKyId, long hocPhanId, Long hocPhanTruocId, int tinChi, int toiDa,
                           int siSoToiDa, boolean moDangKy) {
    }

    public record DonHuy(long lopHocPhanId, boolean moDangKy, boolean coDiem) {
    }

    public Optional<SinhVienDangKy> sinhVien(Connection conn, long taiKhoanId, boolean khoa) throws SQLException {
        String sql = "SELECT id, trang_thai FROM sinh_vien WHERE tai_khoan_id = ?";
        return Sql.mot(conn, khoa ? sql + " FOR UPDATE" : sql,
                rs -> new SinhVienDangKy(rs.getLong("id"), "DANG_HOC".equals(rs.getString("trang_thai"))),
                taiKhoanId);
    }

    public List<LopDangKy> cacLop(Connection conn, long sinhVienId, long hocKyId) throws SQLException {
        return Sql.danhSach(conn, """
                SELECT lp.id, lp.ma, hp.ten, hp.so_tin_chi, dk.id AS dang_ky_id,
                       GREATEST(lp.si_so_toi_da - (SELECT COUNT(*) FROM dang_ky d WHERE d.lop_hoc_phan_id = lp.id), 0)
                           AS con_cho, di.dang_ky_id IS NOT NULL AS co_diem
                FROM lop_hoc_phan lp JOIN hoc_phan hp ON hp.id = lp.hoc_phan_id
                LEFT JOIN dang_ky dk ON dk.lop_hoc_phan_id = lp.id AND dk.sinh_vien_id = ?
                LEFT JOIN diem di ON di.dang_ky_id = dk.id
                WHERE lp.hoc_ky_id = ? ORDER BY hp.ma, lp.ma
                """, rs -> new LopDangKy(rs.getLong("id"), rs.getString("ma"), rs.getString("ten"),
                rs.getInt("so_tin_chi"), rs.getLong("con_cho"), rs.getObject("dang_ky_id", Long.class),
                rs.getBoolean("co_diem")), sinhVienId, hocKyId);
    }

    public Optional<DieuKien> dieuKien(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.mot(conn, """
                SELECT lp.hoc_ky_id, lp.hoc_phan_id, lp.si_so_toi_da, hp.hoc_phan_truoc_id, hp.so_tin_chi,
                       hk.tin_chi_toi_da, CURRENT_TIMESTAMP BETWEEN hk.dk_mo_luc AND hk.dk_dong_luc AS mo
                FROM lop_hoc_phan lp JOIN hoc_phan hp ON hp.id = lp.hoc_phan_id
                JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id WHERE lp.id = ?
                """, rs -> new DieuKien(rs.getLong("hoc_ky_id"), rs.getLong("hoc_phan_id"),
                rs.getObject("hoc_phan_truoc_id", Long.class), rs.getInt("so_tin_chi"), rs.getInt("tin_chi_toi_da"),
                rs.getInt("si_so_toi_da"), rs.getBoolean("mo")), lopHocPhanId);
    }

    public boolean moDangKy(Connection conn, long hocKyId) throws SQLException {
        return Sql.mot(conn, """
                SELECT CURRENT_TIMESTAMP BETWEEN dk_mo_luc AND dk_dong_luc FROM hoc_ky WHERE id = ?
                """, rs -> rs.getBoolean(1), hocKyId).orElse(false);
    }

    public boolean daDangKyHocPhan(Connection conn, long sinhVienId, long hocPhanId, long hocKyId)
            throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*) FROM dang_ky dk JOIN lop_hoc_phan lp ON lp.id = dk.lop_hoc_phan_id
                WHERE dk.sinh_vien_id = ? AND lp.hoc_phan_id = ? AND lp.hoc_ky_id = ?
                """, sinhVienId, hocPhanId, hocKyId) > 0;
    }

    public boolean trungLich(Connection conn, long sinhVienId, long lopHocPhanId) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*)
                FROM dang_ky dk JOIN lop_hoc_phan cu ON cu.id = dk.lop_hoc_phan_id
                JOIN hoc_ky ky_cu ON ky_cu.id = cu.hoc_ky_id JOIN lich_hoc lich_cu ON lich_cu.lop_hoc_phan_id = cu.id
                JOIN lop_hoc_phan moi ON moi.id = ? JOIN hoc_ky ky_moi ON ky_moi.id = moi.hoc_ky_id
                JOIN lich_hoc lich_moi ON lich_moi.lop_hoc_phan_id = moi.id AND lich_moi.thu = lich_cu.thu
                WHERE dk.sinh_vien_id = ?
                AND lich_cu.tiet_bat_dau <= lich_moi.tiet_ket_thuc AND lich_cu.tiet_ket_thuc >= lich_moi.tiet_bat_dau
                AND DATEDIFF(LEAST(ky_cu.ngay_ket_thuc, ky_moi.ngay_ket_thuc),
                             GREATEST(ky_cu.ngay_bat_dau, ky_moi.ngay_bat_dau))
                    >= MOD(lich_cu.thu - (WEEKDAY(GREATEST(ky_cu.ngay_bat_dau, ky_moi.ngay_bat_dau)) + 2) + 7, 7)
                """, lopHocPhanId, sinhVienId) > 0;
    }

    public long tinChiDaChon(Connection conn, long sinhVienId, long hocKyId) throws SQLException {
        return Sql.mot(conn, """
                SELECT COALESCE(SUM(hp.so_tin_chi), 0) FROM dang_ky dk
                JOIN lop_hoc_phan lp ON lp.id = dk.lop_hoc_phan_id JOIN hoc_phan hp ON hp.id = lp.hoc_phan_id
                WHERE dk.sinh_vien_id = ? AND lp.hoc_ky_id = ?
                """, rs -> rs.getLong(1), sinhVienId, hocKyId).orElse(0L);
    }

    public long them(Connection conn, long sinhVienId, long lopHocPhanId) throws SQLException {
        return Sql.them(conn, "INSERT INTO dang_ky (sinh_vien_id, lop_hoc_phan_id) VALUES (?, ?)",
                sinhVienId, lopHocPhanId);
    }

    public Optional<DonHuy> timDonHuy(Connection conn, long taiKhoanId, long dangKyId) throws SQLException {
        return Sql.mot(conn, """
                SELECT lp.id, CURRENT_TIMESTAMP BETWEEN hk.dk_mo_luc AND hk.dk_dong_luc AS mo,
                       d.dang_ky_id IS NOT NULL AS co_diem
                FROM dang_ky dk JOIN sinh_vien sv ON sv.id = dk.sinh_vien_id
                JOIN lop_hoc_phan lp ON lp.id = dk.lop_hoc_phan_id JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id
                LEFT JOIN diem d ON d.dang_ky_id = dk.id
                WHERE dk.id = ? AND sv.tai_khoan_id = ?
                """, rs -> new DonHuy(rs.getLong("id"), rs.getBoolean("mo"), rs.getBoolean("co_diem")),
                dangKyId, taiKhoanId);
    }

    public int huy(Connection conn, long taiKhoanId, long dangKyId) throws SQLException {
        return Sql.ghi(conn, """
                DELETE dk FROM dang_ky dk JOIN sinh_vien sv ON sv.id = dk.sinh_vien_id
                WHERE dk.id = ? AND sv.tai_khoan_id = ?
                """, dangKyId, taiKhoanId);
    }
}
