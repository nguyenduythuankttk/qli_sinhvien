package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.PhongHoc;
import model.LuaChon;

public class PhongHocDao {
    private static final Sql.DocDong<PhongHoc> DOC = rs -> new PhongHoc(rs.getLong("id"),
            rs.getString("ma"),
            rs.getInt("suc_chua"));

    public List<PhongHoc> danhSach(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, """
                SELECT id, ma, suc_chua FROM phong_hoc
                WHERE ma LIKE ? ORDER BY ma
                """, DOC, mau);
    }

    public Optional<PhongHoc> tim(Connection conn, long phongId) throws SQLException {
        return Sql.mot(conn, "SELECT id, ma, suc_chua FROM phong_hoc WHERE id = ?", DOC, phongId);
    }

    public List<LuaChon> luaChon(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ma AS ten FROM phong_hoc ORDER BY ma",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ten")));
    }

    public long them(Connection conn, PhongHoc dong) throws SQLException {
        return Sql.them(conn, """
                INSERT INTO phong_hoc (ma, suc_chua) VALUES (?, ?)
                """, dong.ma(), dong.sucChua());
    }

    public int capNhat(Connection conn, long phongId, PhongHoc dong) throws SQLException {
        return Sql.ghi(conn, """
                UPDATE phong_hoc SET ma = ?, suc_chua = ? WHERE id = ?
                """, dong.ma(), dong.sucChua(), phongId);
    }

    public int xoa(Connection conn, long phongId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM phong_hoc WHERE id = ?", phongId);
    }
}
