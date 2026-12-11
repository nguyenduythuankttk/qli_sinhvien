package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.Lop;
import model.LopForm;
import model.LuaChon;

public class LopDao {

    private static final String LOP = "SELECT l.id, l.ma, l.ten, l.khoa_id, k.ten AS khoa "
            + "FROM lop l JOIN khoa k ON k.id = l.khoa_id ";

    private static final Sql.DocDong<Lop> DOC = rs -> new Lop(
            rs.getLong("id"), rs.getString("ma"), rs.getString("ten"), rs.getLong("khoa_id"), rs.getString("khoa"));

    public List<Lop> danhSach(Connection conn, String tuKhoa) throws SQLException {
        String mau = Sql.chua(tuKhoa);
        return Sql.danhSach(conn, LOP + "WHERE l.ma LIKE ? OR l.ten LIKE ? OR k.ten LIKE ? ORDER BY l.ma",
                DOC, mau, mau, mau);
    }

    public List<LuaChon> luaChon(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ma FROM lop ORDER BY ma",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ma")));
    }

    public Optional<Lop> tim(Connection conn, long lopId) throws SQLException {
        return Sql.mot(conn, LOP + "WHERE l.id = ?", DOC, lopId);
    }

    public long them(Connection conn, LopForm form) throws SQLException {
        return Sql.them(conn, "INSERT INTO lop (ma, ten, khoa_id) VALUES (?, ?, ?)",
                form.ma(), form.ten(), form.khoaId());
    }

    public int capNhat(Connection conn, long lopId, LopForm form) throws SQLException {
        return Sql.ghi(conn, "UPDATE lop SET ma = ?, ten = ?, khoa_id = ? WHERE id = ?",
                form.ma(), form.ten(), form.khoaId(), lopId);
    }

    public int xoa(Connection conn, long lopId) throws SQLException {
        return Sql.ghi(conn, "DELETE FROM lop WHERE id = ?", lopId);
    }
}
