package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import model.TietHoc;

public class DiemDanhDao {
    public record SinhVienDiemDanh(long dangKyId, String ma, String ten, String trangThai) {}

    public List<TietHoc> tietTrongNgay(Connection conn, long lopHocPhanId, LocalDate ngay) throws SQLException {
        return Sql.danhSach(conn, """
                SELECT lh.tiet_bat_dau, lh.tiet_ket_thuc FROM lich_hoc lh
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id
                WHERE lp.id = ? AND ? BETWEEN hk.ngay_bat_dau AND hk.ngay_ket_thuc AND lh.thu = WEEKDAY(?) + 2
                  AND NOT EXISTS (SELECT 1 FROM bao_nghi bn WHERE bn.lich_hoc_id = lh.id
                                  AND bn.ngay_nghi = ? AND bn.trang_thai = 'DA_DUYET')
                UNION ALL
                SELECT db.tiet_bat_dau, db.tiet_ket_thuc FROM day_bu db
                JOIN bao_nghi bn ON bn.id = db.bao_nghi_id JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id
                WHERE lh.lop_hoc_phan_id = ? AND db.ngay_bu = ? AND db.trang_thai = 'DA_DUYET'
                ORDER BY tiet_bat_dau
                """, rs -> new TietHoc(rs.getInt(1), rs.getInt(2)), lopHocPhanId, ngay, ngay, ngay, lopHocPhanId, ngay);
    }

    public List<SinhVienDiemDanh> danhSach(Connection conn, long lopHocPhanId, LocalDate ngay, int tietBatDau)
            throws SQLException {
        return Sql.danhSach(conn, """
                SELECT dk.id, sv.ma_sv, sv.ho_ten, COALESCE(dd.trang_thai, 'CO_MAT') FROM dang_ky dk
                JOIN sinh_vien sv ON sv.id = dk.sinh_vien_id LEFT JOIN buoi_diem_danh b
                  ON b.lop_hoc_phan_id = dk.lop_hoc_phan_id AND b.ngay = ? AND b.tiet_bat_dau = ?
                LEFT JOIN diem_danh dd ON dd.buoi_diem_danh_id = b.id AND dd.dang_ky_id = dk.id
                WHERE dk.lop_hoc_phan_id = ? ORDER BY sv.ma_sv
                """, rs -> new SinhVienDiemDanh(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)),
                ngay, tietBatDau, lopHocPhanId);
    }

    public long buoi(Connection conn, long lopHocPhanId, LocalDate ngay, TietHoc tiet) throws SQLException {
        var cu = Sql.mot(conn, "SELECT id FROM buoi_diem_danh WHERE lop_hoc_phan_id=? AND ngay=? AND tiet_bat_dau=?",
                rs -> rs.getLong(1), lopHocPhanId, ngay, tiet.batDau());
        if (cu.isPresent()) return cu.get();
        return Sql.them(conn, """
                INSERT INTO buoi_diem_danh(lop_hoc_phan_id,ngay,tiet_bat_dau,tiet_ket_thuc) VALUES (?,?,?,?)
                """, lopHocPhanId, ngay, tiet.batDau(), tiet.ketThuc());
    }

    public void luu(Connection conn, long buoiId, long dangKyId, String trangThai) throws SQLException {
        Sql.ghi(conn, """
                INSERT INTO diem_danh(buoi_diem_danh_id,dang_ky_id,trang_thai) VALUES (?,?,?)
                ON DUPLICATE KEY UPDATE trang_thai=?
                """, buoiId, dangKyId, trangThai, trangThai);
    }
}
