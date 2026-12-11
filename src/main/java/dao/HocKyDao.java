package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import model.HocKy;
import model.LuaChon;

public class HocKyDao {
    private static final Sql.DocDong<HocKy> DOC = rs -> new HocKy(rs.getLong("id"),
            rs.getString("ten"),
            rs.getObject("ngay_bat_dau", LocalDate.class),
            rs.getObject("ngay_ket_thuc", LocalDate.class),
            rs.getObject("dk_mo_luc", LocalDateTime.class),
            rs.getObject("dk_dong_luc", LocalDateTime.class),
            rs.getInt("tin_chi_toi_da"));

    public List<HocKy> danhSach(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, """
                SELECT id, ten, ngay_bat_dau, ngay_ket_thuc, dk_mo_luc, dk_dong_luc, tin_chi_toi_da FROM hoc_ky
                WHERE ten LIKE ? ORDER BY ten
                """, DOC, mau);
    }

    public Optional<HocKy> tim(Connection conn, long hocKyId) throws SQLException {
        return Sql.mot(conn, "SELECT id, ten, ngay_bat_dau, ngay_ket_thuc, dk_mo_luc, dk_dong_luc, tin_chi_toi_da FROM hoc_ky WHERE id = ?", DOC, hocKyId);
    }

    public List<LuaChon> luaChon(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ten AS ten FROM hoc_ky ORDER BY ten",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ten")));
    }

    public long them(Connection conn, HocKy dong) throws SQLException {
        return Sql.them(conn, """
                INSERT INTO hoc_ky (ten, ngay_bat_dau, ngay_ket_thuc, dk_mo_luc, dk_dong_luc, tin_chi_toi_da) VALUES (?, ?, ?, ?, ?, ?)
                """, dong.ten(), dong.ngayBatDau(), dong.ngayKetThuc(), dong.dkMoLuc(), dong.dkDongLuc(), dong.tinChiToiDa());
    }

    public int capNhat(Connection conn, long hocKyId, HocKy dong) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE hoc_ky SET ten = ?, ngay_bat_dau = ?, ngay_ket_thuc = ?, dk_mo_luc = ?, dk_dong_luc = ?, tin_chi_toi_da = ? WHERE id = ?
                """, dong.ten(), dong.ngayBatDau(), dong.ngayKetThuc(), dong.dkMoLuc(), dong.dkDongLuc(), dong.tinChiToiDa(), hocKyId);
    }

    public int xoa(Connection conn, long hocKyId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM hoc_ky WHERE id = ?", hocKyId);
    }

    public Optional<HocKy> khoa(Connection conn, long hocKyId) throws SQLException {
        return Sql.mot(conn, """
                SELECT id, ten, ngay_bat_dau, ngay_ket_thuc, dk_mo_luc, dk_dong_luc, tin_chi_toi_da FROM hoc_ky WHERE id = ? FOR UPDATE
                """, DOC, hocKyId);
    }

    public boolean daMoLop(Connection conn, long hocKyId) throws SQLException {
        return Sql.dem(conn, "SELECT COUNT(*) FROM lop_hoc_phan WHERE hoc_ky_id = ?", hocKyId) > 0;
    }

    public Optional<HocKy> macDinhDangKy(Connection conn) throws SQLException {
        return Sql.mot(conn, """
                SELECT id, ten, ngay_bat_dau, ngay_ket_thuc, dk_mo_luc, dk_dong_luc, tin_chi_toi_da FROM hoc_ky
                ORDER BY CASE WHEN CURRENT_TIMESTAMP BETWEEN dk_mo_luc AND dk_dong_luc THEN 0
                              WHEN dk_mo_luc > CURRENT_TIMESTAMP THEN 1 ELSE 2 END,
                         ABS(TIMESTAMPDIFF(SECOND, CURRENT_TIMESTAMP, dk_mo_luc)), id DESC
                LIMIT 1
                """, DOC);
    }
}
