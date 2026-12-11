package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import model.LuaChon;
import model.QuyenHan;
import model.VaiTro;

public class VaiTroDao {

    private static final String QUYEN_CUA_TAI_KHOAN = "FROM tai_khoan tk "
            + "JOIN vai_tro_quyen vq ON vq.vai_tro_id = tk.vai_tro_id JOIN quyen q ON q.id = vq.quyen_id "
            + "WHERE tk.id = ? AND tk.trang_thai = 'HOAT_DONG'";

    public Set<String> quyenCuaTaiKhoan(Connection conn, long taiKhoanId) throws SQLException {
        return new HashSet<>(Sql.danhSach(conn, "SELECT q.ma " + QUYEN_CUA_TAI_KHOAN,
                rs -> rs.getString("ma"), taiKhoanId));
    }

    public boolean coQuyen(Connection conn, long taiKhoanId, String maQuyen) throws SQLException {
        return Sql.dem(conn, "SELECT COUNT(*) " + QUYEN_CUA_TAI_KHOAN + " AND q.ma = ?", taiKhoanId, maQuyen) > 0;
    }

    public List<QuyenHan> tatCaQuyen(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ma, ten FROM quyen ORDER BY id",
                rs -> new QuyenHan(rs.getLong("id"), rs.getString("ma"), rs.getString("ten")));
    }

    public List<VaiTro> danhSach(Connection conn) throws SQLException {
        List<VaiTro> vaiTro = new ArrayList<>();
        for (long vaiTroId : Sql.danhSach(conn, "SELECT id FROM vai_tro ORDER BY id", rs -> rs.getLong("id"))) {
            vaiTro.add(docVaiTro(conn, vaiTroId, "").orElseThrow());
        }
        return vaiTro;
    }

    public Optional<VaiTro> khoaDeSua(Connection conn, long vaiTroId) throws SQLException {
        return docVaiTro(conn, vaiTroId, " FOR UPDATE");
    }

    public void ganQuyen(Connection conn, long vaiTroId, Set<Long> quyenIds) throws SQLException {
        Sql.ghi(conn, "DELETE FROM vai_tro_quyen WHERE vai_tro_id = ?", vaiTroId);
        for (long quyenId : quyenIds) {
            Sql.ghi(conn, "INSERT INTO vai_tro_quyen (vai_tro_id, quyen_id) VALUES (?, ?)", vaiTroId, quyenId);
        }
    }

    public List<LuaChon> khongCanHoSo(Connection conn) throws SQLException {
        return Sql.danhSach(conn, "SELECT id, ten FROM vai_tro WHERE ma NOT IN ('GIANG_VIEN', 'SINH_VIEN') ORDER BY id",
                rs -> new LuaChon(rs.getLong("id"), rs.getString("ten")));
    }

    private static Optional<VaiTro> docVaiTro(Connection conn, long vaiTroId, String khoa) throws SQLException {
        Set<Long> quyenIds = new HashSet<>(Sql.danhSach(conn,
                "SELECT quyen_id FROM vai_tro_quyen WHERE vai_tro_id = ?", rs -> rs.getLong("quyen_id"), vaiTroId));
        return Sql.mot(conn, "SELECT id, ma, ten FROM vai_tro WHERE id = ?" + khoa,
                rs -> new VaiTro(rs.getLong("id"), rs.getString("ma"), rs.getString("ten"), quyenIds), vaiTroId);
    }
}
