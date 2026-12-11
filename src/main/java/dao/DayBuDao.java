package dao;

import java.sql.Connection;
import java.sql.SQLException;

import model.BuoiDayBu;
import model.TrangThaiDon;

public class DayBuDao {
    public long them(Connection conn, long baoNghiId, BuoiDayBu bu) throws SQLException {
        return Sql.them(conn, """
                INSERT INTO day_bu (bao_nghi_id, phong_id, ngay_bu, tiet_bat_dau, tiet_ket_thuc)
                VALUES (?, ?, ?, ?, ?)
                """, baoNghiId, bu.phongId(), bu.ngay(), bu.tiet().batDau(), bu.tiet().ketThuc());
    }

    public int guiLai(Connection conn, long taiKhoanId, long dayBuId, BuoiDayBu bu) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE day_bu db JOIN bao_nghi bn ON bn.id = db.bao_nghi_id
                JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id
                JOIN giang_vien gv ON gv.id = lp.giang_vien_id
                SET db.phong_id = ?, db.ngay_bu = ?, db.tiet_bat_dau = ?, db.tiet_ket_thuc = ?,
                    db.trang_thai = 'CHO_DUYET', db.nguoi_duyet_id = NULL
                WHERE db.id = ? AND gv.tai_khoan_id = ? AND db.trang_thai = 'TU_CHOI'
                """, bu.phongId(), bu.ngay(), bu.tiet().batDau(), bu.tiet().ketThuc(), dayBuId, taiKhoanId);
    }

    public int duyet(Connection conn, long taiKhoanId, long dayBuId, TrangThaiDon ketQua) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE day_bu SET trang_thai = ?, nguoi_duyet_id = ?
                WHERE id = ? AND trang_thai = 'CHO_DUYET'
                """, ketQua.name(), taiKhoanId, dayBuId);
    }

    public int demSinhVienTrung(Connection conn, long lopHocPhanId, BuoiDayBu bu) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*) FROM dang_ky cua_lop
                WHERE cua_lop.lop_hoc_phan_id = ? AND EXISTS (
                    SELECT 1 FROM dang_ky cua_sv
                    JOIN lop_hoc_phan lp ON lp.id = cua_sv.lop_hoc_phan_id JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id
                    JOIN lich_hoc lh ON lh.lop_hoc_phan_id = lp.id
                    WHERE cua_sv.sinh_vien_id = cua_lop.sinh_vien_id AND lp.id <> cua_lop.lop_hoc_phan_id
                    AND ((? BETWEEN hk.ngay_bat_dau AND hk.ngay_ket_thuc AND lh.thu = ?
                            AND lh.tiet_bat_dau <= ? AND lh.tiet_ket_thuc >= ?
                            AND NOT EXISTS (SELECT 1 FROM bao_nghi bn WHERE bn.lich_hoc_id = lh.id
                                AND bn.ngay_nghi = ? AND bn.trang_thai = 'DA_DUYET'))
                         OR EXISTS (SELECT 1 FROM day_bu db JOIN bao_nghi bn ON bn.id = db.bao_nghi_id
                            WHERE bn.lich_hoc_id = lh.id AND db.ngay_bu = ? AND db.trang_thai = 'DA_DUYET'
                            AND db.tiet_bat_dau <= ? AND db.tiet_ket_thuc >= ?)))
                """, lopHocPhanId, bu.ngay(), bu.ngay().getDayOfWeek().getValue() + 1, bu.tiet().ketThuc(),
                bu.tiet().batDau(), bu.ngay(), bu.ngay(), bu.tiet().ketThuc(), bu.tiet().batDau());
    }
}
