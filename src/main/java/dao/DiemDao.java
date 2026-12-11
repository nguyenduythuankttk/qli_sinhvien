package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.DongDiem;
import model.LopDay;
import model.MonHoc;
import model.MonTheoKy;
import util.QuyDoiDiem;

public class DiemDao {

    private static final String LOP_DAY = "SELECT l.id, l.ma, hp.ten AS hoc_phan, hk.ten AS hoc_ky, l.da_chot_diem, "
            + "(SELECT COUNT(*) FROM dang_ky dk WHERE dk.lop_hoc_phan_id = l.id) AS si_so "
            + "FROM lop_hoc_phan l JOIN hoc_phan hp ON hp.id = l.hoc_phan_id JOIN hoc_ky hk ON hk.id = l.hoc_ky_id "
            + "JOIN giang_vien gv ON gv.id = l.giang_vien_id "
            + "WHERE gv.tai_khoan_id = ? AND hk.ngay_bat_dau <= CURDATE() ";

    private static final Sql.DocDong<LopDay> DOC_LOP_DAY = rs -> new LopDay(
            rs.getLong("id"), rs.getString("ma"), rs.getString("hoc_phan"), rs.getString("hoc_ky"),
            rs.getInt("si_so"), rs.getBoolean("da_chot_diem"));

    public List<LopDay> lopDay(Connection conn, long taiKhoanId) throws SQLException {
        return Sql.danhSach(conn, LOP_DAY + "ORDER BY hk.ngay_bat_dau DESC, l.ma", DOC_LOP_DAY, taiKhoanId);
    }

    public Optional<LopDay> timLopDay(Connection conn, long taiKhoanId, long lopHocPhanId) throws SQLException {
        return Sql.mot(conn, LOP_DAY + "AND l.id = ?", DOC_LOP_DAY, taiKhoanId, lopHocPhanId);
    }

    public void giuLop(Connection conn, long lopHocPhanId) throws SQLException {
        Sql.mot(conn, "SELECT id FROM lop_hoc_phan WHERE id = ? FOR UPDATE", rs -> rs.getLong("id"), lopHocPhanId);
    }

    public List<DongDiem> diemCuaLop(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.danhSach(conn, "SELECT dk.id, sv.ma_sv, sv.ho_ten, d.diem_qt, d.diem_thi FROM dang_ky dk "
                        + "JOIN sinh_vien sv ON sv.id = dk.sinh_vien_id LEFT JOIN diem d ON d.dang_ky_id = dk.id "
                        + "WHERE dk.lop_hoc_phan_id = ? ORDER BY sv.ma_sv",
                rs -> new DongDiem(rs.getLong("id"), rs.getString("ma_sv"), rs.getString("ho_ten"),
                        rs.getBigDecimal("diem_qt"), rs.getBigDecimal("diem_thi")), lopHocPhanId);
    }

    public void luu(Connection conn, long dangKyId, BigDecimal diemQt, BigDecimal diemThi) throws SQLException {
        Sql.ghi(conn, "INSERT INTO diem (dang_ky_id, diem_qt, diem_thi) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE diem_qt = VALUES(diem_qt), diem_thi = VALUES(diem_thi)",
                dangKyId, diemQt, diemThi);
    }

    public int chot(Connection conn, long lopHocPhanId) throws SQLException {
        return Sql.ghi(conn, "UPDATE lop_hoc_phan SET da_chot_diem = TRUE WHERE id = ?", lopHocPhanId);
    }

    public List<MonTheoKy> cacMon(Connection conn, long sinhVienId) throws SQLException {
        return Sql.danhSach(conn, "SELECT hk.id AS hoc_ky_id, hk.ten AS hoc_ky, hp.ten AS hoc_phan, hp.so_tin_chi, "
                        + "l.da_chot_diem, d.diem_qt, d.diem_thi FROM dang_ky dk "
                        + "JOIN lop_hoc_phan l ON l.id = dk.lop_hoc_phan_id JOIN hoc_phan hp ON hp.id = l.hoc_phan_id "
                        + "JOIN hoc_ky hk ON hk.id = l.hoc_ky_id LEFT JOIN diem d ON d.dang_ky_id = dk.id "
                        + "WHERE dk.sinh_vien_id = ? ORDER BY hk.ngay_bat_dau DESC, hp.ten",
                rs -> new MonTheoKy(rs.getLong("hoc_ky_id"), rs.getString("hoc_ky"),
                        new MonHoc(rs.getString("hoc_phan"), rs.getInt("so_tin_chi"), rs.getBoolean("da_chot_diem"),
                                rs.getBigDecimal("diem_qt"), rs.getBigDecimal("diem_thi"))), sinhVienId);
    }

    public boolean daDat(Connection conn, long sinhVienId, long hocPhanId) throws SQLException {
        return Sql.danhSach(conn, "SELECT hp.ten, hp.so_tin_chi, d.diem_qt, d.diem_thi FROM dang_ky dk "
                        + "JOIN lop_hoc_phan l ON l.id = dk.lop_hoc_phan_id JOIN hoc_phan hp ON hp.id = l.hoc_phan_id "
                        + "JOIN diem d ON d.dang_ky_id = dk.id "
                        + "WHERE dk.sinh_vien_id = ? AND l.hoc_phan_id = ? AND l.da_chot_diem",
                rs -> new MonHoc(rs.getString("ten"), rs.getInt("so_tin_chi"), true,
                        rs.getBigDecimal("diem_qt"), rs.getBigDecimal("diem_thi")), sinhVienId, hocPhanId)
                .stream().anyMatch(mon -> QuyDoiDiem.dat(mon.tong()));
    }
}
