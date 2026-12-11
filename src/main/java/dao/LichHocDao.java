package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import model.HocKy;
import model.LichHoc;
import model.TietHoc;
import util.KhongTimThayException;

public class LichHocDao {
    private static final Sql.DocDong<LichHoc> DOC = rs -> new LichHoc(rs.getLong("id"), rs.getLong("phong_id"),
            rs.getString("phong"), rs.getInt("thu"),
            new TietHoc(rs.getInt("tiet_bat_dau"), rs.getInt("tiet_ket_thuc")));

    public List<LichHoc> cuaLop(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.danhSach(conn, """
                SELECT lh.*, p.ma AS phong FROM lich_hoc lh JOIN phong_hoc p ON p.id = lh.phong_id
                WHERE lh.lop_hoc_phan_id = ? ORDER BY lh.thu, lh.tiet_bat_dau, lh.id
                """, DOC, lopHocPhanId);
    }

    public void khoaTaiNguyen(Connection conn, long giangVienId, long phongId) throws SQLException {
        Sql.mot(conn, "SELECT id FROM giang_vien WHERE id = ? FOR UPDATE", rs -> rs.getLong(1), giangVienId)
                .orElseThrow(KhongTimThayException::new);
        Sql.mot(conn, "SELECT id FROM phong_hoc WHERE id = ? FOR UPDATE", rs -> rs.getLong(1), phongId)
                .orElseThrow(KhongTimThayException::new);
    }

    public boolean trungLichTuan(Connection conn, long giangVienId, HocKy ky, LichHoc lich) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*) FROM lich_hoc lh
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id
                WHERE lh.thu = ? AND lh.tiet_bat_dau <= ? AND lh.tiet_ket_thuc >= ?
                AND (lh.phong_id = ? OR lp.giang_vien_id = ?)
                AND DATEDIFF(LEAST(hk.ngay_ket_thuc, ?), GREATEST(hk.ngay_bat_dau, ?))
                    >= MOD(lh.thu - (WEEKDAY(GREATEST(hk.ngay_bat_dau, ?)) + 2) + 7, 7)
                """, lich.thu(), lich.tiet().ketThuc(), lich.tiet().batDau(), lich.phongId(), giangVienId,
                ky.ngayKetThuc(), ky.ngayBatDau(), ky.ngayBatDau()) > 0 || Sql.dem(conn, """
                SELECT COUNT(*) FROM lich_thi lt JOIN lop_hoc_phan lp ON lp.id=lt.lop_hoc_phan_id
                WHERE lt.ngay_thi BETWEEN ? AND ? AND WEEKDAY(lt.ngay_thi)+2=?
                AND lt.tiet_bat_dau<=? AND lt.tiet_ket_thuc>=? AND (lt.phong_id=? OR lp.giang_vien_id=?)
                """, ky.ngayBatDau(), ky.ngayKetThuc(), lich.thu(), lich.tiet().ketThuc(),
                lich.tiet().batDau(), lich.phongId(), giangVienId) > 0;
    }

    public boolean trungBuoiBu(Connection conn, long giangVienId, HocKy ky, LichHoc lich) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*) FROM day_bu db
                JOIN bao_nghi bn ON bn.id = db.bao_nghi_id JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id
                WHERE db.trang_thai = 'DA_DUYET' AND db.ngay_bu BETWEEN ? AND ?
                AND WEEKDAY(db.ngay_bu) + 2 = ? AND db.tiet_bat_dau <= ? AND db.tiet_ket_thuc >= ?
                AND (db.phong_id = ? OR lp.giang_vien_id = ?)
                """, ky.ngayBatDau(), ky.ngayKetThuc(), lich.thu(), lich.tiet().ketThuc(),
                lich.tiet().batDau(), lich.phongId(), giangVienId) > 0;
    }

    public long them(Connection conn, long lopHocPhanId, LichHoc lich) throws SQLException {
        return Sql.them(conn, """
                INSERT INTO lich_hoc (lop_hoc_phan_id, phong_id, thu, tiet_bat_dau, tiet_ket_thuc)
                VALUES (?, ?, ?, ?, ?)
                """, lopHocPhanId, lich.phongId(), lich.thu(), lich.tiet().batDau(), lich.tiet().ketThuc());
    }

    public int xoa(Connection conn, long lopHocPhanId, long lichHocId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM lich_hoc WHERE id = ? AND lop_hoc_phan_id = ?", lichHocId, lopHocPhanId);
    }

    public boolean trungTaiNguyenNgay(Connection conn, long giangVienId, long phongId, LocalDate ngay,
                                     TietHoc tiet, long dayBuId) throws SQLException {
        return trungTaiNguyenNgay(conn, giangVienId, phongId, ngay, tiet, dayBuId, 0);
    }

    public boolean trungTaiNguyenNgay(Connection conn, long giangVienId, long phongId, LocalDate ngay,
                                      TietHoc tiet, long dayBuId, long lopThiBoQua) throws SQLException {
        return Sql.dem(conn, """
                SELECT COUNT(*) FROM lich_hoc lh
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id JOIN hoc_ky hk ON hk.id = lp.hoc_ky_id
                WHERE ? BETWEEN hk.ngay_bat_dau AND hk.ngay_ket_thuc
                AND lh.thu = ? AND lh.tiet_bat_dau <= ? AND lh.tiet_ket_thuc >= ?
                AND (lh.phong_id = ? OR lp.giang_vien_id = ?)
                AND NOT EXISTS (SELECT 1 FROM bao_nghi bn WHERE bn.lich_hoc_id = lh.id
                         AND bn.ngay_nghi = ? AND bn.trang_thai = 'DA_DUYET')
                """, ngay, ngay.getDayOfWeek().getValue() + 1, tiet.ketThuc(), tiet.batDau(),
                phongId, giangVienId, ngay) > 0 || Sql.dem(conn, """
                SELECT COUNT(*) FROM day_bu db
                JOIN bao_nghi bn ON bn.id = db.bao_nghi_id JOIN lich_hoc lh ON lh.id = bn.lich_hoc_id
                JOIN lop_hoc_phan lp ON lp.id = lh.lop_hoc_phan_id
                WHERE db.id <> ? AND db.trang_thai = 'DA_DUYET' AND db.ngay_bu = ?
                AND db.tiet_bat_dau <= ? AND db.tiet_ket_thuc >= ?
                AND (db.phong_id = ? OR lp.giang_vien_id = ?)
                """, dayBuId, ngay, tiet.ketThuc(), tiet.batDau(), phongId, giangVienId) > 0 || Sql.dem(conn, """
                SELECT COUNT(*) FROM lich_thi lt JOIN lop_hoc_phan lp ON lp.id=lt.lop_hoc_phan_id
                WHERE lp.id<>? AND lt.ngay_thi=? AND lt.tiet_bat_dau<=? AND lt.tiet_ket_thuc>=?
                AND (lt.phong_id=? OR lp.giang_vien_id=?)
                """, lopThiBoQua, ngay, tiet.ketThuc(), tiet.batDau(), phongId, giangVienId) > 0;
    }
}
