package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.HocPhan;
import model.LuaChon;

public class HocPhanDao {
    private static final Sql.DocDong<HocPhan> DOC = rs -> new HocPhan(rs.getLong("id"),
            rs.getString("ma"),
            rs.getString("ten"),
            rs.getInt("so_tin_chi"),
            rs.getLong("khoa_id"),
            rs.getObject("hoc_phan_truoc_id", Long.class));

    public List<HocPhan> danhSach(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, """
                SELECT id, ma, ten, so_tin_chi, khoa_id, hoc_phan_truoc_id FROM hoc_phan
                WHERE ma LIKE ? OR ten LIKE ? ORDER BY ma
                """, DOC, mau, mau);
    }

    public Optional<HocPhan> tim(Connection conn, long hocPhanId) throws SQLException {
        return Sql.mot(conn, "SELECT id, ma, ten, so_tin_chi, khoa_id, hoc_phan_truoc_id FROM hoc_phan WHERE id = ?", DOC, hocPhanId);
    }

    public List<LuaChon> luaChon(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, CONCAT(ma, ' · ', ten) AS ten FROM hoc_phan ORDER BY ma",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ten")));
    }

    public long them(Connection conn, HocPhan dong) throws SQLException {
        return Sql.them(conn, """
                INSERT INTO hoc_phan (ma, ten, so_tin_chi, khoa_id, hoc_phan_truoc_id) VALUES (?, ?, ?, ?, ?)
                """, dong.ma(), dong.ten(), dong.soTinChi(), dong.khoaId(), dong.hocPhanTruocId());
    }

    public int capNhat(Connection conn, long hocPhanId, HocPhan dong) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE hoc_phan SET ma = ?, ten = ?, so_tin_chi = ?, khoa_id = ?, hoc_phan_truoc_id = ? WHERE id = ?
                """, dong.ma(), dong.ten(), dong.soTinChi(), dong.khoaId(), dong.hocPhanTruocId(), hocPhanId);
    }

    public int xoa(Connection conn, long hocPhanId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM hoc_phan WHERE id = ?", hocPhanId);
    }

    public List<HocPhan> khoaDanhSach(Connection conn) throws SQLException {
        return Sql.danhSach(conn, """
                SELECT id, ma, ten, so_tin_chi, khoa_id, hoc_phan_truoc_id FROM hoc_phan ORDER BY id FOR UPDATE
                """, DOC);
    }
}
