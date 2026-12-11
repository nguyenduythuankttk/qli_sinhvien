package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import model.BuoiHoc;
import model.TietHoc;

public class LichTuanDao {
    public List<BuoiHoc> cuaNgay(Connection conn, long taiKhoanId, LocalDate ngay) throws SQLException {
        return Sql.danhSach(conn, """
                SELECT lh.id AS lich_id, lp.ma, hp.ten, p.ma AS phong, lh.tiet_bat_dau AS dau, lh.tiet_ket_thuc AS cuoi,
                       bn.id IS NOT NULL AS nghi, FALSE AS bu, gv.tai_khoan_id = ? AS cua_gv
                FROM lich_hoc lh JOIN phong_hoc p ON p.id = lh.phong_id
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id
                JOIN hoc_phan hp ON hp.id = lp.hoc_phan_id JOIN giang_vien gv ON gv.id = lp.giang_vien_id
                LEFT JOIN bao_nghi bn ON bn.lich_hoc_id = lh.id AND bn.ngay_nghi = ? AND bn.trang_thai = 'DA_DUYET'
                WHERE ? BETWEEN hk.ngay_bat_dau AND hk.ngay_ket_thuc AND lh.thu = ?
                AND (gv.tai_khoan_id = ? OR EXISTS (
                    SELECT 1 FROM dang_ky dk JOIN sinh_vien sv ON sv.id = dk.sinh_vien_id
                    WHERE dk.lop_hoc_phan_id = lp.id AND sv.tai_khoan_id = ?))
                UNION ALL
                SELECT lh.id, lp.ma, hp.ten, p.ma, db.tiet_bat_dau, db.tiet_ket_thuc,
                       FALSE, TRUE, gv.tai_khoan_id = ?
                FROM day_bu db JOIN bao_nghi bn ON bn.id = db.bao_nghi_id
                JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id
                JOIN hoc_phan hp ON hp.id = lp.hoc_phan_id JOIN giang_vien gv ON gv.id = lp.giang_vien_id
                JOIN phong_hoc p ON p.id = db.phong_id
                WHERE db.ngay_bu = ? AND db.trang_thai = 'DA_DUYET'
                AND (gv.tai_khoan_id = ? OR EXISTS (
                    SELECT 1 FROM dang_ky dk JOIN sinh_vien sv ON sv.id = dk.sinh_vien_id
                    WHERE dk.lop_hoc_phan_id = lp.id AND sv.tai_khoan_id = ?))
                ORDER BY dau, ma
                """, rs -> new BuoiHoc(ngay, rs.getLong("lich_id"), rs.getString("ma"), rs.getString("ten"),
                rs.getString("phong"), new TietHoc(rs.getInt("dau"), rs.getInt("cuoi")), rs.getBoolean("nghi"),
                rs.getBoolean("bu"), rs.getBoolean("cua_gv")),
                taiKhoanId, ngay, ngay, ngay.getDayOfWeek().getValue() + 1, taiKhoanId, taiKhoanId,
                taiKhoanId, ngay, taiKhoanId, taiKhoanId);
    }
}
