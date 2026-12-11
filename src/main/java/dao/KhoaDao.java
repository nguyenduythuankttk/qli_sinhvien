package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.Khoa;
import model.KhoaForm;
import model.LuaChon;

public class KhoaDao {

    private static final Sql.DocDong<Khoa> DOC =
            rs -> new Khoa(rs.getLong("id"), rs.getString("ma"), rs.getString("ten"));

    public List<Khoa> danhSach(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, "SELECT id, ma, ten FROM khoa WHERE ma LIKE ? OR ten LIKE ? ORDER BY ma",
                DOC, mau, mau);
    }

    public List<LuaChon> luaChon(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ten FROM khoa ORDER BY ten",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ten")));
    }

    public Optional<Khoa> tim(Connection conn, long khoaId) throws SQLException {
        return Sql.mot(conn, "SELECT id, ma, ten FROM khoa WHERE id = ?", DOC, khoaId);
    }

    public long them(Connection conn, KhoaForm form) throws SQLException {
        return Sql.them(conn, "INSERT INTO khoa (ma, ten) VALUES (?, ?)", form.ma(), form.ten());
    }

    public int capNhat(Connection conn, long khoaId, KhoaForm form) throws SQLException {
        return Sql.ghi(conn, "UPDATE khoa SET ma = ?, ten = ? WHERE id = ?", form.ma(), form.ten(), khoaId);
    }

    public int xoa(Connection conn, long khoaId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM khoa WHERE id = ?", khoaId);
    }
}
